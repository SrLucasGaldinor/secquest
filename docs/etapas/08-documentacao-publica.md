# Relatório Técnico — Etapa 08: README público, segurança do repositório e teste de clone limpo

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — documentação pública e preparação para repositório público |
| **Data de Execução**  | 31 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21.0.13, Node 24.18, PostgreSQL 18.4 (clusters temporários), PowerShell 5.1 |
| **Status**            | Concluída (README conferido pelo Galdino em 31/12/2026) |

---

## 1. Objetivo

> Tornar o repositório seguro para ficar público e fazer o README ser suficiente para instalar, atualizar, fazer backup e migrar o app para outra máquina. Esta etapa não muda o comportamento do app.

---

## 2. O que foi implementado

| Item | Descrição |
| ---- | --------- |
| Fechamento da Etapa 07 | Documentação do reinício feito pelo Galdino (30/12/2026) e da janela do PowerShell fechada com o app no ar (31/12/2026); status "Concluída"; tag `etapa-07` e push de `main` e da tag (commit `efb9c99`). |
| Auditoria de segredos | Árvore de trabalho e todo o histórico, por padrões, só nomes e contagens (resultado na seção 4). Nada real encontrado. |
| `.gitignore` | Acrescentados `*.dump`, `*.backup`, `*.bak`, `*.sql.gz`, `*.pid`, `*.pem`, `*.key`, `*.pfx`, `*.p12`, `*.jks`, `*.keystore`, `*.session` e `backups-secquest/`. Nenhum arquivo já versionado foi afetado. |
| `SECURITY.md` | Modelo de segurança, uso indevido, como reportar (aba Security do GitHub). Sem e-mail nem telefone. |
| `LICENSE` | MIT, 2026, "Galdino (SrLucasGaldinor)". |
| `LICENSE-ARTE.md` | Artes dedicadas ao domínio público (CC0 1.0), com a origem das imagens e os limites da dedicação. |
| `README.md` | Reescrito em 16 seções com sumário: finalidade, recursos, funcionamento, início rápido, instalação, uso diário, celular, backup e migração, servidor (Windows e Linux), segurança, problemas, testes, stack, etapas, o que foi testado e licença. |
| `docs/api-e-telas.md` | A tabela de rotas e a lista de telas saíram do README para este arquivo (o README mantém o resumo e o link). |

---

## 3. Como rodar

Veja o [README](../../README.md): seções 4 (início rápido) e 5 (passo a passo). Esta etapa não muda como rodar.

---

## 4. Como testar

### 4.1 Auditoria (somente nomes e contagens)

| Padrão | Árvore de trabalho | Histórico (83 commits) |
| ------ | ------------------ | ---------------------- |
| Prefixos de chaves conhecidas (Tailscale, GitHub, tokens `sk-`, AWS) e cabeçalho de chave privada | 0 arquivos | 0 arquivos |
| IPs `100.64-127.x`, `192.168.x`, `10.x` | 0 | 0 |
| Endereços `.ts.net` | 0 | 0 |
| `password`/`senha`/`secret`/`token` com valor | 1: `backend/config/application-local.properties.example` (só o texto `TROQUE_PELA_SUA_SENHA`) | 2: o mesmo arquivo e o local antigo dele em `backend/src/main/resources/` (também só o placeholder) |
| E-mails | 1: `frontend/package-lock.json` (um e-mail de autor de pacote npm; nenhum é o do Galdino) | 1: o mesmo |
| Nomes de arquivo `.env`, `.pid`, `.dump`, `.pem`, `.key`, `.pfx`, `.jks`, `.p12`, `*.session`, backups, logs e `application-local.properties` | não versionados | nenhum em nenhum commit |

A auditoria foi repetida no fim da etapa (seção 4.4).

### 4.2 Teste de clone limpo (o README é a prova)

Clone do repositório local em `%TEMP%\secquest-teste-readme` (fora do repositório e do OneDrive), cluster PostgreSQL 18.4 temporário na porta 55432, app de teste na porta 18081. Nada tocou a 5432, o banco real, a 8080, o Tailscale nem a tarefa `SecQuest`.

| Passo do README | Resultado |
| --------------- | --------- |
| 5.3 Criar usuário (sem superusuário) e banco | OK. `SELECT current_user, current_database()` mostrou `secquest`. |
| 5.4 Copiar o `.example` e preencher | OK. O Git do clone ignorou o arquivo local. |
| 5.5 `gerar-pacote.ps1` | OK em cerca de 30 s depois do `npm ci`: 107 testes, 0 falhas, `BUILD SUCCESS`, jar com tela e sem `application-local.properties`. |
| 5.5 Equivalente manual (`npm ci`, `lint`, `build`, `mvnw -Pempacotar clean package`) | OK. O `.jar` saiu com o **mesmo SHA-256** do gerado pelo script (474 entradas, nenhuma diferença). |
| 5.6 e 5.7 Subir e `/api/saude` | OK: `status: ok`, `banco: ok`, `versao: 0.1.0`; o Flyway aplicou V1 a V8 no banco novo. |
| 8.1 Backup (`pg_dump -F c`) com dados criados pela API (2 atividades, 3 registros) | OK, dump de cerca de 13 KB. |
| 8.2 e 8.3 Restaurar num banco `secquest` vazio de **outro** cluster (porta 55433) | OK, `pg_restore` sem erros. Contagens das 9 tabelas **iguais** antes e depois (comparadas por texto). |
| 8.3 Subir o app no banco restaurado | OK: `/api/saude` ok, 2 atividades pela API, Flyway "Schema is up to date. No migration necessary". |
| Erro de checksum do Flyway (linha da tabela de problemas) | Reproduzido no banco temporário alterando o checksum da V1: o app não sobe (`Validate failed`, `Migration checksum mismatch for migration version 1`); o banco temporário foi corrigido de volta. |
| Medidas do README | Jar 52,7 MB; clone 5,5 MB (+ 6,4 MB de `.git`); `node_modules` 148,8 MB; memória do Java do app de teste cerca de 294 MB (`WorkingSet`). |

**Pontos em que o teste usou algo diferente do README:**

| O que o README diz | O que o teste usou | Por quê |
| ------------------ | ------------------ | ------- |
| PostgreSQL na porta 5432 | 55432 (e 55433 para o segundo cluster) | Nunca tocar na 5432 nem no banco real |
| App na porta 8080 | `--server.port=18081` | Nunca tocar na 8080 (app real) |
| Senha digitada no `psql` (`\password`) e no Bloco de Notas | `ALTER ROLE` lido da entrada do `psql` e arquivo escrito por script, com senhas descartáveis geradas na hora | Teste sem interação; as senhas nunca foram impressas nem salvas no repositório |
| `pg_dump`/`pg_restore` pedem a senha | Variável de ambiente `PGPASSWORD` só na sessão do teste | Teste sem interação; a senha não foi passada em comando nem arquivo |
| Segunda máquina | Segundo cluster na mesma máquina, com a configuração por variáveis de ambiente (5.4, alternativa) | Simulação da migração |
| `java -jar` em janela | Processo oculto com saída para arquivo | Rodar em segundo plano; parado por PID |

**Correções que o teste obrigou no README:** nenhuma de conteúdo. O texto dos passos funcionou como escrito. Duas melhorias foram feitas durante a escrita e conferidas: a linha da tabela de problemas para a porta 8080 ganhou `--server.port=<porta>` (usado no teste) e as medidas e os resultados foram preenchidos.

**Limpeza:** os processos do teste foram parados por PID (`Stop-Process -Id`) e os clusters, por `pg_ctl stop` no diretório de dados; a pasta temporária foi apagada. O app real (8080, PID da tarefa) continuou intocado.

### 4.3 Termos do Google sobre o conteúdo gerado pelo Gemini (leitura em 31/12/2026)

Resumo com palavras próprias das páginas oficiais; não é aconselhamento jurídico.

- <https://policies.google.com/terms> (vigência 30/07/2026): na seção sobre conteúdo nos serviços, o Google diz que não reivindica a propriedade do conteúdo original gerado nos serviços, e a licença que o usuário dá ao Google não tira a titularidade do usuário.
- Não encontrei, nas três páginas lidas, nenhuma cláusula que proíba publicar, redistribuir, licenciar ou dedicar ao domínio público as imagens geradas, nem exigência de atribuição ou menção a marca d'água.
- Restrições gerais relevantes: não usar o conteúdo gerado para treinar modelos de IA; não fazer passar por feito por humano o conteúdo gerado com intenção de enganar; não violar direitos de terceiros. Fontes: <https://policies.google.com/terms> e a política de uso proibido <https://policies.google.com/terms/generative-ai/use-policy> (última modificação 17/12/2024; a página avisa uma atualização em 05/01/2027).
- A página "Termos Adicionais de IA Generativa" (<https://policies.google.com/terms/generative-ai>) informa que deixou de valer para o usuário comum desde 22/05/2024.
- O aviso de que o mesmo conteúdo pode ser gerado para outras pessoas não apareceu nessas páginas (apareceu nos termos da API do Gemini, que não são os do app usado).
- **Consequência:** nada impede a dedicação CC0 por parte do Galdino, mas não é possível garantir pelos termos que ninguém mais tenha imagem igual ou parecida. O `LICENSE-ARTE.md` já diz que a dedicação vale só para o que o Galdino pode dedicar e que os termos do serviço continuam valendo para quem usar as imagens.

### 4.4 Auditoria final

Repetida depois de criar os arquivos novos (README, `SECURITY.md`, `LICENSE`, `LICENSE-ARTE.md`, `docs/api-e-telas.md` e este documento), com o mesmo script de padrões. Resultado:

| Padrão | Árvore de trabalho | Histórico |
| ------ | ------------------ | --------- |
| Chaves, IPs, `.ts.net`, nomes de arquivo sensíveis | 0 | 0 |
| `password`/`senha` com valor | placeholder do `.example` | placeholder do `.example` (2 arquivos) |
| E-mails | só `package-lock.json` | só `package-lock.json` |
| Arquivos novos (README, SECURITY, LICENSE, LICENSE-ARTE, docs) | sem segredos, IPs nem `.ts.net` real | - |

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | Repositório **público**; a visibilidade e as configurações do GitHub (regra na `main`, Secret scanning, Dependabot, CodeQL, relato privado de vulnerabilidades) são do Galdino e já estavam ligadas em 31/12/2026. |
| 2 | Licença **MIT** para o código; artes em **CC0 1.0**. O titular da MIT é "Galdino (SrLucasGaldinor)" e ele pode trocar. |
| 3 | README **só em português**. Roteiro Linux incluído e marcado **[Não testado]**. |
| 4 | **E-mail dos commits mantido**; sem reescrever histórico e sem `--force`. |
| 5 | A janela do PowerShell do início automático é **aceita**; nada foi corrigido. |
| 6 | O achado de segurança (CSRF e DNS rebinding) fica **só descrito**, no README (seção 10) e abaixo; nenhum código do app mudou. |
| 7 | Material de referência longo (tabela de rotas) foi para `docs/api-e-telas.md`; a tabela de etapas continua no README (regra do CLAUDE.md). |

---

## 6. O que ficou de fora

- **Capturas de tela** do app no README (pendência opcional do Galdino).
- **Linux não testado:** o roteiro (JDK, PostgreSQL 18, systemd, firewall, Tailscale) vem da documentação oficial e nunca foi executado; o `pwsh` rodando `gerar-pacote.ps1` também não.
- **Endurecimento HTTP (proposta):** as cinco rotas `POST` sem corpo (`POST /api/descansos` e as de comprar, equipar e remover badge e comprar bônus em `/api/loja`) não checam `Origin`, `Host` nem CORS. Pela leitura do código, uma página aberta no mesmo navegador poderia dispará-las contra `http://localhost:8080` (CSRF), e um ataque de DNS rebinding também seria possível. Impacto baixo (gasta circuitos e usa o bloqueio semanal). Proposta para uma etapa futura, se o Galdino aprovar: rejeitar requisições cujo `Host` não seja `localhost`/o nome da tailnet e cujo `Origin`, quando presente, não seja o mesmo do app; exigir `Content-Type: application/json` mesmo nas rotas sem corpo.
- **Configurações do GitHub (do Galdino):** Secret scanning e Push protection, Dependabot alerts, Private vulnerability reporting (necessário para o `SECURITY.md` funcionar), regra na `main` contra force push e exclusão, 2FA e a mudança de visibilidade.
- Métodos de transferência de dump (Taildrop, `scp`), iPhone e o reinício automático do Agendador continuam sem teste.

---

## 7. Próxima etapa

A tag `etapa-08` e o push desta etapa foram feitos após a conferência do Galdino. Próximos: Etapa 05C (ícones), a migração para o notebook servidor (README, seções 8 e 9) e, se ele aprovar, o endurecimento HTTP.

---

## Conceitos para revisar

1. **CSRF (Cross-Site Request Forgery) e por que um app local sem login ainda precisa checar a origem.** O navegador anexa automaticamente cookies e permite que uma página de **outro site** envie um `POST` para `http://localhost:8080`: o servidor não sabe se o pedido veio da tela do SecQuest ou de uma página qualquer aberta na mesma máquina. Sem login, a única "prova" de que o pedido é legítimo seria a origem. As cinco rotas `POST` sem corpo são o pior caso, porque não exigem dados que a página maliciosa teria de adivinhar (um `fetch` ou um `<form>` simples basta). Checar `Origin` e `Host` (e exigir JSON) fecha a porta. O "DNS rebinding" é parente: um nome de domínio do atacante passa a apontar para `127.0.0.1`, e a checagem de `Host` o barra.
2. **Licença de código (MIT) e dedicação ao domínio público (CC0).** A MIT mantém o aviso de copyright e isenta o autor de garantia; a CC0 abre mão dos direitos "na medida da lei". São instrumentos diferentes para coisas diferentes (código e arte), por isso há dois arquivos.
3. **Compilação reprodutível.** O `.jar` do script e o do passo manual tiveram o mesmo SHA-256: mesmo código, mesmas dependências travadas (`package-lock.json`, `mvnw`) e mesma data de arquivo (1980) dão o mesmo resultado. Isso permite conferir um jar copiado por hash.
4. **Por que testar o README num clone limpo.** O clone tem só o que está no Git; tudo que "funcionava na minha máquina" por causa de arquivo ignorado (como `application-local.properties`) aparece como passo que faltava.

---

*Documento do projeto SecQuest — Portfólio Galdino*
