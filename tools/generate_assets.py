#!/usr/bin/env python3
"""Genera TODOS los recursos graficos y sonoros del juego (arte original, sin copyright).

Uso:  python3 tools/generate_assets.py     (requiere Pillow y numpy)
Salida: carpeta ../assets  y  el icono del launcher de Android.
"""
import math
import os
import random
import wave

import numpy as np
from PIL import Image, ImageDraw

K = 4  # factor de supersampling
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..")
OUT = os.path.join(ROOT, "assets")
ICON_DIR = os.path.join(ROOT, "android", "src", "main", "res", "mipmap-xxxhdpi")
os.makedirs(OUT, exist_ok=True)
os.makedirs(ICON_DIR, exist_ok=True)

OL = (55, 30, 45, 255)
ORANGE = (244, 156, 44, 255)
CREAM = (255, 228, 186, 255)
MAROON = (150, 38, 72, 255)
GOLD = (255, 208, 64, 255)


class C:
    """Lienzo con supersampling. Las coordenadas se expresan en pixeles finales."""

    def __init__(self, w, h):
        self.w, self.h = w, h
        self.im = Image.new("RGBA", (w * K, h * K), (0, 0, 0, 0))
        self.d = ImageDraw.Draw(self.im)

    def ell(self, cx, cy, rx, ry, fill, ol=OL, ow=0.8):
        self.d.ellipse([(cx - rx) * K, (cy - ry) * K, (cx + rx) * K, (cy + ry) * K],
                       fill=fill, outline=ol, width=max(1, int(ow * K)) if ol else 0)

    def poly(self, pts, fill, ol=OL, ow=0.8):
        p = [(x * K, y * K) for x, y in pts]
        self.d.polygon(p, fill=fill)
        if ol:
            self.d.line(p + [p[0]], fill=ol, width=max(1, int(ow * K)), joint="curve")

    def rect(self, x0, y0, x1, y1, fill, ol=OL, ow=0.8, r=0.0):
        box = [x0 * K, y0 * K, x1 * K, y1 * K]
        if r > 0:
            self.d.rounded_rectangle(box, radius=r * K, fill=fill, outline=ol,
                                     width=max(1, int(ow * K)) if ol else 0)
        else:
            self.d.rectangle(box, fill=fill, outline=ol, width=max(1, int(ow * K)) if ol else 0)

    def line(self, p, q, w, fill):
        self.d.line([p[0] * K, p[1] * K, q[0] * K, q[1] * K], fill=fill, width=max(1, int(w * K)))
        r = w * K / 2
        for (x, y) in (p, q):
            self.d.ellipse([x * K - r, y * K - r, x * K + r, y * K + r], fill=fill)

    def thick(self, p, q, w, fill, ol=OL, ow=0.8):
        self.line(p, q, w + 2 * ow, ol)
        self.line(p, q, w, fill)

    def done(self):
        return self.im.resize((self.w, self.h), Image.LANCZOS)


def save(img, name):
    img.save(os.path.join(OUT, name))


def sheet(frames):
    w, h = frames[0].size
    s = Image.new("RGBA", (w * len(frames), h), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        s.paste(f, (i * w, 0))
    return s


# ---------------------------------------------------------------- GATO CON BOTAS (original)
def leg(c, hipx, stride, lift, boot):
    fx, fy = hipx + stride, 61.5 - lift
    c.thick((hipx, 47), (fx, fy - 10), 6.0, ORANGE)
    c.poly([(fx - 4.4, fy - 12), (fx + 4.4, fy - 12), (fx + 4.4, fy - 3.5), (fx + 8.2, fy - 2.6),
            (fx + 8.6, fy), (fx - 4.4, fy)], boot)
    c.rect(fx - 5.6, fy - 15, fx + 5.6, fy - 10.8, (222, 160, 78, 255), r=1.2)


def cat(sword=50, bob=0.0, lean=0.0, ph=None, amp=0.0, lift=0.0, fl=2.0, hurt=False,
        spread=False, tuck=False, reach=0.0):
    c = C(64, 64)
    ox, oy = lean, bob
    # cola
    tail = [(22 + ox, 44 + oy), (15 + ox, 43 + oy), (10 + ox, 38 + oy), (10.5 + ox, 31 + oy)]
    for a, b in zip(tail, tail[1:]):
        c.line(a, b, 5.8, OL)
    for a, b in zip(tail, tail[1:]):
        c.line(a, b, 4.2, ORANGE)
    c.ell(10.5 + ox, 30 + oy, 2.6, 2.6, CREAM, ol=None)
    # capa
    c.poly([(26 + ox, 28 + oy), (33 + ox, 28 + oy), (20 - fl + ox, 47 + oy), (11 - fl + ox, 44 + oy)],
           (206, 42, 66, 255))
    # piernas
    if tuck:
        sb, lb, sf, lf = -3, 7, 4, 4
    elif spread:
        sb, lb, sf, lf = -7, 2, 7, 3
    elif ph is None:
        sb, lb, sf, lf = -2, 0, 3, 0
    else:
        sf = amp * math.sin(ph)
        sb = -sf
        lf = lift * max(0.0, math.cos(ph))
        lb = lift * max(0.0, math.cos(ph + math.pi))
    leg(c, 25 + ox * 0.5, sb, lb, (98, 52, 28, 255))
    # cuerpo
    c.ell(30 + ox, 38 + oy, 9.5, 11.5, ORANGE)
    c.ell(32.5 + ox, 40 + oy, 5.4, 8.0, CREAM, ol=None)
    c.rect(20.5 + ox, 42.4 + oy, 39.5 + ox, 45.8 + oy, (92, 52, 30, 255), r=1)
    c.rect(31 + ox, 42.2 + oy, 35.2 + ox, 46 + oy, GOLD, r=0.8)
    leg(c, 34 + ox * 0.5, sf, lf, (124, 68, 34, 255))
    # cabeza
    c.poly([(19.5 + ox, 16 + oy), (18.5 + ox, 2.5 + oy), (27.5 + ox, 11.5 + oy)], ORANGE)
    c.poly([(42.5 + ox, 16 + oy), (43.5 + ox, 2.5 + oy), (34.5 + ox, 11.5 + oy)], ORANGE)
    c.poly([(21.5 + ox, 13 + oy), (21 + ox, 6 + oy), (25 + ox, 11 + oy)], (255, 150, 160, 255), ol=None)
    c.ell(31 + ox, 21 + oy, 12.5, 11, ORANGE)
    c.ell(36.5 + ox, 25.5 + oy, 6.8, 5.2, CREAM, ol=None)
    if hurt:
        for ex in (28.5, 37.5):
            c.line((ex - 2, 18.5 + oy), (ex + 2, 22.5 + oy), 1.0, OL)
            c.line((ex - 2, 22.5 + oy), (ex + 2, 18.5 + oy), 1.0, OL)
        c.ell(39.5 + ox, 28.8 + oy, 2.4, 2.0, (150, 30, 40, 255))
    else:
        for ex in (28.5, 37.8):
            c.ell(ex + ox, 20.8 + oy, 3.0, 3.6, (255, 255, 255, 255), ow=0.6)
            c.ell(ex + 0.8 + ox, 21.2 + oy, 2.1, 2.8, (62, 178, 84, 255), ol=None)
            c.ell(ex + 1.1 + ox, 21.2 + oy, 1.0, 2.1, (20, 20, 30, 255), ol=None)
            c.ell(ex + 0.2 + ox, 19.8 + oy, 0.8, 0.8, (255, 255, 255, 255), ol=None)
        c.line((38.4 + ox, 28 + oy), (42 + ox, 26.6 + oy), 0.7, OL)
    c.ell(42 + ox, 24.2 + oy, 1.7, 1.3, (255, 120, 140, 255), ow=0.5)
    for dy, ey in ((26.4, 24.2), (27.6, 28), (28.6, 31.4)):
        c.line((40 + ox, dy + oy), (50 + ox, ey + oy), 0.5, (70, 45, 50, 255))
    # sombrero
    c.poly([(24 + ox, 13 + oy), (25.5 + ox, 3.8 + oy), (37.5 + ox, 3.8 + oy), (39 + ox, 13 + oy)], MAROON)
    c.rect(24.2 + ox, 8.6 + oy, 38.8 + ox, 11.4 + oy, GOLD, ow=0.5)
    c.ell(31.5 + ox, 13 + oy, 17.5, 3.8, MAROON)
    c.poly([(35 + ox, 5 + oy), (40 + ox, 0.4 + oy), (47 + ox, 2.5 + oy), (42 + ox, 5.4 + oy)],
           (255, 255, 255, 255), ow=0.6)
    # brazo y espada
    sx, sy = 34 + ox, 34 + oy
    arma = math.radians(sword * 0.5 - 18)
    ln = 8.5 + reach
    hx, hy = sx + ln * math.cos(arma), sy - ln * math.sin(arma)
    c.thick((sx, sy), (hx, hy), 4.6, ORANGE)
    a = math.radians(sword)
    dx, dy = math.cos(a), -math.sin(a)
    px, py = -dy, dx
    tipx, tipy = hx + 23 * dx, hy + 23 * dy
    c.poly([(hx + px * 1.5, hy + py * 1.5), (tipx, tipy), (hx - px * 1.5, hy - py * 1.5)],
           (226, 236, 246, 255), ow=0.6)
    gx, gy = hx + dx * 1.5, hy + dy * 1.5
    c.line((gx + px * 3.6, gy + py * 3.6), (gx - px * 3.6, gy - py * 3.6), 1.7, GOLD)
    c.ell(hx - dx * 1.5, hy - dy * 1.5, 1.5, 1.5, GOLD, ow=0.5)
    c.ell(hx, hy, 2.9, 2.9, (255, 255, 255, 255), ow=0.6)
    return c.done()


def cat_frames():
    f = []
    f.append(cat(sword=55, bob=0.0, fl=2))                       # 0 idle
    f.append(cat(sword=60, bob=-1.0, fl=3))                      # 1 idle
    for i in range(4):                                           # 2-5 caminar
        p = 2 * math.pi * i / 4
        f.append(cat(sword=40, bob=-1.2 * abs(math.sin(p)), ph=p, amp=5.5, lift=3.5, fl=3))
    for i in range(4):                                           # 6-9 correr
        p = 2 * math.pi * i / 4
        f.append(cat(sword=15, bob=-2 * abs(math.sin(p)), lean=2.5, ph=p, amp=8.5, lift=6, fl=8, reach=1.5))
    f.append(cat(sword=85, bob=-2, tuck=True, fl=5))             # 10 salto
    f.append(cat(sword=25, bob=1, spread=True, fl=1))            # 11 caida
    f.append(cat(sword=135, lean=-1, fl=3))                      # 12 ataque 1 (preparar)
    f.append(cat(sword=30, lean=2.5, fl=5, reach=2.5))           # 13 ataque 2 (tajo)
    f.append(cat(sword=-40, lean=3.5, fl=6, reach=3, bob=1))     # 14 ataque 3 (final)
    f.append(cat(sword=105, bob=1.5, lean=-3, hurt=True, spread=True, fl=0))  # 15 dano
    d = cat(sword=-70, hurt=True, spread=True, fl=0)             # 16 muerto
    d = d.rotate(-90, resample=Image.BICUBIC)
    shifted = Image.new("RGBA", d.size, (0, 0, 0, 0))
    shifted.paste(d, (0, 14))
    f.append(shifted)
    save(sheet(f), "cat.png")


# ---------------------------------------------------------------- ENEMIGOS
def slime(squash):
    c = C(48, 48)
    ry = 13 - squash * 2.2
    rx = 17 + squash * 2.4
    cy = 44 - ry
    c.ell(24, cy, rx, ry, (96, 214, 90, 255), ow=1.0)
    c.ell(24 - 6, cy - ry * 0.45, 5, 2.6, (190, 255, 170, 200), ol=None)
    for ex in (17.5, 29.5):
        c.ell(ex, cy - 1.5, 4.0, 4.8, (255, 255, 255, 255), ow=0.7)
        c.ell(ex + 1, cy - 1, 1.9, 2.6, (25, 25, 40, 255), ol=None)
    c.line((20, cy + 5), (28, cy + 5), 1.0, OL)
    c.poly([(16, 20), (19, 14), (21, 20)], (96, 214, 90, 255), ol=OL, ow=0.7) if squash < 0.5 else None
    return c.done()


def bat(up):
    c = C(48, 48)
    wy = -12 if up else 6
    for s in (-1, 1):
        c.poly([(24 + s * 4, 25), (24 + s * 22, 24 + wy), (24 + s * 17, 26 + wy * 0.3),
                (24 + s * 13, 33), (24 + s * 8, 30)], (124, 70, 170, 255), ow=0.9)
    c.poly([(17, 17), (15, 7), (22, 14)], (88, 44, 130, 255))
    c.poly([(31, 17), (33, 7), (26, 14)], (88, 44, 130, 255))
    c.ell(24, 25, 9.5, 10, (92, 48, 138, 255), ow=1.0)
    c.ell(24, 28, 5, 6, (170, 128, 210, 255), ol=None)
    for ex in (20.5, 27.5):
        c.ell(ex, 23, 2.7, 3.1, (255, 240, 120, 255), ow=0.6)
        c.ell(ex, 23.2, 1.0, 1.7, (190, 20, 30, 255), ol=None)
    c.poly([(21.5, 29), (22.4, 33), (23.4, 29)], (255, 255, 255, 255), ow=0.4)
    c.poly([(25.6, 29), (26.6, 33), (27.5, 29)], (255, 255, 255, 255), ow=0.4)
    return c.done()


def boss(pose):
    c = C(128, 128)
    skin = (104, 150, 90, 255)
    dark = (70, 108, 66, 255)
    st = 0 if pose == 0 else (5 if pose == 1 else 0)
    # piernas
    c.rect(36, 92 + (4 if pose == 0 else 0) * 0, 56, 124, dark, r=6, ow=1.2)
    c.rect(72, 92, 92, 124, dark, r=6, ow=1.2)
    c.ell(46 - (3 if pose == 1 else 0), 124, 14, 5, (80, 52, 34, 255), ow=1.2)
    c.ell(82 + (3 if pose == 1 else 0), 124, 14, 5, (80, 52, 34, 255), ow=1.2)
    # cuerpo
    c.ell(64, 76, 36, 34, skin, ow=1.4)
    c.ell(64, 84, 22, 22, (200, 220, 150, 255), ol=None)
    c.rect(34, 90, 94, 100, (110, 70, 40, 255), r=3, ow=1.2)
    c.rect(58, 89, 70, 101, GOLD, r=2, ow=1.0)
    # brazos
    if pose == 2:
        c.thick((34, 62), (22, 20), 13, skin, ow=1.3)
        c.thick((94, 62), (106, 20), 13, skin, ow=1.3)
        c.ell(22, 18, 10, 10, dark, ow=1.2)
        c.ell(106, 18, 10, 10, dark, ow=1.2)
    else:
        c.thick((32, 64), (16, 92 + st), 13, skin, ow=1.3)
        c.thick((96, 64), (112, 92 - st), 13, skin, ow=1.3)
        c.ell(16, 96 + st, 10, 10, dark, ow=1.2)
        c.ell(112, 96 - st, 10, 10, dark, ow=1.2)
    # cabeza
    c.ell(64, 38, 25, 22, skin, ow=1.4)
    c.poly([(42, 28), (30, 8), (50, 20)], (255, 244, 220, 255), ow=1.2)   # cuernos
    c.poly([(86, 28), (98, 8), (78, 20)], (255, 244, 220, 255), ow=1.2)
    # corona
    c.poly([(46, 22), (46, 6), (54, 14), (64, 2), (74, 14), (82, 6), (82, 22)], GOLD, ow=1.2)
    for ex in (54, 74):
        c.ell(ex, 36, 7.0, 7.5, (255, 255, 255, 255), ow=1.0)
        c.ell(ex + (1 if ex > 64 else -1), 37, 3.0, 4.0, (200, 30, 30, 255) if pose == 2 else (30, 30, 50, 255), ol=None)
    c.line((44, 28), (58, 32), 2.4, OL)
    c.line((84, 28), (70, 32), 2.4, OL)
    if pose == 2:
        c.ell(64, 52, 12, 9, (90, 20, 30, 255), ow=1.2)
        c.poly([(56, 45), (59, 51), (62, 45)], (255, 255, 255, 255), ow=0.5)
        c.poly([(66, 45), (69, 51), (72, 45)], (255, 255, 255, 255), ow=0.5)
    else:
        c.line((54, 52), (74, 52), 2.2, OL)
        c.poly([(56, 52), (59, 47), (62, 52)], (255, 255, 255, 255), ow=0.5)
        c.poly([(68, 52), (71, 47), (74, 52)], (255, 255, 255, 255), ow=0.5)
    c.ell(64, 44, 4, 3, dark, ol=None)
    return c.done()


# ---------------------------------------------------------------- OBJETOS
def coin(w):
    c = C(32, 32)
    c.ell(16, 16, max(2.0, w), 12, (255, 200, 40, 255), ow=1.0)
    if w > 6:
        c.ell(16, 16, w * 0.62, 8.5, (255, 230, 110, 255), ol=(200, 140, 20, 255), ow=0.6)
        c.line((16, 11), (16, 21), 1.6, (210, 150, 30, 255))
    return c.done()


def heart(size=32):
    c = C(32, 32)
    pts = []
    for i in range(0, 361, 6):
        t = math.radians(i)
        x = 16 * math.sin(t) ** 3
        y = 13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t)
        pts.append((16 + x * 0.82, 14 - y * 0.82))
    c.poly(pts, (236, 48, 92, 255), ow=1.2)
    c.ell(10.5, 9, 3.2, 2.2, (255, 190, 205, 230), ol=None)
    return c.done()


def portal(phase):
    c = C(64, 96)
    c.rect(4, 14, 60, 96, (118, 112, 130, 255), r=26, ow=1.4)
    cols = [(120, 60, 255), (180, 90, 255), (90, 200, 255)]
    for i, r in enumerate((1.0, 0.82, 0.62, 0.42)):
        base = cols[(i + phase) % 3]
        c.ell(32, 56, 22 * r, 38 * r, base + (255,), ol=None)
    c.ell(32, 56, 6, 12, (255, 255, 255, 235), ol=None)
    for ang in range(0, 360, 60):
        t = math.radians(ang + phase * 20)
        c.ell(32 + 16 * math.cos(t), 56 + 28 * math.sin(t), 2, 2, (255, 255, 255, 230), ol=None)
    c.rect(2, 10, 62, 20, (140, 134, 152, 255), r=5, ow=1.2)
    return c.done()


def spark():
    c = C(16, 16)
    c.poly([(8, 0), (10, 6), (16, 8), (10, 10), (8, 16), (6, 10), (0, 8), (6, 6)], (255, 255, 255, 255), ol=None)
    return c.done()


def slash():
    c = C(96, 96)
    for i, (a, w) in enumerate(((255, 6), (200, 12), (120, 20))):
        pts = []
        for ang in range(-60, 61, 5):
            t = math.radians(ang)
            r = 44 - i * 2
            pts.append((8 + r * math.cos(t), 48 + r * math.sin(t)))
        c.d.line([(x * K, y * K) for x, y in pts], fill=(255, 255, 255, a), width=int(w * K), joint="curve")
    return c.done()


def fireball():
    c = C(24, 24)
    c.ell(12, 12, 11, 11, (255, 120, 30, 140), ol=None)
    c.ell(12, 12, 8, 8, (255, 170, 40, 255), ol=None)
    c.ell(12, 12, 4.5, 4.5, (255, 245, 170, 255), ol=None)
    return c.done()


# ---------------------------------------------------------------- TERRENO
def tiles():
    rnd = random.Random(7)
    # tierra
    c = C(32, 32)
    c.rect(0, 0, 32, 32, (128, 82, 54, 255), ol=None)
    for _ in range(14):
        x, y = rnd.uniform(2, 30), rnd.uniform(2, 30)
        c.ell(x, y, rnd.uniform(1.0, 2.4), rnd.uniform(0.8, 1.8), (104, 64, 42, 255), ol=None)
    for _ in range(6):
        x, y = rnd.uniform(2, 30), rnd.uniform(2, 30)
        c.ell(x, y, 1.6, 1.2, (170, 120, 84, 255), ol=None)
    save(c.done(), "dirt.png")
    # cesped
    c = C(32, 32)
    c.rect(0, 0, 32, 32, (128, 82, 54, 255), ol=None)
    for _ in range(8):
        x, y = rnd.uniform(2, 30), rnd.uniform(14, 30)
        c.ell(x, y, rnd.uniform(1.0, 2.2), rnd.uniform(0.8, 1.6), (104, 64, 42, 255), ol=None)
    c.rect(0, 0, 32, 11, (74, 196, 86, 255), ol=None)
    for x in range(0, 33, 6):
        c.ell(x + 1, 11, 4.2, 4.6, (74, 196, 86, 255), ol=None)
    c.rect(0, 0, 32, 4, (132, 232, 110, 255), ol=None)
    for x in range(2, 32, 8):
        c.poly([(x, 0), (x + 1.5, -3), (x + 3, 0)], (132, 232, 110, 255), ol=None)
    save(c.done(), "grass.png")
    # plataforma flotante (tronco con musgo)
    c = C(32, 16)
    c.rect(0, 3, 32, 15, (150, 98, 58, 255), ol=None)
    c.rect(0, 12, 32, 15, (110, 68, 40, 255), ol=None)
    for x in (6, 18, 27):
        c.line((x, 6), (x + 3, 6), 0.9, (112, 70, 42, 255))
    c.rect(0, 0, 32, 5, (88, 208, 96, 255), ol=None)
    for x in range(0, 33, 7):
        c.ell(x + 1, 5, 3.6, 3.2, (88, 208, 96, 255), ol=None)
    save(c.done(), "platform.png")
    # roca
    c = C(32, 32)
    c.ell(16, 20, 15.2, 12.5, (150, 150, 168, 255), ow=1.0)
    c.ell(12, 14, 7, 4.2, (196, 196, 212, 255), ol=None)
    c.rect(0, 26, 32, 32, (150, 150, 168, 255), ol=None)
    c.ell(24, 14, 4.6, 2.6, (86, 190, 96, 255), ol=None)
    c.line((20, 22), (24, 28), 0.8, (96, 96, 112, 255))
    save(c.done(), "rock.png")
    # espinas
    c = C(32, 32)
    for i, h in enumerate((22, 28, 24)):
        x0 = 1 + i * 10.3
        c.poly([(x0, 32), (x0 + 5.1, 32 - h), (x0 + 10.3, 32)], (150, 52, 160, 255), ow=1.0)
        c.poly([(x0 + 3.2, 32), (x0 + 5.1, 32 - h + 6), (x0 + 6.0, 32)], (214, 120, 224, 255), ol=None)
    c.rect(0, 28, 32, 32, (96, 40, 110, 255), ol=None)
    save(c.done(), "spikes.png")


def decor():
    # arbol magico
    c = C(96, 160)
    c.rect(38, 80, 58, 160, (122, 76, 44, 255), r=5, ow=1.3)
    c.ell(48, 158, 18, 5, (122, 76, 44, 255), ol=None)
    c.line((48, 110), (28, 90), 5, (122, 76, 44, 255))
    c.line((48, 96), (70, 80), 5, (122, 76, 44, 255))
    for (x, y, r, col) in ((48, 40, 34, (52, 168, 96)), (26, 62, 24, (60, 184, 104)), (70, 62, 24, (60, 184, 104)),
                           (48, 64, 26, (72, 200, 116)), (34, 30, 18, (92, 214, 130)), (62, 26, 16, (92, 214, 130))):
        c.ell(x, y, r, r * 0.9, col + (255,), ow=1.2)
    for (x, y) in ((30, 48), (64, 40), (50, 70), (74, 66), (24, 66)):
        c.ell(x, y, 3.4, 3.4, (255, 120, 170, 255), ow=0.7)
        c.ell(x - 0.8, y - 0.8, 1.0, 1.0, (255, 230, 240, 255), ol=None)
    save(c.done(), "tree.png")
    # arbusto
    c = C(48, 32)
    for (x, y, r) in ((14, 20, 12), (32, 18, 14), (24, 14, 11)):
        c.ell(x, y, r, r * 0.85, (66, 190, 100, 255), ow=1.1)
    c.ell(18, 12, 3, 2, (150, 240, 160, 220), ol=None)
    c.ell(30, 20, 2.2, 2.2, (255, 220, 90, 255), ow=0.5)
    c.ell(14, 22, 2.2, 2.2, (255, 130, 190, 255), ow=0.5)
    save(c.done(), "bush.png")
    # seta brillante
    c = C(32, 32)
    c.rect(13, 16, 19, 30, (252, 240, 220, 255), r=2, ow=1.0)
    c.ell(16, 16, 13, 10, (226, 70, 130, 255), ow=1.1)
    c.rect(0, 16, 32, 22, (0, 0, 0, 0), ol=None)
    for (x, y) in ((10, 12), (20, 10), (16, 16), (24, 15)):
        c.ell(x, y, 2.0, 2.0, (255, 255, 255, 255), ol=None)
    save(c.done(), "mushroom.png")
    # nube
    c = C(128, 64)
    for (x, y, r) in ((34, 40, 18), (58, 30, 24), (84, 38, 20), (104, 44, 14), (22, 46, 12)):
        c.ell(x, y, r, r * 0.8, (255, 255, 255, 235), ol=None)
    c.rect(10, 42, 116, 56, (255, 255, 255, 235), ol=None)
    save(c.done(), "cloud.png")


# ---------------------------------------------------------------- FONDOS
def backgrounds():
    W, H = 800, 480
    sky = Image.new("RGBA", (W, H))
    px = sky.load()
    stops = [(0.0, (34, 22, 104)), (0.45, (104, 58, 176)), (0.78, (248, 120, 168)), (1.0, (255, 208, 130))]
    for y in range(H):
        t = y / (H - 1)
        for (t0, c0), (t1, c1) in zip(stops, stops[1:]):
            if t0 <= t <= t1:
                u = (t - t0) / (t1 - t0)
                col = tuple(int(c0[i] + (c1[i] - c0[i]) * u) for i in range(3))
                break
        for x in range(W):
            px[x, y] = col + (255,)
    d = ImageDraw.Draw(sky, "RGBA")
    rnd = random.Random(3)
    for _ in range(90):
        x, y = rnd.randint(0, W - 1), rnd.randint(0, 220)
        r = rnd.choice((1, 1, 2))
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, rnd.randint(120, 255)))
    for r, a in ((70, 26), (54, 40), (40, 90)):
        d.ellipse([610 - r, 110 - r, 610 + r, 110 + r], fill=(255, 245, 210, a))
    d.ellipse([610 - 32, 110 - 32, 610 + 32, 110 + 32], fill=(255, 248, 225, 255))
    save(sky, "bg_sky.png")

    # montanas + castillo (periodico en X)
    W2 = 1024
    far = Image.new("RGBA", (W2 * 2, H * 2), (0, 0, 0, 0))
    d = ImageDraw.Draw(far)

    def ridge(base, amps, col):
        pts = []
        for x in range(0, W2 + 1, 4):
            y = base
            for (k, a, ph) in amps:
                y -= a * math.sin(2 * math.pi * k * x / W2 + ph)
            pts.append((x * 2, y * 2))
        d.polygon(pts + [(W2 * 2, H * 2), (0, H * 2)], fill=col)

    ridge(330, [(1, 46, 0.5), (3, 26, 2.0), (7, 10, 1.0)], (120, 92, 190, 255))
    # castillo
    cx, cy = 640, 262
    col = (86, 64, 150, 255)
    d.rectangle([(cx - 40) * 2, (cy - 20) * 2, (cx + 40) * 2, (cy + 80) * 2], fill=col)
    for tx, th in ((-52, 70), (-18, 96), (18, 88), (52, 64)):
        d.rectangle([(cx + tx - 11) * 2, (cy + 80 - th) * 2, (cx + tx + 11) * 2, (cy + 80) * 2], fill=col)
        d.polygon([((cx + tx - 15) * 2, (cy + 80 - th) * 2), ((cx + tx) * 2, (cy + 80 - th - 30) * 2),
                   ((cx + tx + 15) * 2, (cy + 80 - th) * 2)], fill=(150, 60, 140, 255))
    for wx, wy in ((-18, 20), (18, 10), (0, 40), (-52, 40), (52, 40)):
        d.rectangle([(cx + wx - 3) * 2, (cy + wy - 6) * 2, (cx + wx + 3) * 2, (cy + wy + 6) * 2], fill=(255, 224, 120, 255))
    ridge(380, [(2, 34, 1.4), (5, 18, 0.2), (9, 8, 2.2)], (90, 74, 170, 255))
    save(far.resize((W2, H), Image.LANCZOS), "bg_far.png")

    # bosque medio (periodico)
    mid = Image.new("RGBA", (W2 * 2, H * 2), (0, 0, 0, 0))
    d = ImageDraw.Draw(mid)
    rnd = random.Random(11)
    xs = [i * 92 + rnd.randint(-20, 20) for i in range(12)]
    for x in xs:
        s = rnd.uniform(0.8, 1.3)
        for off in (-W2, 0, W2):
            bx = (x + off) * 2
            by = 470 * 2
            d.rectangle([bx - 8 * s * 2, by - 130 * s * 2, bx + 8 * s * 2, by], fill=(34, 86, 104, 255))
            for (dx, dy, r) in ((0, -150, 50), (-28, -118, 36), (28, -118, 36), (0, -108, 40)):
                d.ellipse([bx + (dx - r * s) * 2, by + (dy - r * s) * 2,
                           bx + (dx + r * s) * 2, by + (dy + r * s) * 2], fill=(40, 120, 126, 255))
    rnd = random.Random(5)
    for _ in range(28):
        x, y = rnd.randint(0, W2 * 2), rnd.randint(200 * 2, 440 * 2)
        for r, a in ((14, 40), (8, 110), (4, 255)):
            d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 245, 140, a))
    save(mid.resize((W2, H), Image.LANCZOS), "bg_mid.png")


# ---------------------------------------------------------------- INTERFAZ
def ui():
    def circle_btn(name, icon):
        c = C(96, 96)
        c.ell(48, 48, 44, 44, (30, 26, 70, 255), ol=(255, 255, 255, 255), ow=2.4)
        c.ell(48, 48, 38, 38, (70, 62, 140, 255), ol=None)
        icon(c)
        save(c.done(), name)

    def left(c): c.poly([(62, 24), (62, 72), (26, 48)], (255, 255, 255, 255), ol=None)
    def right(c): c.poly([(34, 24), (34, 72), (70, 48)], (255, 255, 255, 255), ol=None)

    def jump(c):
        c.poly([(48, 22), (74, 50), (22, 50)], (255, 255, 255, 255), ol=None)
        c.rect(40, 48, 56, 72, (255, 255, 255, 255), ol=None)

    def attack(c):
        c.thick((30, 68), (68, 26), 7, (235, 242, 250, 255), ol=(20, 20, 40, 255), ow=1.2)
        c.line((24, 52), (44, 72), 6, GOLD)
        c.line((22, 74), (32, 64), 6, (150, 98, 58, 255))

    def pause(c):
        c.rect(30, 26, 42, 70, (255, 255, 255, 255), ol=None, r=2)
        c.rect(54, 26, 66, 70, (255, 255, 255, 255), ol=None, r=2)

    circle_btn("btn_left.png", left)
    circle_btn("btn_right.png", right)
    circle_btn("btn_jump.png", jump)
    circle_btn("btn_attack.png", attack)
    circle_btn("btn_pause.png", pause)

    c = C(240, 64)
    c.rect(2, 4, 238, 62, (150, 70, 20, 255), ol=None, r=20)
    c.rect(2, 2, 238, 56, (255, 168, 40, 255), ol=(255, 240, 190, 255), ow=2.0, r=20)
    c.rect(10, 6, 230, 26, (255, 205, 100, 200), ol=None, r=12)
    save(c.done(), "button.png")

    c = C(560, 340)
    c.rect(0, 0, 560, 340, (24, 20, 64, 235), ol=GOLD, ow=4, r=28)
    c.rect(10, 10, 550, 330, (0, 0, 0, 0), ol=(150, 130, 230, 255), ow=1.6, r=22)
    save(c.done(), "panel.png")

    # icono de la app: cara del gato con sombrero
    c = C(192, 192)
    c.rect(0, 0, 192, 192, (88, 52, 170, 255), ol=None, r=36)
    c.ell(96, 118, 58, 52, ORANGE, ow=3)
    c.poly([(48, 90), (42, 36), (84, 74)], ORANGE, ow=3)
    c.poly([(144, 90), (150, 36), (108, 74)], ORANGE, ow=3)
    c.ell(112, 134, 30, 24, CREAM, ol=None)
    for ex in (74, 118):
        c.ell(ex, 112, 14, 17, (255, 255, 255, 255), ow=2)
        c.ell(ex + 3, 114, 9, 13, (62, 178, 84, 255), ol=None)
        c.ell(ex + 4, 114, 4, 10, (20, 20, 30, 255), ol=None)
    c.ell(96, 134, 8, 6, (255, 120, 140, 255), ow=2)
    c.poly([(54, 76), (66, 30), (126, 30), (138, 76)], MAROON, ow=3)
    c.rect(56, 56, 136, 70, GOLD, ow=2)
    c.ell(96, 76, 80, 16, MAROON, ow=3)
    c.poly([(120, 34), (150, 8), (178, 22), (140, 36)], (255, 255, 255, 255), ow=2)
    icon = c.done()
    icon.save(os.path.join(ICON_DIR, "ic_launcher.png"))


# ---------------------------------------------------------------- SONIDO
SR = 22050


def write_wav(name, data):
    data = np.clip(data, -1, 1)
    pcm = (data * 32000).astype("<i2")
    with wave.open(os.path.join(OUT, name), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())


def sweep(f0, f1, dur, kind="sq", vol=0.4):
    n = int(SR * dur)
    t = np.arange(n) / SR
    f = f0 + (f1 - f0) * (t / dur)
    ph = 2 * np.pi * np.cumsum(f) / SR
    if kind == "sq":
        s = np.sign(np.sin(ph))
    elif kind == "saw":
        s = 2 * ((ph / (2 * np.pi)) % 1) - 1
    elif kind == "tri":
        s = 2 * np.abs(2 * ((ph / (2 * np.pi)) % 1) - 1) - 1
    else:
        s = np.sin(ph)
    env = np.minimum(1, t / 0.005) * np.exp(-3.0 * t / dur)
    return s * env * vol


def noise(dur, vol=0.4, decay=5.0, seed=1):
    rng = np.random.default_rng(seed)
    n = int(SR * dur)
    t = np.arange(n) / SR
    x = rng.uniform(-1, 1, n)
    x = x - np.convolve(x, np.ones(8) / 8, mode="same") * 0.8
    return x * np.exp(-decay * t / dur) * vol


def cat_sounds():
    write_wav("jump.wav", sweep(320, 780, 0.18, "sq", 0.28))
    write_wav("attack.wav", noise(0.16, 0.5, 4, 2) + sweep(1100, 300, 0.16, "saw", 0.2))
    hit_noise = np.pad(noise(0.12, 0.3, 6, 3), (0, int(SR * 0.16) - int(SR * 0.12)))
    write_wav("hit.wav", sweep(260, 70, 0.16, "sq", 0.4) + hit_noise)
    write_wav("coin.wav", np.concatenate([sweep(988, 988, 0.07, "sq", 0.25), sweep(1319, 1319, 0.2, "sq", 0.25)]))
    write_wav("hurt.wav", sweep(420, 110, 0.34, "saw", 0.4))
    write_wav("heart.wav", sweep(520, 1100, 0.3, "sin", 0.4))
    write_wav("boss.wav", sweep(130, 60, 0.45, "saw", 0.45) + np.pad(noise(0.3, 0.3, 4, 5), (0, int(SR * 0.45) - int(SR * 0.3))))
    write_wav("win.wav", np.concatenate([sweep(f, f, 0.16, "tri", 0.4) for f in (523, 659, 784)] + [sweep(1047, 1047, 0.7, "tri", 0.4)]))
    write_wav("lose.wav", np.concatenate([sweep(f, f * 0.97, 0.26, "tri", 0.4) for f in (392, 330, 262)] + [sweep(196, 180, 0.7, "tri", 0.4)]))
    write_wav("click.wav", sweep(660, 880, 0.07, "sq", 0.25))


def music():
    bpm = 120
    beat = 60 / bpm
    prog = [(57, [0, 3, 7]), (53, [0, 4, 7]), (60, [0, 4, 7]), (55, [0, 4, 7]),
            (57, [0, 3, 7]), (53, [0, 4, 7]), (55, [0, 4, 7]), (57, [0, 3, 7])]
    total = int(SR * beat * 4 * len(prog))
    out = np.zeros(total)
    mf = lambda m: 440.0 * 2 ** ((m - 69) / 12)

    def note(start_beat, midi, dur_beats, vol, kind="tri"):
        s = int(SR * start_beat * beat)
        n = int(SR * dur_beats * beat)
        t = np.arange(n) / SR
        ph = 2 * np.pi * mf(midi) * t
        w = np.sin(ph) if kind == "sin" else 2 * np.abs(2 * ((ph / (2 * np.pi)) % 1) - 1) - 1
        env = np.minimum(1, t / 0.01) * np.exp(-2.2 * t / (dur_beats * beat))
        end = min(total, s + n)
        out[s:end] += (w * env * vol)[: end - s]

    rnd = random.Random(42)
    penta = [69, 72, 74, 76, 79, 81]
    for bar, (root, ch) in enumerate(prog):
        b0 = bar * 4
        note(b0, root - 24, 2, 0.30, "sin")
        note(b0 + 2, root - 24 + (7 if bar % 2 else 0), 2, 0.26, "sin")
        for i in range(8):
            note(b0 + i * 0.5, root + ch[i % 3], 0.5, 0.14)
        for i in range(4):
            if rnd.random() < 0.75:
                note(b0 + i + (0.5 if rnd.random() < 0.3 else 0), rnd.choice(penta), 0.9, 0.12, "sin")
    out *= 0.75 / max(1e-6, np.max(np.abs(out)))
    write_wav("music.wav", out)


if __name__ == "__main__":
    cat_frames()
    for name, frames in (("slime.png", [slime(0), slime(1)]), ("bat.png", [bat(True), bat(False)]),
                         ("boss.png", [boss(0), boss(1), boss(2)]),
                         ("coin.png", [coin(11), coin(7), coin(2.4), coin(7)])):
        save(sheet(frames), name)
    save(heart(), "heart.png")
    save(sheet([portal(0), portal(1), portal(2)]), "portal.png")
    save(spark(), "spark.png")
    save(slash(), "slash.png")
    save(fireball(), "fireball.png")
    tiles()
    decor()
    backgrounds()
    ui()
    cat_sounds()
    music()
    print("Recursos generados en", os.path.abspath(OUT))
