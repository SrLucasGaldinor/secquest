import numpy as np
from PIL import Image
from scipy import ndimage as ndi

def recortar(caminho, lado=400, tol=34, erode=1):
    im = Image.open(caminho).convert('RGB')
    a = np.asarray(im).astype(np.float32)
    h, w = a.shape[:2]
    borda = np.concatenate([a[0], a[-1], a[:, 0], a[:, -1]])
    bg = np.median(borda, axis=0)
    dist = np.sqrt(((a - bg) ** 2).sum(axis=2))
    parecido = dist < tol
    lab, n = ndi.label(parecido)
    tocam = np.unique(np.concatenate([lab[0], lab[-1], lab[:, 0], lab[:, -1]]))
    tocam = tocam[tocam > 0]
    fundo = np.isin(lab, tocam)
    # tapa buracos pequenos de fundo que sobrem como ruído e suaviza a borda
    frente = ~fundo
    if erode:
        frente = ndi.binary_erosion(frente, iterations=erode)
    frente = ndi.binary_opening(frente, iterations=1)
    # mantém só o maior componente conectado de frente e peças relevantes (>0,02% da área)
    lab2, n2 = ndi.label(frente)
    tam = ndi.sum(frente, lab2, range(1, n2 + 1))
    manter = [i + 1 for i, t in enumerate(tam) if t > 0.0002 * h * w]
    frente = np.isin(lab2, manter)
    frente = ndi.binary_fill_holes(frente) | frente
    alfa = frente.astype(np.float32)
    rgba = np.dstack([a, alfa * 255]).astype(np.uint8)
    img = Image.fromarray(rgba, 'RGBA')
    # redução com alfa pré-multiplicado (evita franja escura)
    arr = np.asarray(img).astype(np.float32) / 255
    pm = arr.copy(); pm[:, :, :3] *= pm[:, :, 3:4]
    pmi = [Image.fromarray((pm[:, :, i] * 255).round().astype(np.uint8)) for i in range(4)]
    red = [np.asarray(p.resize((lado, lado), Image.LANCZOS)).astype(np.float32) / 255 for p in pmi]
    r = np.dstack(red)
    al = r[:, :, 3:4]
    rgb = np.where(al > 1e-4, r[:, :, :3] / np.maximum(al, 1e-4), 0)
    out = np.dstack([np.clip(rgb, 0, 1), al])
    return Image.fromarray((out * 255).round().astype(np.uint8), 'RGBA'), bg
if __name__ == '__main__':
    import sys
    im, bg = recortar(sys.argv[1]); im.save(sys.argv[2]); print(bg)
