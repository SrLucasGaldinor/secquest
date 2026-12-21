package com.secquest.loja;

import com.secquest.conquista.ConquistaService;
import com.secquest.descanso.DescansoRepository;
import com.secquest.jogo.DiaGanhoRepository;
import com.secquest.jogo.TravaDoJogo;
import com.secquest.registro.RegistroRepository;
import com.secquest.regras.Catalogo;
import com.secquest.regras.ConflitoRegraException;
import com.secquest.regras.Loja;
import com.secquest.regras.NaoEncontradoException;
import com.secquest.regras.Ofensiva;
import com.secquest.regras.Semana;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LojaService {

    private final CompraBonusRepository compras;
    private final BadgeCompradoRepository badges;
    private final DiaGanhoRepository diasGanhos;
    private final RegistroRepository registros;
    private final DescansoRepository descansos;
    private final ConquistaService conquistas;
    private final TravaDoJogo trava;
    private final Clock clock;

    public LojaService(CompraBonusRepository compras, BadgeCompradoRepository badges, DiaGanhoRepository diasGanhos,
            RegistroRepository registros, DescansoRepository descansos, ConquistaService conquistas,
            TravaDoJogo trava, Clock clock) {
        this.compras = compras;
        this.badges = badges;
        this.diasGanhos = diasGanhos;
        this.registros = registros;
        this.descansos = descansos;
        this.conquistas = conquistas;
        this.trava = trava;
        this.clock = clock;
    }

    /** Circuitos dos dias perfeitos menos o que já foi gasto. */
    public long saldo() {
        return diasGanhos.somarCircuitos() - badges.somarPrecos() - compras.somarPrecos();
    }

    public LojaResposta.BadgeEquipado equipado() {
        return badges.findFirstByEquipadoTrue()
                .flatMap(b -> Catalogo.badge(b.getBadgeId()))
                .map(b -> new LojaResposta.BadgeEquipado(b.id(), b.nome()))
                .orElse(null);
    }

    /** XP extra que uma sessão de {@code minutos} renderia agora. Não grava. */
    public int bonusPrevisto(int minutos) {
        return Loja.aplicar(fila(compras.findAllByOrderByIdAsc()), minutos).bonusXp();
    }

    /** Consome a fila na ordem da compra e devolve o XP extra. Chame dentro da transação já travada. */
    public int consumir(int minutos) {
        List<CompraBonus> todas = compras.findAllByOrderByIdAsc();
        Loja.Consumo consumo = Loja.aplicar(fila(todas), minutos);
        todas.forEach(c -> {
            Integer usado = consumo.usado().get(c.getId());
            if (usado != null) {
                c.usar(usado);
            }
        });
        return consumo.bonusXp();
    }

    private static List<Loja.Compra> fila(List<CompraBonus> todas) {
        return todas.stream()
                .flatMap(c -> Catalogo.bonus(c.getBonusId()).stream()
                        .map(b -> new Loja.Compra(c.getId(), b, c.getUsadoMinutos())))
                .filter(c -> c.restante() > 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public LojaResposta estado() {
        int ofensiva = ofensivaAtual();
        Map<String, BadgeComprado> meus = badges.findAll().stream()
                .collect(Collectors.toMap(BadgeComprado::getBadgeId, Function.identity()));
        List<LojaResposta.Grupo> grupos = Catalogo.GRUPOS.stream()
                .map(g -> new LojaResposta.Grupo(g.id(), g.nome(), Catalogo.BADGES.stream()
                        .filter(b -> b.grupo().equals(g.id()))
                        .map(b -> new LojaResposta.Badge(b.id(), b.nome(), b.preco(), meus.containsKey(b.id()),
                                meus.containsKey(b.id()) && meus.get(b.id()).isEquipado()))
                        .toList()))
                .toList();
        List<LojaResposta.Bonus> bonus = Catalogo.BONUS.stream()
                .map(b -> new LojaResposta.Bonus(b.id(), b.nome(), b.multiplicador(), b.horas(), b.preco(),
                        b.ofensivaMinima()))
                .toList();
        List<LojaResposta.NaFila> naFila = fila(compras.findAllByOrderByIdAsc()).stream()
                .map(c -> new LojaResposta.NaFila(c.id(), c.bonus().nome(), c.restante(), c.bonus().minutos()))
                .toList();
        return new LojaResposta(saldo(), ofensiva, comprasNaSemana(), Loja.limiteDaSemana(ofensiva),
                Catalogo.LIMITE_SEMANAL, Catalogo.LIMITE_SEMANAL_ALTO, Catalogo.OFENSIVA_DO_LIMITE_ALTO,
                equipado(), grupos, bonus, naFila);
    }

    /** Comprar um badge já o equipa. */
    @Transactional
    public LojaResposta comprarBadge(String id) {
        trava.travar();
        Catalogo.Badge badge = badgeDoCatalogo(id);
        if (badges.existsById(id)) {
            throw new ConflitoRegraException("Você já tem este badge.");
        }
        Loja.recusaPorSaldo(badge.preco(), saldo()).ifPresent(motivo -> {
            throw new ConflitoRegraException(motivo);
        });
        desequipar();
        BadgeComprado novo = new BadgeComprado(id, badge.preco(), LocalDate.now(clock));
        novo.equipar(true);
        badges.save(novo);
        conquistas.sincronizar();
        return estado();
    }

    @Transactional
    public LojaResposta equiparBadge(String id) {
        trava.travar();
        badgeDoCatalogo(id);
        BadgeComprado meu = badges.findById(id)
                .orElseThrow(() -> new ConflitoRegraException("Compre o badge antes de equipar."));
        desequipar();
        meu.equipar(true);
        return estado();
    }

    @Transactional
    public LojaResposta removerBadge(String id) {
        trava.travar();
        badgeDoCatalogo(id);
        badges.findById(id).ifPresent(b -> b.equipar(false));
        return estado();
    }

    @Transactional
    public LojaResposta comprarBonus(String id) {
        trava.travar();
        Catalogo.Bonus bonus = Catalogo.bonus(id)
                .orElseThrow(() -> new NaoEncontradoException("Bônus não encontrado."));
        Loja.recusaDoBonus(bonus, ofensivaAtual(), comprasNaSemana(), saldo()).ifPresent(motivo -> {
            throw new ConflitoRegraException(motivo);
        });
        compras.save(new CompraBonus(id, bonus.preco(), LocalDate.now(clock)));
        return estado();
    }

    private static Catalogo.Badge badgeDoCatalogo(String id) {
        return Catalogo.badge(id).orElseThrow(() -> new NaoEncontradoException("Badge não encontrado."));
    }

    private void desequipar() {
        badges.findAll().forEach(b -> b.equipar(false));
    }

    private int ofensivaAtual() {
        return Ofensiva.calcular(registros.datasComRegistro(), descansos.datas(), LocalDate.now(clock)).atual();
    }

    private long comprasNaSemana() {
        LocalDate segunda = Semana.segunda(LocalDate.now(clock));
        return compras.countByCompradoEmBetween(segunda, segunda.plusDays(6));
    }
}
