"""Check explicit CC BY-SA attribution and JSON syntax, including new untracked artwork."""

import json
from pathlib import Path

from wiki_book import validate_assets

assets = Path("assets")
ledger = (assets / "SOURCES.md").read_text(encoding="utf-8").splitlines()
entries = [line.split(" | ")[0][2:] for line in ledger if " | new | " in line]
actual = []
# Scan both brand/ and cvera/ without counting the top-level ledger itself.
for file in sorted(assets.glob("*/**/*")):
    if not file.is_file() or file.name.startswith("."):
        continue
    actual.append(file.relative_to(assets).as_posix())
    if file.suffix in {".json", ".mcmeta"}:
        json.loads(file.read_text(encoding="utf-8"))
if sorted(entries) != sorted(actual):
    raise SystemExit(
        f"Missing or stale assets (including duplicates): {set(entries) ^ set(actual)}"
    )
print(f"Validated {len(actual)} Cultivera asset sources.")

# Fail the normal build if a new item lacks its own page or generated articles have gone stale.
validate_assets()

# Verify animated fluid textures (still + flow + mcmeta) and sound definitions / bilingual subtitles.
from catalog_data import food_products, read, wine_grades
from fluid_palette import fluid_visuals

_, _liquids = food_products(read("foods"))
_drinks = read("drinks")
_visuals = fluid_visuals(_liquids, _drinks, wine_grades(_drinks))
for _fluid, (_style, _tint) in _visuals.items():
    for _variant in ("still", "flow"):
        _png = assets / f"cvera/textures/block/liquid/{_style}_{_variant}.png"
        _meta = _png.with_name(_png.name + ".mcmeta")
        if not _png.is_file() or not _meta.is_file():
            raise SystemExit(f"Missing animated fluid asset for {_fluid}: {_png} / {_meta}")
        if "animation" not in json.loads(_meta.read_text(encoding="utf-8")):
            raise SystemExit(f"Missing animation section in {_meta}")

_sounds = json.loads((assets / "cvera/sounds.json").read_text(encoding="utf-8"))
_locales = {
    lang: json.loads((assets / f"cvera/lang/{lang}.json").read_text(encoding="utf-8"))
    for lang in ("zh_cn", "en_us")
}
for _event, _entry in _sounds.items():
    for _clip in _entry["sounds"]:
        _ogg = assets / ("cvera/sounds/" + _clip.removeprefix("cvera:") + ".ogg")
        if not _ogg.is_file() or _ogg.read_bytes()[:4] != b"OggS":
            raise SystemExit(f"Missing or invalid Ogg audio for {_event}: {_ogg}")
    _sub = _entry["subtitle"]
    for _lang, _table in _locales.items():
        if not _table.get(_sub):
            raise SystemExit(f"Missing {_lang} subtitle {_sub} for sound {_event}")
print(f"Validated {len(_visuals)} animated fluids and {len(_sounds)} sound events.")


def check_field_assets():
    """Each legal plant state draws one crop and, at most, one marker on the root."""
    from catalog_data import FOUNDERS, HYBRIDS
    from breeding_book import strings

    base = assets / "cvera"
    def check_label(key, cn, en):
        if (_locales["zh_cn"].get(key), _locales["en_us"].get(key)) != (cn, en):
            raise ValueError(f"Stale bilingual breeding text {key}")
        if cn.count("%s") != en.count("%s"):
            raise ValueError(f"Different parameter counts for {key}")

    def check_model(model):
        path = model.removeprefix("cvera:")
        model_data = json.loads((base / "models" / (path + ".json")).read_text())
        role = "badge" if path.startswith("block/field_mark_") else "cross"
        if model_data["textures"].get(role) != model:
            raise ValueError(f"Incorrect field texture for {model}")
        sprite = (base / "textures" / (path + ".png")).read_bytes()
        if sprite[16:24] != b"\0\0\0\x10" * 2:
            raise ValueError(f"Incorrect field texture size for {model}")

    strings(check_label)
    for name in sorted(FOUNDERS | HYBRIDS):
        state = base / "blockstates" / (name + "_crop.json")
        if (base / "blockstates" / ("wild_" + name + ".json")).exists() != (name in FOUNDERS):
            raise ValueError(f"Incorrect wild crop variant for {name}")
        layers = json.loads(state.read_text())["multipart"]
        for layer in layers:
            check_model(layer["apply"]["model"])
        for age in range(8):
            for top in ("true", "false"):
                for mark in range(5):
                    properties = dict(age=str(age), top=top, mark=str(mark))
                    matches = [l["apply"]["model"] for l in layers
                               if all(properties[k] == v for k, v in l["when"].items())]
                    stem = f"cvera:block/{name}_crop_"
                    if top == "true" and age >= 4 and name in {"corn", "sorghum", "pearl_millet", "honey_sorghum"}:
                        stem += "top_"
                    expected = [stem + str(age)]
                    if top == "false" and mark:
                        expected.append("cvera:block/field_mark_" + str(mark))
                    if matches != expected:
                        raise ValueError(f"Missing, doubled or stale state {name} {properties}")

    variants = json.loads((base / "blockstates/hanging_lantern_fruit.json").read_text())["variants"]
    for count in range(5):
        model = variants[f"berries={count}"]["model"]
        if model != f"cvera:block/hanging_lantern_fruit_{count}":
            raise ValueError(f"Incorrect lantern fruit count {count}")
        check_model(model)
    print(f"Checked {len(FOUNDERS | HYBRIDS)} crop models, their field markers and five lantern fruit states.")


check_field_assets()


def check_cellar_assets():
    """Verify that every cellar item binds to its own sprite and beverage IDs stay out of tanks."""
    from catalog_data import CHIPS, GRADES, INDUSTRIAL_FLUIDS, MASHES
    from wine_lang import BLENDS, translations
    from wiki_book import BLEND_WOOD, BUFFS, FINISHES, LANGS

    base = assets / "cvera"
    items = [row["bottle"][6:] for row in wine_grades(_drinks)]
    items.extend(f"bottle/mash/{k}/{g}" for k in MASHES for g, *_ in GRADES)
    items.extend(f"{prefix}{wood}_chips" for wood in CHIPS for prefix in ("", "toasted_"))
    if set(CHIPS) != FINISHES.keys() or BLEND_WOOD.keys() != BLENDS.keys() or len(BLENDS) != 19:
        raise ValueError("Incomplete cellar wood and Reserve blend index")
    for key in items:
        model = json.loads((base / f"models/item/{key}.json").read_text(encoding="utf8"))
        if model["textures"]["layer0"] != "cvera:item/" + key:
            raise ValueError(f"Incorrect bottle or wood texture for {key}")
        if (base / f"textures/item/{key}.png").read_bytes()[16:24] != b"\0\0\0\x10" * 2:
            raise ValueError(f"Incorrect cellar item size for {key}")
    effects = ["tipsy", "cellar_work", *("buff/" + row["id"] for row in _drinks)]
    for effect in effects:
        if (base / f"textures/mob_effect/{effect}.png").read_bytes()[16:24] != b"\0\0\0\x10" * 2:
            raise ValueError(f"Incorrect cellar effect icon for {effect}")
    if (base / "textures/gui/cellar_slots.png").read_bytes()[16:24] != b"\0\0\0\x20\0\0\0\x10":
        raise ValueError("Incorrect bottle/wood marker atlas size")
    if ({k for k in _visuals if k.startswith("industrial_")} != set(INDUSTRIAL_FLUIDS)
            or any(k.startswith(("wine/", "mash/")) for k in _visuals)):
        raise ValueError("Unexpected cellar fluid registration")
    for index, lang in enumerate(LANGS):
        locale = _locales[lang]
        for key in items:
            if not locale.get("item.cvera." + key.replace("/", ".")):
                raise ValueError(f"Missing cellar item name {lang} {key}")
        for key in INDUSTRIAL_FLUIDS:
            if not locale.get("fluid.cvera." + key):
                raise ValueError(f"Missing industrial fluid name {lang} {key}")
        for drink in _drinks:
            key = drink["id"]
            if locale.get("cvera.wine_base." + key) != BUFFS[key][index].replace("%", "%%"):
                raise ValueError(f"Missing or stale wine bonus {lang} {key}")
        for key, texts in translations().items():
            if locale.get(key) != texts[index] or texts[0].count("%s") != texts[1].count("%s"):
                raise ValueError(f"Stale or inconsistent cellar translation {lang} {key}")
        if any(k.startswith(("fluid.cvera.wine.", "fluid.cvera.mash.")) for k in locale):
            raise ValueError(f"Obsolete drinking-wine fluid names in {lang}")
    print(f"Checked {len(items)} cellar items, {len(effects)} effects and {len(BLENDS)} Reserve blends.")


check_cellar_assets()
