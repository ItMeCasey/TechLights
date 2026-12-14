#!/usr/bin/env python3
"""Generate blockstate variants and UV-preserving quarter turns for Tech Lights."""
import argparse
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "shared"
ASSETS = Path("src/main/resources/assets/techlights")
NORMALS = {
    "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0),
    "down": (0, -1, 0), "south": (0, 0, 1), "north": (0, 0, -1),
}
# Minecraft's default UV axes on each of the six element faces.
UV_AXES = {
    "east": ((0, 0, -1), (0, -1, 0)), "west": ((0, 0, 1), (0, -1, 0)),
    "up": ((1, 0, 0), (0, 0, 1)), "down": ((1, 0, 0), (0, 0, -1)),
    "south": ((1, 0, 0), (0, -1, 0)), "north": ((-1, 0, 0), (0, -1, 0)),
}


def rotate(vector, axis, turns):
    x, y, z = vector
    for _ in range(turns % 4):
        x, y, z = {"x": (x, z, -y), "y": (-z, y, x), "z": (y, -x, z)}[axis]
    return x, y, z


def negate(vector):
    return tuple(-v for v in vector)


def uv_coordinate(point, axis):
    index = next(i for i, step in enumerate(axis) if step)
    return point[index] if axis[index] == 1 else 16 - point[index]


def local_turn(variant, face, roll):
    """Preserve the stock model's mount transform, then roll in world space."""
    normal = NORMALS[face]
    local = rotate(rotate(normal, "y", -variant.get("y", 0) // 90), "x", -variant.get("x", 0) // 90)
    axis = next((axis, sign) for axis, sign in zip("xyz", local) if sign)
    return axis[0], roll * axis[1] % 4


def rotate_element(element, axis, turns):
    start, end = element["from"], element["to"]
    def turn_point(point):
        return tuple(round(v + 8, 6) for v in rotate(tuple(v - 8 for v in point), axis, turns))
    corners = [turn_point(p) for p in (start, end)]
    rotated = {**element, "from": list(map(min, zip(*corners))), "to": list(map(max, zip(*corners))), "faces": {}}
    if "rotation" in element:
        original = element["rotation"]
        basis = tuple(int(component == original["axis"]) for component in "xyz")
        new_axis, sign = next((component, value) for component, value in zip("xyz", rotate(basis, axis, turns)) if value)
        rotated["rotation"] = {**original, "origin": turn_point(original["origin"]),
                               "axis": new_axis, "angle": original["angle"] * sign}
    direction_names = {normal: name for name, normal in NORMALS.items()}
    for name, face in element["faces"].items():
        new_name = direction_names[rotate(NORMALS[name], axis, turns)]
        u, v = UV_AXES[name]
        new_u, new_v = UV_AXES[new_name]
        old_u = rotate(u, axis, turns)
        rotation = (new_u, new_v, negate(new_u), negate(new_v)).index(old_u) * 90
        uv = face.get("uv", [
            min(uv_coordinate(start, u), uv_coordinate(end, u)),
            min(uv_coordinate(start, v), uv_coordinate(end, v)),
            max(uv_coordinate(start, u), uv_coordinate(end, u)),
            max(uv_coordinate(start, v), uv_coordinate(end, v)),
        ])
        new_face = {**face, "uv": uv}
        rotation = (rotation + face.get("rotation", 0)) % 360
        if rotation:
            new_face["rotation"] = rotation
        else:
            new_face.pop("rotation", None)
        if "cullface" in face:
            new_face["cullface"] = direction_names[rotate(NORMALS[face["cullface"]], axis, turns)]
        rotated["faces"][new_name] = new_face
    return rotated


class Generator:
    def __init__(self, family, output):
        self.common = ROOT / "common" / ASSETS
        self.family = ROOT / family / ASSETS
        self.output = output / "assets/techlights"
        self.generated_models = {}

    def read_model(self, name):
        relative = Path("models") / (name + ".json")
        for assets in (self.family, self.common):
            path = assets / relative
            if path.is_file():
                return json.loads(path.read_text())
        raise FileNotFoundError(relative)

    def write(self, relative, content):
        path = self.output / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(content, separators=(",", ":")) + "\n", newline="\n")

    def model(self, name, axis, turns):
        key = name, axis, turns
        if key in self.generated_models:
            return self.generated_models[key]
        data = self.read_model(name)
        rainbow = name.startswith("block/tech_bar_rainbow_run")
        if rainbow and "elements" not in data:
            data["elements"] = self.read_model(data["parent"].split(":")[1])["elements"]
            data["parent"] = "block/block"
        if rainbow:
            # North faces sample U from +X toward -X. Keep U traveling along
            # the same world axis on all four long faces, including on ceilings.
            reverse = "_rev" in name
            for element in data["elements"]:
                for face in ("north", "south", "up", "down"):
                    lens = element["faces"].get(face)
                    if lens and lens["texture"] == "#lens":
                        flip = reverse != (face == "north")
                        lens["uv"] = [16, 0, 0, 16] if flip else [0, 0, 16, 16]
        if turns:
            if "elements" in data:
                data["elements"] = [rotate_element(e, axis, turns) for e in data["elements"]]
            elif data.get("parent", "").startswith("techlights:"):
                parent = data["parent"].split(":")[1]
                data["parent"] = "techlights:" + self.model(parent, axis, turns)
        result = f"{name}_roll_{axis}{turns}" if turns else name
        if turns or rainbow:
            self.write(f"models/{result}.json", data)
        self.generated_models[key] = result
        return result

    def variant(self, variant, face, roll):
        axis, turns = local_turn(variant, face, roll)
        model = variant["model"].removeprefix("techlights:")
        return {**variant, "model": "techlights:" + self.model(model, axis, turns)}

    def blockstate(self, file, count):
        data = json.loads(file.read_text())
        if "variants" in data:
            variants = {}
            for key, entry in data["variants"].items():
                properties = dict(pair.split("=") for pair in key.split(","))
                for roll in range(count):
                    variants[f"{key},roll={roll}"] = self.variant(entry, properties["direction"], roll)
            data["variants"] = variants
        else:
            parts = []
            for part in data["multipart"]:
                face = part["when"].get("direction")
                if face is None:
                    parts.append(part)
                    continue
                for roll in range(count):
                    parts.append({"when": {**part["when"], "roll": str(roll)},
                                  "apply": self.variant(part["apply"], face, roll)})
            data["multipart"] = parts
        self.write(f"blockstates/{file.name}", data)

    def generate(self):
        self.blockstate(self.family / "blockstates/tech_bar.json", 2)
        for path in sorted((self.common / "blockstates").glob("tech_*.json")):
            self.blockstate(path, 4)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("family", choices=("v1_19_v1_20", "v1_21_1", "v26_x"))
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    Generator(args.family, args.output).generate()
