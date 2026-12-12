"""Generates crisp 24x24 pixel-art style previews (upscaled 4x NEAREST to 96x96)
for all 8 Tech Lights architectural styles in branding/source/styles/.
"""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent / "styles"
OUT.mkdir(parents=True, exist_ok=True)

N = 24

def render_sprite(name, rows, pal):
    im = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    for y, row in enumerate(rows[:N]):
        for x, ch in enumerate(row[:N]):
            if ch in pal:
                im.putpixel((x, y), (*pal[ch], 255))
    im.resize((96, 96), Image.NEAREST).save(OUT / f"{name}.png")

PAL = {
    "d": (14, 13, 22),
    "h": (90, 98, 124),
    "m": (54, 60, 80),
    "s": (36, 40, 56),
    "c": (46, 196, 214),
    "l": (180, 246, 255),
    "w": (244, 248, 255),
    "g": (244, 198, 72),
    "y": (255, 232, 130),
    "r": (240, 72, 92),
    "o": (245, 168, 52),
    "b": (74, 155, 255),
    "p": (180, 96, 245),
}

# 1. Compact Tech Light
render_sprite("compact", [
    "........................",
    "........................",
    "........................",
    "........................",
    "........................",
    "........................",
    ".......dddddddddd.......",
    "......dhhhhhhhhhhd......",
    ".....dhmmmmmmmmmmhd.....",
    ".....dmmccccccccmmd.....",
    ".....dmcllllllllcmd.....",
    ".....dmclwwwwwwlcmd.....",
    ".....dmcllllllllcmd.....",
    ".....dmmccccccccmmd.....",
    "......dssssssssssd......",
    ".......dddddddddd.......",
    "........c..ll..c........",
    ".......c...ww...c.......",
    "........................",
    "........................",
], PAL)

# 2. LED Light Bar (connected rainbow/cyan strip)
render_sprite("bar", [
    "........................",
    "........................",
    "........................",
    "........................",
    "........................",
    "........................",
    "........................",
    ".dddddddddddddddddddddd.",
    ".dhhhhhhhhhhhhhhhhhhhhd.",
    ".dmmmmmmmmmmmmmmmmmmmmd.",
    ".drrrooooggccbbbbbppppd.",
    ".drrrooooggccbbbbbppppd.",
    ".dssssssssssssssssssssd.",
    ".dddddddddddddddddddddd.",
    "...r..o..g..c..b..p.....",
    "....r..o..g..c..b..p....",
    "........................",
], PAL)

# 3. Industrial Bulkhead
render_sprite("bulkhead", [
    "........................",
    "........................",
    ".......dddddddddd.......",
    ".....ddhhhhhhhhhhdd.....",
    "....dhmmmmmmmmmmmmhd....",
    "...dhmddggggggggddmhd...",
    "..dhmdgyyyyyyyyyygdmhd..",
    "..dhmdgywwwwwwwwygdmhd..",
    "..dhmdgddddddddddgdmhd..",
    "..dhmdgywwwwwwwwygdmhd..",
    "..dhmdgyyyyyyyyyygdmhd..",
    "...dhmddggggggggddmhd...",
    "....dhmmmmmmmmmmmmhd....",
    ".....ddssssssssssdd.....",
    ".......dddddddddd.......",
    "........g..yy..g........",
    "........................",
], PAL)

# 4. Ceiling Panel
render_sprite("panel", [
    "........................",
    "........................",
    "..dddddddddddddddddddd..",
    "..dhhhhhhhhhhhhhhhhhhd..",
    "..dhcccccccccccccccchd..",
    "..dhclllllllllllllllhd..",
    "..dhclwwwwwwwwwwwwlchd..",
    "..dhclwwwwwwwwwwwwlchd..",
    "..dhclwwwwwwwwwwwwlchd..",
    "..dhclllllllllllllllhd..",
    "..dhcccccccccccccccchd..",
    "..dssssssssssssssssssd..",
    "..dddddddddddddddddddd..",
    "....c...l...w...l...c...",
    "...c....l...w...l....c..",
    "........................",
], PAL)

# 5. Pendant Fixture
render_sprite("pendant", [
    ".....dd..........dd.....",
    ".....dh..........hd.....",
    ".....dm..........md.....",
    ".....dm..........md.....",
    ".....dm..........md.....",
    ".....dm..........md.....",
    "..dddddddddddddddddddd..",
    "..dhhhhhhhhhhhhhhhhhhd..",
    "..dmmmmmmmmmmmmmmmmmmhd.",
    "..dssssssssssssssssssd..",
    "...dlllllllllllllllld...",
    "...dwwwwwwwwwwwwwwwwd...",
    "....dddddddddddddddd....",
    ".....l...w....w...l.....",
    "....c....l....l....c....",
    "........................",
], PAL)

# 6. Floodlight
render_sprite("floodlight", [
    "........................",
    "........................",
    "....dddddddddddddddd....",
    "...dhhhhhhhhhhhhhhhhd...",
    "...dhmmmmmmmmmmmmmmhd...",
    "...dhmllllllllllllmhd...",
    "...dhmllwwwwwwwwllmhd...",
    "...dhmllwwwwwwwwllmhd...",
    "...dhmccccccccccccmhd...",
    "....ddssssssssssssdd....",
    ".......dmm....mmd.......",
    "......dssssssssssd......",
    "....c...l..ww..l...c....",
    "...c....l..ll..l....c...",
    "..c.....c......c.....c..",
    "........................",
], PAL)

# 7. Corner Strip
render_sprite("corner", [
    "........................",
    "........................",
    "....dddddddddddddddd....",
    "...dhhhhhhhhhhhhhhhhd...",
    "...dhmccccccccccccmhd...",
    "...dhmcllllllllllcmhd...",
    "...dhmcwwwwwwwwwwcmhd...",
    "...dhmcddddddddddcmhd...",
    "...dhmcll...........d...",
    "...dhmcww...............",
    "...dhmcll...............",
    "...dhmc.................",
    "...dssd.................",
    "....dd..................",
    "......c..l..w..l..c.....",
    "........................",
], PAL)

# 8. Hazard Beacon (rotating beams)
render_sprite("beacon", [
    "........................",
    "........................",
    "........................",
    "........................",
    "c......................c",
    ".ll....dddddddddd....ll.",
    "..ww..drrrrrrrrrrd..ww..",
    "...ll.droooooooord.ll...",
    ".....drrorwwwwrroord....",
    ".....drrorwwwwrroord....",
    ".....drrrrrrrrrrrrd.....",
    ".....dhhhhhhhhhhhhd.....",
    "....dmmmmmmmmmmmmmmhd...",
    "....dssssssssssssssd....",
    ".....dddddddddddddd.....",
    "........................",
], PAL)

print("wrote 8 style preview sprites to", OUT)
