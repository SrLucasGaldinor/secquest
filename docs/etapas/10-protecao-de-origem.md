# Relatório Técnico — Etapa 10: proteção contra requisições de outros sites (CSRF e DNS rebinding)

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — filtro `ProtecaoDeOrigem` (conferência de `Host`, `Sec-Fetch-Site` e `Origin`) |
| **Data de Execução**  | 31 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21.0.13, Node 24.18.0, PostgreSQL 18.4 (cluster temporário), PowerShell 5.1, `curl.exe` |
| **Status**            | Em conferência (falta o teste no celular real; push e tag `etapa-10` só depois do "funcionou" do Galdino) |

---

## 1. Objetivo

> Fazer o backend conferir de onde vem cada requisição, para que uma página de outro site, aberta no mesmo navegador, não consiga alterar nem ler os dados do SecQuest. É a correção da "Limitação conhecida" que o README descrevia desde a Etapa 08.

O problema, em duas partes:

- **CSRF:** uma página maliciosa faz o navegador enviar `POST` ou `PATCH` para `http://localhost:8080`. As rotas sem corpo (descanso e as quatro da Loja) nem precisam de pré-voo de CORS.
- **DNS rebinding:** um domínio do atacante passa a apontar para `127.0.0.1`; o navegador trata o app local como "do mesmo site" da página dele, e ela consegue **ler e alterar**. O cabeçalho `Host` seria o do atacante, e o servidor não olhava para ele.

---

## 2. O que foi implementado

| Item | Descrição |
| ---- | --------- |
| `ProtecaoDeOrigem` | Filtro único (`com.secquest.http`, `OncePerRequestFilter`, `@Order(HIGHEST_PRECEDENCE)`), no estilo de `SemCacheNaApi` e `EtagDaTela`. Sem Spring Security, sem token, sessão ou cookie, sem dependência nova no `pom.xml`. |
| Regra 1: `Host` | Em **toda** requisição e **todo** método (inclusive a tela). Lê o cabeçalho bruto (nunca `X-Forwarded-Host` nem `Forwarded`), em minúsculas, sem porta e sem ponto final. Passam `localhost`, `127.0.0.1`, `[::1]` e os nomes de `app.hosts-permitidos`. Ausente, em branco, mal formado ou fora da lista: `403`. Compara o nome inteiro (`localhost.exemplo-mal.com`, `exemplo-mal.com#localhost` e `localhost@exemplo-mal.com` não passam). |
| Regra 2: origem | Só `POST`, `PUT`, `PATCH` e `DELETE`. Se há `Sec-Fetch-Site`: só `same-origin` e `none` passam. Senão, se há `Origin`: o nome da máquina dela (esquema e porta ignorados) precisa ser igual ao do `Host`; `null` e inválida dão `403`. Sem nenhum dos dois: passa (curl, scripts, testes). |
| Configuração | `app.hosts-permitidos=${SECQUEST_HOSTS_PERMITIDOS:}` no `application.properties` (vazio por padrão). Lista separada por vírgula, só nomes. Entrada inválida (vazia, `*`, com `://`, `/` ou espaço, ou com caracteres fora de letras, números, ponto e hífen) é **ignorada** com `WARN` no log, nunca vira curinga, e o app sobe. Linha comentada no `application-local.properties.example`. |
| Resposta de recusa | `403`, `text/plain;charset=UTF-8`, texto fixo em português que não ecoa nada da requisição. Um `WARN` por recusa, com o valor sanitizado (letras, números e `. : - _ [ ]`, no máximo 100 caracteres); o do `Host` diz como resolver. Sem limitador de frequência. |
| Cabeçalhos de defesa | Em **todas** as respostas (API, tela e `403`): `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Content-Security-Policy: frame-ancestors 'none'`. |
| CORS | Nada configurado, de propósito. Um teste garante que nenhuma resposta traz `Access-Control-Allow-Origin`. |
| Apoio dos testes | `HostPadraoNosTestes` (só em `src/test`): um filtro que põe `Host: localhost` nas requisições do MockMvc que não trazem nenhum. |
| Correção da Etapa 08 | O `docs/api-e-telas.md` tinha sido gravado **truncado** na Etapa 08 (só o cabeçalho e uma linha de tabela vazia, e já estava publicado). A tabela de rotas foi recuperada do histórico (`git show efb9c99:README.md`) e o documento foi refeito, com a lista das rotas que alteram dados e o significado do `403`. |
| Documentação | README (seções 6.2, 7, 8.3, 9.2, 10, 11, 12, 13, 14 e 15), `SECURITY.md`, `docs/api-e-telas.md` e este documento. |

### Rotas que alteram dados (conferidas nos controllers)

Seu mapa listava 11 rotas, mas numerava 10 itens; nos controllers há **10** e nenhuma `PUT` ou `DELETE`:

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

**Nenhum `GET` grava no banco.** Conferido: `/api/atividades`, `/api/atividades/{id}`, `/api/conquistas`, `/api/conquistas/novas`, `/api/descansos`, `/api/loja`, `/api/registros`, `/api/registros/previa`, `/api/resumo`, `/api/titulos` e `/api/saude` só chamam serviços `@Transactional(readOnly = true)` ou consultas simples; `/manifest.webmanifest` só devolve um arquivo. A única gravação "automática" é o `Retroativo`, que roda **na partida** do app (`ApplicationRunner`), não em requisição. Também confirmado: nenhum `@CrossOrigin`, nenhuma configuração de CORS e nenhum Spring Security no `pom.xml`.

---

## 3. Como rodar

Nada muda para quem usa só o PC (`http://localhost:8080`). **Para o celular, o nome da máquina no Tailscale precisa entrar na lista** (README, seção 7.3):

```
app.hosts-permitidos=<nome-da-maquina>.<nome-da-tailnet>.ts.net
```

no `backend\config\application-local.properties` (arquivo que o Git ignora) ou na variável de ambiente `SECQUEST_HOSTS_PERMITIDOS`. A ordem de atualização é a do README 6.2: parar o app, `git pull`, gerar o pacote, acrescentar a linha, subir de novo. O nome real nunca vai para arquivo versionado.

---

## 4. Como testar

### 4.1 Testes automatizados

| Classe | Testes | O que cobre |
| ------ | ------ | ----------- |
| `ProtecaoDeOrigemApiTest` (MockMvc sobre H2) | 87 | `Host` aceito (9 formas) e recusado (12 formas, incluindo `localhost.exemplo-mal.com`, `#`, `@`, vazio e em branco); **as 10 rotas × 4 pedidos hostis** (`Sec-Fetch-Site: cross-site`, `same-site`, `Origin` de outro site e `Origin: null`) devolvem `403` e **o banco fica idêntico** (todas as linhas das 7 tabelas, antes e depois); a mesma rota sem cabeçalhos hostis não dá `403`; `PUT` e `DELETE`; caminhos que continuam funcionando (`same-origin`, `none`, `Origin` igual ao `Host`, sem cabeçalho, `Host` e `Origin` no estilo Tailscale Serve); `GET` de outro site não é barrado; sem CORS e pré-voo sem `Allow-Origin`; os três cabeçalhos na API, na tela e na recusa |
| `ListaDeHostsInvalidaTest` | 2 | `*`, `https://...`, `a/b`, vazia e com espaço são ignoradas; o app sobe; só o nome bom vale |
| `ProtecaoDeOrigemTest` (unitário, sem Spring) | 47 | leitura do `Host` e da `Origin`, lista, sanitização do log, **Host ausente** e em branco, e `X-Forwarded-Host` e `Forwarded` ignorados |
| Os 107 testes que já existiam | 107 | passam **sem alteração** |

Total: **243 testes**, 0 falhas (136 novos). Com a tela empacotada (`-Pempacotar`), nenhum fica ignorado; sem ela, o teste dos arquivos reais da tela fica `Skipped`.

**Sobre o filtro de teste:** o MockMvc não manda o cabeçalho `Host` (navegador e `curl` sempre mandam), então, com a Regra 1, os testes antigos passariam a receber `403`. Em vez de editar os 107 testes, o `HostPadraoNosTestes` coloca `Host: localhost` nas requisições que não trazem nenhum. Ele é do tipo `PriorityOrdered` para rodar antes do filtro de produção, e quem quer outro valor usa `.header("Host", ...)`. A ausência de `Host` é testada direto no filtro.

### 4.2 Teste real no clone limpo

Em `%TEMP%\secquest-teste-seguranca` (clone do commit `4e6a84d`, apagado no fim), PostgreSQL temporário na porta 55432 e o app na 18081 (nunca a 8080), com `curl.exe`. Nomes de teste: `exemplo-mal.test`, `site-malicioso.exemplo` e `maquina.exemplo.test`.

Pacote: `npm ci` (0 vulnerabilidades), `lint` (0), `build` (121 entradas de precache) e `mvnw -Pempacotar clean package` com **243 testes, 0 falhas, 0 ignorados**; o `.jar` tem a tela e **não** tem `application-local`.

| Pedido | Esperado | Obtido |
| ------ | -------- | ------ |
| `GET /api/saude`, `Host: localhost` | 200 | 200 |
| `GET /api/saude`, `Host: exemplo-mal.test` | 403 | 403 |
| DNS rebinding: `curl --resolve rebind.exemplo.test:18081:127.0.0.1 http://rebind.exemplo.test:18081/api/saude` | 403 | 403 |
| `POST /api/descansos` com `Origin: https://site-malicioso.exemplo` e `Sec-Fetch-Site: cross-site` (banco preparado para o descanso dar certo) | 403, `GET /api/descansos` igual antes e depois | 403, `[]` antes e `[]` depois |
| `POST /api/descansos` com `Origin: http://localhost:18081` e `Sec-Fetch-Site: same-origin` | sucesso | 201, `["2026-12-31"]` |
| `GET /`, `/sw.js`, `/manifest.webmanifest` | 200 com os três cabeçalhos | 200, os três cabeçalhos |
| `GET /api/saude` e uma recusa `403` | os três cabeçalhos | os três cabeçalhos |
| `OPTIONS /api/descansos` com `Origin` de outro site e `Access-Control-Request-Method: POST` | sem `Access-Control-*` | 200, sem nenhum `Access-Control-*` |
| `GET /api/resumo` com `Origin` de outro site | 200, sem `Allow-Origin` | 200, sem `Allow-Origin` |
| Com `SECQUEST_HOSTS_PERMITIDOS=maquina.exemplo.test` (app reiniciado): `GET /api/saude` com `Host: maquina.exemplo.test:8443` | 200 | 200 |
| `POST /api/atividades` com `Host: maquina.exemplo.test:8443` e `Origin: https://maquina.exemplo.test:8443`, sem `Sec-Fetch-Site` | aceito | 201 |
| o mesmo `POST` com `Sec-Fetch-Site: same-origin` | aceito | 201 |
| `Host: outra.exemplo.test` | 403 | 403 |
| `POST` com `Host` liberado e `Origin` de outro site, ou `Sec-Fetch-Site: cross-site` | 403 | 403 e 403 |
| `Host: localhost` com a lista configurada | 200 | 200 |

Para o `POST /api/descansos` ter sentido (um `403` só prova algo se o pedido teria dado certo), o banco temporário recebeu um registro de ontem. Limpeza: os dois processos que iniciei foram parados por PID e o cluster temporário, apagado; a 8080 (PID 15012), a 5432, o Tailscale e a tarefa não foram tocados.

O log registrou, por exemplo, `Requisição recusada: Host 'rebind.exemplo.test:18081' fora da lista...` e `Requisição POST ?api?descansos recusada: Sec-Fetch-Site 'cross-site' ...`. O `?` no caminho é a sanitização (a barra não está entre os caracteres permitidos no log).

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | **Sem Spring Security, token ou sessão.** Não há login, então não há "sessão" a proteger. Um token CSRF exigiria que a tela o guardasse e o devolvesse; a conferência da origem pelos cabeçalhos que o **navegador** preenche resolve o mesmo problema com uma classe pequena e legível. |
| 2 | **`Sec-Fetch-Site` primeiro, `Origin` de reserva.** O `Sec-Fetch-Site` diz direto se o pedido é do mesmo site, e a página não consegue forjá-lo (é cabeçalho "proibido" para scripts). O `Origin` vale para navegadores que não o mandam, mas só compara o nome da máquina. |
| 3 | **Cliente sem cabeçalho passa.** Um navegador sempre manda pelo menos um dos dois em `POST` e `PATCH`; sem nenhum, é `curl`, script ou teste, que não são o ataque que esta etapa trata. |
| 4 | **Três cabeçalhos e não uma CSP completa.** O `frame-ancestors 'none'` fecha o clickjacking (a Regra 2 não o pegaria, porque o clique partiria da própria origem). Uma CSP completa pode quebrar o PWA, e `Referrer-Policy: no-referrer` pode fazer o navegador mandar `Origin: null` em alguns envios. |
| 5 | **Host ausente ou em branco dá `403`**, mesmo que isso recuse um cliente HTTP/1.0 sem `Host` (que não existe na prática). |
| 6 | **Sem CORS.** A ausência de `Access-Control-Allow-Origin` é a defesa que impede outro site de **ler** as respostas. |
| 7 | **Lista vazia por padrão**, mesmo padrão das variáveis do banco: só `localhost` vale até o Galdino liberar o nome do Tailscale. |
| 8 | **Filtro de teste em vez de editar os 107 testes** (ver 4.1). |

---

## 6. O que ficou de fora

| Item | Motivo |
| ---- | ------ |
| Teste no celular real, pelo Tailscale Serve, com o nome verdadeiro na lista | É a Fase 1 do portão: o Galdino atualiza o app em uso e responde "funcionou" ou descreve o erro. Não depende de nada que o clone limpo consiga reproduzir (o nome real da máquina não entra em arquivo versionado). Pelo arquivo `application-local.properties`, a lista também não foi testada (o clone usou a variável de ambiente). |
| `npm run dev` (servidor do Vite) | Não rodado: o proxy dele aponta para `http://localhost:8080`, o app real. |
| iPhone | Sem teste. |
| Limitador de frequência e lista de bloqueio | Exagero para este app. |
| Login, CORS, Spring Security | Fora do escopo, de propósito. |
| Reescrever o histórico | O texto da "Limitação conhecida" continua nos commits antigos; é esperado. |

**Riscos residuais** (ditos com franqueza, e também no README, seção 10): navegadores muito antigos sem `Sec-Fetch-Site` caem na regra do `Origin`, que compara **só o nome da máquina**, não a porta (outro app no mesmo nome e em outra porta passaria; há um teste que documenta isso); clientes que não são navegador não são restringidos; e quem já tem acesso à tailnet e à porta continua podendo usar o app, porque não há login.

---

## 7. Próxima etapa

Depois que o Galdino atualizar o app em uso e confirmar PC e celular: trocar `[Não testado]` do celular por "testado em `<data>`", marcar esta etapa como "Concluída", criar a tag `etapa-10` e enviar. Depois: Etapa 05C (ícones) e a migração para o notebook servidor (README, seções 8 e 9, que já incluem a atualização da lista de nomes).

---

## Conceitos para revisar

1. **CSRF (Cross-Site Request Forgery).** Você está com o SecQuest aberto no navegador e abre uma página qualquer. O código dela manda o seu navegador enviar um `POST` para `http://localhost:8080/api/descansos`. O navegador envia, porque `localhost` é um endereço como outro qualquer. O servidor, sem login, não sabe que o pedido não veio da tela do SecQuest e o executa. O filtro barra isso olhando **de onde** o navegador diz que o pedido veio (`Sec-Fetch-Site` e, na falta dele, `Origin`).
2. **DNS rebinding.** O atacante registra um domínio dele (`exemplo-mal.com`) e, depois de a página carregar, faz o domínio passar a apontar para `127.0.0.1`. Para o navegador, a página e o seu app agora são do **mesmo site** (`exemplo-mal.com`), e o script **lê** as respostas sem que o CORS impeça. O endereço IP é o do seu PC, mas o cabeçalho `Host` continua dizendo `exemplo-mal.com`. Por isso a Regra 1 só aceita `Host` de uma lista: o servidor recusa tudo cujo nome não seja o dele.
3. **`Origin` versus `Sec-Fetch-Site`.** O `Origin` diz o site de origem (`https://site-malicioso.exemplo`) e só é enviado em alguns pedidos; o `Sec-Fetch-Site` diz a relação (`same-origin`, `same-site`, `cross-site`, `none`) e é enviado pelos navegadores modernos em quase todos. Os dois são preenchidos pelo próprio navegador e a página não consegue trocá-los (JavaScript não pode definir esses cabeçalhos); `curl` e scripts, sim, mas eles não são o ataque.
4. **Por que a ausência de CORS é uma defesa.** O CORS é a permissão que um servidor dá para **outros sites lerem** as respostas dele. Sem `Access-Control-Allow-Origin`, o navegador **não entrega** a resposta ao script do outro site: ele a esconde. O CSRF ainda envia o pedido (por isso a Regra 2), mas não consegue ler nada.
5. **O que a proteção não cobre:** navegador muito antigo sem `Sec-Fetch-Site` (cai no `Origin`, que ignora a porta), clientes que não são navegador, e quem já tem acesso à tailnet e à porta (não há login).

---

*Documento do projeto SecQuest — Portfólio Galdino*
