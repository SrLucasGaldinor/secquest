package com.secquest.regras;

import java.util.List;
import java.util.Optional;

/**
 * Catálogo da Loja e das conquistas, igual ao do protótipo. O CatalogoTest compara item a item com
 * {@code vetores/catalogo-loja-conquistas.json}. O servidor é a única fonte destes textos, preços e metas.
 */
public final class Catalogo {

    public record Grupo(String id, String nome) {
    }

    public record Badge(String id, String grupo, String nome, int preco) {
    }

    public record Bonus(String id, int multiplicador, int horas, int preco, int ofensivaMinima) {
        public int minutos() {
            return horas * 60;
        }

        /** MEGABIT é o dobro e GIGABIT o triplo, como no protótipo. */
        public String nome() {
            return (multiplicador == 2 ? "MEGABIT" : "GIGABIT") + " - " + horas + (horas == 1 ? " Hora" : " Horas");
        }
    }

    /** metrica é a chave de {@link Conquistas#metricas}; unidade e formato podem ser nulos. */
    public record Conquista(String id, String familia, String dificuldade, String metrica, long meta,
            String unidade, String formato, String nome, String descricao) {
    }

    public static final int CIRCUITOS_MINIMO = 3;
    public static final int CIRCUITOS_MAXIMO = 10;
    public static final int LIMITE_SEMANAL = 3;
    public static final int LIMITE_SEMANAL_ALTO = 5;
    public static final int OFENSIVA_DO_LIMITE_ALTO = 90;

    public static final List<Grupo> GRUPOS = List.of(
            new Grupo("chapeus", "chapéus"),
            new Grupo("comum", "comum"),
            new Grupo("raro", "raro"),
            new Grupo("epico", "épico"),
            new Grupo("lendario", "lendário"));

    public static final List<Badge> BADGES = List.of(
            new Badge("green", "chapeus", "Green Hat", 50),
            new Badge("blue", "chapeus", "Blue Hat", 100),
            new Badge("white", "chapeus", "White Hat", 150),
            new Badge("gray", "chapeus", "Gray Hat", 200),
            new Badge("red", "chapeus", "Red Hat", 300),
            new Badge("purple", "chapeus", "Purple Hat", 400),
            new Badge("black", "chapeus", "Black Hat", 600),
            new Badge("cadeado", "comum", "Cadeado", 60),
            new Badge("chave", "comum", "Chave Mestra", 80),
            new Badge("terminal", "comum", "Terminal", 90),
            new Badge("pendrive", "comum", "Pendrive Suspeito", 100),
            new Badge("escudo", "comum", "Escudo", 110),
            new Badge("bug", "comum", "Bug", 120),
            new Badge("firewall", "comum", "Firewall", 140),
            new Badge("digital", "comum", "Impressão Digital", 150),
            new Badge("wifi", "raro", "Antena Wi-Fi", 170),
            new Badge("placa", "raro", "Placa de Circuito", 190),
            new Badge("servidor", "raro", "Servidor", 210),
            new Badge("ctf", "raro", "Bandeira CTF", 230),
            new Badge("honeypot", "raro", "Honeypot", 260),
            new Badge("osint", "raro", "Olho OSINT", 290),
            new Badge("radar", "raro", "Radar", 320),
            new Badge("cripto", "raro", "Moeda Criptográfica", 350),
            new Badge("cofre", "epico", "Cofre", 400),
            new Badge("caveira", "epico", "Caveira", 450),
            new Badge("troia", "epico", "Cavalo de Troia", 500),
            new Badge("chuva", "epico", "Chuva de Código", 550),
            new Badge("mascara", "epico", "Máscara Digital", 600),
            new Badge("dragao", "lendario", "Dragão Digital", 750),
            new Badge("root", "lendario", "Prompt Root", 850),
            new Badge("bomba", "lendario", "Bomba Lógica", 1000));

    public static final List<Bonus> BONUS = List.of(
            new Bonus("x2-1", 2, 1, 12, 15),
            new Bonus("x2-2", 2, 2, 24, 15),
            new Bonus("x2-3", 2, 3, 36, 15),
            new Bonus("x3-1", 3, 1, 28, 45),
            new Bonus("x3-2", 3, 2, 56, 45),
            new Bonus("x3-3", 3, 3, 84, 45));

    public static final List<Conquista> CONQUISTAS = List.of(
            new Conquista("first", "reg", "Fácil", "sessions", 1,
                    null, null, "Hello, World", "Registre sua primeira sessão."),
            new Conquista("multi", "reg", "Fácil", "multi", 1,
                    null, null, "Multiclasse", "Registre Estudo, Leitura e Projeto no mesmo dia."),
            new Conquista("sessions25", "reg", "Fácil", "sessions", 25,
                    "sessões", null, "Rotina de Logs", "Registre 25 sessões."),
            new Conquista("reboot", "reg", "Fácil", "reboots", 1,
                    null, null, "Reboot", "Volte a registrar depois de 7 dias ou mais parado."),
            new Conquista("sessions100", "reg", "Média", "sessions", 100,
                    "sessões", null, "Syslog", "Registre 100 sessões."),
            new Conquista("marathon", "reg", "Média", "maxSess", 120,
                    null, "min", "Deep Work", "Fique 2 horas seguidas em uma única sessão."),
            new Conquista("dayMax", "reg", "Difícil", "dayMax", 360,
                    null, "min", "Hackathon", "Some 6 horas no mesmo dia, em qualquer categoria."),
            new Conquista("overclock", "reg", "Difícil", "maxSess", 240,
                    null, "min", "Overclock", "Fique 4 horas seguidas em uma única sessão."),
            new Conquista("sessions300", "reg", "Difícil", "sessions", 300,
                    "sessões", null, "SIEM Humano", "Registre 300 sessões."),
            new Conquista("streak3", "ofe", "Fácil", "best", 3,
                    "dias", null, "Handshake", "Alcance uma ofensiva de 3 dias."),
            new Conquista("streak7", "ofe", "Fácil", "best", 7,
                    "dias", null, "Hábito Detectado", "Alcance uma ofensiva de 7 dias."),
            new Conquista("streak14", "ofe", "Média", "best", 14,
                    "dias", null, "Cron Job", "Alcance uma ofensiva de 14 dias."),
            new Conquista("streak30", "ofe", "Média", "best", 30,
                    "dias", null, "Persistência Avançada", "Alcance uma ofensiva de 30 dias."),
            new Conquista("streak60", "ofe", "Difícil", "best", 60,
                    "dias", null, "Rootkit de Rotina", "Alcance uma ofensiva de 60 dias."),
            new Conquista("streak100", "ofe", "Difícil", "best", 100,
                    "dias", null, "Zero Downtime", "Alcance uma ofensiva de 100 dias."),
            new Conquista("streak365", "ofe", "Épica", "best", 365,
                    "dias", null, "Cinco Noves", "Alcance uma ofensiva de 365 dias."),
            new Conquista("study10", "est", "Fácil", "estudoMin", 600,
                    null, "min", "Boot Sequence", "Acumule 10 horas de Estudo."),
            new Conquista("study50", "est", "Média", "estudoMin", 3000,
                    null, "min", "Escalada de Privilégios", "Acumule 50 horas de Estudo."),
            new Conquista("study100", "est", "Difícil", "estudoMin", 6000,
                    null, "min", "Acesso Root", "Acumule 100 horas de Estudo."),
            new Conquista("study300", "est", "Épica", "estudoMin", 18000,
                    null, "min", "Domain Admin", "Acumule 300 horas de Estudo."),
            new Conquista("read10", "lei", "Fácil", "leituraMin", 600,
                    null, "min", "Primeiras Páginas", "Acumule 10 horas de Leitura."),
            new Conquista("pages500", "lei", "Média", "pages", 500,
                    "páginas", null, "Hex Dump", "Leia 500 páginas no total."),
            new Conquista("read50", "lei", "Média", "leituraMin", 3000,
                    null, "min", "RTFM", "Acumule 50 horas de Leitura."),
            new Conquista("read150", "lei", "Difícil", "leituraMin", 9000,
                    null, "min", "Man Pages", "Acumule 150 horas de Leitura."),
            new Conquista("proj10", "prj", "Fácil", "projetoMin", 600,
                    null, "min", "Prova de Conceito", "Acumule 10 horas em Projetos."),
            new Conquista("proj50", "prj", "Média", "projetoMin", 3000,
                    null, "min", "Em Produção", "Acumule 50 horas em Projetos."),
            new Conquista("proj150", "prj", "Difícil", "projetoMin", 9000,
                    null, "min", "Mantenedor", "Acumule 150 horas em Projetos."),
            new Conquista("finEstudo", "con", "Média", "finEstudo", 1,
                    null, null, "Missão Cumprida", "Conclua 1 trilha ou curso."),
            new Conquista("finLivro", "con", "Média", "finLeitura", 1,
                    null, null, "Capa a Capa", "Conclua a leitura de 1 livro."),
            new Conquista("finProj1", "con", "Média", "finProjeto", 1,
                    null, null, "Deploy Concluído", "Conclua 1 projeto."),
            new Conquista("finLivro5", "con", "Difícil", "finLeitura", 5,
                    "livros", null, "Biblioteca Pessoal", "Conclua a leitura de 5 livros."),
            new Conquista("finProj5", "con", "Difícil", "finProjeto", 5,
                    "projetos", null, "Portfólio Sólido", "Conclua 5 projetos."),
            new Conquista("killChain", "con", "Difícil", "killChain", 1,
                    null, null, "Kill Chain Completa", "Conclua 1 curso, 1 livro e 1 projeto."),
            new Conquista("perfect1", "mis", "Fácil", "perfect", 1,
                    null, null, "Dia Perfeito", "Conclua as 3 missões diárias no mesmo dia: Estudar, Ler e Projeto."),
            new Conquista("perfectRun2", "mis", "Média", "perfectRun", 2,
                    "dias", null, "Dupla Autenticação", "Tenha 2 dias perfeitos seguidos."),
            new Conquista("perfect10", "mis", "Difícil", "perfect", 10,
                    "dias", null, "Cobertura Total", "Tenha 10 dias perfeitos."),
            new Conquista("perfect50", "mis", "Épica", "perfect", 50,
                    "dias", null, "Superfície Zero", "Tenha 50 dias perfeitos."),
            new Conquista("rest1", "vol", "Fácil", "rest", 1,
                    null, null, "Modo Descanso", "Use o bloqueio semanal para marcar um dia de descanso."),
            new Conquista("rest10", "vol", "Média", "rest", 10,
                    "vezes", null, "Manutenção Programada", "Use o bloqueio semanal 10 vezes."),
            new Conquista("total100", "vol", "Média", "totalMin", 6000,
                    null, "min", "Horas de Voo", "Acumule 100 horas somando todas as categorias."),
            new Conquista("total500", "vol", "Difícil", "totalMin", 30000,
                    null, "min", "Data Center", "Acumule 500 horas somando todas as categorias."),
            new Conquista("total1337", "vol", "Épica", "totalMin", 80220,
                    null, "min", "1337", "Acumule 1.337 horas somando todas as categorias."),
            new Conquista("rank5", "rnk", "Média", "level", 5,
                    null, null, "Promovido", "Alcance o nível 5 e vire Analista N2."),
            new Conquista("rank10", "rnk", "Difícil", "level", 10,
                    null, null, "Meio da Escada", "Alcance o nível 10 e vire Bug Hunter."),
            new Conquista("rank15", "rnk", "Épica", "level", 15,
                    null, null, "Entrou no Leet", "Alcance o nível 15 e vire Elite."),
            new Conquista("rank20", "rnk", "Épica", "level", 20,
                    null, null, "Lenda Viva", "Alcance o nível 20 e vire Lenda."),
            new Conquista("hat1", "loj", "Fácil", "hats", 1,
                    null, null, "Chapéu Novo", "Compre seu primeiro badge na loja."),
            new Conquista("wardrobe", "loj", "Média", "hats", 5,
                    "badges", null, "Guarda-Roupa", "Tenha 5 badges."),
            new Conquista("hatBlack", "loj", "Difícil", "black", 1,
                    null, null, "Black Hat", "Compre o Black Hat na loja."),
            new Conquista("collection", "loj", "Épica", "hats", 31,
                    "badges", null, "Coleção Completa", "Tenha todos os badges da loja."));

    private Catalogo() {
    }

    public static Optional<Badge> badge(String id) {
        return BADGES.stream().filter(b -> b.id().equals(id)).findFirst();
    }

    public static Optional<Bonus> bonus(String id) {
        return BONUS.stream().filter(b -> b.id().equals(id)).findFirst();
    }

    public static Optional<Conquista> conquista(String id) {
        return CONQUISTAS.stream().filter(a -> a.id().equals(id)).findFirst();
    }
}
