"""Genera los assets propios del juego (sprites pixel art y efectos de sonido).

Uso (desde la raíz del repositorio): python tools/generate_assets.py
Requiere Pillow. La salida es determinista.
"""
import math
import random
import struct
import wave
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent / "src" / "main" / "resources" / "assets"
SPRITES = ROOT / "sprites"
SOUNDS = ROOT / "sounds"


def canvas(w, h):
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def rect(d, x0, y0, x1, y1, color):
    d.rectangle([x0, y0, x1, y1], fill=color)


def player():
    img, d = canvas(24, 12)
    hull, dark, glass = (80, 255, 120, 255), (30, 150, 70, 255), (160, 240, 255, 255)
    rect(d, 11, 0, 12, 2, hull)
    rect(d, 9, 3, 14, 5, hull)
    rect(d, 11, 4, 12, 5, glass)
    rect(d, 5, 6, 18, 8, hull)
    rect(d, 0, 8, 23, 10, hull)
    rect(d, 3, 11, 20, 11, dark)
    rect(d, 0, 10, 2, 10, dark)
    rect(d, 21, 10, 23, 10, dark)
    return img


def alien(row):
    palette = [(255, 90, 90), (255, 170, 60), (240, 230, 80), (200, 120, 255)]
    c = palette[row] + (255,)
    dark = (20, 10, 30, 255)
    img, d = canvas(20, 14)
    rect(d, 2, 3, 17, 9, c)
    rect(d, 4, 1, 15, 3, c)
    rect(d, 5, 5, 7, 6, dark)
    rect(d, 12, 5, 14, 6, dark)
    rect(d, 7, 8, 12, 8, dark)
    if row == 0:
        rect(d, 2, 10, 4, 13, c)
        rect(d, 15, 10, 17, 13, c)
    elif row == 1:
        rect(d, 0, 4, 1, 9, c)
        rect(d, 18, 4, 19, 9, c)
        rect(d, 5, 10, 7, 12, c)
        rect(d, 12, 10, 14, 12, c)
    elif row == 2:
        rect(d, 4, 0, 5, 1, c)
        rect(d, 14, 0, 15, 1, c)
        rect(d, 3, 10, 5, 12, c)
        rect(d, 14, 10, 16, 12, c)
    else:
        rect(d, 8, 0, 11, 1, c)
        rect(d, 1, 10, 3, 12, c)
        rect(d, 16, 10, 18, 12, c)
        rect(d, 8, 10, 11, 11, c)
    return img


def bullet(color):
    img, d = canvas(2, 6)
    rect(d, 0, 0, 1, 5, color)
    return img


def thruster(frame):
    img, d = canvas(6, 4)
    outer, inner = (255, 140, 40, 255), (255, 240, 120, 255)
    if frame == 0:
        rect(d, 1, 0, 4, 1, outer)
        rect(d, 2, 2, 3, 3, inner)
    else:
        rect(d, 1, 0, 4, 2, outer)
        rect(d, 2, 3, 3, 3, inner)
    return img


def write_wav(name, samples, rate=22050):
    with wave.open(str(SOUNDS / name), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 32767)) for s in samples))


def sweep(f0, f1, seconds, volume, rate=22050):
    n = int(seconds * rate)
    phase, out = 0.0, []
    for i in range(n):
        t = i / n
        phase += 2 * math.pi * (f0 + (f1 - f0) * t) / rate
        square = 1.0 if math.sin(phase) >= 0 else -1.0
        out.append(square * volume * (1 - t) ** 1.5)
    return out


def explosion(seconds=0.35, rate=22050):
    rng = random.Random(7)
    n = int(seconds * rate)
    out, held = [], 0.0
    for i in range(n):
        if i % 4 == 0:
            held = rng.uniform(-1, 1)
        out.append(held * 0.5 * (1 - i / n) ** 2)
    return out


def main():
    SPRITES.mkdir(parents=True, exist_ok=True)
    SOUNDS.mkdir(parents=True, exist_ok=True)
    player().save(SPRITES / "player.png")
    for row in range(4):
        alien(row).save(SPRITES / f"alien-row-{row}.png")
    bullet((200, 255, 255, 255)).save(SPRITES / "bullet-player.png")
    bullet((255, 80, 60, 255)).save(SPRITES / "bullet-enemy.png")
    thruster(0).save(SPRITES / "thruster-0.png")
    thruster(1).save(SPRITES / "thruster-1.png")
    write_wav("shoot.wav", sweep(900, 300, 0.12, 0.25))
    write_wav("explosion.wav", explosion())
    write_wav("life-lost.wav", sweep(420, 90, 0.5, 0.35))


if __name__ == "__main__":
    main()
