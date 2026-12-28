"""Export an offline tasting notebook and whole-batch electricity calculator for 4.1."""
import base64
import json
from pathlib import Path

from catalog_data import GRADES, CHIPS, industrial_routes, read
from wiki_book import BUFFS, INGREDIENTS, FLAVORS, PAIRINGS, FINISHES, ALE
from wine_lang import NOTES, BLENDS, MEALS, WOODS

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "assets/cvera"
ZH = json.loads((ASSETS / "lang/zh_cn.json").read_text(encoding="utf-8"))
MACHINES = {m["id"]: m for m in read("machines")}


def icon(path):
    contents = (ASSETS / "textures" / (path + ".png")).read_bytes()
    return "data:image/png;base64," + base64.b64encode(contents).decode("ascii")


def material(item):
    if item in INGREDIENTS:
        return INGREDIENTS[item][0]
    return ZH["item." + item.replace(":", ".")]


def drinks():
    for row in read("drinks"):
        key, route = row["id"], row["route"]
        parts = [part.split("@") for part in row["ingredients"].split()]
        crops = []
        for item, _ in parts:
            name = item.split(":")[1]
            name = {"aromatic_hops": "hops", "late_grape": "grape"}.get(name, name)
            if name in FLAVORS:
                crops.append(name)
        spirit = route != "ferment"
        yield dict(
            key=key, title=row["zh"], buff=BUFFS[key][0], crops=crops, spirit=spirit,
            points=3 if spirit else 1 if key.endswith(("_beer", "_ale")) else 2,
            items="、".join(f"{material(item)} × {n}" for item, n in parts),
            images=[icon(f"item/bottle/wine/{key}/{grade[0]}") for grade in GRADES],
        )


def factory():
    ids, raw, passes = industrial_routes()
    profiles = {
        "minecraft:sugar": "糖", "kaleidoscope_cookery:rice": "大米（森罗厨房）",
        "farmersdelight:rice": "大米（农夫乐事）",
    }
    return dict(
        recipes=[dict(title=profiles[key] if key in profiles else material(key),
                      count=int(count), kind=kind, wine=ZH["fluid.cvera." + ids[kind]],
                      volume=int(volume), syrup=key == "cvera:sorghum_syrup")
                 for key, count, kind, volume in raw],
        steps={a + b: [int(dose), int(amount), int(cycles)] for a, dose, b, amount, cycles in passes},
    )


def payload():
    return dict(
        drinks=list(drinks()), factory=factory(), crops=FLAVORS,
        cropNames={crop: material("cvera:" + crop) for crop in FLAVORS},
        notes={key: [value[0], value[2].replace("%%", "%"), PAIRINGS[key]]
               for key, value in NOTES.items()},
        blends={key: [value[0], value[2].replace("%%", "%")] for key, value in BLENDS.items()},
        ale={"_".join(pair): note for note, pair in ALE.items()},
        meals={k: v[0] for k, v in MEALS.items()},
        wood={key: [ZH[f"item.cvera.{key}_chips"][:-1], WOODS[key][0], *FINISHES[key],
                    icon("item/toasted_" + key + "_chips")] for key in CHIPS},
        grade=[[g[1], g[3] // 20] for g in GRADES],
        machines={k: [v["zh"], int(v["ticks"]), int(v["fe_per_tick"]), icon("block/" + k)]
                  for k, v in MACHINES.items() if v["group"] == "酿造"},
    )


if __name__ == "__main__":
    template = (ROOT / "tools/brewing_preview.html").read_text(encoding="utf-8")
    data = json.dumps(payload(), ensure_ascii=False, separators=(",", ":")).replace("</", "<\\/")
    assert template.count("/*DATA*/") == 1
    (ROOT / "docs/Brewing.html").write_text(template.replace("/*DATA*/", data), encoding="utf-8")
