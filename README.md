# SecQuest — Monitoramento Gamificado de Estudos

---

## Identificação

| Campo                 | Informação                                                  |
| --------------------- | ----------------------------------------------------------- |
| **Título do Projeto** | SecQuest: app gamificado de estudos de Segurança da Informação |
| **Responsável**       | Galdino                                                     |
| **Ambiente**          | Aplicação local (Windows 11), uso pessoal, sem login        |
| **Status**            | Em desenvolvimento                                          |

---

## 1. Objetivo

> O SecQuest é um app pessoal para acompanhar, de forma gamificada, os estudos de Segurança da Informação. Já é possível cadastrar atividades, registrar sessões de estudo (manualmente ou com cronômetro) e acompanhar XP, nível, ofensiva e bloqueio semanal pelo computador.

---

## 2. Etapas

| Etapa | Descrição                                  | Status    | Documento                                        |
| ----- | ------------------------------------------ | --------- | ------------------------------------------------ |
| 01    | Esqueleto do projeto (backend, banco, PWA) | Concluída | [01-esqueleto.md](docs/etapas/01-esqueleto.md)   |
| 02    | Núcleo de monitoramento (regras, API, telas) | Concluída | [02-nucleo-monitoramento.md](docs/etapas/02-nucleo-monitoramento.md) |

---

## 3. Stack

| Componente   | Tecnologia                               |
| ------------ | ---------------------------------------- |
| **Backend**  | Java 21, Spring Boot 4.2.0, Spring Data JPA, Maven Wrapper |
| **Banco**    | PostgreSQL 18, Flyway (H2 nos testes)    |
| **Frontend** | React 19, Vite 8, TypeScript, PWA        |

### Estrutura

```
secquest/
  backend/       Spring Boot
  frontend/      React + Vite + TypeScript (PWA)
  docs/etapas/   Documentação de cada etapa
```

---

## 4. API e Telas

| Método e rota | O que faz |
| ------------- | --------- |
| `GET /api/saude` | Status do servidor e do banco |
| `GET /api/resumo` | Data de hoje, XP, nível, título e ofensiva |
| `GET /api/titulos` | Lista dos 20 títulos |
| `POST /api/atividades` | Cria uma atividade |
| `GET /api/atividades?categoria=&concluida=` | Lista atividades, com os minutos registrados |
| `PATCH /api/atividades/{id}` | Edita nome e total |
| `POST /api/registros` | Registra uma sessão no dia de hoje |
| `GET /api/registros?mes=AAAA-MM` ou `?dia=AAAA-MM-DD` | Registros, mais recentes primeiro |
| `PATCH /api/registros/{id}` | Edita minutos e nota |
| `POST /api/descansos` | Usa o bloqueio semanal hoje |
| `GET /api/descansos?mes=AAAA-MM` | Dias de descanso do mês |

Não há rota para apagar.

**Telas:** Hoje, Registrar, Histórico, Atividades e Herói.

---

## 5. Como Rodar

### 5.1 Pré-requisitos

- JDK 21 ativo no terminal (`java -version` deve mostrar 21)
- Node.js 24
- PostgreSQL 18 rodando em `localhost:5432`

### 5.2 Criar o banco e o usuário (uma única vez)

**Passos:**

1. No PowerShell, abrir o `psql` como administrador (pede a senha do usuário `postgres`, definida na instalação do PostgreSQL):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -h localhost
```

2. Criar o usuário do app:

```sql
CREATE ROLE secquest WITH LOGIN;
```

3. Definir a senha dele (o `psql` pergunta duas vezes e a senha não fica no histórico):

```
\password secquest
```

4. Criar o banco, tendo o novo usuário como dono, e sair:

```sql
CREATE DATABASE secquest OWNER secquest ENCODING 'UTF8';
\q
```

5. Conferir o acesso (pede a senha do usuário `secquest`):

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U secquest -h localhost -d secquest -c "SELECT current_user, current_database();"
```

As tabelas são criadas pelo Flyway quando o backend sobe.

### 5.3 Configurar a conexão local

A partir da raiz do projeto:

```powershell
cd backend\src\main\resources
Copy-Item application-local.properties.example application-local.properties
notepad application-local.properties
```

Trocar `TROQUE_PELA_SUA_SENHA` pela senha criada no passo 3. O arquivo não é versionado.

> No formato `.properties`, a barra invertida (`\`) precisa ser escrita em dobro. Evite também acentos na senha.

### 5.4 Subir o backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Disponível em `http://localhost:8080/api/saude`.

### 5.5 Subir o frontend (em outro terminal)

```powershell
cd frontend
npm install
npm run dev
```

Abrir `http://localhost:5173`.

---

## 6. Como Testar

```powershell
cd backend
.\mvnw.cmd test
```

```powershell
cd frontend
npm run lint
npm run build
```

---

*Documento do projeto SecQuest — Portfólio Galdino*
