"""Generate the original monitor models, textures and crafting recipe."""
import json
import pathlib
import struct
import zlib

root = pathlib.Path(__file__).parent / "src/main/resources"
assets = root / "assets/webmonitor"

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")

def png(path, base, accent):
    path.parent.mkdir(parents=True, exist_ok=True)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    pixels = bytearray()
    for y in range(16):
        pixels.append(0)
        for x in range(16):
            pixels.extend(accent if (x * 7 + y * 11) % 29 == 0 else base)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(bytes(pixels))) + chunk(b"IEND", b""))

for name, base, accent in [
    ("case", (35, 41, 51), (45, 53, 65)),
    ("screen", (15, 43, 58), (24, 61, 76)),
]:
    png(assets / f"textures/block/{name}.png", base, accent)

def cube(start, end, tex):
    return {"from": start, "to": end, "faces": {
        face: {"texture": "#" + tex} for face in ("down", "up", "north", "south", "west", "east")}}

textures = {"case": "webmonitor:block/case", "screen": "webmonitor:block/screen", "particle": "webmonitor:block/case"}
write_json(assets / "models/block/monitor.json", {"textures": textures, "elements": [
    cube([0, 0, 0], [16, 16, 3], "case"),
    cube([0, 0, -0.01], [16, 16, 0], "screen"),
]})
write_json(assets / "items/monitor.json", {"model": {"type": "minecraft:model", "model": "webmonitor:block/monitor"}})
write_json(assets / "blockstates/monitor.json", {"variants": {
    f"facing={direction}": {"model": "webmonitor:block/monitor", "y": angle}
    for direction, angle in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]}})
write_json(assets / "lang/en_us.json", {"block.webmonitor.monitor": "LED Monitor"})
write_json(root / "data/webmonitor/loot_table/blocks/monitor.json", {
    "type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "webmonitor:monitor"}],
    "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
write_json(root / "data/webmonitor/recipe/monitor.json", {
    "type": "minecraft:crafting_shaped", "category": "redstone",
    "pattern": ["III", "IGI", " R "],
    "key": {"I": "minecraft:iron_ingot", "G": "minecraft:glass_pane", "R": "minecraft:redstone"},
    "result": {"id": "webmonitor:monitor", "count": 1}})
