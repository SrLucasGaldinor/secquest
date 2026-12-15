# Relatório Técnico — Etapa 01: Esqueleto do Projeto

---

## Identificação

| Campo                 | Informação                                       |
| --------------------- | ------------------------------------------------ |
| **Título do Projeto** | SecQuest — Esqueleto do projeto                  |
| **Data de Execução**  | 14 de Dezembro de 2026                           |
| **Responsável**       | Galdino                                          |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18    |
| **Status**            | Concluído                                        |

---

## 1. Objetivo

> Criar a base do SecQuest: um backend Spring Boot ligado ao PostgreSQL e um frontend PWA que mostra o status do servidor. Nenhuma regra do app faz parte desta etapa.

---

## 2. O que foi implementado

### 2.1 Backend

- Spring Boot 4.2.0, Java 21, Maven Wrapper, pacote base `com.secquest`.
- Configuração genérica em `application.properties` e conexão local em `application-local.properties` (não versionado), com um arquivo `.example`.
- Bean `Clock` no fuso `America/Sao_Paulo`.
- Migration `V1__criar_app_meta.sql`: tabela `app_meta` com a linha `('etapa_inicial', '01')`.
- Endpoint `GET /api/saude`, que testa o banco com `SELECT 1`:

| Situação    | HTTP | `status` | `banco` |
| ----------- | ---- | -------- | ------- |
| Banco ok    | 200  | `ok`     | `ok`    |
| Banco falha | 503  | `falha`  | `falha` |

```json
{"status":"ok","banco":"ok","versao":"0.1.0","horaServidor":"2026-12-14T19:49:28-03:00"}
```

### 2.2 Frontend

- React + Vite + TypeScript, com proxy de `/api` para `http://localhost:8080`.
- PWA com `vite-plugin-pwa`: manifest, ícones provisórios e service worker (`autoUpdate`) com cache somente do shell. As chamadas `/api` não são guardadas.
- Uma tela, com a paleta e as fontes do protótipo: cartão **Status do servidor** (Backend, Banco, Hora do servidor), botão **Atualizar** e mensagem de erro em português.

---

## 3. Como rodar

Passo a passo completo, incluindo a criação do banco, na seção 4 do [README.md](../../README.md).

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

### 4.1 Resultados

| Verificação      | Resultado                                        |
| ---------------- | ------------------------------------------------ |
| Testes (backend) | 2 executados, 0 falhas (caso ok e banco em falha) |
| Lint (frontend)  | Sem apontamentos                                 |
| Build (frontend) | Concluído, com geração do service worker         |

### 4.2 Smoke test

Feito com um **cluster PostgreSQL 18 temporário** (porta 55432), criado só para o teste e apagado depois. O PostgreSQL da máquina (porta 5432) não foi usado.

| Cenário                             | Resultado observado                                      |
| ----------------------------------- | -------------------------------------------------------- |
| Subida do backend                   | Migration V1 aplicada e linha presente em `app_meta`     |
| `/api/saude` direto e pelo proxy    | HTTP 200, `banco: ok`                                    |
| Tela no navegador                   | Backend `online`, Banco `ok`, hora do servidor exibida   |
| Banco parado                        | HTTP 503 em cerca de 3 s; tela mostra Banco `falha`      |
| Backend parado                      | Tela mostra `sem resposta` e a mensagem de erro          |
| Build de produção (`npm run preview`) | Service worker ativo, shell em cache, nada de `/api`   |

**Banco real (14 de Dezembro de 2026, depois da entrega):** com o `application-local.properties` preenchido, o backend conectou no banco `secquest` do PostgreSQL 18.4 (porta 5432), o Flyway validou a migration V1 (schema na versão 1) e `GET /api/saude` respondeu HTTP 200 com `banco: ok`.

**Não testado:** a instalação do PWA e o uso em celular.

---

## 5. Decisões tomadas

- **Perfil `local` por padrão** (`spring.profiles.default=local`): `mvnw spring-boot:run` funciona sem parâmetros.
- **Servidor só em `localhost`** (`server.address`): o app não tem login, então não fica exposto na rede.
- **Tempo limite curto no banco** (3 s): o 503 chega rápido quando o banco cai.
- **`status: "falha"` no 503**, junto com `banco: "falha"`.
- **Versão lida do `pom.xml`** (`app.versao=@project.version@`).
- **Fontes empacotadas** (`@fontsource`, subconjunto latin): Inter e JetBrains Mono entram no cache do shell e não dependem do Google Fonts.
- **Backend parado no banco:** o Flyway exige o banco no ar para o app subir. O 503 cobre quedas depois da subida.
- **Alertas do `npm audit`:** 4 moderados em dependências de build do `vite-plugin-pwa` (`workbox-build`, `glob`, `minimatch`). `npm audit --omit=dev` não aponta nenhum. A correção automática rebaixaria o plugin, por isso não foi aplicada.

---

## 6. O que ficou de fora

- Todas as regras do app (XP, nível, ofensiva, missões, Loja, conquistas).
- JPA.
- Ícones definitivos do PWA.
- Publicação ou acesso por outros dispositivos.

---

## 7. Próxima etapa

A definir.

---

*Documento gerado como parte do projeto SecQuest — Portfólio Galdino*
