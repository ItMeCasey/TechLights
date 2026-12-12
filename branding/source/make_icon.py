"""Draws the Tech Lights icon as 32x32 pixel art (a glowing cyan/gold tech light fixture)
in the exact same frame and palette style as Control+F / BEI / BarelyStorage.

Run from the repository root: python branding/source/make_icon.py
Writes branding/icon/icon_<size>.png, branding/icon/icon.svg, and copies icon_128.png to mod resources.
"""
import math
import shutil
from pathlib import Path

from PIL import Image

N = 32
HERE = Path(__file__).resolve().parent
OUT = HERE.parent / "icon"
MOD_ICON = HERE.parent.parent / "shared" / "common" / "src" / "main" / "resources" / "assets" / "techlights" / "icon.png"

BG = (24, 22, 38)
BG_EDGE = (46, 42, 70)
BG_TOP = (58, 54, 88)

px = [[None] * N for _ in range(N)]


def put(x, y, c):
    if 0 <= x < N and 0 <= y < N:
        px[y][x] = c


# Background tile with stepped rounded corners.
R = 4
for y in range(N):
    for x in range(N):
        cx = min(max(x, R - 0.5), N - R - 0.5)
        cy = min(max(y, R - 0.5), N - R - 0.5)
        if math.hypot(x - cx, y - cy) <= R:
            px[y][x] = BG
for y in range(N):
    for x in range(N):
        if px[y][x] is None:
            continue
        edge = any(
            not (0 <= x + dx < N and 0 <= y + dy < N) or px[y + dy][x + dx] is None
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
        )
        if edge:
            px[y][x] = BG_TOP if y < N // 2 else BG_EDGE


def stamp(rows, pal, x0, y0):
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch in pal:
                put(x0 + i, y0 + j, pal[ch])


# 32x32 pixel-art industrial tech light fixture + glowing cyan/gold beam + RGB pips
FIXTURE = [
    "......dddddddddd......",
    "....ddHHHHHHHHHHdd....",
    "...dHHttttttttttHHd...",
    "..dHttCCCCCCCCCCttHd..",
    "..dHtCllllllllllCtHd..",
    "..dHtClWWWWWWWWlCtHd..",
    "..dHtClWWWWWWWWlCtHd..",
    "..dHtCllllllllllCtHd..",
    "...dHHCCCCCCCCCCCHd...",
    "....ddGGGGGGGGGGdd....",
    ".....d.g.g..g.g.d.....",
    "....c..g..gg..g..c....",
    "...c...l..ll..l...c...",
    "..c....l..WW..l....c..",
    ".c.....g..ll..g.....c.",
    ".......c..gg..c.......",
    ".......c......c.......",
    "......................",
    "...RRRR..GGGG..BBBB...",
    "...RRRR..GGGG..BBBB...",
]

PAL = {
    "d": (14, 13, 22),       # dark outline
    "H": (88, 96, 122),      # metal highlight
    "t": (56, 62, 82),       # dark steel housing
    "C": (46, 196, 214),     # primary cyan glow
    "l": (180, 246, 255),    # bright cyan core
    "W": (244, 248, 255),    # white hot filament
    "G": (36, 138, 160),     # bezel shadow
    "g": (46, 196, 214),     # ray mid
    "c": (27, 102, 124),     # ray tip
    "R": (240, 72, 92),      # RGB red pip
    "B": (74, 155, 255),     # RGB blue pip
}
# Override green pip separately below so G isn't overloaded
stamp(FIXTURE, PAL, 5, 5)
for y in (23, 24):
    for x in range(14, 18):
        put(x, y, (68, 224, 132))
    for x in range(8, 12):
        put(x, y, (240, 72, 92))
    for x in range(20, 24):
        put(x, y, (74, 155, 255))

# Corner highlight ticks
for (x, y) in [(3, 3), (4, 3), (3, 4), (28, 3), (27, 3), (28, 4), (3, 28), (4, 28), (3, 27)]:
    put(x, y, (180, 246, 255))

OUT.mkdir(parents=True, exist_ok=True)
base = Image.new("RGBA", (N, N), (0, 0, 0, 0))
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            base.putpixel((x, y), (*px[y][x], 255))

for size in (32, 128, 256, 512, 1024):
    resized = base.resize((size, size), Image.NEAREST)
    resized.save(OUT / f"icon_{size}.png")

if MOD_ICON.parent.exists():
    shutil.copy2(OUT / "icon_128.png", MOD_ICON)

# SVG crisp pixel export
rects = []
for y in range(N):
    for x in range(N):
        c = px[y][x]
        if c is not None:
            rects.append(f'<rect x="{x}" y="{y}" width="1" height="1" fill="rgb({c[0]},{c[1]},{c[2]})"/>')
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {N} {N}" shape-rendering="crispEdges">\n' + "\n".join(rects) + "\n</svg>\n"
(OUT / "icon.svg").write_text(svg, encoding="utf-8")
print("wrote pixel-art icons to", OUT)
