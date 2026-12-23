# Matriz de Paridade — Protótipo × SecQuest

---

## Identificação

| Campo                 | Informação                                                                                   |
| --------------------- | -------------------------------------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — Inventário de paridade entre o protótipo e o app                                   |
| **Data**              | 15 de Dezembro de 2026                                                                       |
| **Responsável**       | Galdino                                                                                      |
| **Referência**        | `referencia\prototipo\Main.dc.html` (protótipo do Claude Design, versão de 14/12/2026)        |
| **Base comparada**    | App na tag `etapa-03` (commit `13c54f2`), lido no código, sem executar                        |
| **Status**            | Aberta: cada etapa atualiza as colunas **Status** e **Etapa**. Esta cópia versionada é a que vale; a original em `referencia\` serve de ponto de partida. |

---

## 1. Regra

> O produto final é **idêntico ao protótipo**: as mesmas telas, opções, textos e lógica. O que o protótipo faz, o app faz do mesmo jeito. Divergência só existe com autorização escrita do Galdino e fica registrada neste documento.

### 1.1 Como ler as tabelas

| Coluna     | Significado                                                                                          |
| ---------- | ---------------------------------------------------------------------------------------------------- |
| **ID**     | Código do item (N, H, M, I, C, T, L, K, D, P, Q, S, B, A, X, Z) para citar em commits e relatórios.   |
| **Status** | `Igual`, `Divergente`, `Falta`, `Verificar` (não foi possível afirmar só pela leitura), `Igual` só depois da conferência do Galdino; `Verificar` quando a conferência manual não foi feita (ver as notas V1 a V3 no fim) ou `Fora`. |
| **Etapa**  | Etapa que entrega o item: `03B` (fidelidade), `04` (missões, circuitos, Loja, conquistas), `05` (arte final), `—` (nada a fazer). |

### 1.2 Quem manda nos textos

Os textos entre crases nesta matriz foram conferidos no protótipo, mas **o protótipo é a fonte**: onde um texto aqui divergir do `Main.dc.html`, vale o protótipo (e a matriz é corrigida no mesmo commit). Textos montados em código (por exemplo `{pct}%`, `faltam n`) seguem a lógica do protótipo, não só o exemplo escrito aqui.

### 1.3 Regras para cada etapa

1. Antes de começar, ler esta matriz e listar os itens da etapa.
2. Implementar o item **como o protótipo faz** (markup e estilos em `Main.dc.html`; textos copiados letra por letra).
3. Ao terminar, mudar o **Status** para `Igual` e registrar no relatório da etapa os itens entregues.
4. Um item que não dá para deixar idêntico (limite técnico, decisão ainda aberta) **não é aproximado em silêncio**: fica `Divergente` com o motivo escrito aqui e no relatório.
5. A etapa só é considerada concluída quando todos os itens dela estão `Igual`, ou `Divergente` com motivo e aprovação do Galdino.

---

## 2. Estrutura e navegação (N)

| ID  | Protótipo                                                                                                                                       | App hoje                                                                         | Status      | Etapa |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------- | ----------- | ----- |
| N1  | Coluna única centrada, largura máxima 480 px, margens de 16 px e 16 px entre os blocos.                                                          | Largura máxima 560 px.                                                           | Igual | 03B   |
| N2  | Fundo `#080c10` com grade de pontos (22 px). Fontes Inter e JetBrains Mono. Paleta do protótipo.                                                 | Já usa a mesma paleta, grade e fontes.                                           | Igual       | —     |
| N3  | **4 abas**: Missões, Logs, Perfil, Loja, em caixa alta, logo abaixo do cabeçalho, só nas telas principais.                                        | 5 abas (Hoje, Registrar, Histórico, Atividades, Herói), barra fixa embaixo no celular. | Igual | 03B e 04 |
| N4  | Registrar **não é aba**: entra pelo botão "Iniciar atividade" ou tocando numa missão (com a categoria já escolhida).                              | É uma aba.                                                                       | Igual | 03B   |
| N5  | Telas internas sem abas: Iniciar atividade, Cronômetro, Tempo manual, Concluídas (volta para "Logs") e Conquistas (volta para "Perfil").          | Não existem.                                                                     | Igual | 03B e 04 |
| N6  | O protótipo guarda a tela em estado interno.                                                                                                     | Endereço por `#` (recarregar e botão voltar funcionam).                           | Igual (acréscimo necessário do app real) | — |
| N7  | Modal da atividade e pop-up de ajuda fecham ao tocar fora; o modal da atividade também fecha com Esc.                                             | Não existem.                                                                     | Verificar (nota V2) | 03B   |
| N8  | `prefers-reduced-motion` desliga as animações. Foco visível: contorno verde de 2 px. Alvos de toque de 44 a 52 px.                                | Não conferido.                                                                   | Verificar (nota V2) | 03B   |

Rotas sugeridas para o `#`: `#missoes`, `#logs`, `#perfil`, `#loja`, `#registrar`, `#cronometro`, `#manual`, `#concluidas`, `#conquistas`.

---

## 3. Cabeçalho (H)

| ID  | Protótipo                                                                                                       | App hoje                          | Status     | Etapa |
| --- | --------------------------------------------------------------------------------------------------------------- | --------------------------------- | ---------- | ----- |
| H1  | Escudo com `>_` (26 px, verde `#3ddc84`) e `secquest` em mono 800 (19 px) com `_` piscando (1,1 s).             | "SecQuest_" a 24 px, sem ícone, `_` parado. | Igual | 03B   |
| H2  | Chip da ofensiva: chama (acesa ou apagada) e o número, em âmbar, mono 800 (15 px), altura mínima 36 px.         | Não existe.                       | Igual | 03B   |
| H3  | Chip `LV n`.                                                                                                    | Não existe.                       | Igual | 03B   |
| H4  | Chip de circuitos (ícone de chip e saldo, ciano `#22d3ee`).                                                     | Não existe.                       | Igual      | 04    |

---

## 4. Aba Missões (M)

| ID  | Protótipo                                                                                                                                                                                                                                                                                                                                  | App hoje                                                                    | Status     | Etapa |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------- | ---------- | ----- |
| M1  | Seletor `DEV` de nível.                                                                                                                                                                                                                                                                                                                    | —                                                                           | Fora       | —     |
| M2  | Aviso verde depois de salvar: `[ OK ] REGISTRO SALVO`, título e detalhe. **Título**: `Nível N desbloqueado` se subiu de nível, senão `+N XP`. **Detalhe** (frases juntas por espaço, nesta ordem): `+N XP.` (só quando subiu de nível), `Bônus da Loja: +N XP.`, `Novo rank: X.` (só quando o rank mudou), `Missão cumprida: Estudar.` (uma por missão que fechou nesta sessão), `Dia perfeito: +N circuitos.`; **no começo** entra o progresso (`Concluída: X.` quando a atividade fechou, ou `X: a/b unidade.` quando andou) e **no fim** `Ofensiva garantida: N dia.` / `N dias.` (só no primeiro registro do dia). Sem nenhuma frase: `Sessão salva: {tempo} em {atividade}.` O aviso do bloqueio usa a etiqueta `BLOQUEIO USADO`. | Cartão "Registro salvo" dentro da tela Registrar. | Igual (nota V4) | 03B e 04 |
| M3  | Painel do herói: anel de XP de 120 px, avatar do rank, selo `LVL n`, "Rank atual", nome do rank (e badge equipado), barra de XP, `xp / necessário XP` e `N XP para virar <próximo rank>` (no nível 20: `para o nível 21`).                                                                                                              | Texto "Nível n", rank, barra e `xp / necessário`.                            | Igual | 03B e 04 |
| M4  | Painel da ofensiva com 4 estados. **OK** (verde, chama acesa): "Ofensiva garantida" / "Você já registrou {tempo} hoje. Amanhã a sequência continua." **DESCANSO** (azul claro `#9fb6dc`): "Dia de descanso" / "Ofensiva protegida pelo bloqueio semanal." **ALERTA** (vermelho `#ff5c5c`, pulsando 1,2 s): "Sua ofensiva está em risco" / "Registre algo em {h}h {mm}min ou ela zera." **INATIVA** (chama apagada): "Sem ofensiva ainda" / "Registre a primeira atividade de hoje para acender a chama." Número grande e "dia(s) de ofensiva". | Texto curto sem os estados visuais e sem a contagem regressiva.              | Verificar (nota V1) | 03B   |
| M5  | Linha do bloqueio semanal: cadeado, `bloqueio semanal`, `{n} disponível esta semana` ou `usado · renova na segunda`. Botão **Usar hoje** (só aparece se pode usar) que vira **Confirmar**: o segundo toque confirma. A confirmação some ao trocar de tela. Depois de usar: aviso `BLOQUEIO USADO` / "Dia de descanso" / "Sua ofensiva está protegida hoje." | Botão "Usar bloqueio semanal" que age no primeiro toque.                     | Verificar (nota V1) | 03B   |
| M6  | **Missões de hoje**: 3 cartões (Estudar, Ler, Projeto) com meta, progresso `x/y min` ou `x/y pgs`, barra e marca de concluída. Tocar abre "Iniciar atividade" na categoria. Rodapé `Bônus do dia: +N circuitos` (ou `[ OK ] +N circuitos garantidos hoje`) com ajuda (?).                                                                | Não existe.                                                                 | Igual      | 04    |
| M7  | **Esta semana**: `// esta semana` e `{n} de 7 dias`. Sete quadrados SEG a DOM: com registro (âmbar e check), descanso (azul claro e lua), hoje (borda verde de 2 px), futuro (tracejado), passado sem registro (neutro). Rodapé `> {tempo} registrados na semana`.                                                                    | Não existe.                                                                 | Igual | 03B   |
| M8  | **Atividades**: `// atividades` e `{n} atividade(s)`. Grupos `// estudo`, `// leitura`, `// projeto`. Cada linha: ícone da categoria, nome, progresso à direita, barra e legenda (à esquerda `{pct}%`, à direita o tempo total). Projeto mostra `{tempo} / {estimado}` e, ao passar, `acima do estimado` em âmbar com a barra âmbar. Tocar abre o modal da atividade. Vazio: `> nenhuma atividade em andamento. Inicie uma para acompanhar o progresso aqui.` | Cartão "Atividades em andamento" com lista simples.                          | Igual | 03B   |
| M9  | Botão principal **Iniciar atividade** (verde, mono, caixa alta, ícone de play) no fim da tela.                                                                                                                                                                                                                                              | Link "Registrar sessão" dentro do cartão de registros.                       | Igual | 03B   |
| M10 | A aba não lista os registros do dia (eles aparecem em Logs).                                                                                                                                                                                                                                                                                | Cartão "Registros de hoje" na aba.                                          | Igual (parte da 03B) | 03B (remover) |

---

## 5. Iniciar atividade (I)

| ID  | Protótipo                                                                                                                                                                                                                                                       | App hoje                                                                 | Status     | Etapa |
| --- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------ | ---------- | ----- |
| I1  | Botão `Voltar`. Título `$ Iniciar atividade` com ajuda (?) **Categorias de atividade** (texto abaixo).                                                                                                                                                            | Cartões "Atividade" e "Sessão".                                          | Igual | 03B   |
| I2  | **Categoria**: 3 cartões (ícone e nome) Estudo, Leitura, Projeto; o escolhido fica verde. Trocar de categoria limpa a atividade escolhida e os campos de nova atividade.                                                                                           | Lista suspensa agrupada.                                                 | Igual | 03B   |
| I3  | `// atividades · {Categoria}`: atividades em andamento da categoria, com botão de rádio. Vazio: `> nenhuma atividade em andamento em {Categoria}. Adicione uma abaixo.`                                                                                             | Lista suspensa.                                                          | Igual | 03B   |
| I4  | `// nova atividade`: nome (placeholders: Estudo `Ex.: trilha do TryHackMe, curso da Security+`; Leitura `Ex.: nome do livro`; Projeto `Ex.: Servidor DHCP`). Estudo: alternador **Salas / Aulas** e `Total de salas` ou `Total de aulas`. Leitura: `Total de páginas`. Projeto: `Tempo estimado` em horas, **obrigatório** (maior que 0 e até 10000). Botão **Adicionar**, ativo só com dados válidos (total de 1 a 100000). | Formulário com categoria, nome, unidade e quantidade; a estimativa do projeto é opcional. | Verificar (nota V1) | 03B   |
| I5  | Nome repetido: se já existe atividade em andamento da mesma categoria com o mesmo nome (sem diferenciar maiúsculas), o app **seleciona a existente** em vez de criar outra.                                                                                       | Cria duplicada.                                                          | Verificar (nota V1) | 03B   |
| I6  | Depois de adicionar, a nova atividade já fica selecionada.                                                                                                                                                                                                         | Já seleciona.                                                            | Verificar (nota V1) | 03B   |
| I7  | Botões **Iniciar cronômetro** (verde, caixa alta) e **Lançar o tempo manualmente** (link sublinhado). Os dois ficam desabilitados sem atividade escolhida.                                                                                                        | Abas "Manual" e "Cronômetro" dentro do cartão "Sessão".                  | Igual | 03B   |

Texto da ajuda **Categorias de atividade** (parágrafos, nesta ordem):

1. `Antes de iniciar uma atividade, escolha a categoria que combina com o que você vai fazer.`
2. `Estudo: cursos, aulas e salas. O tempo vai para o atributo Conhecimento do seu herói.`
3. `Leitura: livros e artigos de TI. O tempo vai para o atributo Sabedoria do seu herói.`
4. `Projeto: avanço no que você constrói. O tempo vai para o atributo Criação do seu herói.`
5. `O tempo registrado também conta para as missões do dia (Estudar, Ler e Projeto).`

---

## 6. Cronômetro (C)

| ID  | Protótipo                                                                                                                                                                                                                                                     | App hoje                                                         | Status     | Etapa |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------- | ---------- | ----- |
| C1  | `[ REC ]` verde piscando (ou `[ PAUSA ]` âmbar) e `sessão em andamento`. Cartão com o ícone da categoria, a categoria e o nome da atividade.                                                                                                                      | Relógio simples.                                                 | Verificar (nota V1) | 03B   |
| C2  | Relógio `HH:MM:SS` em mono 800 (52 px), cinza quando pausado, com `tempo decorrido`.                                                                                                                                                                             | Relógio em outro estilo.                                         | Verificar (nota V1) | 03B   |
| C3  | `XP ao concluir` com `+N XP` ao vivo, barra de 1 minuto e `próximo XP em N s` (`em pausa · ` quando pausado). O N vem do servidor (prévia do XP).                                                                                                                  | Só `próximo XP em N s`.                                          | Igual (nota V4) | 03B e 04   |
| C4  | Faixa `+N circuitos: fecha as 3 missões de hoje` quando a sessão fecha o dia perfeito.                                                                                                                                                                           | Não existe.                                                      | Igual      | 04    |
| C5  | **Progresso da sessão** (igual na tela de tempo manual). Estudo: `Aulas concluídas nesta sessão` ou `Salas concluídas nesta sessão`, botões − e + (52 px) e legenda `> x/y {unidade} · faltam n` (ou `· conclui a atividade ao salvar`). Leitura: `Parei na página`, campo numérico, `de N` e legenda `> p/N Pgs · +d nesta sessão` (ou `· conclui o livro ao salvar`). O valor digitado é limitado entre a página atual e o total. Projeto: nada. A dica `> missão de hoje: ...` é da etapa 04. | Número solto (estudo), página (leitura), caixa "Concluir projeto" e campo "Nota". | Igual (nota V5) | 03B e 04   |
| C6  | **Concluir e salvar** (desabilitado com menos de 1 minuto) e dica: `> registre pelo menos 1 minuto para poder salvar` ou `> serão salvos {tempo} em {atividade}`.                                                                                               | Finalizar e depois "Salvar N min".                               | Verificar (nota V1) | 03B   |
| C7  | **Pausar** / **Retomar**. **Descartar sessão**: o texto vira `Toque de novo para descartar a sessão` (vermelho); com menos de 1 minuto descarta direto.                                                                                                            | Existe, com outros textos.                                       | Verificar (nota V1) | 03B   |
| C8  | —                                                                                                                                                                                                                                                              | O início fica guardado no aparelho e o cronômetro sobrevive a recarregar e à tela bloqueada (validado no Android). | Igual (acréscimo necessário) | — |
| C9  | O protótipo não trata o limite de 600 minutos por registro.                                                                                                                                                                                                   | Avisa e não salva (o servidor recusa acima de 600).              | Igual (acréscimo necessário) | — |

---

## 7. Tempo manual (T)

| ID  | Protótipo                                                                                                                                              | App hoje                                                | Status     | Etapa |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------- | ---------- | ----- |
| T1  | `Voltar`, título `$ Tempo manual` e cartão com ícone, categoria e nome da atividade.                                                                    | Cartão "Sessão" com abas.                               | Igual | 03B   |
| T2  | `// quanto tempo?`: 6 atalhos `15 min`, `30 min`, `45 min`, `1h`, `1h 30`, `2h` (padrão 30) e `Outro valor (min)` de 1 a 600.                            | Campo e atalhos `15 30 45 60 90 120`, sem valor padrão.  | Igual | 03B   |
| T3  | Progresso da sessão (igual ao item C5).                                                                                                                | Ver C5.                                                 | Igual | 03B   |
| T4  | `Recompensa +N XP` (N vem do servidor) e, com bônus da Loja, `> inclui +N XP de bônus da Loja`.                                                         | Não mostra a recompensa.                                | Igual | 03B e 04 |
| T5  | **Salvar registro**, desabilitado se os minutos estão fora de 1 a 600.                                                                                  | Salvar registro.                                        | Igual | 03B   |
| T6  | Depois de salvar, volta para Missões com o aviso (M2) e zera o formulário (categoria Estudo, 30 min).                                                   | Mostra um cartão de resultado.                           | Verificar (nota V1) | 03B   |

---

## 8. Aba Logs (L) e Concluídas (K)

| ID  | Protótipo                                                                                                                                                                                                                                                                                             | App hoje                                                                | Status     | Etapa |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------- | ---------- | ----- |
| L1  | Calendário do mês: setas (44 px), título `Dezembro de 2026`, cabeçalho `S T Q Q S S D`. Dia com registro em âmbar, descanso em azul claro, hoje com borda verde, futuro desabilitado, selecionado com contorno claro (tocar de novo desmarca). Botão **Limpar** quando há dia selecionado. Não navega antes do primeiro mês com registro nem depois do mês atual. | Grade parecida, cabeçalho `seg ter qua...`, navega para qualquer mês passado. | Igual | 03B   |
| L2  | Dois números: `{n}` / `dias com registro no mês` e `{n}` / `dias: maior ofensiva` (no singular, `dia: maior ofensiva`).                                                                                                                                                                                  | Não existe.                                                             | Igual | 03B   |
| L3  | Botão **Ver atividades concluídas** com a contagem.                                                                                                                                                                                                                                                      | Existe a aba "Atividades".                                              | Igual | 03B   |
| L4  | Lista agrupada por dia (mais recente primeiro): cabeçalho `// Hoje`, `// Ontem` ou `// seg, 14 dez` e o total do dia. Linhas com ícone, **nome da atividade**, `Categoria · +2 salas` e o tempo (`45 min`, `1h 05min`). Sem dia selecionado, mostra o mês inteiro; com dia selecionado, só aquele dia. | Mostra só o dia selecionado (hoje por padrão), com textos diferentes.    | Igual | 03B   |
| L5  | Vazios: `> nenhum registro em {mês} de {ano}.`, `> nenhum registro em {dia}.` (ou `hoje`/`ontem` sem "em") e `> {dia}: dia de descanso (bloqueio semanal).`                                                                                                                                              | `Nenhum registro neste dia.` e `Dia de descanso.`                       | Igual | 03B   |
| L6  | Botão "Zerar todos os registros (testar do zero)".                                                                                                                                                                                                                                                       | —                                                                       | Fora       | —     |
| K1  | Tela **Concluídas**: botão `Logs` (volta), título `$ Concluídas` e `{n} atividade(s) concluída(s)`.                                                                                                                                                                                                      | Seção dentro da aba "Atividades".                                       | Igual | 03B   |
| K2  | Grupos por categoria com contagem. Cada linha: ícone, nome, à direita `{feito}/{total} {unidade}` ou `{tempo} / {estimado}` (projeto) e, abaixo, `{tempo} · {n} sessão(ões)`. Ordem: última sessão mais recente primeiro. Tocar abre o modal da atividade.                                                | Lista simples.                                                          | Igual | 03B   |

---

## 9. Modal da atividade (D)

| ID  | Protótipo                                                                                                                                                                                                                                                                                                                                                         | App hoje     | Status | Etapa |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------ | ------ | ----- |
| D1  | Janela sobre a tela (fecha no botão, tocando fora ou com Esc): ícone, categoria e nome; valor grande (`{feito}/{total} {unidade}` ou o tempo do projeto), barra e subtítulo. Estudo e Leitura: `{pct}% concluído · faltam n {unidade}` ou `[ OK ] concluída`. Projeto: `de {estimado} estimadas · {pct}% · faltam {tempo}`, `passou {tempo} do estimado de {x}` (âmbar), `sem estimativa` ou `[ OK ] projeto concluído`. | Não existe.  | Igual | 03B   |
| D2  | 4 números. Estudo e Leitura: `tempo total`, `sessões`, `última sessão`, `média por sessão`. Projeto: `tempo total`, `tempo estimado`, `sessões`, `última sessão`.                                                                                                                                                                                                  | Não existe.  | Igual | 03B   |
| D3  | `// sessões recentes`: as 6 últimas (dia, extra como `+2 salas` e tempo). Vazio: `> nenhuma sessão registrada ainda.`                                                                                                                                                                                                                                           | Não existe.  | Igual | 03B   |
| D4  | Só em Projeto: botão **Concluir projeto** ou **Reabrir projeto**. É o único jeito de concluir um projeto.                                                                                                                                                                                                                                                       | Concluir é uma caixa na sessão; não há como reabrir. | Verificar (nota V1) | 03B   |

---

## 10. Aba Perfil (P)

| ID  | Protótipo                                                                                                                                                                              | App hoje                                                      | Status     | Etapa |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------- | ---------- | ----- |
| P1  | Seletor `DEV`.                                                                                                                                                                         | —                                                             | Fora       | —     |
| P2  | Anel de XP de 176 px com avatar, selo `LVL n`, `Rank atual`, nome do rank (e badge), barra e `xp / necessário XP`.                                                                       | Texto "Nível", barra, XP total, ofensiva atual e melhor ofensiva. | Igual | 03B e 04 |
| P3  | `// atributos`: **Conhecimento** (Estudo), **Sabedoria** (Leitura) e **Criação** (Projeto), cada um com ícone, tempo acumulado e barra sobre a base de **1000 horas** (limitada a 100%).     | Não existe.                                                   | Igual | 03B   |
| P4  | Quatro números: `tempo total de estudo` (o valor soma o tempo de todas as categorias), `dias com registro`, `dias: maior ofensiva` e `dias perfeitos` (singular: `dia perfeito`).                                                       | XP total, ofensiva atual, melhor ofensiva.                    | Igual | 03B e 04 |
| P5  | Cartão de **conquistas**: troféu, `// conquistas`, `{n} de 50 desbloqueadas`, porcentagem, barra dourada, `recentes` (3) ou `> nenhuma conquista desbloqueada ainda.` e o botão **Ver todas as conquistas**. | Não existe.                                                   | Igual      | 04    |
| P6  | Não tem lista de títulos.                                                                                                                                                               | Cartão "Títulos" com os 20 ranks.                              | Igual (parte da 03B) | 03B (remover da tela; o endpoint continua) |
| P7  | Não tem cartão de status do servidor.                                                                                                                                                   | Cartão "Status do servidor".                                  | Igual | 03B   |

---

## 11. Conquistas (Q) e Loja (S): etapa 04

Itens inteiros que a Etapa 04 entregou, idênticos ao protótipo.

| ID  | Protótipo                                                                                                                                                                                                                                                                                                  | Status | Etapa |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ | ----- |
| Q1  | Tela **Conquistas** (botão `Perfil`, título `$ Conquistas`, contador `{n}/50`, porcentagem, barra dourada) com os grupos `// desbloqueadas · n` (mais recentes primeiro) e `// bloqueadas · n` (maior progresso primeiro).                                                                                | Igual  | 04    |
| Q2  | **50 conquistas** (lista completa em `ACHS`): Registro 9, Ofensiva 7, Conclusão 6, Volume 5, Estudo 4, Leitura 4, Missões 4, Rank 4, Loja 4, Projeto 3. Dificuldades: Fácil 12, Média 16, Difícil 15, Épica 7.                                                                                             | Igual  | 04    |
| Q3  | Cada linha: ícone de 64 px (cinza se bloqueada), nome, descrição, barra de progresso (só se a meta é maior que 1 e está bloqueada) e rodapé `DIFICULDADE · Desbloqueada hoje|em {data}` ou `{progresso} · {pct}%` ou `Bloqueada`.                                                                           | Igual  | 04    |
| Q4  | Aviso `Conquista desbloqueada` com ícone, nome e descrição, no topo, por 6,5 s (ou até tocar).                                                                                                                                                                                                              | Igual  | 04    |
| S1  | Aba **Loja**: cartão "seu saldo" (avatar, rank, badge equipado ou `Nenhum badge equipado`) e alternador **Badges / XP**.                                                                                                                                                                                  | Igual  | 04    |
| S2  | **Badges**: 31 itens em 5 grupos (chapéus 7, comum 8, raro 8, épico 5, lendário 3). Cada cartão: imagem, nome, preço (ou `adquirido`), selo `EQUIPADO` e botão (`Comprar`, `Equipar`, `Remover` ou `Faltam n`). Comprar equipa na hora. | Igual  | 04    |
| S3  | **XP**: `ofensiva atual`, `compras na semana` (com ajuda), aviso de compra, `// fila de bônus` e os 6 bônus Megabit/Gigabit (1, 2 e 3 horas) com ajuda individual e botão (`Comprar`, `Faltam n`, `Exige n dias`, `Limite da semana`).                                                                      | Igual  | 04    |
| S4  | Pop-ups de ajuda: `Bônus de circuitos do dia`, `Compras na semana` e um por bônus de XP.                                                                                                                                                                                                                   | Igual  | 04    |

---

## 12. Regras de negócio (B)

| ID  | Protótipo                                                                                                                                                                                                                                                                                          | Backend hoje                                                            | Status     | Etapa |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------- | ---------- | ----- |
| B1  | 1 minuto = 1 XP. Nível L exige `720 × (L − 1)²` XP no total.                                                                                                                                                                                                                                        | `Xp.java`, igual.                                                       | Igual      | —     |
| B2  | 20 ranks, um por nível, com **cor** própria.                                                                                                                                                                                                                                                         | `Titulos.java` tem os 20 nomes, na mesma ordem. As cores não existem.   | Igual | 03B |
| B3  | Ofensiva: dias com registro; dia de descanso mantém a sequência sem somar; melhor ofensiva.                                                                                                                                                                                                         | `Ofensiva.java`, igual.                                                 | Igual      | —     |
| B4  | Bloqueio semanal: 1 por semana (segunda a domingo); só com ofensiva maior que 0 e sem registro hoje.                                                                                                                                                                                              | `BloqueioSemanal.java`, igual.                                          | Igual      | —     |
| B5  | Minutos por registro: de 1 a 600.                                                                                                                                                                                                                                                                  | `RegrasDeRegistro`, igual.                                              | Igual      | —     |
| B6  | Estudo: unidades de 0 até o que falta; conclui ao chegar no total. Leitura: página entre a atual e o total; conclui na última. **Projeto: só conclui (e reabre) pelo modal.**                                                                                                                       | Estudo e Leitura iguais. Projeto conclui pela sessão e não reabre.       | Verificar (nota V1) | 03B   |
| B7  | Leitura: a página digitada é limitada (nunca abaixo da atual, nunca acima do total) antes de salvar.                                                                                                                                                                                                | O servidor recusa (400) fora do intervalo.                              | Verificar (nota V1) | 03B (o campo limita; o servidor continua validando) |
| B8  | O dia vira à 00:00 (America/Sao_Paulo).                                                                                                                                                                                                                                                              | Igual.                                                                  | Igual      | —     |
| B9  | **Missões do dia**: sorteadas pela data (o mesmo dia sempre gera as mesmas). Estudo e Projeto em minutos (10 a 60, de 5 em 5); Leitura em minutos ou em páginas (5 a 15). Média do dia entre 0,12 e 0,65 e diferença entre a mais leve e a mais pesada até 0,7. `FNV-1a` e `mulberry32`.            | Não existe.                                                             | Igual      | 04    |
| B10 | **Circuitos do dia perfeito**: de 3 a 10, conforme a dificuldade das missões do dia.                                                                                                                                                                                                                | Não existe.                                                             | Igual      | 04    |
| B11 | **Saldo de circuitos** = circuitos ganhos nos dias perfeitos − preço dos badges − preço dos bônus comprados.                                                                                                                                                                                        | Não existe.                                                             | Igual      | 04    |
| B12 | **Bônus de XP** Megabit (2x) e Gigabit (3x), 1/2/3 horas, preços 12/24/36 e 28/56/84, ofensiva mínima 15 e 45 dias, limite de 3 compras por semana (5 com ofensiva de 90 dias ou mais), fila na ordem da compra, vale só para XP e nível (conquistas contam só o tempo real).                        | Não existe.                                                             | Igual      | 04    |
| B13 | **Badges**: 31 itens com preço; comprar, equipar e remover; um equipado por vez.                                                                                                                                                                                                                    | Não existe.                                                             | Igual      | 04    |
| B14 | **Conquistas**: 50 regras calculadas do histórico (métricas em `achMetrics`), com a data em que foram desbloqueadas.                                                                                                                                                                                | Não existe.                                                             | Igual      | 04    |
| B15 | **Atributos**: tempo por categoria e barra sobre 1000 horas. **Dias com registro**, **tempo total** e **tempo da semana**.                                                                                                                                                                          | O servidor não expõe esses totais.                                      | Igual | 03B   |

---

## 13. Arte (A)

| ID  | Item                                                                                                                                                               | Situação                                                                                                                           | Etapa |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------- | ----- |
| A1  | Ícones das 3 categorias (SVG).                                                                                                                                     | Entregues em `referencia\icones-ui\`.                                                                                              | 03B   |
| A2  | Chama acesa e apagada (SVG).                                                                                                                                       | Entregues em `referencia\icones-ui\`.                                                                                              | 03B   |
| A3  | Avatares dos níveis 1 a 10 (aprovados, fundo transparente).  | Os 10 estão no app como WebP 400×400 (`avatar-01` a `avatar-10`), com a arte final aprovada e centralizada em 21/12/2026 (mais nova que a do protótipo); o 10 já com aura. `Igual`: o Galdino conferiu e aprovou em 22/12/2026, na página de conferência dos 20 avatares nos três tamanhos (no app real, PC e celular, a conferência fica registrada à parte). | 05 |
| A4  | Avatares dos níveis 11 a 20 (arte provisória do protótipo). | Os 10 estão no app como WebP 400×400 (`avatar-11` a `avatar-20`), todos com aura e o 18 (Mr. Robot) já definitivo; arte final aprovada em 21/12/2026, mais nova que a do protótipo. `Igual`: o Galdino conferiu e aprovou em 22/12/2026, na página de conferência dos 20 avatares nos três tamanhos (no app real, PC e celular, a conferência fica registrada à parte). | 05 |
| A5  | Ícones das conquistas, badges por raridade, chapéus e troféu. | As 50 conquistas (ícone de 52, 56 e 64 px, raio 10, cinza com `grayscale(1) brightness(0.55)` quando bloqueada) e os 31 badges (cartão da Loja de 88 px, `object-fit: contain`) usam a arte final em WebP (Etapa 05B, Z15). `Igual`: o Galdino conferiu e aprovou em 22/12/2026, na página de conferência e na demonstração (porta 8081): lista, aviso, recentes, Loja e `conquista-hat1`, sem divergência. Tamanhos, raio e filtro são os do protótipo e nenhum losango, selo ou texto vai sobre o ícone. O badge equipado ao lado do nome do rank é o Z16. **O troféu continua o `icone-trophy.svg` do protótipo, e o estilo dele difere dos adesivos novos: o Galdino decide depois se haverá troféu novo.** Não registrado: a conferência no app real (PC e celular), depois de subir o `.jar` novo e atualizar o PWA. | 05B |
| A6  | Ícones do app (PWA). | Provisórios. As imagens finais ainda não existem; entram na Etapa 05C, quando o Galdino as entregar. | 05C |

---

## 14. Fora de escopo (decidido) (X)

| ID  | Item do protótipo                                                                                  | Motivo                                              |
| --- | -------------------------------------------------------------------------------------------------- | --------------------------------------------------- |
| X1  | `TEST_XP_BONUS`, `TEST_CIRCUITS_BONUS` e `TEST_STREAK_FLOOR`.                                       | Existem só para testar o protótipo.                 |
| X2  | Seletor `DEV` de nível (Missões e Perfil).                                                          | Só para pré-visualizar avatares.                    |
| X3  | Dados de exemplo (`seed`, `seedActs`, `seedAch`).                                                    | O app usa os dados reais do banco.                  |
| X4  | Botão "Zerar todos os registros (testar do zero)".                                                  | No app real não existe apagar registro.             |

---

## 15. Acréscimos do app real que o protótipo não tem (Z)

Estes itens existem porque o app é real e não há como apagar um registro. Ficam **escondidos dentro de elementos que já existem no protótipo**, sem mudar o visual da tela fechada. O Galdino aprova ou veta cada um.

| ID  | Acréscimo                                                                                                                                                                                  | Onde fica                                                                                             | Status      |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------- | ----------- |
| Z1  | **Editar sessão** (minutos e nota). Não existe apagar, então corrigir um erro precisa ser possível.                                                                                         | Tocar na linha de uma sessão em Logs abre o painel de edição abaixo dela. A linha fechada fica igual.  | Aprovado (prompt da 03B, 15/12/2026) |
| Z2  | **Editar atividade** (nome e total).                                                                                                                                                       | Botão discreto no fim do modal da atividade.                                                            | Aprovado (prompt da 03B, 15/12/2026) |
| Z3  | **Estado do servidor** (`Backend online · Banco ok · versão`).                                                                                                                              | Uma linha discreta no fim do Perfil, no estilo `> ...` do protótipo. Foi usada no teste do Android.     | Aprovado (prompt da 03B, 15/12/2026) |
| Z4  | **Carregando e erro** (`> carregando...`, e o painel de erro com a mensagem em português e **Tentar de novo**). O protótipo não tem servidor.                                                | Em qualquer tela que busca dados, no estilo do protótipo (mono, borda vermelha no erro).                | Aprovado (prompt da 03B, 15/12/2026) |
| Z5  | **Nota da sessão** (campo opcional). O protótipo não tem o campo.                                                                                                                           | Só em "Editar sessão" (Z1). A coluna e a API continuam.                                                 | Aprovado (prompt da 03B, 15/12/2026) |
| Z6  | **Limite de 600 minutos** no cronômetro (aviso e nada é salvo).                                                                                                                             | Tela do cronômetro.                                                                                    | Mantido     |
| Z7  | **Cronômetro guardado no aparelho** (sobrevive a recarregar e à tela bloqueada).                                                                                                            | Tela do cronômetro.                                                                                    | Mantido     |
| Z8  | **Endereço por `#`**.                                                                                                                                                                      | Navegação.                                                                                              | Mantido     |
| Z9  | **Loja: botões desativados durante o pedido e erro do servidor.** Sem isso, um toque duplo poderia comprar duas vezes; se o servidor recusar (saldo, limite, ofensiva), a mensagem aparece no painel de erro (Z4).                    | Só aparece depois de uma compra recusada; a tela fechada é igual ao protótipo.                        | Decisão do prompt da 04 (21/12/2026) |
| Z10 | **Aviso de conquista só conta como visto depois de exibido** (some em 6,5 s ou ao tocar). Se o app for fechado antes, o aviso volta na próxima abertura; no protótipo o estado é local e não há esse caso.                       | Invisível.                                                                                            | Decisão do prompt da 04 (21/12/2026) |
| Z11 | **Passo retroativo** na primeira subida da Etapa 04: credita os dias perfeitos e as conquistas do histórico já existente, sem avisos. O protótipo nasce com dados de exemplo. O saldo inicial pode ser maior que zero.                | Invisível (roda uma vez, marcado em `app_meta`).                                                      | Decisão do prompt da 04 (21/12/2026) |
| Z12 | **Dia perfeito congelado.** Editar uma sessão (Z1) não tira circuitos já ganhos; o texto `[ OK ] +N circuitos garantidos hoje` segue o dia já creditado. No protótipo não existe editar sessão.                                    | Invisível, até editar uma sessão de um dia perfeito.                                                  | Decisão do prompt da 04 (21/12/2026) |
| Z13 | **Editar sessão não recalcula o bônus da Loja** já gravado nela.                                                                                                                                                                       | Em "Editar sessão" (Z1).                                                                               | Decisão do prompt da 04 (21/12/2026) |
| Z14 | **Avatares em WebP, não em PNG.** O arquivo muda; o desenho, o tamanho na tela e o CSS são os do protótipo. O WebP é gerado no PC por `docs/arte/avatares/gerar-webp-avatares.py` (qualidade 88, alfa 100), e o `Math.min` de `avatarDoRank` segura qualquer rank além do 20. | Nenhuma diferença visível esperada (diferença média de pixels contra o PNG mestre de no máximo 2,75 em 255, e a maior diferença em um pixel é 94). | Decisão do prompt da 05 (21/12/2026) |
| Z15 | **Conquistas e badges em WebP, não em PNG nem SVG.** O arquivo muda; o desenho, o tamanho na tela e o CSS são os do protótipo (52, 56, 64 e 88 px, raio 10, filtro de bloqueada). O WebP é gerado no PC por `docs/arte/loja/gerar-webp-loja.py` (qualidade 88, alfa 100) a partir dos PNG mestres, que ficam fora do repositório. | Nenhuma diferença visível esperada; o script confere a diferença média de pixels contra o PNG mestre (abaixo de 4 em 255, máxima abaixo de 120). | Decisão do prompt da 05B (22/12/2026), conferida pelo Galdino |
| Z16 | **Badge equipado ao lado do nome do rank: 33 e 42 px (o protótipo usa 30 e 38), com margem vertical negativa e ajuste vertical.** O badge novo é quadrado (256×256) e o chapéu do protótipo era largo (320×213); com a largura de 30 px a linha ficaria mais alta. A largura sobe para 33 e 42 px (o chapéu aparece do mesmo tamanho de antes) e a margem de −6,5 px e −8,4 px mantém a altura da linha do protótipo (24 px no painel, 20,39 px no resumo da Loja e 28,8 px no Perfil). **Ajuste por badge:** cada desenho tem o peso visual numa altura diferente; `ajusteDoBadge.ts` (gerado do manifesto) desloca cada um com `translateY(ajuste × largura / 256)`. **Correção fixa por tamanho do título,** igual para todos os badges: **−0,1 px no painel (fonte 20 px), −0,7 px no resumo (17 px) e −1,2 px no Perfil (24 px)**, porque o centro das maiúsculas fica acima do centro da linha e a diferença cresce com a fonte. | Só o badge equipado nas três telas; a Loja (88 px), as conquistas e os avisos não mudam. A altura da linha do rank não muda com ou sem badge. Medido no Chromium (DPR 1 e 1,25): no Perfil e no resumo os quatro badges testados ficam a no máximo 0,25 px do centro das maiúsculas; **no painel, a no máximo 0,43 px (critério de 0,3 px não atendido):** o Chromium alinha o texto à grade de pixels e o centro das maiúsculas muda 0,68 px entre DPR 1 e 1,25, então nenhum valor fixo serve aos dois. | Decisão do Galdino (22/12/2026): opção "mesmo tamanho", ajuste por badge (opção B) e painel aceito com −0,1 px |

---

## 16. Quando isto mudar

- O Galdino altera o protótipo: a mudança entra aqui primeiro e depois no app.
- O CLAUDE.md dizia que "valores, títulos e curvas do protótipo ainda não são finais". Passa a valer: **os valores do protótipo são os valores do app** até o Galdino mudar.

---

## 17. Notas da conferência da 03B (15/12/2026)

A conferência do Galdino foi feita no celular (Brave), olhando as telas com os dados que já existem no banco real. O Galdino **não criou, editou nem concluiu nada** no banco real, para não sujá-lo. Por isso:

| Nota | Texto |
| ---- | ----- |
| **V1** | Coberto pelo smoke test no cluster temporário (porta 55432); conferência manual pendente porque exige gravar no banco real. |
| **V2** | N7: o fechar por toque fora foi usado, mas o fechar por Esc só foi testado no smoke test (celular não tem Esc). N8: movimento reduzido, foco visível e alvos de toque não se confirmam só olhando; testados apenas no navegador do computador. |
| **V3** | Os itens Igual valem para o que apareceu nas telas com os dados reais do momento. |
| **V4** | Etapa 04: conferido pelo Galdino em 21/12/2026, lado a lado com o protótipo, na instância de demonstração (porta 8081, cluster temporário com histórico simulado). Gravar no banco real só acontece quando o Galdino subir o pacote novo, depois do backup. |
| **V5** | C5 (dica `> missão de hoje: x/y pgs · cumprida` ou `· faltam n`, na Leitura em páginas): não conferida porque a missão de Leitura de 21/12/2026 era em minutos. O Galdino conferiu em 22/12/2026, com a Leitura de 13 páginas, e a dica estava igual ao protótipo: C5 passou a `Igual`. |

**Contagem por status (seções 2 a 13, depois da Etapa 05B, em 22/12/2026):** Igual 74 (inclui A3, A4, A5 e C5) · Verificar 15 (os da 03B, notas V1 e V2) · Fora 3 · Arte da Etapa 05C 1 (A6) · Divergente 0 · Falta 0. Nenhum item `Falta` sobrou.

**Pendência para a Etapa 05C:** os ícones do app (PWA, A6). Os arquivos finais ainda não existem; são do Galdino. As 50 conquistas e os 31 badges (A5) entraram na Etapa 05B e foram aprovados pelo Galdino; o troféu continua o do protótipo, e o Galdino decide depois se haverá um novo.