# Relatório Técnico — Etapa 04: Missões do Dia, Circuitos, Loja e Conquistas

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — Missões do dia, circuitos, Loja (badges e bônus de XP) e 50 conquistas |
| **Data de Execução**  | 21 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18                 |
| **Status**            | Concluído, com um item pendente de conferência (ver seção 6): a dica da Leitura em páginas |

---

## 1. Objetivo

> Entregar o que o protótipo (`Main.dc.html`) faz com missões, circuitos, Loja e conquistas, do mesmo jeito: três missões sorteadas por dia, o dia perfeito que paga circuitos, a Loja de badges e de bônus de XP (Megabit e Gigabit) e as 50 conquistas com aviso. As regras ficam no backend, em Java, conferidas com vetores gerados pelo código original do protótipo. Itens e status em [paridade-prototipo.md](../paridade-prototipo.md).

---

## 2. O que foi implementado

### 2.1 Backend

**Regras puras** (`com.secquest.regras`, sem Spring nem banco):

| Classe | O que faz |
| ------ | --------- |
| `Catalogo` | Os 31 badges, os 6 bônus e as 50 conquistas, e as constantes (circuitos de 3 a 10, limite semanal 3 e 5, ofensiva 90). Gerada a partir do protótipo. |
| `Missoes` | Missões do dia pela data: semente FNV-1a de `secquest:AAAA-MM-DD`, gerador mulberry32, até 300 tentativas, Leitura em minutos ou páginas. |
| `DiaPerfeito` | Dia perfeito, circuitos ganhos e maior sequência de dias perfeitos. |
| `Conquistas` | As métricas do histórico e a regra de cada conquista, com o progresso para a barra. |
| `Loja` | Consumo da fila de bônus, limite da semana e motivos de recusa. |

**Migrações** (só acrescentam; V1 a V4 não foram alteradas):

| Migração | Conteúdo |
| -------- | -------- |
| `V5__registro_bonus_xp.sql` | `registro.bonus_xp INTEGER NOT NULL DEFAULT 0`. Registros antigos ficam com 0. |
| `V6__criar_dia_perfeito.sql` | Tabela `dia_perfeito (data, circuitos, criado_em)`: o dia perfeito é gravado e não muda mais. |
| `V7__criar_loja.sql` | `compra_bonus` (com o preço pago e os minutos já usados), `badge_comprado` e a linha de trava `trava_loja` em `app_meta`. |
| `V8__criar_conquista.sql` | `conquista (id, desbloqueada_em, avisada)`. |

**API** (as rotas da seção 4 do README):

| Rota | O que faz |
| ---- | --------- |
| `GET /api/resumo` | Ganhou `circuitos`, `badgeEquipado`, `diasPerfeitos` e `missoes`. Saiu `xpPorMinuto`. O XP total soma o bônus da Loja. |
| `GET /api/loja` | Saldo, ofensiva, compras da semana e limite, badges por grupo, bônus e fila. |
| `POST /api/loja/badges/{id}/comprar`, `/equipar`, `/remover` e `POST /api/loja/bonus/{id}/comprar` | Devolvem a Loja atualizada. Recusas: 404 (badge desconhecido) e 409 (já comprado, saldo, ofensiva ou limite). |
| `GET /api/conquistas`, `GET /api/conquistas/novas`, `POST /api/conquistas/avisadas` | Lista com progresso, avisos pendentes e marcação de avisadas (204). |
| `GET /api/registros/previa` | XP, bônus da Loja e circuitos que uma sessão daria, sem gravar nada. |
| `POST /api/registros` | A resposta ganhou `bonusXp`, `missoesCumpridas` e `circuitosGanhos`. |

**Passo retroativo** (`Retroativo`): na primeira subida, credita os dias perfeitos do histórico e reexecuta o histórico dia a dia para gravar as conquistas com a data em que foram alcançadas, todas já avisadas. Fica marcado em `app_meta` e roda na mesma transação.

### 2.2 Frontend

| Tela ou parte | O que mudou |
| ------------- | ----------- |
| Cabeçalho | Chip de circuitos (ciano) e a quarta aba, Loja. |
| Missões | Cartão "// missões de hoje" com as 3 missões, rodapé de bônus com ajuda (?) e badge ao lado do rank. |
| Loja | Cartão de saldo, alternador Badges / XP, 31 badges em 5 grupos e, em XP, a ofensiva, as compras da semana, o aviso de compra, a fila e os 6 bônus. |
| Perfil | Badge ao lado do rank, quarto número (dias perfeitos) e o cartão de conquistas. |
| Conquistas | Tela com os grupos desbloqueadas e bloqueadas, barras e rodapés. |
| Avisos | "Conquista desbloqueada" no topo, por 6,5 s ou até tocar. |
| Registro | Prévia do XP e do bônus vindos do servidor; faixa "+N circuitos" no cronômetro; frases novas no aviso verde (Bônus da Loja, Missão cumprida, Dia perfeito). |
| Ajudas | Missões, compras da semana e uma por bônus, com os números do servidor. |

O frontend não calcula regra: só exibe o que o servidor devolve. As imagens (47 arquivos) vêm do manifesto, sem conversão.

### 2.3 Acréscimos do app real (Z9 a Z13)

Registrados na matriz: botões da Loja desativados durante o pedido e erro do servidor no painel de erro (Z9), aviso de conquista contado como visto só depois de exibido (Z10), passo retroativo (Z11), dia perfeito congelado (Z12) e bônus da Loja não recalculado ao editar uma sessão (Z13). Nenhum muda a tela fechada.

### 2.4 Defeito corrigido: tela em branco no endereço `/`

Aberto pelo endereço raiz, num navegador sem o app instalado, o `.jar` respondia 200 com corpo vazio (o `index.html` direto vinha certo). Causa: `/` é um encaminhamento (forward) para o `index.html`, e o filtro de ETag da 03B respondia antes de copiar o corpo. O defeito já existia no pacote da 03B; no celular não aparecia porque o service worker entrega a página guardada. Correção: `/` fora do filtro, com teste (`RaizDaTelaTest`) que sobe o servidor de verdade, pois o MockMvc não executa o encaminhamento. Commit `fix:` próprio.

---

## 3. Como rodar

```powershell
.\scripts\gerar-pacote.ps1
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

**Antes de subir o pacote novo no banco real, faça o backup (README, seção 5.9).** As migrações V5 a V8 rodam uma vez, na primeira subida, e o passo retroativo credita o histórico: o saldo inicial pode ser maior que zero e as conquistas antigas aparecem desbloqueadas, sem avisos. `tailscale serve` não muda. Para desenvolvimento, `mvnw spring-boot:run` e `npm run dev` como antes.

---

## 4. Como testar

| Verificação | Resultado |
| ----------- | --------- |
| `mvnw test` | **107 testes, 0 falhas** (H2; nenhum toca a porta 5432) |
| `npm run lint` e `npm run build` | Limpos; precache de 45 entradas, 2398 KiB |
| Senha do banco no `.jar` | Ausente (32.815 entradas, incluindo os jars internos) |
| Funções de exibição do protótipo × portadas | **468 comparações iguais, 0 diferentes**, com script Node temporário (não versionado): `fmtMin`, `fullDay`, texto dos botões de badge e de bônus e rodapé das conquistas, extraídos do código do próprio protótipo |
| Upgrade V4 → V8 em PostgreSQL temporário (porta 55432) | Atividades, registros e descanso idênticos; 12 dias perfeitos; 13 conquistas, todas avisadas; subir de novo não mudou nada |
| Histórico simulado (55 a 95 dias, 3 sessões por dia) | Compra de badge (equipa), Megabit e Gigabit, limites de 3 e 5, fila em duas sessões, dia perfeito congelado, avisos |
| Smoke test na tela | Missões, Loja (badges e XP), Perfil, Conquistas, ajuda, tempo manual, cronômetro, avisos; service worker sem nenhuma entrada de `/api` |

**Vetores.** Os 3 arquivos de `backend/src/test/resources/vetores/` foram gerados pelo **código original do protótipo**, e os testes do Java os conferem:

- `missoes-2026-2029.json`: as missões de **1461 dias** (2026 a 2029), todas iguais.
- `regras-cenarios.json`: **18 cenários** (histórico vazio, sequências, descansos, bônus da Loja, badges, concluídas, histórico longo), com métricas, XP, dias perfeitos, ofensiva e conquistas.
- `catalogo-loja-conquistas.json`: badges, bônus e as 50 conquistas.

Para regenerar (só se o protótipo mudar; nunca altere um vetor para um teste passar: se o Java divergir, o erro está no Java):

```powershell
node scripts\gerar-vetores-missoes.js "C:\Users\Test_\Downloads\SecQuest\referencia\prototipo\Main.dc.html" backend\src\test\resources\vetores\missoes-2026-2029.json
node scripts\gerar-vetores-regras.js "C:\Users\Test_\Downloads\SecQuest\referencia\prototipo\Main.dc.html" backend\src\test\resources\vetores
```

Testes de API: `JogoApiTest` (8), `UpgradeDoBancoTest` (V4 para V8) e `RaizDaTelaTest`.

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | **Um catálogo só, no backend.** O frontend só tem a imagem de cada id; os textos das ajudas usam os números do servidor. O `CatalogoTest` compara o catálogo com o JSON. |
| 2 | **Missões pela data** (FNV-1a, mulberry32, 300 tentativas), no mesmo fluxo aleatório do protótipo. |
| 3 | **Dia perfeito congelado** na tabela `dia_perfeito`: só acrescenta; recalcula o dia afetado ao registrar ou editar, sem retirar o que já foi ganho. |
| 4 | **O saldo não é coluna**: ganhos menos badges menos bônus. O preço pago fica na compra. |
| 5 | **XP total = minutos + `bonus_xp`**. Editar uma sessão não recalcula o bônus. `xpPorMinuto` saiu do resumo. |
| 6 | **Prévia no servidor** (`/api/registros/previa`) alimenta a recompensa, o XP ao concluir, a linha de bônus e a faixa de circuitos (só no cronômetro). |
| 7 | **Fila de bônus** na ordem da compra, na mesma transação, com travamento de linha. A compra valida ofensiva, limite semanal (segunda a domingo) e saldo, e devolve 409. |
| 8 | **Badges:** comprar equipa na hora; 404 se desconhecido; 409 se já comprado ou sem saldo. |
| 9 | **Conquistas** gravadas com data e `avisada`; sincronizam no fim de cada operação; só acrescentam. |
| 10 | **Passo retroativo único e idempotente**, marcado em `app_meta`. |
| 11 | **Resumo e registro** ganharam os campos da seção 2.1. |
| 12 | **Imagens copiadas sem converter**: 47 arquivos, 623 KB; o `.jar` engordou 462.831 bytes e o precache foi de 2019 para 2398 KiB (de 29 para 45 entradas; os SVG ficam fora do precache). |
| 13 | **Acréscimos** na matriz como Z9 a Z13. |

Nenhuma decisão foi vetada pelo Galdino. Escolhas de implementação:

- **Uma trava só**, a linha `trava_loja` em `app_meta` (`SELECT ... FOR UPDATE`): compra, registro, edição e descanso passam por ela, então dois aparelhos não furam a fila nem o limite.
- **Aviso de conquista:** `GET /novas` não marca nada; o `POST /avisadas` só vem depois de o aviso aparecer. Se o app for fechado antes, o aviso volta (Z10).
- **`boostName` não foi portado:** o servidor envia o nome do bônus, e o `CatalogoTest` cobre.
- **Texto do rodapé das missões:** `[ OK ] +N circuitos garantidos hoje` segue o dia perfeito já creditado (Z12), não só o 3/3 do momento.
- As constantes `TEST_*`, o seletor DEV, os dados de exemplo e o botão de zerar não foram portados.

---

## 6. O que ficou de fora

- **Não conferido visualmente:** a dica `> missão de hoje: x/y pgs · cumprida` (ou `· faltam n`) na Leitura em páginas (C5, `Verificar`, nota V5). Em 21/12/2026 a missão de Leitura era em minutos. O Galdino confere em 22/12/2026, quando a Leitura é de 13 páginas. Também não foi conferida a largura de celular pelo agente (a conferência do Galdino cobriu os itens 1 a 6).
- **Banco real:** nada desta etapa foi gravado nele. As migrações e o passo retroativo rodam quando o Galdino subir o pacote, depois do backup. Tudo foi verificado em PostgreSQL temporário e em H2.
- **Verificar da 03B** (notas V1 e V2, 15 itens): continuam como estavam.
- **Etapa 05, arte final:** os avatares 10 (com aura) e 11 a 20, os ícones do PWA e as conquistas que usam o bloco com sigla do protótipo (`familia-*`) até haver arte própria.
- **Etapa 06:** quiz e trilha.

---

## 7. Próxima etapa

**Etapa 05:** arte final (avatares, ícones e peso do precache). Depois, a **Etapa 06**: quiz e trilha.

---

*Documento do projeto SecQuest — Portfólio Galdino*
