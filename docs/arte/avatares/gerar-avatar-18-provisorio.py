"""Gera o PNG provisório do nível 18 (Mr. Robot) a partir de Chars/avatar-18-aura.png.

1) recorta o fundo escuro (mesma função do recortar-avatar.py) e reduz para 400x400;
2) aplica o enquadramento usado nos níveis 19 e 20: escala 1,08 e deslocamento x=6, y=21,
   cortando o que passar do quadro de 400x400.
Uso:  python gerar-avatar-18-provisorio.py <Chars/avatar-18-aura.png> <png/avatar-18.png>
Requer: Pillow, NumPy e SciPy. É PROVISÓRIO: o Galdino ainda não aprovou este enquadramento.
"""
import sys
from PIL import Image
from importlib.machinery import SourceFileLoader

recortar = SourceFileLoader('recortar_avatar', 'recortar-avatar.py').load_module().recortar

ESCALA, DX, DY = 1.08, 6, 21
im, _ = recortar(sys.argv[1])
n = int(round(400 * ESCALA))
grande = im.resize((n, n), Image.LANCZOS)
tela = Image.new('RGBA', (400, 400), (0, 0, 0, 0))
tela.paste(grande, (DX, DY), grande)
tela.save(sys.argv[2])
print('gravado', sys.argv[2])
