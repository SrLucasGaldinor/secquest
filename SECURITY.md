# Segurança

O SecQuest é um projeto **pessoal**, feito para um único usuário, e **não tem garantia** de nenhum tipo (veja o `LICENSE`).

## Como o app foi desenhado

- **Um usuário, sem login.** Não existe tela de entrada, senha do app nem permissões por usuário. Quem consegue abrir o endereço do app consegue ler e alterar tudo.
- **O servidor só escuta em `localhost`** (`server.address=localhost`). Nenhuma outra máquina da rede alcança a porta 8080 diretamente.
- **O celular acessa só pela tailnet** (a rede privada do Tailscale), com `tailscale serve`, que publica o `localhost:8080` com HTTPS apenas para os dispositivos da sua conta.
- **O PostgreSQL também fica em `localhost`**, com um usuário dedicado (sem superusuário). A senha fica em `backend/config/application-local.properties`, que o Git ignora.

## O que é uso indevido

Estas ações tiram a única proteção que o app tem e **não são suportadas**:

- usar `tailscale funnel` (publica o app na internet aberta, sem login);
- abrir ou redirecionar a porta 8080 (ou a 5432) no roteador;
- trocar `server.address` para outro valor que não seja `localhost`;
- colocar o app atrás de um proxy público sem uma camada de autenticação própria.

## Como reportar um problema

Use a aba **Security** deste repositório no GitHub, opção **Report a vulnerability** (relato privado). Não abra uma issue pública com detalhes de uma falha e não cole senhas, chaves ou dados pessoais em nenhum relato.

O projeto é mantido por uma pessoa, no tempo livre: não há prazo de resposta garantido.
