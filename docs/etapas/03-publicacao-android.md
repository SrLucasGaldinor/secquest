# Relatório Técnico — Etapa 03: Publicação com HTTPS e Instalação no Android

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — Pacote único, HTTPS pelo Tailscale e PWA no Android |
| **Data de Execução**  | 15 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18, Tailscale 1.104 |
| **Status**            | Concluído                                                     |

---

## 1. Objetivo

> Tirar o app do modo de desenvolvimento: um único `.jar` serve a API e a tela, sem a senha do banco dentro dele, e fica acessível por HTTPS pelo celular Android, instalado como aplicativo (PWA), por meio do Tailscale. Nenhuma regra do app mudou.

---

## 2. O que foi implementado

### 2.1 Senha fora do jar

O `application-local.properties` saiu de `src/main/resources/` e passou a ficar em `backend/config/`. O Spring Boot lê `./config/` a partir da pasta onde o programa é iniciado (a pasta `backend`), então `mvnw spring-boot:run` e `java -jar` funcionam sem parâmetro novo. O arquivo continua ignorado pelo Git; o modelo `application-local.properties.example` é versionado na mesma pasta. A configuração por variáveis de ambiente (`SECQUEST_DB_URL`, `SECQUEST_DB_USER`, `SECQUEST_DB_PASSWORD`) foi mantida: é como o programa será configurado no futuro servidor.

### 2.2 Um único programa

`scripts/gerar-pacote.ps1` roda `npm ci`, `npm run lint`, `npm run build` e `mvnw -Pempacotar clean package`. O perfil Maven `empacotar` (inativo por padrão) copia `frontend/dist` para `static/` dentro do jar. O `mvnw test` comum não depende do frontend. No fim, o script confere que o jar tem `static/index.html` e não tem `application-local.properties`.

O jar entrega a tela em `http://localhost:8080/`. O app navega pelo `#` do endereço, então não há fallback de rotas. Uma rota `/api/...` inexistente continua devolvendo 404 em JSON.

### 2.3 Cache

| Recurso                                | Cabeçalho                | Por quê                                                                                   |
| -------------------------------------- | ------------------------ | ----------------------------------------------------------------------------------------- |
| `/api/**` (sucesso e erro)             | `Cache-Control: no-store`  | Os dados mudam a cada registro e nunca devem ser reaproveitados. Filtro `SemCacheNaApi`.   |
| Arquivos da tela (html, js, css, sw)   | `Cache-Control: no-cache`  | O navegador revalida a cada uso e recebe 304 se nada mudou; o app atualiza sozinho.        |

O service worker guarda só o shell do app (16 arquivos). Nenhuma chamada `/api` entra no cache dele.

### 2.4 Manifesto do PWA

Ajustes feitos depois de validar pelo HTTPS: o manifesto saía como `application/octet-stream`; o `ManifestoController` passou a entregá-lo como `application/manifest+json`, e o `vite.config.ts` passou a declarar `id: '/'`. Os ícones (provisórios) são PNGs válidos em 192, 512 e maskable 512.

### 2.5 HTTPS pelo Tailscale

O backend continua escutando só em `localhost:8080`. O Tailscale Serve, no mesmo computador, repassa o tráfego HTTPS da tailnet:

```powershell
tailscale serve --bg --https=8443 8080
```

O app fica em `https://<nome-da-maquina>.<nome-da-tailnet>.ts.net:8443/`. Foi usada a porta 8443 porque a 443 já era usada por outro serviço do Galdino.

---

## 3. Como rodar

### 3.1 Gerar o pacote (na raiz do projeto)

```powershell
.\scripts\gerar-pacote.ps1
```

Resultado: `backend\target\secquest-backend-0.1.0.jar`.

### 3.2 Subir o .jar (na pasta backend)

```powershell
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

A conexão com o banco vem de `backend\config\application-local.properties` ou das variáveis de ambiente. Abrir `http://localhost:8080/` no próprio computador.

### 3.3 Publicar pela tailnet (uma vez)

1. Criar a conta no Tailscale (plano pessoal gratuito) e instalar o cliente no PC e o app no celular, com a mesma conta.
2. Dar ao PC um nome neutro no painel de administração (o nome vai para um certificado HTTPS público). Em **DNS**, conferir que **MagicDNS** e **HTTPS Certificates** estão ligados.
3. Com o `.jar` rodando: `tailscale serve --bg --https=8443 8080`. Sem `--bg` o comando fica em primeiro plano e para com Ctrl+C; com `--bg` a configuração fica guardada no Tailscale até ser desligada com `tailscale serve --https=8443 off`.
4. Conferir: `tailscale serve status` deve mostrar `(tailnet only)`.

**Nunca usar `tailscale funnel`**: o app não tem login e só pode ser visto dentro da tailnet.

### 3.4 Instalar no Android

Com o Tailscale ligado no celular, abrir `https://<nome-da-maquina>.<nome-da-tailnet>.ts.net:8443/` (com `https://` e com a porta) no navegador, abrir o menu e escolher **Instalar app** ou **Adicionar à tela inicial**. Abrir pelo ícone novo.

Para o app funcionar: PC ligado, `.jar` rodando, Tailscale ligado no PC e no celular.

### 3.5 Backup manual do banco

O backup contém **todos os estudos**. Guardar fora do repositório (por exemplo `C:\Users\Test_\backups-secquest\`); essa pasta nunca entra no Git. Não há backup automático.

Gerar (pede a senha do usuário `secquest`; ela não vai em comando nem em arquivo):

```powershell
New-Item -ItemType Directory -Force C:\Users\Test_\backups-secquest | Out-Null
& "C:\Program Files\PostgreSQL\18\bin\pg_dump.exe" -U secquest -h localhost -F c -f C:\Users\Test_\backups-secquest\secquest-AAAA-MM-DD.dump secquest
```

Restaurar em um banco novo. Primeiro criar o banco como administrador (`psql -U postgres -h localhost`):

```sql
CREATE DATABASE secquest_restaurado OWNER secquest ENCODING 'UTF8';
```

Depois restaurar e conferir:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\pg_restore.exe" -U secquest -h localhost -d secquest_restaurado --no-owner C:\Users\Test_\backups-secquest\secquest-AAAA-MM-DD.dump
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U secquest -h localhost -d secquest_restaurado -c "SELECT count(*) FROM registro;"
```

---

## 4. Como testar

```powershell
cd backend
.\mvnw.cmd test                       # 56 testes; o da tela empacotada é ignorado sem o perfil
.\mvnw.cmd -Pempacotar test           # exige frontend\dist (gerado por npm run build)
```

Resultado nesta etapa: 56 testes, 0 falhas (com o pacote, 0 ignorados). Os testes usam H2 e não tocam o PostgreSQL da máquina.

### 4.1 Verificações feitas

| Verificação                                                                                   | Resultado |
| --------------------------------------------------------------------------------------------- | --------- |
| `jar tf` não lista `application-local*`                                                       | Passou    |
| Senha do banco procurada nos arquivos descompactados do jar (263 arquivos)                    | Não encontrada |
| Jar iniciado só com variáveis de ambiente, em pasta sem `config/`, em cluster temporário       | Passou    |
| Cinco telas, recarga, service worker ativo, nenhuma entrada `/api` no cache                    | Passou    |
| Porta 8080 escuta só em `127.0.0.1`; os IPs da rede local e do Tailscale do próprio PC não respondem | Passou |
| `tailscale serve status` e `tailscale funnel status` mostram `tailnet only`                    | Passou    |
| Backup (`pg_dump -F c`) e restauração (`pg_restore`) em cluster temporário, também com usuário comum | Passou |

### 4.2 Roteiro no Android (confirmado pelo Galdino)

| Item | Resultado confirmado |
| ---- | -------------------- |
| 1. Abrir o endereço HTTPS no celular | A tela abriu e a aba Herói mostrou Backend online e Banco ok. Na primeira tentativa o navegador usou `http://` (erro "Client sent an HTTP request to an HTTPS server") e, sem a porta, caiu na 443, onde o SecQuest não está publicado. |
| 2. Instalar | Instalado e visível entre os aplicativos; abre sem barra de endereço (standalone); Herói mostra Backend e Banco ok. O Galdino usa o Brave como navegador. |
| 3. Sessão manual real | Registrada; aparece em Hoje, em Histórico e em consulta SQL no banco. |
| 4. Cronômetro com a tela bloqueada | O cronômetro continuou contando, a sessão foi finalizada, salva e aparece no banco. Logo após desbloquear, uma mensagem de falha ao conectar com o backend apareceu por um instante; ao tocar em tentar novamente o cronômetro voltou e foi possível finalizar e salvar. O log do backend não registrou erro: a causa provável é a VPN do celular reconectando depois do bloqueio. |
| 5. Tailscale desligado no celular | O app e o endereço abriram a tela (cache) e mostraram "Não foi possível falar com o servidor…" em português. |
| 6. Tailscale ligado e `.jar` parado | A tela abriu, no app e no navegador, com a mensagem "Não foi possível falar com o servidor. Verifique se o backend está rodando e tente novamente.", sem tela quebrada. |
| 7. Atualização | Com uma mudança visível de teste (descartada depois), o app já estava atualizado após forçar a parada e abrir de novo. Sem limpar dados nem reinstalar. |

---

## 5. Decisões tomadas

| Decisão | Motivo |
| ------- | ------ |
| `no-cache` nos arquivos da tela | O navegador revalida a cada uso (304 se igual). É simples, barato e evita o app preso em versão antiga. |
| `no-store` em `/api/**` por filtro | Um único ponto cobre todas as rotas, inclusive respostas de erro. |
| Script PowerShell + perfil Maven inativo | Sem `frontend-maven-plugin` e sem baixar outra ferramenta; o `mvnw test` continua rápido. |
| Manifesto por controller | O Spring não conhece a extensão `.webmanifest` e respondia `octet-stream`. |
| Porta 8443 no Serve | A 443 já servia outro serviço do Galdino; assim nada existente foi sobrescrito. |
| Sem `funnel` | O app não tem login: só a tailnet pode vê-lo. |

---

## 6. O que ficou de fora

- Docker, notebook servidor, inicialização automática com o Windows, backup automático, domínio próprio e HTTPS próprio.
- **Não testado:** acesso à porta 8080 a partir de **outro aparelho** da rede Wi-Fi (só foi testado a partir do próprio PC, pelos IPs dele); iPhone; instalação em outro navegador; duração exata do bloqueio no teste do cronômetro; comportamento depois de reiniciar o PC (o `serve --bg` fica guardado no Tailscale, mas isso não foi verificado); o menu exato que o Brave ofereceu (Instalar app ou Adicionar à tela inicial); o passo de PC desligado (foi testado só com o `.jar` parado).
- A entrada antiga do `serve` na porta 443 (para outro serviço, com o nome antigo da máquina) não foi alterada e pode estar desatualizada depois da renomeação.
- Os ícones continuam provisórios; a arte final entra na Etapa 05.

---

## 7. Próxima etapa

Etapa 04: missões, circuitos, Loja e conquistas.

---

*Documento do projeto SecQuest — Portfólio Galdino*
