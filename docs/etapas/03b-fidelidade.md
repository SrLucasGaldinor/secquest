# Relatório Técnico — Etapa 03B: Fidelidade ao Protótipo

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — Telas e regras idênticas ao protótipo (Missões, Logs, Perfil e telas internas) |
| **Data de Execução**  | 15 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18, Tailscale 1.104 |
| **Status**            | Concluído, com a conferência manual de ações que gravam dados pendente (ver seção 6) |

---

## 1. Objetivo

> Deixar as telas e o comportamento do app iguais ao protótipo (`Main.dc.html`), do jeito que ele faz. A fonte da verdade é o protótipo; o inventário de itens e o status de cada um estão em [paridade-prototipo.md](../paridade-prototipo.md). Ficaram fora, para a Etapa 04: missões do dia, circuitos, Loja, conquistas, badges e dias perfeitos.

---

## 2. O que foi implementado

### 2.1 Backend

Nenhuma migração nova: o banco real não foi tocado. As regras continuam em `com.secquest.regras`; a tela só exibe.

| Mudança | Detalhe |
| ------- | ------- |
| **Resumo** (`GET /api/resumo`) | Passou a trazer `semana` (sete dias com registro, descanso e minutos), `totais` (minutos por categoria, dias com registro, primeiro dia), `fimDoDia` (o servidor informa quando o dia vira), `xpPorMinuto` e `minutosHoje`. Tudo calculado por consultas agregadas no banco. |
| **Atividades** | A lista traz minutos registrados, número de sessões e última sessão. Novo `GET /api/atividades/{id}` com as 6 últimas sessões. |
| **Nome repetido** | Atividade em andamento da mesma categoria com o mesmo nome (sem diferenciar maiúsculas) devolve **409**. A tela seleciona a existente. |
| **Projeto** | A estimativa em horas é obrigatória. Uma sessão de Projeto nunca conclui o projeto: concluir e reabrir é ação própria (`PATCH /api/atividades/{id}` com `concluida`), só para Projeto. |
| **Edição** | Editar atividade (nome, total, concluída) com 409 ao renomear ou reabrir para um nome já ocupado. |
| **Sessões** | `RegistroResposta` ganhou a unidade da atividade, para exibir `+2 salas`. |
| **Revalidação da tela** | Filtro `EtagDaTela` (ver seção 5.4). |

Testes: 71, todos verdes, sobre H2 (nenhum toca o PostgreSQL da porta 5432).

### 2.2 Frontend

Telas: **Missões** (herói, ofensiva em 4 estados, bloqueio semanal em dois toques, semana, atividades por categoria), **Iniciar atividade**, **Cronômetro**, **Tempo manual**, **Logs** (calendário, números do mês, lista por dia), **Concluídas**, **Perfil** (herói, atributos, totais) e o **modal da atividade**, mais o pop-up de ajuda. A navegação é por `#` com as abas Missões, Logs e Perfil. O CSS usa classes e variáveis com os mesmos valores do protótipo. As telas antigas (Hoje, Registrar, Histórico, Atividades, Herói) foram apagadas.

Arte copiada para `frontend/src/arte/`: 3 ícones de categoria, 2 chamas e os avatares 01 a 10.

### 2.3 Acréscimos do app real (Z1 a Z8)

Recursos que o protótipo não tem, mas o app real precisa, escondidos dentro de elementos do protótipo: editar sessão (Z1), editar atividade (Z2), estado do servidor (Z3), carregando e erro (Z4), nota da sessão (Z5), limite de 600 minutos (Z6), cronômetro guardado no aparelho (Z7) e endereço por `#` (Z8).

---

## 3. Como rodar

```powershell
.\scripts\gerar-pacote.ps1
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

O `tailscale serve` na porta 8443 não muda. Para desenvolvimento, `mvnw spring-boot:run` e `npm run dev` como antes (README, seção 5).

---

## 4. Como testar

| Verificação | Resultado |
| ----------- | --------- |
| `mvnw test` | 71 testes, 0 falhas |
| `npm run lint` | Limpo |
| `npm run build` | Ok (precache de 29 entradas, 2019 KiB) |
| Senha do banco no `.jar` | Ausente (285 arquivos examinados; sem `application-local`) |
| Funções puras do protótipo × portadas | **59 comparações iguais, 0 diferentes**, com script Node temporário (não versionado): `fmtMin`, `dateLabel`, `diaAnterior`, unidades, progresso e legenda de estudo e leitura, XP restante, contagem regressiva |
| Smoke test | Feito em PostgreSQL temporário (porta 55432), já apagado; ver abaixo |
| App servido pelo `.jar` | `/` com `no-cache`, `/api/*` com `no-store`, manifesto `application/manifest+json`, service worker sem nenhuma entrada de `/api` |

O smoke test percorreu: criar atividade dos 3 tipos, nome repetido (409), sessão manual, cronômetro (pausar, retomar, descartar em dois toques, concluir), progresso de estudo e leitura, concluir e reabrir Projeto, bloqueio semanal em dois toques, calendário em meses diferentes, Concluídas, modal e edição de sessão e de atividade.

A observação sobre a comparação de funções: o texto do XP restante foi transcrito do protótipo; as demais funções foram extraídas do código dele.

---

## 5. Decisões tomadas

### 5.1 Vírgula no tempo estimado do Projeto (aprovada)

O campo usa `type="text"` com `inputMode="decimal"` e aceita `1,5` além de `1.5`, porque o teclado numérico do celular em português mostra a vírgula.

### 5.2 `minutosHoje` no resumo (aprovada)

O resumo ganhou `minutosHoje` para o painel da ofensiva (`Você já registrou {tempo} hoje.`). O servidor soma no banco; a tela só exibe.

### 5.3 Outras decisões

- O cartão **Títulos** saiu do Perfil (o protótipo não tem); o endpoint `/api/titulos` continua.
- Sem aba Loja, chip de circuitos, missões de hoje, cartão de conquistas nem tile de dias perfeitos (Etapa 04).
- Os níveis 11 a 20 mostram o avatar 10 (arte provisória) até a Etapa 05.
- `xpPorMinuto` é, por ora, uma constante do servidor. Na Etapa 04 vira uma prévia calculada no servidor, com o bônus da Loja.
- Sufixo B: tag `etapa-03b` e este documento.

### 5.4 Defeito encontrado: datas de 1980 no `.jar`

| Item | Detalhe |
| ---- | ------- |
| **Sintoma** | Depois de gerar um pacote novo, o app instalado no celular continuava na versão antiga; só "forçar parada" resolvia. |
| **Causa** | Todo arquivo dentro de um `.jar` tem a mesma data de modificação (1980). O servidor mandava `Last-Modified` com essa data, o navegador perguntava "mudou desde 1980?" e recebia 304 ("não") mesmo com `index.html` e `sw.js` novos; sem `sw.js` novo, o service worker não troca. Reproduzido num Chrome de teste, que ficou preso no build antigo. |
| **Correção** | Revalidação por conteúdo: o `Last-Modified` foi desligado (`spring.web.resources.cache.use-last-modified=false`) e o filtro `EtagDaTela` calcula um ETag a partir do corpo dos arquivos da tela. A API fica de fora (já sai com `no-store`). |
| **Teste de regressão** | `CacheEEmpacotamentoTest.arquivosDaTelaSaemComEtagDoConteudoESemLastModified`: `index.html` e `sw.js` têm ETag e não têm `Last-Modified`; com o ETag certo a resposta é 304, com outro é 200; `/api/resumo` não tem ETag. O teste só roda no pacote (`-Pempacotar`), como o `gerar-pacote.ps1` faz. |
| **Confirmação** | Depois da correção, o Chrome de teste trocou sozinho para o build novo. |

---

## 6. O que ficou de fora

- **Etapa 04:** missões do dia, circuitos, Loja, 50 conquistas, badges e dias perfeitos (itens `Falta` da matriz).
- **Etapa 05:** arte final. Pendências de arte: os avatares 10 (com aura) e 11 ainda não foram copiados; o app usa o avatar 10 antigo (134.819 bytes; o novo tem 158.911). Os avatares 11 a 20 não existem.
- **Etapa 05, peso do precache:** os avatares pesam cerca de 130 KB cada e o precache do PWA está em 2019 KiB. Com 20 avatares chega perto de 3,5 MB. Avaliar WebP sem perda e/ou cache sob demanda. Não foi implementado.
- **Não conferido visualmente pelo Galdino:** o Galdino conferiu as telas no celular (Brave) com os dados que já existem no banco real, e tudo estava igual ao protótipo. Para não sujar o banco real, **não criou, editou nem concluiu nada**. Ficam como `Verificar` na matriz (18 itens, notas V1 e V2), cobertos só pelo smoke test no cluster temporário: criar atividade (3 tipos), nome repetido, tempo manual, cronômetro gravando, concluir e reabrir Projeto, bloqueio semanal gravado, edição de sessão e de atividade, o aviso depois de salvar e o fechar por Esc.
- Não portados, por regra: `TEST_*`, seletor DEV, dados de exemplo e o botão de zerar registros.

---

## 7. Próxima etapa

**Etapa 04:** missões do dia, circuitos, Loja e as 50 conquistas.

---

*Documento do projeto SecQuest — Portfólio Galdino*
