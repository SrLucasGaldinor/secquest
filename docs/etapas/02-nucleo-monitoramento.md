# Relatório Técnico — Etapa 02: Núcleo de Monitoramento

---

## Identificação

| Campo                 | Informação                                       |
| --------------------- | ------------------------------------------------ |
| **Título do Projeto** | SecQuest — Núcleo de monitoramento               |
| **Data de Execução**  | 14 de Dezembro de 2026                           |
| **Responsável**       | Galdino                                          |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18    |
| **Status**            | Concluído                                        |

---

## 1. Objetivo

> Registrar e acompanhar os estudos pelo computador: atividades, sessões, XP, nível, ofensiva e bloqueio semanal. As regras ficam no backend; o frontend só exibe o que o servidor devolve.

---

## 2. O que foi implementado

### 2.1 Banco

Spring Data JPA com o schema controlado somente pelo Flyway (`ddl-auto=validate`). Nenhuma rota apaga dados e a chave estrangeira usa `ON DELETE RESTRICT`.

| Migration             | Tabela      |
| --------------------- | ----------- |
| `V2__criar_atividade` | `atividade` |
| `V3__criar_registro`  | `registro`  |
| `V4__criar_descanso`  | `descanso`  |

### 2.2 Regras (pacote `com.secquest.regras`, sem Spring e sem JPA)

- **XP e nível:** 1 minuto = 1 XP. O nível L exige 720 × (L − 1)² XP. Sem teto.
- **Títulos:** 20, em um único lugar (`Titulos.java`). Do nível 20 em diante, `Lenda`.
- **Ofensiva:** dias seguidos com registro. Descanso mantém a sequência, mas não soma. Há a ofensiva atual e a melhor.
- **Bloqueio semanal:** 1 por semana (segunda a domingo), com ofensiva maior que 0, sem registro e sem descanso hoje.
- **Registro:** data de hoje, de 1 a 600 minutos, nota de até 200 caracteres. Estudo soma unidades, leitura avança a página e projeto pode ser concluído. Atividade e registro são gravados na mesma transação.
- **Virada do dia:** 00:00 em `America/Sao_Paulo`, pelo bean `Clock`.

### 2.3 API

A tabela das rotas está na seção 4 do [README.md](../../README.md). Erros saem como `{ "erro": "mensagem" }`, com HTTP 400, 404 ou 409.

### 2.4 Telas

| Tela       | Conteúdo                                                                                  |
| ---------- | ----------------------------------------------------------------------------------------- |
| Hoje       | Nível, barra de XP, ofensiva, bloqueio semanal, registros de hoje e atividades ativas     |
| Registrar  | Lançamento manual ou cronômetro, com criação de atividade na própria tela                 |
| Histórico  | Calendário do mês, registros do dia e edição de minutos e nota                            |
| Atividades | Ativas e concluídas, criação, edição de nome e total e progresso                          |
| Herói      | Nível, XP total, ofensiva atual e melhor, lista dos 20 títulos e status do servidor       |

Abas embaixo no celular e em cima no computador. O cronômetro mede o tempo pela diferença entre o instante atual e o instante de início, e sobrevive a recarregar a página.

---

## 3. Como rodar

Passo a passo na seção 5 do [README.md](../../README.md). As migrations novas são aplicadas sozinhas quando o backend sobe.

---

## 4. Como testar

```powershell
cd backend
.\mvnw.cmd test
```

```powershell
cd frontend
npm run lint
npm run build
```

Os testes usam o perfil `test`, com banco H2 em memória. Eles não carregam o `application-local.properties`.

### 4.1 Resultados

| Verificação      | Resultado                  |
| ---------------- | -------------------------- |
| Testes (backend) | 52 executados, 0 falhas    |
| Lint (frontend)  | Sem apontamentos           |
| Build (frontend) | Concluído                  |

### 4.2 Smoke test

Os cenários com dados foram feitos em um **cluster PostgreSQL 18 temporário** (porta 55432), apagado ao final, para não deixar dados de teste no banco real.

| Cenário (API)                                     | Resultado observado                                  |
| ------------------------------------------------- | ---------------------------------------------------- |
| Atividades das três categorias e sessões          | Estudo e leitura concluídos ao completar o total     |
| `GET /api/resumo` e edição de um registro         | XP 795, depois 825; nível 2                          |
| Bloqueio semanal duas vezes                       | 201 na primeira, 409 na segunda                      |
| Minutos 0, atividade concluída, `DELETE`, id falso | 400, 409, 405 e 404, com JSON de erro                |

| Cenário (navegador)                               | Resultado observado                                  |
| ------------------------------------------------- | ---------------------------------------------------- |
| Criar atividades e registrar manualmente          | XP, subida de nível e novo título exibidos           |
| Cronômetro, com a página recarregada              | Contagem mantida; salvou 1 minuto                    |
| Menos de 1 minuto e mais de 600 minutos           | Aviso; nada salvo                                    |
| Histórico: editar minutos e nota                  | Atualizado; minutos 0 recusado                       |
| Atividades: editar total                          | Menor que o feito recusado; aumentar reabre          |
| Bloqueio semanal pela tela Hoje                   | Dia marcado; em uma tela desatualizada, erro 409     |
| Backend parado                                    | Erro em português nas cinco telas; formulário mantido |
| Largura de 360 px (quadro dentro da página)       | Sem rolagem lateral; abas embaixo                    |

Boa parte dos cliques foi automatizada por script na própria página. O caso de mais de 600 minutos foi simulado alterando o instante de início guardado.

**Banco real (porta 5432):** as migrations V2, V3 e V4 foram aplicadas sobre a V1 e validadas, e as rotas de leitura responderam com o banco vazio. Nada foi gravado.

**Não testado:** uso em celular de verdade, instalação do PWA, service worker nesta etapa (a configuração não mudou), cronômetro em duas abas ou muito tempo em segundo plano, virada de meia-noite com o app aberto (coberta só pelos testes) e registro de dados no banco real.

### 4.3 Defeitos encontrados no smoke test e corrigidos

- A estimativa digitada como `1,5` era descartada em silêncio. O campo agora aceita vírgula e recusa texto que não é número.
- Em 360 px, a aba "Atividades" quebrava em duas linhas.

---

## 5. Decisões tomadas

- **JPA para persistir, Flyway para o schema.** O `JdbcTemplate` continua no `/api/saude`.
- **Editar o total recalcula a conclusão** (decisão do Galdino): total igual ao feito conclui; aumentar o total de uma concluída a reabre.
- **Cronômetro acima de 600 minutos:** avisa e não salva; o tempo continua na tela até ser descartado.
- **Cronômetro que atravessa a meia-noite:** o registro fica no dia em que foi salvo.
- **Requisições estritas:** campo desconhecido, minuto quebrado ou campo de outra categoria resultam em 400.
- **Edição parcial:** campo ausente não muda; nota vazia apaga a nota.
- **Linha travada durante o registro**, para dois envios seguidos não somarem um sobre o outro.
- **`GET /api/titulos`** (rota a mais): a tela do Herói mostra os 20 títulos sem repetir a lista no TypeScript.
- **H2 nos testes:** dispensa o PostgreSQL. As migrations são conferidas no PostgreSQL pelo smoke test.
- **Navegação pelo `#` do endereço,** sem biblioteca de rotas.
- **Status do servidor** passou para a tela Herói.
- **Bloqueio semanal com um toque,** sem pedido de confirmação.

---

## 6. O que ficou de fora

- Missões diárias, circuitos, Loja, bônus, conquistas, avatares, arte final, quiz e trilha.
- Login, Docker, deploy, HTTPS e acesso pelo celular ou pela rede.
- Apagar dados e editar a estimativa de um projeto.
- Testes automáticos de frontend.
- **Limitação:** com o backend parado, a tela Registrar mostra só o erro depois de recarregar. O cronômetro continua guardado, mas não aparece até o servidor voltar.

---

## 7. Próxima etapa

**Etapa 03:** publicar e instalar no Android (HTTPS).

Ponto de atenção (resolvido na [Etapa 03](03-publicacao-android.md)): nesta etapa o `application-local.properties` era copiado para dentro do `.jar` gerado. Agora ele fica em `backend/config/`, fora do jar.

---

*Documento gerado como parte do projeto SecQuest — Portfólio Galdino*
