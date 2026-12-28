"""Shared inputs for the packaged catalog, recipes, asset generator and tests."""

import csv
import re
from pathlib import Path

SOURCE = Path(__file__).resolve().parents[1] / "src/datagen"
VERSIONS = ("1.19.2", "1.20.1", "1.21.1", "26.1.2", "26.2")
CHIPS = ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "crimson", "warped")
INDUSTRIAL_FLUIDS = ("industrial_fruit_wine", "industrial_grain_wine", "industrial_molasses_wine", "industrial_spirit")
MASHES = ("sorghum_spirit", "corn_whiskey")
TAVERN = "kaleidoscope_tavern"
# Only the five wild founders supply ordinary, reproducible samples.
FOUNDERS = frozenset(("grape", "hops", "corn", "sorghum", "flax"))
HYBRIDS = frozenset((
    "pearl_millet", "honey_sorghum", "dewberry", "golden_hops",
    "honey_flax", "long_flax", "lantern_fruit", "moon_grape",
))
SPECIAL_HARVESTS = frozenset((
    "juicy_grape", "late_grape", "aromatic_hops", "waxy_corn",
    "popping_corn", "flour_sorghum", "brewing_sorghum",
))
# Stable registry suffix, display names and effect duration in ascending barrel order.
GRADES = (
    ("young", "标准", "Standard", 600),
    ("aged", "佳品", "Premium", 900),
    ("reserve", "典藏", "Reserve", 1200),
)


def read(name):
    with (SOURCE / "catalog" / (name + ".csv")).open(
        encoding="utf8", newline=""
    ) as stream:
        rows = list(csv.DictReader(stream))
    if not rows or any(None in row or None in row.values() for row in rows):
        raise ValueError(f"Empty or malformed catalog table: {name}")
    return rows


def unique(rows, key="id"):
    result = {}
    for row in rows:
        if row[key] in result:
            raise ValueError(f"Duplicate {key}: {row[key]}")
        result[row[key]] = row
    return result


def food_products(foods):
    """Derive both the internal IDs and the item models from the same portion rules."""
    cans, liquids = [], []
    for food in foods:
        key = food["id"]
        path = key.replace(":", "/")
        if food["canning"] == "1":
            cans.append(
                dict(id="cvera:can/" + path, zh=food["zh"] + "罐头", source=key)
            )
        count = int(food["portions"])
        for kind in ("juice", "sauce"):
            if not food[kind]:
                continue
            item = kind + "/" + path
            imported = kind == "juice" and key.startswith(TAVERN + ":")
            liquids.append(
                dict(
                    id=key + "_juice" if imported else "cvera:" + item,
                    zh=food[kind],
                    type=kind,
                    source=key,
                    count=count,
                    water=int(food["water"]) if kind == "juice" else 0,
                    output_mb=250,
                    package="cvera:bottle/" + item,
                    hunger=min(20, int(food["hunger"]) * count),
                    saturation=min(
                        20, max(1, round(float(food["saturation"]) * count, 1))
                    ),
                )
            )
    # These two external juices are accepted by pipes. They have no pressing recipe.
    by_id = unique(liquids)
    for berry in ("sweet_berries", "glow_berries"):
        base = by_id["cvera:juice/minecraft/" + berry]
        liquids.append(
            dict(
                base,
                id=TAVERN + ":" + berry + "_juice",
                source="",
                count=0,
                package="cvera:bottle/juice/" + TAVERN + "/" + berry,
            )
        )
    # Mixed from juice and syrup at the reaction pool, never pressed out of a free placeholder.
    liquids.append(
        dict(
            id="cvera:juice/cvera/dewberry_punch",
            zh="蜜露果饮",
            type="juice",
            source="",
            count=0,
            water=0,
            output_mb=250,
            package="cvera:bottle/juice/cvera/dewberry_punch",
            hunger=6,
            saturation=5,
        )
    )
    for row in read("porridge"):
        liquids.append(
            dict(
                id="cvera:porridge/" + row["id"],
                zh=row["zh"],
                type="porridge",
                source=row["grain"],
                count=int(row["count"]),
                water=500,
                output_mb=500,
                package="cvera:bowl/" + row["id"] + "_porridge",
                hunger=int(row["hunger"]),
                saturation=float(row["saturation"]),
            )
        )
    unique(cans)
    unique(liquids)
    unique(liquids, "package")
    return cans, liquids


def wine_grades(drinks):
    wines = []
    for drink in drinks:
        route = drink["route"]
        for grade, label, english, ticks in GRADES:
            path = drink["id"] + "/" + grade
            product = "cvera:wine/" + path
            if route == "mash":
                product = "cvera:mash/" + path
            elif route != "ferment":
                product = "cvera:wine/" + route + "/" + grade
            wines.append(
                dict(
                    id="cvera:wine/" + path,
                    zh=drink["zh"] + "（" + label + "）",
                    grade_en=english,
                    bottle="cvera:bottle/wine/" + path,
                    barrel_product=product,
                    buff_ticks=ticks,
                )
            )
    unique(wines)
    unique(wines, "bottle")
    return wines


def industrial_routes():
    """Use one set of brewing and rectification quantities for both offline and in-game guides."""
    source = (SOURCE.parent / "common/src/main/java/com/cultivera/cvera/cellar/IndustrialBrewing.java").read_text(encoding="utf8")
    ids = dict(re.findall(r'String (\w+) = "cvera:(industrial_\w+)";', source))
    ids = {k: v for k, v in ids.items() if v in INDUSTRIAL_FLUIDS}
    raw = re.findall(r'new Batch\("([^"]+)", (\d+), (\w+), (\d+)\)', source)
    passes = re.findall(r'new Pass\((\w+), (\d+), (\w+), (\d+), (\d+)\)', source)
    if set(ids.values()) != set(INDUSTRIAL_FLUIDS) or len(raw) != 14 or len(passes) != 7:
        raise ValueError("Check industrial recipe coverage against IndustrialBrewing")
    return ids, raw, passes
