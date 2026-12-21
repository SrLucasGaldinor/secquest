package com.secquest.registro;

import com.secquest.regras.Sessao;
import com.secquest.regras.Categoria;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistroRepository extends JpaRepository<Registro, Long> {

    /** Totais de uma atividade, calculados no banco em uma consulta só. */
    interface ResumoDaAtividade {
        Long getAtividadeId();

        Long getMinutos();

        Long getSessoes();

        LocalDate getUltimaSessao();
    }

    interface MinutosDaCategoria {
        Categoria getCategoria();

        Long getMinutos();
    }

    String SESSAO = "new com.secquest.regras.Sessao(r.data, r.atividade.categoria, r.minutos, r.paginas, r.bonusXp)";

    /** Todo o histórico, no formato que as regras puras usam. */
    @Query("select " + SESSAO + " from Registro r")
    List<Sessao> sessoes();

    @Query("select " + SESSAO + " from Registro r where r.data = :dia")
    List<Sessao> sessoesDoDia(@Param("dia") LocalDate dia);

    @Query("select coalesce(sum(r.bonusXp), 0) from Registro r")
    long somarBonus();

    /** Registros do período, mais recentes primeiro. */
    @Query("""
            select r from Registro r join fetch r.atividade
            where r.data between :inicio and :fim
            order by r.data desc, r.criadoEm desc, r.id desc
            """)
    List<Registro> doPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("select distinct r.data from Registro r")
    Set<LocalDate> datasComRegistro();

    @Query("select min(r.data) from Registro r")
    LocalDate primeiraData();

    @Query("select count(distinct r.data) from Registro r")
    long contarDiasComRegistro();

    @Query("select coalesce(sum(r.minutos), 0) from Registro r")
    long somarMinutos();

    @Query("select coalesce(sum(r.minutos), 0) from Registro r where r.data between :inicio and :fim")
    long somarMinutosEntre(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

    @Query("""
            select r.atividade.categoria as categoria, sum(r.minutos) as minutos
            from Registro r group by r.atividade.categoria
            """)
    List<MinutosDaCategoria> somarMinutosPorCategoria();

    @Query("""
            select r.atividade.id as atividadeId, sum(r.minutos) as minutos, count(r) as sessoes,
                   max(r.data) as ultimaSessao
            from Registro r group by r.atividade.id
            """)
    List<ResumoDaAtividade> resumirPorAtividade();

    @Query("""
            select r.atividade.id as atividadeId, sum(r.minutos) as minutos, count(r) as sessoes,
                   max(r.data) as ultimaSessao
            from Registro r where r.atividade.id = :id group by r.atividade.id
            """)
    Optional<ResumoDaAtividade> resumirDaAtividade(@Param("id") Long atividadeId);

    /** As 6 sessões mais recentes: data mais nova primeiro e, no mesmo dia, a lançada por último. */
    List<Registro> findTop6ByAtividade_IdOrderByDataDescIdDesc(Long atividadeId);
}
