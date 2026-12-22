#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Gera, a partir dos PNG da arte final (pastas Achiviments e Badges), os WebP que o app vai usar
(Etapa 05B), o manifesto com hashes e tamanhos, duas previas em PNG e a pagina de conferencia.

Uso (a partir de qualquer pasta):
    python gerar-webp-loja.py

Le:      <raiz>/Achiviments/conquista-<id>.png (50)  e  <raiz>/Badges/badge-<id>.png (31)
         <raiz>/referencia/vetores/catalogo-loja-conquistas.json (fonte dos ids)
Escreve: webp/conquistas/*.webp, webp/badges/*.webp, manifesto-loja-final.json,
         previa-conquistas.png, previa-badges.png, conferencia-loja.html (todos ao lado deste script)

Regras de seguranca do script:
  - cada WebP so pode ter os blocos RIFF VP8X, ALPH e VP8 (sem EXIF, XMP, ICC nem C2PA);
  - cada PNG de origem precisa ter o tamanho esperado (288 ou 256) e modo RGBA;
  - a diferenca entre o WebP e o PNG (sobre a cor do painel do app) nao pode passar dos limites abaixo;
  - se algo falhar, o script aborta e nao grava manifesto nem previas.
Os PNG de origem NAO sao alterados. Eles trazem um bloco C2PA (caBX) que o WebP nao herda.
"""
import hashlib
import html
import json
import os
import struct
import sys

import numpy as np
import PIL
from PIL import Image, features

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.abspath(os.path.join(AQUI, "..", ".."))
CATALOGO = os.path.join(RAIZ, "referencia", "vetores", "catalogo-loja-conquistas.json")
PASTA_CONQ = os.path.join(RAIZ, "Achiviments")
PASTA_BADGE = os.path.join(RAIZ, "Badges")
SAIDA_CONQ = os.path.join(AQUI, "webp", "conquistas")
SAIDA_BADGE = os.path.join(AQUI, "webp", "badges")

QUALIDADE = 88
QUALIDADE_ALFA = 100
METODO = 6
PAINEL = (14, 20, 27)  # #0e141b, cor do painel no protótipo
LIMITE_MEDIA = 4.0
LIMITE_MAXIMO = 120
BLOCOS_PERMITIDOS = {"VP8X", "ALPH", "VP8 "}

FAMILIAS = {
    "reg": ("Registro", "#38d9f0"), "ofe": ("Ofensiva", "#fb923c"), "est": ("Estudo", "#38bdf8"),
    "lei": ("Leitura", "#a78bfa"), "prj": ("Projeto", "#f472b6"), "con": ("Conclusão", "#2dd4bf"),
    "mis": ("Missões", "#fb7185"), "vol": ("Volume", "#94a3b8"), "rnk": ("Rank", "#fbbf24"),
    "loj": ("Loja", "#3ddc84"),
}


def sha256_bytes(b):
    return hashlib.sha256(b).hexdigest()


def sha256_arquivo(caminho):
    with open(caminho, "rb") as f:
        return sha256_bytes(f.read())


def blocos_riff(caminho):
    with open(caminho, "rb") as f:
        d = f.read()
    if d[:4] != b"RIFF" or d[8:12] != b"WEBP":
        raise SystemExit("ERRO: %s nao e um WebP valido" % caminho)
    i, nomes = 12, []
    while i + 8 <= len(d):
        nomes.append(d[i:i + 4].decode("latin1"))
        tam = struct.unpack("<I", d[i + 4:i + 8])[0]
        i += 8 + tam + (tam & 1)
    return nomes


def blocos_png(caminho):
    with open(caminho, "rb") as f:
        d = f.read()
    i, nomes = 8, []
    while i < len(d):
        n = struct.unpack(">I", d[i:i + 4])[0]
        nomes.append(d[i + 4:i + 8].decode("latin1"))
        i += 12 + n
    return nomes


def sobre_painel(rgba):
    a = rgba[..., 3:4].astype(np.float32) / 255.0
    rgb = rgba[..., :3].astype(np.float32)
    fundo = np.array(PAINEL, dtype=np.float32)
    return rgb * a + fundo * (1.0 - a)


def converter(origem, destino, tamanho_esperado):
    im = Image.open(origem)
    if im.size != (tamanho_esperado, tamanho_esperado) or im.mode != "RGBA":
        raise SystemExit("ERRO: %s tem %s %s (esperado %dx%d RGBA)" % (
            origem, im.size, im.mode, tamanho_esperado, tamanho_esperado))
    rgba = np.array(im)
    im.save(destino, "WEBP", quality=QUALIDADE, alpha_quality=QUALIDADE_ALFA, method=METODO)
    extras = [b for b in blocos_riff(destino) if b not in BLOCOS_PERMITIDOS]
    if extras:
        raise SystemExit("ERRO: %s tem blocos nao permitidos: %s" % (destino, extras))
    volta = np.array(Image.open(destino).convert("RGBA"))
    dif = np.abs(sobre_painel(rgba) - sobre_painel(volta))
    alfa = rgba[..., 3]
    ys, xs = np.where(alfa > 8)
    return {
        "rgba": rgba,
        "diff_media": float(dif.mean()),
        "diff_max": float(dif.max()),
        "bbox": [int(xs.min()), int(ys.min()), int(xs.max()), int(ys.max())],
        "cantos_alfa": [int(alfa[0, 0]), int(alfa[0, -1]), int(alfa[-1, 0]), int(alfa[-1, -1])],
        "sha256_pixels": sha256_bytes(rgba.tobytes()),
    }


def main():
    cat = json.load(open(CATALOGO, encoding="utf-8"))
    os.makedirs(SAIDA_CONQ, exist_ok=True)
    os.makedirs(SAIDA_BADGE, exist_ok=True)
    itens_c, itens_b, falhas = [], [], []
    tot = {"png_c": 0, "png_b": 0, "webp_c": 0, "webp_b": 0}

    for c in cat["conquistas"]:
        origem = os.path.join(PASTA_CONQ, "conquista-%s.png" % c["id"])
        rel = "webp/conquistas/conquista-%s.webp" % c["id"]
        destino = os.path.join(AQUI, rel)
        if not os.path.isfile(origem):
            raise SystemExit("ERRO: falta %s" % origem)
        r = converter(origem, destino, 288)
        if max(r["cantos_alfa"]) > 8:
            falhas.append("%s: canto nao transparente %s" % (c["id"], r["cantos_alfa"]))
        if r["diff_media"] > LIMITE_MEDIA or r["diff_max"] > LIMITE_MAXIMO:
            falhas.append("%s: diferenca media %.2f maxima %.0f" % (c["id"], r["diff_media"], r["diff_max"]))
        tp, tw = os.path.getsize(origem), os.path.getsize(destino)
        tot["png_c"] += tp
        tot["webp_c"] += tw
        itens_c.append({
            "id": c["id"], "familia": c["familia"], "nome": c["nome"], "dificuldade": c["dificuldade"],
            "origem": "Achiviments/conquista-%s.png" % c["id"],
            "png_bytes": tp, "sha256_png_origem": sha256_arquivo(origem),
            "origem_tem_c2pa": "caBX" in blocos_png(origem),
            "sha256_pixels_origem": r["sha256_pixels"],
            "largura": 288, "altura": 288, "caixa_visivel": r["bbox"],
            "webp": rel, "webp_bytes": tw, "sha256_webp": sha256_arquivo(destino),
            "diff_media_webp": round(r["diff_media"], 3), "diff_max_webp": round(r["diff_max"], 1),
        })

    for b in cat["badges"]:
        origem = os.path.join(PASTA_BADGE, "badge-%s.png" % b["id"])
        rel = "webp/badges/badge-%s.webp" % b["id"]
        destino = os.path.join(AQUI, rel)
        if not os.path.isfile(origem):
            raise SystemExit("ERRO: falta %s" % origem)
        r = converter(origem, destino, 256)
        x0, y0, x1, y1 = r["bbox"]
        if max(x1 - x0 + 1, y1 - y0 + 1) > 240:
            falhas.append("%s: objeto maior que 240 px (%s)" % (b["id"], r["bbox"]))
        if r["diff_media"] > LIMITE_MEDIA or r["diff_max"] > LIMITE_MAXIMO:
            falhas.append("%s: diferenca media %.2f maxima %.0f" % (b["id"], r["diff_media"], r["diff_max"]))
        tp, tw = os.path.getsize(origem), os.path.getsize(destino)
        tot["png_b"] += tp
        tot["webp_b"] += tw
        itens_b.append({
            "id": b["id"], "grupo": b["grupo"], "nome": b["nome"], "preco": b["preco"],
            "origem": "Badges/badge-%s.png" % b["id"],
            "png_bytes": tp, "sha256_png_origem": sha256_arquivo(origem),
            "origem_tem_c2pa": "caBX" in blocos_png(origem),
            "sha256_pixels_origem": r["sha256_pixels"],
            "largura": 256, "altura": 256, "caixa_visivel": r["bbox"],
            "webp": rel, "webp_bytes": tw, "sha256_webp": sha256_arquivo(destino),
            "diff_media_webp": round(r["diff_media"], 3), "diff_max_webp": round(r["diff_max"], 1),
        })

    todos = itens_c + itens_b
    print("conquistas: %d  badges: %d" % (len(itens_c), len(itens_b)))
    print("PNG origem:  conquistas %d bytes, badges %d bytes" % (tot["png_c"], tot["png_b"]))
    print("WebP gerado: conquistas %d bytes, badges %d bytes (total %d)" % (
        tot["webp_c"], tot["webp_b"], tot["webp_c"] + tot["webp_b"]))
    print("diff media: max %.3f | diff max: max %.1f" % (
        max(i["diff_media_webp"] for i in todos), max(i["diff_max_webp"] for i in todos)))
    if falhas:
        print("FALHAS:")
        for f in falhas:
            print("  -", f)
        raise SystemExit("Abortado: nada de manifesto, previa ou pagina foi gravado.")

    manifesto = {
        "descricao": "Arte final de conquistas e badges (Etapa 05B): WebP gerados dos PNG em Achiviments e Badges.",
        "gerado_com": {"pillow": PIL.__version__, "libwebp": features.version("webp"),
                       "qualidade": QUALIDADE, "alpha_quality": QUALIDADE_ALFA, "method": METODO},
        "limites_de_diferenca": {"media": LIMITE_MEDIA, "maximo": LIMITE_MAXIMO, "sobre": "#0e141b"},
        "totais": {"png_origem_conquistas": tot["png_c"], "png_origem_badges": tot["png_b"],
                   "webp_conquistas": tot["webp_c"], "webp_badges": tot["webp_b"],
                   "webp_total": tot["webp_c"] + tot["webp_b"]},
        "exibicao_no_prototipo": {
            "conquista": "52 (aviso), 56 (recentes), 64 (lista) px, border-radius 10 px; bloqueada: grayscale(1) brightness(0.55)",
            "badge_na_loja": "88x88 px, object-fit: contain",
            "badge_equipado": "width 30 px (nome do rank no painel e no resumo) e 38 px (perfil), height auto",
        },
        "conquistas": itens_c,
        "badges": itens_b,
    }
    with open(os.path.join(AQUI, "manifesto-loja-final.json"), "w", encoding="utf-8") as f:
        json.dump(manifesto, f, ensure_ascii=False, indent=2)
        f.write("\n")

    previa_conquistas(itens_c)
    previa_badges(itens_b)
    pagina(itens_c, itens_b)
    print("OK: manifesto, previas e conferencia-loja.html gravados.")


def previa_conquistas(itens):
    col, lado, esp = 10, 112, 14
    lin = (len(itens) + col - 1) // col
    folha = Image.new("RGB", (col * (lado + esp) + esp, lin * (lado + esp) + esp), (8, 12, 16))
    for n, it in enumerate(itens):
        im = Image.open(os.path.join(AQUI, it["webp"])).convert("RGBA").resize((lado, lado), Image.LANCZOS)
        x, y = esp + (n % col) * (lado + esp), esp + (n // col) * (lado + esp)
        folha.paste(im, (x, y), im)
    folha.save(os.path.join(AQUI, "previa-conquistas.png"))


def previa_badges(itens):
    col, lado, esp = 8, 128, 14
    lin = (len(itens) + col - 1) // col
    folha = Image.new("RGB", (col * (lado + esp) + esp, lin * (lado + esp) + esp), PAINEL)
    for n, it in enumerate(itens):
        im = Image.open(os.path.join(AQUI, it["webp"])).convert("RGBA").resize((lado, lado), Image.LANCZOS)
        x, y = esp + (n % col) * (lado + esp), esp + (n // col) * (lado + esp)
        folha.paste(im, (x, y), im)
    folha.save(os.path.join(AQUI, "previa-badges.png"))


GRUPOS_BADGE = [("chapeus", "chapéus"), ("comum", "comum"), ("raro", "raro"), ("epico", "épico"), ("lendario", "lendário")]


def pagina(itens_c, itens_b):
    e = html.escape
    sec_c = []
    for sigla, (rotulo, cor) in FAMILIAS.items():
        lista = [i for i in itens_c if i["familia"] == sigla]
        linhas = []
        for i in lista:
            linhas.append(
                '<div class="ach"><img class="ic" src="%s" alt="" width="64" height="64">'
                '<img class="ic bloq" src="%s" alt="" width="64" height="64">'
                '<div class="tx"><b>%s</b><span>%s · %s</span></div></div>' % (
                    e(i["webp"]), e(i["webp"]), e(i["nome"]), e(i["id"]), e(i["dificuldade"].upper())))
        sec_c.append('<h3 style="color:%s"><span>//</span> %s · %d</h3><div class="grade">%s</div>' % (
            cor, e(rotulo), len(lista), "".join(linhas)))
    sec_b = []
    for gid, rotulo in GRUPOS_BADGE:
        lista = [i for i in itens_b if i["grupo"] == gid]
        cards = []
        for i in lista:
            cards.append(
                '<div class="card"><img src="%s" alt="" width="88" height="88" style="object-fit:contain">'
                '<b>%s</b><span>%s · %d</span></div>' % (e(i["webp"]), e(i["nome"]), e(i["id"]), i["preco"]))
        sec_b.append('<h3><span>//</span> badges · %s · %d</h3><div class="grade2">%s</div>' % (
            e(rotulo), len(lista), "".join(cards)))
    linhas_eq = []
    for i in itens_b:
        w = e(i["webp"])
        linhas_eq.append(
            '<tr><td>%s</td>'
            '<td><div class="rk" style="font-size:20px"><b>NOOB</b><img src="%s" style="width:30px;height:auto" alt=""></div></td>'
            '<td><div class="rk" style="font-size:20px"><b>NOOB</b><img src="%s" style="width:30px;height:auto;margin:-5px 0" alt=""></div></td>'
            '<td><div class="rk" style="font-size:20px"><b>NOOB</b><img src="%s" style="width:33px;height:auto;margin:-6.5px 0" alt=""></div></td>'
            '<td><div class="rk" style="font-size:24px"><b>NOOB</b><img src="%s" style="width:38px;height:auto" alt=""></div></td>'
            '<td><div class="rk" style="font-size:24px"><b>NOOB</b><img src="%s" style="width:38px;height:auto;margin:-6.35px 0" alt=""></div></td>'
            '<td><div class="rk" style="font-size:24px"><b>NOOB</b><img src="%s" style="width:42px;height:auto;margin:-8.4px 0" alt=""></div></td>'
            '</tr>' % (e(i["id"]), w, w, w, w, w, w))
    doc = """<!doctype html>
<html lang="pt-BR"><head><meta charset="utf-8"><title>Conferência da arte final: conquistas e badges (Etapa 05B)</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style>
body{margin:0;background:#080c10;color:#e6edf3;font-family:system-ui,Segoe UI,Roboto,sans-serif;padding:24px;max-width:1100px;margin:auto}
h1{font-size:22px} h2{margin-top:40px;border-top:1px solid #1f2a36;padding-top:20px} h3{font-family:ui-monospace,Consolas,monospace;font-size:13px;letter-spacing:.1em;text-transform:uppercase;color:#8a97a8;margin:26px 0 10px}
h3 span{color:#3ddc84} p.n{color:#8a97a8;font-size:14px;line-height:1.5;max-width:820px}
.grade{display:grid;grid-template-columns:repeat(auto-fill,minmax(310px,1fr));gap:10px}
.ach{display:flex;gap:12px;align-items:center;padding:12px;background:#0e141b;border:1px solid #1f2a36;border-radius:10px}
.ic{flex:none;width:64px;height:64px;border-radius:10px}.bloq{filter:grayscale(1) brightness(.55)}
.tx{display:flex;flex-direction:column;gap:3px;min-width:0}.tx b{font-size:15px}.tx span{font-family:ui-monospace,Consolas,monospace;font-size:11px;color:#8a97a8}
.grade2{display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:12px}
.card{display:flex;flex-direction:column;align-items:center;gap:8px;padding:12px;background:#0e141b;border:1px solid #1f2a36;border-radius:10px;text-align:center}
.card b{font-size:15px}.card span{font-family:ui-monospace,Consolas,monospace;font-size:11px;color:#8a97a8}
table{border-collapse:collapse;width:100%%;font-size:13px}td,th{border-bottom:1px solid #1f2a36;padding:8px 10px;text-align:left;vertical-align:middle}
th{color:#8a97a8;font-weight:600;font-size:12px}.rk{display:flex;align-items:center;column-gap:8px;line-height:1.2;background:#0e141b;border:1px dashed #2b3a4a;padding:0 8px;width:max-content}
td:first-child{font-family:ui-monospace,Consolas,monospace;color:#8a97a8}
</style></head><body>
<h1>Arte final: conquistas e badges (Etapa 05B)</h1>
<p class="n">Esta página não precisa de servidor: abra o arquivo direto no navegador. Mostra os WebP que o app vai usar, nos mesmos tamanhos do protótipo.
%d conquistas e %d badges. A dificuldade aparece só como texto no app, nunca desenhada sobre o ícone.</p>
<h2>1. Conquistas a 64 px (desbloqueada à esquerda, bloqueada à direita)</h2>
<p class="n">A versão bloqueada usa o mesmo filtro do protótipo: <code>grayscale(1) brightness(0.55)</code>. O canto arredondado de 10 px também é o do protótipo.</p>
%s
<h2>2. Badges na Loja (88 por 88, object-fit contain)</h2>
%s
<h2>3. Badge equipado ao lado do nome do rank</h2>
<p class="n">No protótipo o badge é <code>width: 30px; height: auto</code> (painel e resumo) e <code>width: 38px</code> (perfil). A arte antiga dos chapéus era larga (320 por 213); a nova é quadrada (256 por 256), então a linha do rank fica mais alta.
Colunas: <b>literal</b> = CSS idêntico ao protótipo; <b>mesma linha</b> = largura igual, com margem vertical negativa para a linha não crescer; <b>mesmo tamanho</b> = largura 33 e 42 px, com margem negativa, para o chapéu parecer do mesmo tamanho que o antigo.
A moldura tracejada mostra a altura da linha em cada caso.</p>
<table><tr><th>id</th><th>30 px literal</th><th>30 px mesma linha</th><th>33 px mesmo tamanho</th><th>38 px literal</th><th>38 px mesma linha</th><th>42 px mesmo tamanho</th></tr>
%s</table>
</body></html>
""" % (len(itens_c), len(itens_b), "".join(sec_c), "".join(sec_b), "".join(linhas_eq))
    with open(os.path.join(AQUI, "conferencia-loja.html"), "w", encoding="utf-8") as f:
        f.write(doc)


if __name__ == "__main__":
    main()
