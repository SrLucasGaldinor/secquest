# SecQuest: API e telas

Material de referência do [README](../README.md). A API é só para a tela do próprio app; não há login (veja a seção 10 do README).

---

## 1. Rotas da API

| Método e rota | O que faz |
| ------------- | --------- |
| `GET /api/saude` | Status do servidor e do banco |
| `GET /api/resumo` | Hoje, fim do dia, XP (com o bônus da Loja), nível, rank, ofensiva, semana, totais, minutos de hoje, circuitos, badge equipado, dias perfeitos e as 3 missões do dia |
| `GET /api/titulos` | Lista dos 20 títulos |
| `POST /api/atividades` | Cria uma atividade |
| `GET /api/atividades?categoria=&concluida=` | Lista atividades, com minutos, sessões e última sessão |
| `GET /api/atividades/{id}` | Detalhe da atividade e as 6 últimas sessões |
| `PATCH /api/atividades/{id}` | Edita nome, total e, em Projeto, concluída |
| `POST /api/registros` | Registra uma sessão no dia de hoje; devolve também o bônus da Loja, as missões cumpridas e os circuitos ganhos |
| `GET /api/registros/previa?categoria=&minutos=&paginas=` | XP, bônus e circuitos que a sessão daria, sem gravar |
| `GET /api/registros?mes=AAAA-MM` ou `?dia=AAAA-MM-DD` | Registros, mais recentes primeiro |
| `PATCH /api/registros/{id}` | Edita minutos e nota |
| `POST /api/descansos` | Usa o bloqueio semanal hoje |
| `GET /api/descansos?mes=AAAA-MM` | Dias de descanso do mês |
| `GET /api/loja` | Saldo, ofensiva, compras da semana e limite, badges, bônus e fila |
| `POST /api/loja/badges/{id}/comprar`, `/equipar`, `/remover` | Compra (e equipa), equipa ou remove um badge |
| `POST /api/loja/bonus/{id}/comprar` | Compra um bônus de XP (Megabit ou Gigabit); entra na fila |
| `GET /api/conquistas` | As 50 conquistas, desbloqueadas e bloqueadas, com progresso |
| `GET /api/conquistas/novas` | Conquistas ainda não avisadas na tela |
| `POST /api/conquistas/avisadas` | Marca conquistas como avisadas (204) |

Não há rota para apagar. O manifesto do PWA sai em `GET /manifest.webmanifest`.

### Rotas que alteram dados

São as **10** rotas conferidas pela proteção de origem (README, seção 10). Nenhuma rota `GET` grava no banco; os `GET` só leem (conferido na Etapa 10 em cada controller e serviço).

| Rota | Corpo |
| ---- | ----- |
| `POST /api/atividades` | JSON |
| `PATCH /api/atividades/{id}` | JSON |
| `POST /api/registros` | JSON |
| `PATCH /api/registros/{id}` | JSON |
| `POST /api/conquistas/avisadas` | JSON |
| `POST /api/descansos` | nenhum |
| `POST /api/loja/badges/{id}/comprar` | nenhum |
| `POST /api/loja/badges/{id}/equipar` | nenhum |
| `POST /api/loja/badges/{id}/remover` | nenhum |
| `POST /api/loja/bonus/{id}/comprar` | nenhum |

---

## 2. Respostas `403` da proteção de origem

O filtro `ProtecaoDeOrigem` roda antes de qualquer rota e também vale para a tela (`index.html`, `sw.js`, `.js`, `.css`, manifesto). A resposta é sempre `text/plain;charset=UTF-8`, com texto fixo (nunca repete nada vindo da requisição):

| Texto da resposta | Quando | O que fazer |
| ----------------- | ------ | ----------- |
| `Acesso negado: o nome deste servidor não está na lista permitida. Veja o README, seção 7.` | O cabeçalho `Host` está ausente, vazio, mal formado ou fora da lista (`localhost`, `127.0.0.1`, `[::1]` e `app.hosts-permitidos`). Vale para qualquer método. | Acrescente o nome em `app.hosts-permitidos` (README 7.3). O log (`%LOCALAPPDATA%\SecQuest\logs\secquest.log`) mostra o nome recusado. |
| `Requisição bloqueada: ela não veio desta página.` | Uma rota que altera dados (`POST`, `PUT`, `PATCH` ou `DELETE`) chegou com `Sec-Fetch-Site` diferente de `same-origin` e `none` ou, sem esse cabeçalho, com `Origin` de outro nome de máquina. | Use o app pelo endereço dele. Cliente sem `Origin` (curl, scripts) passa. |

`GET`, `HEAD` e `OPTIONS` só passam pela regra do `Host`. Toda resposta, inclusive o `403`, leva `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` e `Content-Security-Policy: frame-ancestors 'none'`. Não há CORS: nenhuma resposta traz `Access-Control-Allow-Origin`.

---

## 3. Telas

Iguais ao protótipo: abas Missões, Logs, Perfil e Loja; telas internas Iniciar atividade, Cronômetro, Tempo manual, Concluídas e Conquistas; modal da atividade.

## 4. Migrações

`V1` a `V4` (Etapas 01 e 02) e `V5` a `V8` (Etapa 04: bônus de XP no registro, dias perfeitos, Loja e conquistas). Só acrescentam; nunca edite uma migração já aplicada.

---

*Documento do projeto SecQuest — Portfólio Galdino*
