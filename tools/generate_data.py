"""Write data pack entries for a single loader and Minecraft release."""

import json
from catalog_data import CHIPS, SOURCE, food_products, read, wine_grades
from advancements import available
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
mc, directory = sys.argv[1:]
out = Path(directory)
out.mkdir(parents=True, exist_ok=True)
for file in (SOURCE / "chemical_reaction").glob("*.json"):
    if file.stem == "knead_cookery":
        continue
    dest = out / "data/cvera/chemical_reaction" / file.name
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(json.loads(file.read_text()), indent=2) + "\n")


def put(key, value, namespace="cvera"):
    file = out / "data" / namespace / (key + ".json")
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


modern = mc.startswith("26.")
neo = mc == "1.21.1" or modern


def optional(key):
    return {"id": key, "required": False}


def farmers(body, enabled=True):
    prefix = "neoforge" if neo else "forge"
    loaded = dict(type=prefix + ":mod_loaded", modid="farmersdelight")
    body["neoforge:conditions" if neo else "conditions"] = [
        loaded if enabled else dict(type=prefix + ":not", value=loaded)
    ]
    return body


def tag(kind, key, values, ns="cvera"):
    folder = kind if neo else kind + "s"
    put("tags/" + folder + "/" + key, dict(replace=False, values=values), ns)


tag("item", "soil_nutrients", ["minecraft:bone_meal", "minecraft:rotten_flesh"])
tag("item", "milling/wheat", ["minecraft:wheat"])
tag("item", "milling/sorghum", ["cvera:sorghum"])
if mc in ("1.20.1","1.21.1"):
    tag("item", "milling/cookery_outputs", [optional("kaleidoscope_cookery:" + name)
                                             for name in ("flour", "rice", "oil")])
# Keep packaged food out of the generic tin-can fallback, including optional products.
cans, liquids = food_products(read("foods"))
tag(
    "item",
    "exclude_from_food_canning",
    ["cvera:tomato_noodles"]
    + [optional(can["id"]) for can in cans]
    + [optional(liquid["package"]) for liquid in liquids]
    + [optional(w["bottle"]) for w in wine_grades(read("drinks"))],
    "mhera",
)
tag("block", "rich_farmland", [optional("farmersdelight:rich_soil_farmland")])
tag("block", "trellises", [optional("farmersdelight:rope")])


def item(key):
    if modern:
        return key
    return {"tag": key[1:]} if key.startswith("#") else {"item": key}


def result(key, count=1):
    return {"id" if neo else "item": key, "count": count}


def recipe(name, body):
    if name in ("tomato_noodles", "cut_flax", "corn_beef_patty", "grape_roll"):
        if modern:
            return
        farmers(body)
    put(("recipe/" if neo else "recipes/") + name, body)


def shapeless(name, ingredients, target, n=1):
    recipe(
        name,
        {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [item(i) for i in ingredients],
            "result": result(target, n),
        },
    )


machines = read("machines")
symbols = json.loads((SOURCE / "ingredients.json").read_text())
conventions = "c" if neo else "forge"


# Only interchangeable supplies use generic tags. Tools, preloaded machines and samples keep their identity.
materials = {
    "G": ("glass", "glass_blocks/colorless" if neo else "glass/colorless"),
    "I": ("iron_casing", "casings/iron"),
    "T": ("tin_casing", "casings/tin"),
    "C": ("circuit", None),
    "V": ("advanced_circuit", None),
    "W": ("copper_cable", None),
    "E": ("electric_motor", None),
    "L": ("coil", None),
    "R": ("iron_plate", "plates/iron"),
    "Y": ("linen_strap", None),
    "A": ("advanced_housing", None),
    "B": ("housing", None),
    "P": ("small_bronze_fluid_pipe", None),
}
for letter, (key, alias) in materials.items():
    tag(
        "item",
        "assembly/" + key,
        [symbols[letter]] + ([optional("#" + conventions + ":" + alias)] if alias else []),
    )
    symbols[letter] = "#cvera:assembly/" + key
tag("item", "can_casings", ["#cvera:assembly/tin_casing", "#cvera:assembly/iron_casing"])


def assemble(path, grid):
    pattern = grid.replace(".", " ").split("/")
    letters = sorted(set("".join(pattern)) - {" "})

    def body(materials):
        return dict(
            type="cvera:assembly",
            pattern=pattern,
            key={k: item(materials[k]) for k in letters},
            result=result("cvera:" + path),
        )

    if path in {
        "soil_enricher",
        "kitchen_base",
        "electric_pot",
        "electric_board",
        "electric_skillet",
    }:
        if not modern:
            recipe(path, farmers(body(symbols)))
        if mc in ("1.20.1", "1.21.1") and path != "soil_enricher":
            alt = body(dict(symbols, O="kaleidoscope_cookery:stockpot",
                            D="kaleidoscope_cookery:chopping_board", S="kaleidoscope_cookery:pot"))
            conditions = [dict(type=("neoforge" if neo else "forge") + ":mod_loaded",
                               modid="kaleidoscope_cookery")]
            if path == "kitchen_base":
                # The base has identical materials for both kitchens.
                conditions.append(dict(type=("neoforge" if neo else "forge") + ":not",
                                       value=dict(type=("neoforge" if neo else "forge") + ":mod_loaded",
                                                  modid="farmersdelight")))
            alt["neoforge:conditions" if neo else "conditions"] = conditions
            recipe(path + "_cookery", alt)
    elif path in {"food_processor", "porridge_cooker"}:
        fallback = body(dict(symbols, O="minecraft:cauldron", K="minecraft:shears"))
        if modern:
            recipe(path, fallback)
        else:
            recipe(path, farmers(body(symbols)))
            recipe(path + "_standalone", farmers(fallback, False))
    else:
        recipe(path, body(symbols))


for machine in machines:
    assemble(machine["id"], machine["craft"])
for wood in CHIPS:
    source = wood + ("_stem" if wood in ("crimson", "warped") else "_log")
    raw, toasted = wood + "_chips", "toasted_" + wood + "_chips"
    if wood == "cherry" and mc == "1.19.2":
        shapeless(raw, ["cvera:birch_chips", "minecraft:pink_tulip"], "cvera:" + raw)
    else:
        shapeless(raw, ["minecraft:" + source], "cvera:" + raw, 8)
    for method, ticks in (("smelting", 200), ("smoking", 100)):
        recipe(toasted + "_" + method, dict(
            type="minecraft:" + method, ingredient=item("cvera:" + raw),
            result=result("cvera:" + toasted) if neo else "cvera:" + toasted,
            experience=0.0, cookingtime=ticks))

assemble("meal_flask", ".Y./GZG/TCT")
shapeless("peel_flax", ["cvera:flax"], "cvera:flax_fiber")
shapeless("grape_seeds", ["cvera:grape"], "cvera:grape_seeds")
shapeless("corn_kernels", ["cvera:corn"], "cvera:corn_kernels", 2)
tag("item", "linen_fibers", ["cvera:flax_fiber"])
shapeless("flax_string", ["#cvera:linen_fibers"] * 2, "minecraft:string")
recipe(
    "linen_strap",
    dict(
        type="minecraft:crafting_shaped",
        pattern=["FFF"],
        key={"F": item("#cvera:linen_fibers")},
        result=result("cvera:linen_strap"),
    ),
)
shapeless("millet_grain", ["cvera:pearl_millet"], "cvera:millet_grain")
shapeless("pumpkin_millet_mix", ["cvera:millet_grain", "minecraft:pumpkin"], "cvera:pumpkin_millet_mix")
shapeless("waxy_batter", ["cvera:waxy_corn", "minecraft:sugar"], "cvera:waxy_batter")
for row in read("campfire"):
    recipe(
        row["id"].split(":")[-1],
        dict(
            type="minecraft:campfire_cooking",
            ingredient=item(row["ingredient"]),
            result=result(row["id"]) if neo else row["id"],
            experience=0.35,
            cookingtime=600,
        ),
    )
recipe(
    "tomato_noodles",
    dict(
        type="farmersdelight:cooking",
        cookingtime=200,
        experience=0.5,
        ingredients=[item("cvera:tomato_noodle_mix")],
        container=result("minecraft:bowl"),
        result=result("cvera:tomato_noodles"),
    ),
)
knife = item("#c:tools/knife" if neo else "#forge:tools/knives")
tools = (
    knife
    if mc == "1.19.2"
    else [
        dict(
            type="farmersdelight:" + ("item_ability" if neo else "tool_action"),
            action="knife_dig",
        ),
        knife,
    ]
)
flax = result("cvera:flax_fiber", 2)
recipe(
    "cut_flax",
    dict(
        type="farmersdelight:cutting",
        ingredients=[item("cvera:flax")],
        tool=tools,
        result=[{"item": flax} if neo else flax],
    ),
)
block_loot = "loot_table/blocks/" if neo else "loot_tables/blocks/"

# None of these tools consumes a hybrid material to acquire the first pollen.
shapeless("pollination_brush", ["minecraft:stick", "minecraft:feather", "minecraft:string"],
          "cvera:pollination_brush")
shapeless("silk_brush", ["minecraft:stick", "cvera:honey_flax", "minecraft:string"],
          "cvera:silk_brush")
shapeless("seed_tape", ["cvera:long_flax", "cvera:long_flax", "minecraft:string"],
          "cvera:seed_tape")


def drops(block, pools):
    put(block_loot + block, dict(type="minecraft:block", pools=pools))


def pool(name, low=1, high=1, conditions=()):
    entry = {"type": "minecraft:item", "name": name}
    if low != 1 or high != 1:
        amount = low if low == high else {"type": "minecraft:uniform", "min": low, "max": high}
        entry["functions"] = [dict(function="minecraft:set_count", count=amount)]
    return dict(rolls=1, entries=[entry], conditions=list(conditions))


for machine in machines:
    path = machine["id"]
    drops(path, [pool("cvera:" + path)])
# Breaking a partly picked bunch returns only its remaining fruit. No reusable full
# block drops from an empty stalk, even when the support is removed.
drops("hanging_lantern_fruit", [
    pool("cvera:lantern_fruit", count, count, [
        dict(condition="minecraft:block_state_property",
             block="cvera:hanging_lantern_fruit", properties={"berries": str(count)})])
    for count in range(1, 5)
])
tag(
    "block",
    "mineable/pickaxe",
    ["cvera:" + m["id"] for m in machines if m["id"] != "barrel"],
    "minecraft",
)
tag("block", "mineable/axe", ["cvera:barrel"], "minecraft")
biomes = {
    "grape": ["#minecraft:is_forest"],
    "hops": ["#minecraft:is_river", "minecraft:swamp"],
    "flax": ["minecraft:meadow", "minecraft:sunflower_plains"],
    "corn": ["minecraft:plains", "minecraft:sunflower_plains"],
    "sorghum": ["#minecraft:is_savanna"],
}
profiles = json.loads((ROOT / "src/datagen/parts/04/fields.json").read_text(encoding="utf8"))
platform = "neoforge" if neo else "forge"
for profile in profiles:
    species = profile["produce"].split(":")[1]
    block = species + "_crop"
    seed = profile["seed"]
    wild = "wild_" + species
    harvest = profile["harvest"]

    def state(properties):
        return dict(
            condition="minecraft:block_state_property",
            block=profile["block"],
            properties=properties,
        )

    lower = state({"top": "false"})
    mature = state({"age": "7", "top": "false"})
    produce = pool(profile["produce"], harvest["min"], harvest["max"], [mature])
    if species not in biomes:
        # Hybrid seed bags are recovered from the root's lineage at runtime. Ordinary
        # aliases are registration handles, never wild, trade or break-loot seeds.
        drops(block, [produce])
        continue
    if seed == profile["produce"]:
        pools = [
            pool(seed, 1, 1, [lower, dict(condition="minecraft:inverted", term=mature)]),
            produce,
        ]
        drops(wild, [pool(seed, 2, 3)])
    else:
        pools = [pool(seed, 1, 1, [lower]), produce]
        if harvest["seed_max"] > 1:
            pools.append(
                pool(
                    seed,
                    1,
                    1,
                    [mature, dict(condition="minecraft:random_chance", chance=0.5)],
                )
            )
        drops(wild, [pool(seed, 1, 2), pool(profile["produce"])])
        tag("item", "seeds/" + species, [seed], conventions)
    drops(block, pools)
    tag("item", "crops/" + species, [profile["produce"]], conventions)
    put("tags/worldgen/biome/has_" + wild, dict(replace=False, values=biomes[species]))
    plant = dict(
        type="minecraft:simple_block",
        config={
            "to_place": {
                "type": "minecraft:simple_state_provider",
                "state": {"Name": "cvera:" + wild},
            }
        },
    )
    ground = dict(
        type="minecraft:block_predicate_filter",
        predicate={
            "type": "minecraft:all_of",
            "predicates": [
                {"type": "minecraft:matching_blocks", "blocks": ["minecraft:air"]},
                {
                    "type": "minecraft:matching_blocks",
                    "blocks": ["minecraft:grass_block", "minecraft:dirt"],
                    "offset": [0, -1, 0],
                },
            ],
        },
    )
    placement = [
        {"type": "minecraft:rarity_filter", "chance": 24},
        {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
        {"type": "minecraft:biome"},
    ]
    if modern:
        # 26.x moved random patch repetition and spread into the placement pipeline.
        def spread(n):
            return dict(type="minecraft:trapezoid", min=-n, max=n, plateau=0)

        placement.extend(
            [
                dict(type="minecraft:count", count=3),
                dict(type="minecraft:random_offset", xz_spread=spread(3), y_spread=spread(1)),
                ground,
            ]
        )
    else:
        plant = dict(
            type="minecraft:random_patch",
            config=dict(
                tries=3,
                xz_spread=3,
                y_spread=1,
                feature=dict(feature=plant, placement=[ground]),
            ),
        )
    put("worldgen/configured_feature/" + wild, plant)
    put("worldgen/placed_feature/" + wild, dict(feature="cvera:" + wild, placement=placement))
    put(
        platform + "/biome_modifier/" + wild,
        dict(
            type=platform + ":add_features",
            biomes="#cvera:has_" + wild,
            features="cvera:" + wild,
            step="vegetal_decoration",
        ),
    )
tag(
    "item",
    "crops",
    ["#" + conventions + ":crops/" + key for key in biomes],
    conventions,
)
ordinary_seeds = [p["seed"] for p in profiles if p["produce"].split(":")[1] in biomes]
tag("item", "seeds", ordinary_seeds, conventions)
tag("block", "crops", [p["block"] for p in profiles], "minecraft")
tag("block", "wild_crops", ["cvera:wild_" + k for k in biomes])
tag("item", "seeds", ordinary_seeds)
tag("item", "field_harvest", [p["produce"] for p in profiles])


def owned(key):
    return key if ":" in key else "cvera:" + key


if modern:
    for model in (ROOT / "assets/cvera/models/item").rglob("*.json"):
        path = model.relative_to(ROOT / "assets/cvera/models/item")
        target = out / "assets/cvera/items" / path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(
            json.dumps(
                {
                    "model": {
                        "type": "minecraft:model",
                        "model": "cvera:item/" + path.with_suffix("").as_posix(),
                    }
                }
            )
        )


def inventory(*keys):
    return {
        "trigger": "minecraft:inventory_changed",
        "conditions": {"items": [{"items": list(keys)}]},
    }


for node in available(modern):
    key, icon = node.key, owned(node.icon)
    display = {
        "title": {"translate": node.translation()},
        "description": {"translate": node.translation() + ".desc"},
        "icon": {"id" if neo else "item": icon},
        "frame": node.frame,
        "show_toast": True,
        "announce_to_chat": node.frame == "challenge" and node.xp > 0,
        "hidden": False,
    }
    if node.criteria:
        criteria = {name: {"trigger": "minecraft:impossible"} for name in node.criteria}
    elif key == "root":
        unlock = [p["seed"] for p in profiles] + [
            "cvera:" + path for path in ("pollination_brush", "silk_brush", "barrel", "iron_barrel", "industrial_brewer")
        ]
        criteria = {"seed": inventory(*unlock)}
        display["background"] = (
            "minecraft:gui/advancements/backgrounds/stone"
            if modern
            else "minecraft:textures/block/oak_planks.png"
        )
    else:
        criteria = {"held": inventory(icon)}
        if key == "kitchen":
            criteria["base"] = inventory("cvera:kitchen_base")
    data = {"display": display, "criteria": criteria, "requirements": [[c] for c in criteria]}
    if node.parent:
        data["parent"] = "cvera:" + node.parent
    if node.xp:
        data["rewards"] = {"experience": node.xp}
    if node.requires:
        data["neoforge:conditions" if neo else "conditions"] = [
            dict(type=platform + ":mod_loaded", modid=node.requires)
        ]
    put(("advancement/" if neo else "advancements/") + key, data)
