#!/usr/bin/env python3
"""Writes blockstates/tech_bar.json and the two end cap models.

The bar stays multipart: vanilla tests every `variants` key against every one of the
block's 239,616 states, which took about a minute with the 2808 keys this replaces.
Each part adds load time, so keep the number of parts low.

26.x only. Minecraft 1.21.1 and older bake every part again for every state, which runs out of
memory with this many parts, so those builds keep the `variants` file in shared/v1_19_v1_20
and shared/v1_21_1.
"""
import json
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[1] / "shared/v26_x/src/main/resources/assets/techlights"
COLORS = ["white", "brown", "red", "orange", "gold", "green", "dark_green", "cyan",
          "dark_blue", "blue", "purple", "magenta", "pink"]
ROTATIONS = {"down": {"x": 180}, "up": {}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
             "west": {"x": 90, "y": 270}, "east": {"x": 90, "y": 90}}


def part(when, model, direction):
    return {"when": when, "apply": {"model": "techlights:block/" + model, **ROTATIONS[direction]}}


def main():
    # Some loaders take every state's break particle from the first part in the file, which
    # would give all bars one lens color. This part matches no state and supplies a neutral one.
    parts = [{"when": {"on": "!true|false"}, "apply": {"model": "techlights:block/tech_bar_particle"}}]
    # The lit and unlit bars come next: where loaders pick the particle per state, they use these.
    for direction in ROTATIONS:
        for color in COLORS:
            base = {"color": color, "direction": direction}
            parts.append(part({**base, "on": "false"}, f"tech_bar_{color}_off", direction))
            on = {**base, "on": "true"}
            for effect, suffix in (("solid", "on"), ("pulse", "pulse"), ("strobe", "strobe")):
                parts.append(part({**on, "effect": effect}, f"tech_bar_{color}_{suffix}", direction))
            for reverse, suffix in (("false", "chase"), ("true", "chase_rev")):
                parts.append(part({**on, "effect": "chase", "reverse": reverse},
                                  f"tech_bar_{color}_{suffix}", direction))
        # Rainbow and alarm look the same in every color.
        on = {"direction": direction, "on": "true"}
        for reverse, model in (("false", "tech_bar_rainbow_run"), ("true", "tech_bar_rainbow_run_rev")):
            parts.append(part({**on, "effect": "rainbow_run", "reverse": reverse}, model, direction))
        parts.append(part({**on, "effect": "alarm"}, "tech_bar_alarm", direction))
    for direction in ROTATIONS:
        for side in ("left", "right"):
            parts.append(part({f"conn_{side}": "false", "direction": direction}, f"tech_bar_end_{side}", direction))

    models = ASSETS / "models/block"
    (models / "tech_bar_particle.json").write_text(
        '{"textures":{"particle":"techlights:block/tech_housing"}}\n', newline="\n")
    for side, x in (("left", 0), ("right", 15)):
        faces = {f: {"texture": "#trim"} for f in ("north", "east", "south", "west", "up", "down")}
        model = {"parent": "block/block",
                 "textures": {"particle": "techlights:block/tech_trim", "trim": "techlights:block/tech_trim"},
                 "elements": [{"from": [x, 0.5, 6.8], "to": [x + 1, 1.5, 9.2], "faces": faces}]}
        (models / f"tech_bar_end_{side}.json").write_text(json.dumps(model, separators=(",", ":")) + "\n",
                                                          newline="\n")

    rows = ",\n".join("    " + json.dumps(p, separators=(",", ":")) for p in parts)
    (ASSETS / "blockstates/tech_bar.json").write_text('{\n  "multipart": [\n' + rows + "\n  ]\n}\n", newline="\n")
    print(len(parts), "parts")


if __name__ == "__main__":
    main()
