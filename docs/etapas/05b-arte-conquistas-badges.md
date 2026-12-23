# Relatório Técnico — Etapa 05B: Arte Final de 50 Conquistas e 31 Badges (WebP)

---

## Identificação

| Campo                 | Informação                                                    |
| --------------------- | ------------------------------------------------------------- |
| **Título do Projeto** | SecQuest — arte final das 50 conquistas e dos 31 badges        |
| **Data de Execução**  | 22 de Dezembro de 2026                                        |
| **Responsável**       | Galdino                                                       |
| **Ambiente**          | Windows 11, JDK 21, Node.js 24, PostgreSQL 18 (cluster temporário), Python com Pillow, Edge/Chromium para as medições |
| **Status**            | Concluído. O Galdino conferiu e aprovou na página de conferência e na demonstração (porta 8081); no app real (porta 8080, jar novo subido em 22/12/2026), o Galdino conferiu no PC e no celular (PWA atualizado): correto, sem problemas (ver seção 6) |

---

## 1. Objetivo

> Trocar a arte provisória das conquistas e dos badges pela arte final aprovada pelo Galdino, em WebP, e ajustar o badge equipado ao lado do nome do rank para o desenho quadrado. Esta etapa não tem migração, não muda o backend e não toca no banco.

---

## 2. O que foi implementado

| Onde | O que mudou |
| ---- | ----------- |
| `frontend/src/arte/loja/conquista-<id>.webp` | 50 ícones de conquista, 288×288, com transparência (alfa). |
| `frontend/src/arte/loja/badge-<id>.webp` | 31 badges, 256×256, com alfa. |
| `frontend/src/arte/loja/` (apagados) | 46 arquivos provisórios: 9 `familia-*.png`, 4 `raridade-*.png`, 7 `chapeu-*` e 26 `icone-*`. Só `icone-trophy.svg` (o troféu do protótipo) ficou. |
| `frontend/src/arte/imagensDaLoja.ts` | Importa os 81 WebP (83 com o bônus de XP, ver o Complemento) e o troféu e monta `IMAGEM_DA_CONQUISTA` (50 ids), `IMAGEM_DO_BADGE` (31 ids) e `TROFEU`. |
| `frontend/src/arte/ajusteDoBadge.ts` | `AJUSTE_VERTICAL_DO_BADGE`: o deslocamento vertical de cada um dos 31 badges, gerado a partir do manifesto por script (não é editado à mão). |
| `frontend/src/componentes/BadgeEquipado.tsx` | Passa o ajuste do badge ao CSS na variável `--ajuste`. |
| `frontend/src/index.css` | Geometria do badge equipado (`--w`, `--m`, `--corr`); ver seção 5. |
| `docs/arte/loja/` | `manifesto-loja-final.json` (tamanho, SHA-256 e, nos badges, o ajuste vertical), `gerar-webp-loja.py`, `previa-conquistas.png` e `previa-badges.png`. |

Nenhum CSS mudou nos usos de conquista e de badge na Loja: lista de conquistas 64 px, recentes no Perfil 56 px, aviso 52 px (raio 10 nos três; bloqueada com `grayscale(1) brightness(0.55)`) e cartão da Loja 88 px com `object-fit: contain`. Nenhum losango, selo ou texto vai sobre os ícones; a dificuldade só aparece como texto no rodapé.

**Onde ficam as imagens:** os WebP que o app usa estão em `frontend/src/arte/loja/`. Os PNG mestres **não** vão ao Git: ficam fora do repositório, nas pastas `Achiviments\` (conquistas) e `Badges\` (badges) do Galdino. O troféu continua o `icone-trophy.svg` do protótipo.

**Peso, antes e depois:**

| | Antes | Depois |
| --- | --- | --- |
| Entradas do precache | 55 | 119 |
| Precache | 1734,90 KiB | 2292,57 KiB |
| `dist/assets` | 2.048.507 bytes | 2.349.019 bytes |
| `.jar` | 54.637.415 bytes | 55.216.857 bytes |

O `badge-terminal.webp` (3.806 bytes) fica **dentro do JavaScript**: o Vite embute em base64 o que tem menos de 4.096 bytes (`assetsInlineLimit`). É o único dos 81; os outros 80 viram arquivo separado.

---

## 3. Como rodar

```powershell
.\scripts\gerar-pacote.ps1
cd backend
java -jar target\secquest-backend-0.1.0.jar
```

Esta etapa não tem migração: o banco não muda e não precisa de backup extra por causa dela. Mas se o pacote das Etapas 04 e 05 ainda não estiver no banco real, **faça o backup antes (README, seção 5.9)**: as migrações V5 a V8 rodam na primeira subida.

Para atualizar o app instalado no celular, veja a seção 5.10 do README (fechar e abrir o app, às vezes duas vezes; se não pegar, Forçar parada).

---

## 4. Como testar

| Verificação | Resultado |
| ----------- | --------- |
| `npm run lint` e `npm run build` | Limpos. O `dist/sw.js` lista os 81 WebP novos (o `badge-terminal` está embutido no JS) e nenhum arquivo provisório. |
| `mvnw -Pempacotar clean package` | **107 testes, 0 falhas** (H2; nenhum toca a porta 5432). |
| SHA-256 dos WebP contra o manifesto | Batem. Na tag: 81 WebP, 612.442 bytes (conquistas) + 313.036 bytes (badges) = 925.478 bytes. Depois da tag entraram os 2 do bônus de XP (36.404 bytes): 83 WebP e 961.882 bytes (ver o Complemento). |
| Blocos de cada WebP | Só `VP8X`, `ALPH` e `VP8`; nenhum dos 83 com bloco C2PA. |
| Ids | Catálogo do Galdino, `Catalogo.java`, manifesto, arquivos e chaves de `imagensDaLoja.ts`: 50 conquistas e 31 badges, sem sobra nem falta. |
| Jar novo em cluster temporário (porta 8081, só localhost) | Os 80 arquivos separados respondem 200, `Content-Type: image/webp` e `Content-Length` igual ao do arquivo. |
| Segredos no `.jar` | Nenhuma senha de banco nem endereço da tailnet dentro do jar (conferido sem imprimir). |
| CSS contra o protótipo (linhas 542, 713, 827 e 1851) | Igual nos quatro usos (64, 56, 52 e 88 px). No navegador: 50 ícones de 64×64, nenhum quebrado, 19 em cor e 31 em cinza; 31 cartões de 88×88. |

**Regenerar os WebP e conferir o SHA-256** (no PC, dentro de `referencia\loja-final`, onde ficam os PNG mestres):

```powershell
python gerar-webp-loja.py
```

O script converte os PNG mestres em WebP (qualidade 88, alfa 100, método 6), **para** se algum arquivo ganhar bloco que não seja `VP8X`, `ALPH` ou `VP8`, compara cada WebP com o PNG de origem (média abaixo de 4 e máxima abaixo de 120, em 255), calcula o ajuste vertical de cada badge e regrava o manifesto e as prévias. Para conferir os arquivos do app, compare o SHA-256 de cada `frontend/src/arte/loja/*.webp` com o `sha256_webp` do manifesto (por exemplo, com `Get-FileHash`).

### Alinhamento do badge equipado (medições)

Medido no Chromium (Edge sem tela, por CDP) com viewport de 430 px e DPR 1 e 1,25, nos três lugares onde o badge aparece ao lado do título, com os badges `dragao`, `black`, `cadeado` e `caveira`. O centro das maiúsculas vem dos pixels de uma captura (extensão da letra "A", com a fração de pixel da borda); o centro de massa do badge vem de `getBoundingClientRect` (que inclui o `transform`) e do manifesto.

**Altura da linha do rank**, com badge e sem badge, antes e depois do ajuste e da correção, nas 24 combinações:

| Local | Fonte | Altura |
| ----- | ----- | ------ |
| Painel (Missões) | 20 px | 24,00 px |
| Resumo (saldo da Loja) | 17 px | 20,39 px |
| Perfil | 24 px | 28,80 px |

**Centro de massa do badge menos o centro das maiúsculas** (px de CSS; positivo = badge mais baixo). Antes = sem ajuste por badge e sem correção, só tamanho e margem. Depois = com os dois. Ordem: dragao, black, cadeado, caveira.

| Local | DPR | Antes | Depois |
| ----- | --- | ----- | ------ |
| Painel | 1 | +0,36 / +0,42 / +0,42 / +0,42 | +0,26 / +0,32 / +0,32 / +0,32 |
| Painel | 1,25 | −0,33 / −0,26 / −0,26 / −0,26 | −0,43 / −0,36 / −0,36 / −0,36 |
| Resumo | 1 | +0,45 / +0,51 / +0,51 / +0,51 | −0,25 / −0,19 / −0,19 / −0,19 |
| Resumo | 1,25 | +0,78 / +0,85 / +0,85 / +0,85 | +0,08 / +0,15 / +0,15 / +0,15 |
| Perfil | 1 | +1,14 / +1,22 / +1,22 / +1,22 | −0,06 / +0,02 / +0,02 / +0,02 |
| Perfil | 1,25 | +1,10 / +1,18 / +1,18 / +1,18 | −0,10 / −0,02 / −0,02 / −0,02 |

Sem o ajuste por badge (só com tamanho e margem), o cadeado ficava até 3,5 px mais baixo que a caveira: o ajuste vertical por badge, calculado pelo peso do desenho, tira essa diferença (entre os quatro badges sobra no máximo 0,08 px).

**Limite de cerca de meio pixel no painel.** No Perfil e no resumo os quatro badges ficam a no máximo 0,25 px do centro das maiúsculas. No painel ficam a no máximo 0,43 px, e o critério de 0,3 px **não foi atendido**. O motivo é que o Chromium alinha o texto à grade de pixels do aparelho: o centro das maiúsculas do painel vai de 194,63 (DPR 1) a 195,31 (DPR 1,25), 0,68 px de diferença. Uma correção fixa em CSS não acompanha isso. Com −0,1 px o painel fica em cerca de +0,3 px em DPR 1 e −0,4 px em DPR 1,25. O Galdino aceitou assim, sem mexer mais nos valores.

---

## 5. Decisões tomadas

| # | Decisão |
| - | ------- |
| 1 | **A fonte são os 81 WebP de `referencia\loja-final\webp\`**, conferidos pelo SHA-256 contra o `manifesto-loja-final.json`. Só WebP vai ao Git. |
| 2 | **WebP, não PNG nem SVG.** Registrado como Z15 na matriz (o arquivo muda; o desenho e o CSS são os do protótipo). |
| 3 | **Badge equipado "mesmo tamanho":** 33 px onde o protótipo usa 30 e 42 px onde usa 38, `height: auto`, com margem vertical de −6,5 px e −8,4 px, para a linha do rank manter a altura do protótipo. O Galdino escolheu essa coluna na conferência (as outras eram "literal" e "mesma linha"). Registrado como Z16. |
| 4 | **Ajuste vertical por badge (opção B do Galdino).** O centro geométrico do badge já estava perto do centro das maiúsculas, mas o peso visual do desenho não: o cadeado tem a massa mais baixa, o dragão um pouco mais baixa, outros mais alta. `ajuste_vertical_256` = −(centro de massa do miolo − centro da caixa visível), sem o contorno branco (erosão de 9 px), limitado a ±24 px na imagem de 256 px. Em CSS: `translateY(ajuste × largura / 256)`. `transform` não altera o layout, então a altura da linha não muda. |
| 5 | **Correção fixa por tamanho do título,** igual para todos os badges e somada ao mesmo `translateY`: **−0,1 px no painel (20 px), −0,7 px no resumo (17 px) e −1,2 px no Perfil (24 px).** É a média medida nos dois DPR. Painel e resumo usam o mesmo badge de 33 px, então a correção vem do irmão anterior no CSS (`.rank-nome--17 ~ .badge-equipado`), sem JavaScript. Registrado em Z16. |
| 6 | **O troféu não muda.** `icone-trophy.svg` continua o do protótipo; o estilo dele difere dos adesivos novos, e o Galdino decide depois se haverá um novo. |
| 7 | **Os ícones do app (PWA, A6) ficam para a Etapa 05C,** quando o Galdino entregar as imagens. |
| 8 | **Nenhum losango, selo ou texto sobre os ícones.** A dificuldade só aparece como texto no rodapé da linha. |
| 9 | **A arte provisória foi apagada** (46 arquivos), e os nomes novos são `conquista-<id>.webp` e `badge-<id>.webp`. `imagensDaLoja.ts` mantém os nomes `IMAGEM_DA_CONQUISTA`, `IMAGEM_DO_BADGE` e `TROFEU`. |
| 10 | **Tag `etapa-05b` só depois da conferência do Galdino e da documentação dela commitada.** Acréscimos fora do protótipo entram na matriz como Z (Z15 e Z16). |
| 11 | **`assetsInlineLimit` continua 4096 e `/api` continua sem cache.** O Vite embute o `badge-terminal.webp` (3.806 bytes) no JS; foi mantido assim. |

---

## 6. O que ficou de fora

- **Conferido pelo Galdino em 22/12/2026:** na página de conferência e na demonstração (porta 8081), os 50 ícones em cor e em cinza (incluindo o `conquista-hat1`, "Chapéu Novo", que ocupa cerca de 1 px a menos), os 31 badges no cartão de 88 px, o aviso, a lista, os recentes, a Loja e a linha do rank. Não encontrou divergência. Escolheu o badge "mesmo tamanho" com o ajuste por badge e aceitou o painel como está.
- **Conferido no app real em 22/12/2026:** o Galdino subiu o `.jar` novo na instância real (porta 8080) e conferiu no PC e no celular (PWA atualizado): correto, sem problemas. Ele não listou itens específicos; vale o que apareceu nas telas.
- **Painel:** o centro do badge fica a até 0,43 px do centro das maiúsculas (seção 4); não passa do critério de 0,3 px por limite do alinhamento do texto.
- **Troféu novo:** não existe; fica o do protótipo até o Galdino decidir.
- **Etapa 05C:** os ícones do app (PWA, A6). As imagens finais ainda não existem; são do Galdino.
- **`gerar-pacote.ps1`:** o `npm ci` dele ficou travado por um `npm run dev` aberto que não era desta etapa. Repeti os passos à mão (lint, build e `mvnw -Pempacotar clean package`) e conferi o jar.
- **Banco real:** nada desta etapa foi gravado nele.
- **Atualização futura:** quiz e trilha.

---

## 7. Próxima etapa

**Etapa 05C:** os ícones do app (PWA), quando as imagens estiverem prontas (e, se o Galdino quiser, um troféu novo). Depois, a **Etapa 07** (fechamento da versão 1.0) e, numa atualização futura, quiz e trilha.

---

## Conceitos para revisar

1. **Mapa de id para imagem.** `IMAGEM_DA_CONQUISTA[id]` devolve `undefined` quando falta a chave: o erro aparece na tela (imagem quebrada), não na compilação, porque o tipo é `Record<string, string>`. Em Java, `Map.get(id)` devolve `null` e o `NullPointerException` só aparece quando alguém usa o valor. Aqui, a conferência por script (ids do catálogo, do `Catalogo.java`, do manifesto e do arquivo) pega cedo; se as chaves fossem tipadas, o `tsc` também pegaria.
2. **Filtro no navegador ou 50 imagens cinzas.** `grayscale(1) brightness(0.55)` é aplicado pelo navegador, na hora de desenhar, sobre o mesmo arquivo colorido: não custa arquivo, cache nem banda, mas custa um pouco de GPU por imagem. Guardar 50 versões cinzas dobraria o peso e o precache.
3. **Caixa de layout contra pixels visíveis.** A imagem de 33 px ocupa 33 px de altura na linha, mas o desenho visível é menor. A margem vertical negativa tira espaço do layout (a linha volta à altura do protótipo) sem tirar pixels da imagem. No Swing seria a diferença entre o `Insets` (espaço reservado) e o tamanho preferido do componente.
4. **Limite de 4.096 bytes do Vite.** Arquivos menores que isso são embutidos em base64 no JavaScript: uma requisição a menos, mas o arquivo cresce cerca de um terço e só é baixado e guardado em cache junto com o JS. Offline, o `badge-terminal` vem com o JS do precache; os outros 80 vêm do precache como arquivos separados.
5. **C2PA.** Os PNG de origem têm um bloco C2PA (`caBX`), a assinatura de proveniência que a ferramenta de geração grava. O WebP do app não tem e **não pode ter**: o script para se aparecer bloco além de `VP8X`, `ALPH` e `VP8`, porque um bloco acrescentado por fora muda o SHA-256 (isso aconteceu na Etapa 05).
6. **Três SHA-256 diferentes.** O SHA-256 do PNG de origem identifica o arquivo (inclusive o C2PA); o dos pixels identifica só a imagem; o do WebP identifica o arquivo que o app serve. É a mesma ideia do checksum do Flyway: se o conteúdo mudar sem querer, o hash acusa.
7. **Centro geométrico e centro óptico.** O centro geométrico é o meio da caixa que cerca o desenho visível; o centro óptico (peso visual) é onde fica a massa do desenho. Um cadeado tem a argola fina em cima e o corpo grosso embaixo: a caixa é simétrica, mas o olho vê o corpo, mais baixo. Por isso o ajuste usa o centro de massa do miolo, sem o contorno branco, e não o centro da caixa.
8. **`transform` não altera o layout e `margin` altera.** `margin` entra na conta do tamanho da linha: com margem negativa a linha encolhe e os vizinhos se movem. `transform: translateY` só muda onde o elemento é desenhado, depois de o layout estar calculado; a linha do rank continua com a mesma altura e nada ao redor se move. Por isso a margem corrige a altura e o `transform` corrige a posição visual.
9. **Texto alternativo (`alt`) da imagem.** Ver o Complemento depois da tag, abaixo.

---

## Complemento depois da tag: arte do bônus de XP

O bônus de XP (Megabit e Gigabit) entrou **depois** da tag `etapa-05b`, que continua em `c326ab6` (código e documentação da conferência das conquistas e dos badges). A arte do bônus foi entregue em seguida e entrou como commit novo em `main`: **`1ef27d0`** (`feat(front): arte do bonus de XP (Megabit e Gigabit) no cartao da Loja`). O Galdino conferiu os cartões, liberado e bloqueado, em 22/12/2026, e aprovou.

**Contagem atual:** 83 WebP em `frontend/src/arte/loja/` (50 conquistas, 31 badges e 2 bônus de XP), 961.882 bytes; o manifesto ganhou a lista `bonus_xp`. Os PNG originais do bônus (`Bonus-XP\xp-x2.png` e `xp-x3.png`, 288×288) têm C2PA e ficam fora do app e do repositório.

| Onde | O que mudou |
| ---- | ----------- |
| `frontend/src/arte/loja/bonus-xp-x2.webp` e `bonus-xp-x3.webp` | 288×288 com alfa, 17.608 e 18.796 bytes. Têm mais de 4.096 bytes, então **não** são embutidos no JavaScript. |
| `frontend/src/arte/imagensDaLoja.ts` | `IMAGEM_DO_BONUS: Record<Bonus['multiplicador'], string>`: a chave 2 usa `bonus-xp-x2` e a chave 3 usa `bonus-xp-x3`. |
| `frontend/src/api/loja.ts` | `Bonus.multiplicador` passou de `number` a `2 \| 3`. Sem imagem reserva: se entrar um multiplicador novo, o `tsc` acusa a chave que falta (testado removendo a chave 3). |
| `frontend/src/telas/Loja.tsx` | A div com o texto `2X` ou `3X` virou `<img className="bonus-mult" … alt="2X">` (ou `3X`). |
| `frontend/src/index.css` | Saíram cor, fundo, borda, fonte e as variantes `--2` e `--3`. Ficou a caixa de 56×56 px, raio 10, e, bloqueado, `filter: grayscale(1) brightness(0.55)`. |
| `docs/arte/loja/` | Script e manifesto com o bloco `bonus_xp`. |

**Mapeamento:** pelo multiplicador, não pelo id. `x2-1`, `x2-2` e `x2-3` (Megabit, 2×) usam `bonus-xp-x2.webp`; `x3-1`, `x3-2` e `x3-3` (Gigabit, 3×) usam `bonus-xp-x3.webp`. A duração (1, 2 ou 3 horas) não muda a arte.

**Estado bloqueado (ofensiva menor que a mínima).** A própria imagem fica em cinza, com o mesmo filtro das conquistas bloqueadas. No protótipo o texto e a borda ficavam apagados e a tinta de fundo ia a 5%. Registrado como Z17 na matriz. O resto do cartão (título, cadeado, preço, botão e ajuda) não mudou.

**Altura dos cartões** (px de CSS, Chromium, larguras de 360 e 430 px, antes e depois da troca; os seis cartões deram o mesmo valor):

| Cartão | Liberado antes | Liberado depois | Bloqueado antes | Bloqueado depois |
| ------ | -------------- | --------------- | --------------- | ---------------- |
| Megabit 1, 2 e 3 | 148,89 | 148,89 | 165,78 | 165,78 |
| Gigabit 1, 2 e 3 | 148,89 | 148,89 | 165,78 | 165,78 |

A linha de cima do cartão também ficou igual (62,89 px liberado e 79,78 px bloqueado). No estado bloqueado o texto "Liberado com N dias de ofensiva" passa a duas linhas, e isso já era assim antes.

**Testes:** `npm run lint` e `npm run build` limpos; `mvnw -Pempacotar clean package` com 107 testes e 0 falhas. Precache: 119 para 121 entradas (2292,57 para 2327,82 KiB), com os dois `bonus-xp-*.webp` no `dist/sw.js`. O jar tem 55.253.839 bytes e serve os dois arquivos com 200, `Content-Type: image/webp` e `Content-Length` igual ao do arquivo (17608 e 18796). Os 83 WebP batem com o manifesto e nenhum tem bloco C2PA.

**Conferido no app real em 22/12/2026** (PC e celular, PWA atualizado): correto, sem problemas.

**Conceito 9: texto alternativo (`alt`) de imagem.** O protótipo mostrava "2X" ou "3X" como texto na tela. Ao trocar por imagem, um leitor de tela perderia essa informação, porque só o desenho a carrega. O `alt="2X"` devolve o mesmo texto ao leitor de tela, no mesmo lugar do cartão. Se a imagem fosse só decorativa, o `alt` iria vazio (`alt=""`), para o leitor pular.

---

*Documento do projeto SecQuest — Portfólio Galdino*
