"""Generate bilingual Wikiera guides, block bindings and item pages from the live catalog."""

import json
import re
from collections import defaultdict

from catalog_data import CHIPS, SOURCE, GRADES, INDUSTRIAL_FLUIDS, read, food_products, wine_grades, unique
from wiki_articles import ARTICLES, MACHINES
import breeding_book
import field_wiki
import industrial_wiki
import wine_lang

ASSETS = SOURCE.parents[1] / "assets/cvera"
LANGS = ("zh_cn", "en_us")
CATEGORIES = {
    "production": ("种植与收获", "Growing and harvesting", "grape_seeds"),
    "machines": ("机器与厨具", "Machines and appliances", "organic_chamber"),
    "materials": ("材料与容器", "Materials and containers", "meal_flask"),
    "kitchen": ("面点与备料", "Ingredients and meals", "roasted_corn"),
    "cans": ("罐头", "Canned food", "can/minecraft/golden_carrot"),
    "juice": ("果蔬汁", "Juices", "bottle/juice/cvera/grape"),
    "sauce": ("酱料", "Purées", "bottle/sauce/minecraft/apple"),
    "porridge": ("粥", "Porridge", "bowl/corn_porridge"),
    "wine": ("酿造酒与烈酒", "Wines and spirits", "bottle/wine/red_wine/young"),
    "field_guides": ("田间杂交与选育", "Field breeding", "pollination_brush"),
    "cellar_guides": ("酿造指南", "Brewing guides", "barrel"),
}
GUIDES = {"field_guides", "cellar_guides"}
MATERIALS = {
    "empty_can",
    "flax_fiber",
    "linen_strap",
    "meal_flask",
}
CRAFT = {"grape_seeds", "corn_kernels", "flax_fiber", "linen_strap", "meal_flask"}
CRAFT.update({"pollination_brush", "silk_brush", "seed_tape", "millet_grain", "pumpkin_millet_mix", "waxy_batter"})
MACHINERA = {
    "crop_breeding": ("作物架育种", "Crop stick breeding"),
    "crop_stick": ("作物架", "Crop Stick"),
    "crop_seed_bag": ("种子袋", "Seed Bag"),
    "cropnalyzer": ("作物分析器", "Cropnalyzer"),
    "crop_flax": ("机电纪元的亚麻", "Machinera flax"),
    "crop_shining": ("闪光作物", "Shining Crop"),
    "seed_sorter": ("种子分选机", "Seed Sorter"),
    "seed_producer": ("专用制种机", "Seed Producer"),
    "crop_harvester": ("作物收割机", "Crop Harvester"),
    "ethanol": ("乙醇", "Ethanol"),
    "solid_canner": ("固体装罐机", "Solid Canner"),
    "canner": ("流体/固体装罐机", "Canning Machine"),
    "fluid_bottler": ("流体装罐机", "Fluid Bottler"),
    "chemical_reaction_pool": ("化学反应池", "Chemical Reaction Pool"),
    "semifluid_generator": ("半流质发电机", "Semifluid Generator"),
    "fluid_cell": ("通用流体单元", "Universal Fluid Cell"),
    "fertilizer_slurry": ("肥浆", "Fertilizer Slurry"),
    "overclocker_upgrade": ("超频升级", "Overclocker"),
    "transformer_upgrade": ("I/O升级", "I/O Upgrade"),
    "energy_storage_upgrade": ("储能升级", "Energy Storage"),
    "redstone_inverter_upgrade": ("红石信号反转升级", "Redstone Inverter"),
    "pulling_upgrade": ("抽入升级", "Pulling"),
    "advanced_pulling_upgrade": ("高级抽入升级", "Advanced Pulling"),
    "ejector_upgrade": ("弹出升级", "Ejector"),
    "advanced_ejector_upgrade": ("高级弹出升级", "Advanced Ejector"),
    "fluid_pulling_upgrade": ("流体抽入升级", "Fluid Pulling"),
    "fluid_ejector_upgrade": ("流体弹出升级", "Fluid Ejector"),
}
MODULES = {
    "farmersdelight": ("农夫乐事", "Farmer's Delight"),
    "kaleidoscope_tavern": ("森罗酒馆", "Kaleidoscope Tavern"),
    "kaleidoscope_cookery": ("森罗厨房", "Kaleidoscope Cookery"),
}
EFFECTS = {
    "minecraft:regeneration": ("生命恢复", "Regeneration"),
    "minecraft:absorption": ("伤害吸收", "Absorption"),
    "minecraft:resistance": ("抗性提升", "Resistance"),
    "minecraft:fire_resistance": ("抗火", "Fire Resistance"),
    "minecraft:night_vision": ("夜视", "Night Vision"),
    "minecraft:poison": ("中毒", "Poison"),
    "minecraft:hunger": ("饥饿", "Hunger"),
    "farmersdelight:nourishment": ("滋养", "Nourishment"),
    "farmersdelight:comfort": ("舒适", "Comfort"),
    "kaleidoscope_cookery:sulfur": ("硫磺", "Sulfur"),
}
NEGATIVE_EFFECTS = {"minecraft:poison", "minecraft:hunger"}
BUFFS = {
    "dewberry_wine": ("游泳速度 +20%", "+20% swim speed"),
    "moon_wine": ("黑暗环境下挖掘速度 +15%", "+15% mining speed in darkness"),
    "lantern_wine": ("摔落伤害减少 20%", "20% less fall damage"),
    "sweet_wine": ("移动速度 +8%", "+8% movement speed"),
    "millet_wine": ("挖掘速度 +10%", "+10% mining speed"),
    "dewberry_ale": ("移动速度 +8%、游泳速度 +10%", "+8% movement speed and +10% swim speed"),
    "sorghum_rum": ("攻击伤害 +1、移动速度 +8%", "+1 attack damage and +8% movement speed"),
    "millet_spirit": ("挖掘速度 +15%、击退抗性 +0.05", "+15% mining speed and +0.05 knockback resistance"),
    "late_harvest_wine": ("攻击伤害 +1、击退抗性 +0.08", "+1 attack damage and +0.08 knockback resistance"),
    "aromatic_beer": ("攻击速度 +10%、移动速度 +5%", "+10% attack speed and +5% movement speed"),
    "fruit_beer": ("攻击速度 +5%、移动速度 +10%", "+5% attack speed and +10% movement speed"),
    "wheat_beer": ("攻击速度 +10%", "+10% attack speed"),
    "red_wine": ("攻击伤害 +1", "+1 attack damage"),
    "dry_cider": ("攻击速度和移动速度各 +6%", "+6% attack speed and +6% movement speed"),
    "berry_wine": ("移动速度 +10%", "+10% movement speed"),
    "rice_wine": (
        "攻击伤害 +1、击退抗性 +0.05",
        "+1 attack damage and +0.05 knockback resistance",
    ),
    "sorghum_spirit": ("攻击伤害 +2", "+2 attack damage"),
    "corn_whiskey": ("攻击速度 +15%", "+15% attack speed"),
    "brandy": (
        "攻击伤害 +1、攻击速度 +10%",
        "+1 attack damage and +10% attack speed",
    ),
    "tea_rice_wine": (
        "攻击速度 +8%、击退抗性 +0.05",
        "+8% attack speed and +0.05 knockback resistance",
    ),
    "ice_wine": (
        "攻击伤害 +1、移动速度 +8%",
        "+1 attack damage and +8% movement speed",
    ),
}
# Ingredient, bottle note and serving group. The same notes serve the in-game tasting hints.
FLAVORS = {
    "grape": ("floral", "honey_sweet"),
    "hops": ("herbal", "spicy"),
    "dewberry": ("tart", "fresh"),
    "moon_grape": ("night", "crisp"),
    "lantern_fruit": ("tropical", "nectar"),
    "golden_hops": ("citrus", "peach"),
    "sorghum": ("grain", "cellar"),
    "corn": ("milky", "caramel"),
    "honey_sorghum": ("molasses", "caramel"),
    "pearl_millet": ("rice", "nutty"),
}
PAIRINGS = {
    "floral": "fruit", "honey_sweet": "sweet", "tart": "fish", "fresh": "vegetable",
    "night": "mushroom", "crisp": "porridge", "tropical": "fruit", "nectar": "sweet",
    "herbal": "vegetable", "spicy": "meat", "citrus": "meat", "peach": "bread",
    "grain": "porridge", "cellar": "stew", "milky": "bread", "caramel": "baked",
    "molasses": "sweet", "rice": "porridge", "nutty": "grain",
    "green_citrus": "fish", "green_peach": "bread", "orange": "meat", "honey_peach": "sweet",
}
FINISHES = {
    "oak": (("bread",), ("honey_sweet", "milky")),
    "spruce": (("fish", "mushroom"), ("herbal", "crisp")),
    "birch": (("vegetable", "porridge"), ("fresh", "peach", "rice")),
    "jungle": (("fruit",), ("tropical", "nectar")),
    "acacia": (("meat",), ("grain", "molasses")),
    "dark_oak": (("stew",), ("caramel", "nutty")),
    "mangrove": (("fish",), ("tart", "citrus")),
    "cherry": (("sweet",), ("floral",)),
    "crimson": (("hot",), ("spicy", "cellar")),
    "warped": (("mushroom", "special"), ("night",)),
}
BLEND_WOOD = {note: wood for wood, (_, notes) in FINISHES.items() for note in notes}
ALE = {
    "green_citrus": ("tart", "citrus"),
    "green_peach": ("tart", "peach"),
    "orange": ("fresh", "citrus"),
    "honey_peach": ("fresh", "peach"),
}

# English ingredient names for vanilla descriptions whose IDs do not match their item names.
NAMES = {
    "minecraft:cooked_beef": "Steak",
    "minecraft:melon_slice": "Melon Slice",
    "farmersdelight:wheat_dough": "Wheat Dough",
    "farmersdelight:cooked_chicken_cuts": "Cooked Chicken Cuts",
    "farmersdelight:cooked_mutton_chops": "Cooked Mutton Chops",
    "kaleidoscope_cookery:sticky_rice_cake": "Sticky Rice Cake",
    "kaleidoscope_cookery:tea_egg": "Tea Egg",
}
INGREDIENTS = {
    "minecraft:wheat": ("小麦", "Wheat"),
    "minecraft:sweet_berries": ("甜浆果", "Sweet Berries"),
    "minecraft:apple": ("苹果", "Apple"),
    "farmersdelight:rice": ("大米", "Rice"),
    "kaleidoscope_cookery:dried_tea_leaves": ("干茶叶", "Dried Tea Leaves"),
    "kaleidoscope_tavern:ice_grape": ("冰葡萄", "Ice Grape"),
}
ZH_UNITS = {
    "minecraft:apple": "个",
    "minecraft:bread": "个",
    "minecraft:golden_apple": "个",
    "minecraft:enchanted_golden_apple": "个",
    "minecraft:cookie": "块",
    "minecraft:dried_kelp": "片",
    "minecraft:carrot": "根",
    "minecraft:potato": "个",
    "minecraft:baked_potato": "个",
    "minecraft:poisonous_potato": "个",
    "minecraft:golden_carrot": "根",
    "minecraft:chorus_fruit": "个",
    "minecraft:beetroot": "个",
    "minecraft:sweet_berries": "颗",
    "minecraft:glow_berries": "颗",
    "minecraft:cooked_beef": "块",
    "minecraft:cooked_porkchop": "块",
    "minecraft:cooked_mutton": "块",
    "minecraft:cooked_cod": "条",
    "minecraft:cooked_salmon": "条",
    "farmersdelight:cabbage": "颗",
    "farmersdelight:tomato": "个",
    "farmersdelight:onion": "个",
    "farmersdelight:tomato_sauce": "碗",
    "farmersdelight:cabbage_leaf": "片",
    "farmersdelight:sweet_berry_cookie": "块",
    "farmersdelight:melon_popsicle": "根",
    "farmersdelight:cooked_rice": "碗",
    "farmersdelight:beef_patty": "块",
    "cvera:grape": "串",
    "cvera:corn": "根",
    "cvera:roasted_corn": "根",
    "cvera:sorghum": "粒",
    "cvera:sorghum_flatbread": "块",
    "kaleidoscope_cookery:tomato": "个",
    "kaleidoscope_cookery:lettuce": "颗",
    "kaleidoscope_cookery:red_chili": "根",
    "kaleidoscope_cookery:green_chili": "根",
    "kaleidoscope_cookery:mantou": "个",
    "kaleidoscope_cookery:sticky_rice_cake": "块",
    "kaleidoscope_cookery:zongzi": "个",
    "kaleidoscope_cookery:cooked_rice": "碗",
    "kaleidoscope_cookery:cooked_pork_belly": "块",
    "farmersdelight:fried_egg": "个",
    "kaleidoscope_cookery:fried_egg": "个",
    "kaleidoscope_cookery:tea_egg": "个",
    "kaleidoscope_tavern:grape": "串",
    "kaleidoscope_tavern:ice_grape": "串",
    "kaleidoscope_tavern:green_grape": "串",
    "kaleidoscope_tavern:gold_grape": "串",
}
EN_PLURALS = {
    "minecraft:apple": "Apples",
    "minecraft:cookie": "Cookies",
    "minecraft:melon_slice": "Melon Slices",
    "minecraft:potato": "Potatoes",
    "minecraft:beetroot": "Beetroots",
    "farmersdelight:tomato": "Tomatoes",
    "farmersdelight:pumpkin_slice": "Pumpkin Slices",
    "farmersdelight:cabbage_leaf": "Cabbage Leaves",
    "farmersdelight:sweet_berry_cookie": "Sweet Berry Cookies",
    "cvera:grape": "Grapes",
    "kaleidoscope_cookery:tomato": "Tomatoes",
    "kaleidoscope_tavern:grape": "Grapes",
    "kaleidoscope_tavern:ice_grape": "Ice Grapes",
    "kaleidoscope_tavern:green_grape": "Green Grapes",
    "kaleidoscope_tavern:gold_grape": "Gold Grapes",
}
EN_PLURAL_ONLY = {
    "minecraft:sweet_berries",
    "minecraft:glow_berries",
    "farmersdelight:cooked_chicken_cuts",
    "farmersdelight:cooked_mutton_chops",
    "kaleidoscope_cookery:cooked_lamb_chops",
    "kaleidoscope_cookery:cooked_cut_small_meats",
    "kaleidoscope_cookery:dried_tea_leaves",
}
def local(key):
    return key.removeprefix("cvera:")


def entry_id(key):
    return local(key).replace("/", "_")


def paragraph(text):
    return {"type": "paragraph", "text": text}


def section(key, title, *lines):
    return dict(id=key, title=title, blocks=[paragraph(line) for line in lines if line])


class Book:
    def __init__(self, language, strings, save):
        self.lang = language
        self.i = LANGS.index(language)
        self.strings = strings
        self.save = save
        self.pages = {}
        self.groups = defaultdict(int)
        self.conditional = []
        self.foods = unique(read("foods"))
        self.effects = json.loads((SOURCE / "effects.json").read_text(encoding="utf8"))
        self.machines = unique(read("machines"))
        self.layouts = json.loads((SOURCE / "layouts.json").read_text(encoding="utf8"))
        self.drinks = unique(read("drinks"))
        self.plants = field_wiki.block_bindings()

    def t(self, cn, us):
        return (cn, us)[self.i]

    def name(self, key):
        if key.startswith("mhera:"):
            return MACHINERA[key.split(":")[1]][self.i]
        key = local(key)
        if key in INDUSTRIAL_FLUIDS:
            return self.strings["fluid.cvera." + key]
        prefix = "block" if key in self.machines else "item"
        return self.strings[prefix + ".cvera." + key.replace("/", ".")]

    def link(self, key, label=None):
        anchor = key if key.startswith("mhera:") else "cvera:" + entry_id(key)
        return f"§<link;{anchor}#overview;{label or self.name(key)}>"

    def topic(self, key, label):
        # Guide links point at stable sections, never at a language-dependent page number.
        anchor = key if ":" in key else "cvera:" + key
        if "#" not in anchor:
            anchor += "#overview"
        return f"§<link;{anchor};{label}>"

    def links(self, text):
        return re.sub(
            r"\{([a-z0-9_:/]+)(?:\|([^}]+))?\}",
            lambda m: self.link(m[1], m[2]),
            text,
        )

    def join(self, elements):
        items = list(elements)
        if not items:
            return ""
        if len(items) == 1:
            return items[0]
        if self.i == 0:
            left = "、".join(items[:-1])
            right = items[-1]
            left_plain = re.sub(r"§<link;[^;]+;([^>]+)>", r"\1", left)
            right_plain = re.sub(r"§<link;[^;]+;([^>]+)>", r"\1", right)
            pre = " " if left_plain and left_plain[-1].isascii() and left_plain[-1].isalnum() else ""
            post = " " if right_plain and right_plain[0].isascii() and right_plain[0].isalnum() else ""
            return f"{left}{pre}和{post}{right}"
        if len(items) == 2:
            return f"{items[0]} and {items[1]}"
        return f"{', '.join(items[:-1])}, and {items[-1]}"

    def duration(self, ticks):
        total_seconds = ticks // 20
        if total_seconds < 60:
            unit = "second" if total_seconds == 1 else "seconds"
            return self.t(
                f"{ticks:,} 刻（{total_seconds} 秒）",
                f"{ticks:,} ticks ({total_seconds} {unit})",
            )
        mins, secs = divmod(total_seconds, 60)
        if secs == 0:
            unit = "minute" if mins == 1 else "minutes"
            return self.t(
                f"{ticks:,} 刻（{mins} 分钟）",
                f"{ticks:,} ticks ({mins} {unit})",
            )
        min_unit = "minute" if mins == 1 else "minutes"
        sec_unit = "second" if secs == 1 else "seconds"
        return self.t(
            f"{ticks:,} 刻（{mins} 分 {secs} 秒）",
            f"{ticks:,} ticks ({mins} {min_unit} {secs} {sec_unit})",
        )

    def quantity(self, source, count):
        count = int(count)
        if self.i == 0:
            unit = ZH_UNITS.get(source, "份")
            return f"{count} {unit}{self.ingredient(source)}"
        if count == 1 and source in EN_PLURAL_ONLY:
            return f"1 portion of {self.ingredient(source)}"
        if count != 1 and source in EN_PLURALS:
            label = EN_PLURALS[source]
            display = self.link(source, label) if source.startswith("cvera:") else label
            return f"{count} {display}"
        return f"{count} {self.ingredient(source)}"

    def page(
        self, key, category, summary, sections, tags=(), craft=False, optional=False
    ):
        key = local(key)
        intro = key == "field"
        icon = "cvera:" + ("grape_seeds" if intro else key)
        title = (
            self.t("从第一株葡萄开始", "Your first vineyard")
            if intro
            else self.name(key)
        )
        bindings = [] if intro else [icon, *self.plants.get(key, ())]
        field_wiki.related(self, key, sections)
        self.cellar_links(key, sections)
        if craft:
            sections.append(
                dict(
                    id="crafting",
                    title=self.t("合成", "Crafting"),
                    blocks=[dict(type="recipe", item=icon, title=title)],
                )
            )
        self.write(entry_id(key), category, title, summary, icon, sections, tags, bindings, optional)

    def guide(self, key, category, title, summary, icon, sections, tags=()):
        if category not in GUIDES:
            raise ValueError("Unrecognized Wikiera guide category " + category)
        bindings = ["cvera:" + key] if key in INDUSTRIAL_FLUIDS else []
        self.write(key, category, title, summary, "cvera:" + local(icon), sections, tags, bindings, False)

    def write(self, identifier, category, title, summary, icon, sections, tags, bindings, optional):
        if identifier in self.pages:
            raise ValueError("Duplicate wiki article " + identifier)
        self.groups[category] += 1
        data = dict(
            id=identifier,
            category=category,
            order=100 * list(CATEGORIES).index(category) + self.groups[category],
            title=title,
            summary=summary,
            icon=icon,
            tags=list(dict.fromkeys([CATEGORIES[category][self.i], *tags])),
            item_bindings=bindings,
            sections=sections,
        )
        self.pages[identifier] = data
        folder = "entries"
        if optional:
            self.conditional.append(icon)
            folder = "conditional"
        self.save(f"{folder}/{self.lang}/{identifier}", data)

    def cellar_links(self, key, sections):
        t = self.t
        topics = {
            "brewing_guide": t("酿造指南", "Brewing guide"),
            "brewing_barrels": t("封桶与蒸馏", "Barrels and distilling"),
            "brewing_casks": t("桶香与复合香型", "Cask finishes and blends"),
            "brewing_ale": t("青露白啤合酿", "Dewberry ale co-fermentation"),
            "brewing_pairings": t("饮用与配餐", "Food pairings"),
            "brewing_alcohol": t("酒意与醒酒", "Alcohol and recovery"),
            "brewing_flavors": t("选育风味", "Breeding for flavor"),
            "brewing_industrial": t("工业酿酒与发电", "Industrial brewing and power"),
        }
        pages = {
            "field": ["brewing_guide"],
            "barrel": ["brewing_guide", "brewing_barrels", "brewing_casks"],
            "iron_barrel": ["brewing_guide", "brewing_barrels", "brewing_ale"],
            "distiller": ["brewing_barrels", "brewing_pairings"],
            "industrial_brewer": ["brewing_industrial", "industrial_fruit_wine",
                                  "industrial_grain_wine", "industrial_molasses_wine"],
            "rectifier": ["brewing_industrial", "industrial_spirit"],
            "bottle/juice/cvera/dewberry": ["brewing_alcohol"],
            "bottle/juice/cvera/dewberry_punch": ["brewing_alcohol"],
        }.get(key, [])
        if key.startswith("bottle/wine/"):
            pages = ["brewing_pairings", "brewing_alcohol"]
            if "/dewberry_ale/" in key:
                pages.insert(0, "brewing_ale")
        elif key.startswith("bottle/mash/"):
            pages = ["brewing_barrels", "brewing_flavors"]
        elif key.endswith("_chips"):
            wood = key.removeprefix("toasted_").removesuffix("_chips")
            target = "brewing_casks#wood_" + wood
            topics[target] = wine_lang.WOODS[wood][self.i]
            pages = [target, "brewing_casks", "brewing_flavors"]
        if pages:
            links = [self.topic(k, topics[k] if k in topics else self.strings["fluid.cvera." + k])
                     for k in pages]
            sections[0]["blocks"].append(paragraph(" · ".join(links)))

    def basics(self):
        crops = {c[k] for c in read("crops") for k in ("seed", "produce")}
        crops.update({"pollination_brush", "silk_brush", "seed_tape", "hanging_lantern_fruit"})
        for key, versions in (ARTICLES | breeding_book.ARTICLES).items():
            summary, *lines = versions[self.i]
            if key in breeding_book.NOTES:
                lines.append(breeding_book.NOTES[key][self.i])
            category = (
                "production"
                if key in crops or key == "field"
                else "materials"
                if key in MATERIALS
                else "kitchen"
            )
            heading = {
                "production": ("种植与收获", "Growing and harvesting"),
                "materials": ("获取与使用", "Obtaining and using"),
                "kitchen": ("制作方法", "Preparation"),
            }[category]
            blocks = [section("overview", heading[self.i], *map(self.links, lines))]
            self.page(key, category, summary, blocks, craft=key in CRAFT)

    def equipment(self):
        for key, row in self.machines.items():
            summary, *lines = MACHINES[key][self.i]
            if key in breeding_book.NOTES:
                lines.append(breeding_book.NOTES[key][self.i])
            blocks = [
                section(
                    "overview", self.t("使用方法", "Operation"), *map(self.links, lines)
                )
            ]
            supply = row["supply"]
            if supply == "PASSIVE":
                blocks.append(
                    section("journal", self.t("酿酒手册", "Cellar journal"), self.t(
                        "主手拿普通书右击酒桶，查阅酿酒手册。再次右击翻到下一页，潜行右击返回上一页。取酒或饮用时可记录风味。",
                        "Use a regular book in your main hand on the barrel to read your cellar journal. Use it again to turn the page, or sneak and use it to go back. Collecting or drinking a bottle records its flavor.",
                    ))
                )
                note = self.t(
                    "酿酒发酵不需要用电，酒桶也没有电池槽和升级槽。",
                    "Fermentation uses no electricity, and barrels have no battery or upgrade slots.",
                )
                blocks.append(
                    section("power", self.t("供电与升级", "Power and upgrades"), note)
                )
            else:
                draw = int(row["fe_per_tick"])
                if supply == "APPLIANCE":
                    limit = self.t(
                        f"这台厨具由下方的供电底座供电，基础功耗为 {draw} FE/t。",
                        f"The base below powers this appliance at {draw} FE/t before upgrades.",
                    )
                    upgrades = self.t(
                        "厨具本体不能直接接线，电池和各类升级都要装在下方的{kitchen_base}里。",
                        "Install cables, batteries, and upgrades on the {kitchen_base} underneath.",
                    )
                else:
                    if key == "organic_chamber":
                        limit = self.t(
                            "耗电随样本种类和产量变化。普通葡萄耗电 64 FE/t，增效后为 192 FE/t。输入上限为基础功耗的 64 倍，最低 4,096 FE/t。",
                            "Power draw depends on the sample and yield. Grapes cost 64 FE/t normally and 192 FE/t when boosted. The input limit is 64 times the base draw, with a minimum of 4,096 FE/t.",
                        )
                    elif draw:
                        limit = self.t(
                            f"基础功耗 {draw} FE/t，输入上限 {max(4096, draw * 64):,} FE/t。",
                            f"Base draw is {draw} FE/t. The input limit is {max(4096, draw * 64):,} FE/t.",
                        )
                    else:
                        limit = self.t(
                            "底座自带 32,000 FE 储备，顶面不接线。底座本身不耗电，功耗取决于正上方的厨具。",
                            "The base stores 32,000 FE and accepts power on any face except the top. The base itself draws no power; consumption depends on the appliance placed above it.",
                        )
                    gauges = {g["role"] for g in self.layouts[key]["gauges"]}
                    has_fluid_in = bool(
                        gauges & {"water", "booster", "finished_wine"}
                    )
                    has_fluid_out = bool(
                        gauges & {"juice", "sauce", "porridge", "industrial_wine", "ethanol"}
                    )
                    core_cn = (
                        "四个升级槽支持{mhera:overclocker_upgrade}和 {mhera:transformer_upgrade}，"
                        "也可以安装{mhera:energy_storage_upgrade}或{mhera:redstone_inverter_upgrade}。"
                        "每片 I/O升级会把输入上限提高至原来的 4 倍（最多 4 片），储能升级每片增加 40,000 FE。"
                    )
                    core_en = (
                        "The four upgrade slots accept {mhera:overclocker_upgrade}, "
                        "{mhera:transformer_upgrade}, {mhera:energy_storage_upgrade}, "
                        "and {mhera:redstone_inverter_upgrade}. Each I/O Upgrade multiplies the input limit by 4 (up to four), and each Energy Storage upgrade adds 40,000 FE."
                    )
                    item_cn = (
                        "做自动化时兼容物品抽入（{mhera:pulling_upgrade}、{mhera:advanced_pulling_upgrade}）"
                        "与弹出（{mhera:ejector_upgrade}、{mhera:advanced_ejector_upgrade}）"
                    )
                    item_en = (
                        "For automation, you can install item transfer upgrades "
                        "({mhera:pulling_upgrade}, {mhera:advanced_pulling_upgrade}, "
                        "{mhera:ejector_upgrade}, and {mhera:advanced_ejector_upgrade})"
                    )
                    if has_fluid_in and has_fluid_out:
                        upgrades = self.t(
                            core_cn
                            + item_cn
                            + "，流体接口还可以安装{mhera:fluid_pulling_upgrade}和{mhera:fluid_ejector_upgrade}。",
                            core_en
                            + " "
                            + item_en
                            + ", plus {mhera:fluid_pulling_upgrade} and {mhera:fluid_ejector_upgrade}.",
                        )
                    elif has_fluid_in:
                        upgrades = self.t(
                            core_cn
                            + item_cn
                            + "，输入流体时还可以安装{mhera:fluid_pulling_upgrade}。",
                            core_en
                            + " "
                            + item_en
                            + " along with {mhera:fluid_pulling_upgrade}.",
                        )
                    elif has_fluid_out:
                        upgrades = self.t(
                            core_cn
                            + item_cn
                            + "，输出流体时还可以安装{mhera:fluid_ejector_upgrade}。",
                            core_en
                            + " "
                            + item_en
                            + " along with {mhera:fluid_ejector_upgrade}.",
                        )
                    else:
                        upgrades = self.t(
                            core_cn + item_cn + "。",
                            core_en
                            + " For item automation, you can install {mhera:pulling_upgrade}, "
                            "{mhera:advanced_pulling_upgrade}, {mhera:ejector_upgrade}, "
                            "and {mhera:advanced_ejector_upgrade}.",
                        )
                blocks.append(
                    section(
                        "power",
                        self.t("供电与升级", "Power and upgrades"),
                        limit,
                        self.links(upgrades),
                    )
                )
            self.page(key, "machines", summary, blocks, craft=True)

    def ingredient(self, source):
        if source.startswith("cvera:"):
            return self.link(source)
        if source in INGREDIENTS:
            return INGREDIENTS[source][self.i]
        row = self.foods[source]
        return self.t(
            row["zh"], NAMES.get(source, source.split(":")[1].replace("_", " ").title())
        )

    def effect_label(self, entry):
        name = EFFECTS[entry["effect"]][self.i]
        if entry["amplifier"]:
            name += " " + ("I", "II", "III", "IV")[entry["amplifier"]]
        return name

    def effects_for(self, key, verb="eat"):
        entries = self.effects.get(key, [])
        if not entries:
            return ""
        act_zh = "饮用" if verb == "drink" else "食用"
        direct_zh = "喝下去" if verb == "drink" else "吃下去"
        gerund_en = "Drinking" if verb == "drink" else "Eating"
        gerund_low_en = gerund_en.lower()

        lines = []
        guaranteed = []
        versioned = []
        for e in entries:
            action = e.get("handler")
            if action == "cvera:extinguish":
                lines.append(
                    self.t(
                        f"如果你正着火，{direct_zh}会立刻把身上的火扑灭。",
                        f"If you are on fire, {gerund_low_en} this puts the flames out right away.",
                    )
                )
            elif action == "cvera:chorus_teleport":
                lines.append(
                    self.t(
                        f"{act_zh}后会随机把你传送到附近位置，并与紫颂果共享 1 秒冷却时间。",
                        f"{gerund_en} this randomly teleports you nearby and shares a 1-second cooldown with chorus fruit.",
                    )
                )
            elif action == "cvera:magic_damage":
                n = e["amount"]
                lines.append(
                    self.t(
                        f"{direct_zh}会让你立刻受到 {n} 点魔法伤害，{act_zh}前留意血量。",
                        f"{gerund_en} this deals {n} magic damage right away, so watch your health.",
                    )
                )
            elif e.get("versions"):
                versioned.append(e)
            elif e["percent"] < 100:
                name = self.effect_label(e)
                duration = e["ticks"] // 20
                chance = e["percent"]
                negative = e["effect"] in NEGATIVE_EFFECTS
                lines.append(
                    self.t(
                        f"{act_zh}后有 {chance}% 的概率{'触发' if negative else '获得'} {duration} 秒{name}效果。",
                        f"{gerund_en} this has a {chance}% chance to {'inflict' if negative else 'grant'} {name} for {duration} seconds.",
                    )
                )
            else:
                guaranteed.append(e)

        if guaranteed:
            if len(guaranteed) == 1:
                e = guaranteed[0]
                name = self.effect_label(e)
                duration = e["ticks"] // 20
                lines.append(
                    self.t(
                        f"{act_zh}后会获得 {duration} 秒{name}效果。",
                        f"{gerund_en} this grants {name} for {duration} seconds.",
                    )
                )
            elif len(guaranteed) == 2:
                parts_zh = [
                    f"{e['ticks'] // 20} 秒{self.effect_label(e)}" for e in guaranteed
                ]
                parts_en = [
                    f"{self.effect_label(e)} for {e['ticks'] // 20} seconds"
                    for e in guaranteed
                ]
                lines.append(
                    self.t(
                        f"{act_zh}后会获得 {self.join(parts_zh)}效果。",
                        f"{gerund_en} this grants {self.join(parts_en)}.",
                    )
                )
            else:
                first_zh = [
                    f"{e['ticks'] // 20} 秒{self.effect_label(e)}"
                    for e in guaranteed[:2]
                ]
                rest_zh = [
                    f"{e['ticks'] // 20} 秒{self.effect_label(e)}"
                    for e in guaranteed[2:]
                ]
                first_en = [
                    f"{self.effect_label(e)} for {e['ticks'] // 20} seconds"
                    for e in guaranteed[:2]
                ]
                rest_en = [
                    f"{self.effect_label(e)} for {e['ticks'] // 20} seconds"
                    for e in guaranteed[2:]
                ]
                lines.append(
                    self.t(
                        f"{act_zh}后会获得 {self.join(first_zh)}，同时附加 {self.join(rest_zh)}效果。",
                        f"{gerund_en} this grants {self.join(first_en)}, along with {self.join(rest_en)}.",
                    )
                )

        if versioned:
            clauses_zh = []
            clauses_en = []
            for idx, e in enumerate(versioned):
                vers = self.join(e["versions"])
                name = self.effect_label(e)
                duration = e["ticks"] // 20
                if idx == 0:
                    clauses_zh.append(
                        f"在 {vers} 中{act_zh}会获得 {duration} 秒{name}效果"
                    )
                    clauses_en.append(
                        f"In {vers}, {gerund_low_en} this grants {name} for {duration} seconds"
                    )
                else:
                    clauses_zh.append(f"在 {vers} 中则会获得 {duration} 秒{name}效果")
                    clauses_en.append(
                        f"while in {vers} it grants {name} for {duration} seconds"
                    )
            lines.append(
                self.t("，".join(clauses_zh) + "。", ", ".join(clauses_en) + ".")
            )

        return self.t("", " ").join(lines)

    def related(self, source, current):
        if not source:
            return ""
        links = [self.link(k) for k in self.alternatives[source] if k != current]
        if not links:
            return ""
        others = self.join(links)
        return self.t(
            f"用同一种原料还可以制作{others}。",
            f"The same ingredient can also be turned into {others}.",
        )

    def supplier(self, key):
        return MODULES.get(key.split(":")[0], ("", ""))[self.i]

    def can_loot_note(self, source):
        if source == "minecraft:enchanted_golden_apple":
            return self.t(
                "这种罐头有极低概率直接出现在地牢、废弃矿井或沙漠神殿的战利品箱里，林地府邸和废弃传送门，以及猪灵堡垒宝藏室和远古城市的箱子里也一样。",
                "You also have a very small chance to find this can directly in dungeon, mineshaft, and desert pyramid chests, as well as in woodland mansions, ruined portals, bastion treasure rooms, and ancient cities.",
            )
        if source in (
            "minecraft:chorus_fruit",
            "kaleidoscope_cookery:chorus_fruit_skewer",
            "kaleidoscope_cookery:candied_chorus_fruit_skewer",
        ):
            return self.t(
                "探索末地城和要塞的战利品箱时也有机会直接找到它。",
                "You can also find this can in end city and stronghold loot chests.",
            )
        if source in (
            "minecraft:golden_apple",
            "minecraft:golden_carrot",
            "kaleidoscope_tavern:gold_grape",
        ):
            return self.t(
                "地牢、神殿和要塞的战利品箱里也有机会直接找到它，沉船宝藏和埋藏的宝藏，以及下界遗迹、远古城市和末地城等箱子里也一样。",
                "You can also find this can in dungeon, temple, and stronghold loot chests, as well as in treasure, Nether, ancient city, and end city chests.",
            )
        if source == "minecraft:poisonous_potato":
            return self.t(
                "沉船补给箱和废弃矿井里偶尔也能翻到它，地牢和林地府邸的箱子里同样如此。",
                "It also turns up occasionally in shipwreck supply and mineshaft chests, as well as in dungeons and woodland mansions.",
            )
        if source in (
            "minecraft:dried_kelp",
            "minecraft:cooked_cod",
            "minecraft:cooked_salmon",
            "farmersdelight:cooked_cod_slice",
            "farmersdelight:cooked_salmon_slice",
        ):
            return self.t(
                "村庄渔夫小屋和沉船的战利品箱里也有机会直接开出它，海底废墟和埋藏的宝藏等箱子里同样如此。",
                "You can also find this can in village fisher and shipwreck chests, as well as in ocean ruins and buried treasure.",
            )
        if source == "kaleidoscope_tavern:ice_grape":
            return self.t(
                "雪屋、雪原和针叶林村庄的箱子里也有机会直接开出它，远古城市冰窖和海底废墟等箱子里同样如此。",
                "You can also find this can in igloo, snowy village, and taiga village chests, as well as in ancient city ice boxes and ocean ruins.",
            )
        return self.t(
            "除了自己加工，村庄、沉船和地牢的战利品箱里也有机会直接找到它，矿井、神殿和各类遗迹的箱子里同样如此。",
            "Besides canning it yourself, you can also find this can in village, shipwreck, and dungeon loot chests, as well as in mineshafts, temples, and ruins.",
        )

    def canned(self, row):
        source = row["source"]
        food = self.foods[source]
        module = self.supplier(source)
        hunger = food["hunger"]
        sat = f"{(float(food['saturation']) or 0.6):g}"
        summary = self.t(
            f"食用后恢复 {hunger} 点饱食度和 {sat} 点饱和度，饱食度已满时也能吃。",
            f"Restores {hunger} hunger and {sat} saturation, and can still be eaten at full hunger.",
        )
        qty = self.quantity(source, 1)
        prep = self.t(
            f"把 {qty}和 1 个{{empty_can}}放进{{mhera:solid_canner}}就能装成罐头，也可以在{{mhera:canner}}里切到固体装罐模式来封装。",
            f"Put {qty} and 1 {{empty_can}} into a {{mhera:solid_canner}}, or use solid canning mode in a {{mhera:canner}}, to seal this can.",
        )
        loot = self.can_loot_note(source)
        returned = {
            "minecraft:bowl": ("和原料原本带的碗", " and the original bowl"),
            "minecraft:stick": ("和原料原本带的木棍", " and the original stick"),
            "": ("", ""),
        }[food["return_item"]][self.i]
        effect_entries = self.effects.get(source, [])
        effect = self.effects_for(source, verb="eat")
        harmful = bool(effect_entries) and all(
            e.get("handler") == "cvera:magic_damage"
            or e.get("effect") in NEGATIVE_EFFECTS
            for e in effect_entries
        )
        multi = sum(1 for e in effect_entries if not e.get("versions")) > 1
        if harmful:
            use = self.t(
                f"即使饱食度已经满到 20 也能吃下去补足饱和度，不过上面的负面影响同样会生效。吃完后会退回{{empty_can}}{returned}。",
                f"You can eat this even at full hunger to top up saturation, though its drawback still applies. Finishing it returns the {{empty_can}}{returned}.",
            )
        elif effect:
            use = self.t(
                f"即使饱食度已经满到 20 也能吃下去，方便补足饱和度或触发上面的效果。吃完后会退回{{empty_can}}{returned}。",
                f"You can eat this even at full hunger to top up saturation or trigger {'its effects' if multi else 'its effect'}. Finishing it returns the {{empty_can}}{returned}.",
            )
        else:
            use = self.t(
                f"即使饱食度已经满到 20 也能吃下去，方便把饱和度补满。吃完后会退回{{empty_can}}{returned}。",
                f"You can eat this even at full hunger to top up your saturation. Finishing it returns the {{empty_can}}{returned}.",
            )
        self.page(
            row["id"],
            "cans",
            summary,
            [
                section(
                    "overview",
                    self.t("装罐", "Canning"),
                    self.links(prep),
                    loot,
                    self.related(source, row["id"]),
                ),
                section("food", self.t("食用", "Eating"), effect, self.links(use)),
            ],
            tags=filter(None, [self.ingredient_name(source), module]),
            optional=bool(module),
        )

    def ingredient_name(self, source):
        if source.startswith("cvera:"):
            return self.name(source)
        return self.ingredient(source)

    def liquid(self, row):
        source = row["source"]
        key = row["package"]
        kind = row["type"]
        hunger = row["hunger"]
        sat = f"{float(row['saturation']):g}"
        module = self.supplier(source or row["id"])
        tags = [module]
        count = row["count"]
        amount = row["output_mb"]
        water = row["water"]
        side = ""
        machine = None
        if kind == "porridge":
            machine = "porridge_cooker"
            qty = self.quantity(source, count)
            source_text = self.ingredient_name(source)
            summary = self.t(
                f"每碗 250 mB，喝完恢复 {hunger} 点饱食度和 {sat} 点饱和度。",
                f"Each 250 mB bowl restores {hunger} hunger and {sat} saturation.",
            )
            prep = self.t(
                f"在{{porridge_cooker}}里放入 {qty}并通入 {water} mB 水，就能煮出 {amount} mB 粥。拿空碗右键出液面，每次可以盛出 250 mB。",
                f"Cook {qty} with {water} mB of water in a {{porridge_cooker}} to make {amount} mB of porridge. Right-click the fluid outlet with an empty bowl to scoop out 250 mB.",
            )
            if source == "farmersdelight:rice":
                side = self.t(
                    "森罗厨房的大米也能煮出这种大米粥，但同一锅里的两份大米必须来自同一个模组。",
                    "Rice from Kaleidoscope Cookery works here too, as long as both portions in the batch come from the same mod.",
                )
            use = self.t(
                "喝完会退回空碗。不想占背包格子的话，也可以用管道把粥直接灌进{meal_flask}。",
                "Eating a bowl returns the empty bowl. You can also pipe the porridge into a {meal_flask} to carry it with you.",
            )
            effect = self.t(
                "如果安装了农夫乐事，喝完还会获得 30 秒舒适效果。",
                "When Farmer's Delight is installed, eating a bowl also grants Comfort for 30 seconds.",
            )
            tags += [source_text, self.name("porridge_cooker")]
        else:
            is_juice = kind == "juice"
            verb_zh = "饮用" if is_juice else "食用"
            summary = self.t(
                f"每瓶 250 mB，{verb_zh}后恢复 {hunger} 点饱食度和 {sat} 点饱和度。",
                f"Each 250 mB bottle restores {hunger} hunger and {sat} saturation.",
            )
            if source:
                qty = self.quantity(source, count)
                fluid_zh = row["zh"]
                machine = "juicer" if is_juice else "food_processor"
                process = self.link(machine)
                if is_juice and water:
                    prep = self.t(
                        f"把 {qty}放进{process}，再通入 {water} mB 水，就能榨出 {amount} mB {fluid_zh}，正好够装一瓶。",
                        f"Load {qty} and {water} mB of water into a {process} to press {amount} mB of juice, enough for one bottle.",
                    )
                elif is_juice:
                    prep = self.t(
                        f"把 {qty}放进{process}就能榨出 {amount} mB {fluid_zh}，正好够装一瓶，不需要加水。",
                        f"Load {qty} into a {process} to press {amount} mB of juice, enough for one bottle, with no water needed.",
                    )
                else:
                    prep = self.t(
                        f"把{process}切到“制酱”模式，放入 {qty}就能打出 {amount} mB {fluid_zh}，正好够装一瓶。",
                        f"Set a {process} to Purée mode and load {qty} to make {amount} mB of purée, enough for one bottle.",
                    )
                remainder = self.foods[source]["return_item"]
                if remainder:
                    shell = {
                        "minecraft:bowl": ("碗", "bowl"),
                        "minecraft:stick": ("木棍", "stick"),
                    }[remainder][self.i]
                    side = self.t(
                        f"原料自带的{shell}会在加工后退到余物格，记得留出空位。",
                        f"The original {shell} goes to the remainder slot when processing finishes, so leave space for it.",
                    )
                tags += [self.ingredient_name(source), self.name(machine)]
            elif row["id"] == "cvera:juice/cvera/dewberry_punch":
                prep = self.t(
                    "把 250 mB {bottle/juice/cvera/dewberry|青露果汁}和一份{sorghum_syrup}送入{mhera:chemical_reaction_pool}，4 秒后得到 250 mB 蜜露果饮，共消耗 1,280 FE。",
                    "Mix 250 mB of {bottle/juice/cvera/dewberry|dewberry juice} and one portion of {sorghum_syrup} in a {mhera:chemical_reaction_pool}. A batch yields 250 mB in 4 seconds and costs 1,280 FE.",
                )
                tags.append(self.name("sorghum_syrup"))
            else:
                berry = "glow_berries" if "glow_berries" in key else "sweet_berries"
                fruit = (
                    self.t("发光浆果", "Glow Berry")
                    if berry == "glow_berries"
                    else self.t("甜浆果", "Sweet Berry")
                )
                prep = self.t(
                    f"这种果汁由森罗酒馆产出，把它的{fruit}汁原液通过管道或容器送到灌装设备即可装瓶。用农厨纪元的榨汁机榨原版浆果得到的是{{bottle/juice/minecraft/{berry}}}，这两种汁液属于不同流体，需要分开存放。",
                    f"This juice comes from Kaleidoscope Tavern. Pipe or transfer its {fruit} Juice to a bottling machine to fill bottles. Pressing vanilla berries in Cultivera's juicer produces {{bottle/juice/minecraft/{berry}}} instead, so keep the two fluids in separate tanks.",
                )
                tags.append(fruit)
            use = self.t(
                f"把原液送进{{mhera:fluid_bottler}}（或{{mhera:canner}}的灌装模式）即可灌装到玻璃瓶里，{'喝完' if is_juice else '食用后'}会退回空玻璃瓶。也可以直接灌进{{meal_flask}}随身携带。",
                f"Use a {{mhera:fluid_bottler}} or the filling mode of a {{mhera:canner}} to bottle the liquid; {'drinking' if is_juice else 'finishing'} it returns the empty glass bottle. You can also load the liquid into a {{meal_flask}}.",
            )
            effect = self.effects_for(source, verb="drink" if is_juice else "eat")
        extras = {
            "cvera:juice/cvera/dewberry_punch": (
                "饮用后每 10 秒消退 1 点酒意。再喝酒或完全清醒后，消退速度恢复正常。",
                "After drinking this punch, you lose one alcohol point every 10 seconds until you sober up or have another alcoholic drink.",
            ),
            "cvera:juice/cvera/grape": (
                "改用一串{juicy_grape}也能榨出一瓶葡萄汁。",
                "One bunch of {juicy_grape} gives the same amount of juice.",
            ),
            "cvera:juice/cvera/honey_sorghum": (
                "将 500 mB 甜汁送到{mhera:chemical_reaction_pool}，可熬成一份{sorghum_syrup}。",
                "Cook 500 mB of juice in a {mhera:chemical_reaction_pool} to make {sorghum_syrup}.",
            ),
            "cvera:juice/cvera/dewberry": (
                "饮用后每 15 秒消退 1 点酒意。加入一份{sorghum_syrup}，在{mhera:chemical_reaction_pool}调成{bottle/juice/cvera/dewberry_punch}。",
                "This drink reduces alcohol by one point every 15 seconds. Add one portion of {sorghum_syrup} in a {mhera:chemical_reaction_pool} for {bottle/juice/cvera/dewberry_punch}.",
            ),
            "cvera:sauce/cvera/grape": (
                "装有农夫乐事时，把 250 mB 葡萄酱和 2 份面团送进{mhera:chemical_reaction_pool}，就能做出 2 个{grape_roll_dough}。",
                "With Farmer's Delight installed, combine 250 mB of this purée with 2 wheat dough in a {mhera:chemical_reaction_pool} to make 2 portions of {grape_roll_dough}.",
            ),
            "cvera:sauce/minecraft/cooked_beef": (
                "装有农夫乐事时，把 250 mB 牛肉酱、1 根{corn}和 1 份面团送进{mhera:chemical_reaction_pool}，就能拌出 2 份{corn_beef_patty_mix}。",
                "With Farmer's Delight installed, combine 250 mB of this purée with 1 {corn} and 1 wheat dough in a {mhera:chemical_reaction_pool} to make 2 portions of {corn_beef_patty_mix}.",
            ),
            "cvera:juice/farmersdelight/tomato": (
                "把 250 mB 番茄汁、1 份生意面和 1 个洋葱送进{mhera:chemical_reaction_pool}，就能配出 1 份{tomato_noodle_mix}。",
                "Combine 250 mB of this juice with 1 raw pasta and 1 onion in a {mhera:chemical_reaction_pool} to make 1 portion of {tomato_noodle_mix}.",
            ),
            "cvera:sauce/farmersdelight/tomato": (
                "把 250 mB 鲜番茄酱和 1 只空碗送进{mhera:chemical_reaction_pool}，可以直接盛成 1 碗农夫乐事番茄酱。",
                "Combine 250 mB of this purée with 1 empty bowl in a {mhera:chemical_reaction_pool} to make 1 bowl of Farmer's Delight tomato sauce.",
            ),
        }
        detail = extras.get(row["id"], ("", ""))[self.i]
        cost = ""
        if machine:
            spec = self.machines[machine]
            ticks = int(spec["ticks"])
            fe = ticks * int(spec["fe_per_tick"])
            dur = self.duration(ticks)
            cost = self.t(
                f"不装升级时，每批耗时 {dur}，共消耗 {fe:,} FE。",
                f"Without upgrades, each batch takes {dur} and uses {fe:,} FE.",
            )
        blocks = [
            section(
                "overview",
                self.t("制作方法", "Preparation"),
                self.links(prep),
                side,
                cost,
            ),
            section("food", self.t("分装与食用", "Serving"), self.links(use), effect),
        ]
        alternatives = self.related(source, key) if kind != "porridge" else ""
        if detail or alternatives:
            blocks.append(
                section(
                    "uses",
                    self.t("相关加工", "Related recipes"),
                    self.links(detail),
                    alternatives,
                )
            )
        self.page(
            key, kind, summary, blocks, tags=filter(None, tags), optional=bool(module)
        )

    def chips(self):
        for wood in CHIPS:
            raw, toasted = wood + "_chips", "toasted_" + wood + "_chips"
            finish = wine_lang.WOODS[wood][self.i]
            meals, notes = FINISHES[wood]
            pairing = self.join(wine_lang.MEALS[k][self.i] for k in meals)
            source = self.t("菌柄", "stem") if wood in {"warped", "crimson"} else self.t("原木", "log")
            obtain = self.t(
                f"把一根对应的{source}放入合成栏，可以得到 8 份木片。放进熔炉或烟熏炉烘烤，得到{self.link(toasted)}。",
                f"Craft a matching {source} into eight portions of chips. Toast the chips in a furnace or smoker to make {self.link(toasted)}.",
            )
            if wood == "cherry":
                obtain += self.t("在 1.19.2 版中，改用一份{birch_chips}和一朵粉红色郁金香合成一份樱花木片。", " On 1.19.2, combine one portion of {birch_chips} with a pink tulip to make one portion of cherry chips.")
            self.page(raw, "materials", self.t("烘烤后用来给酒添香。", "Toast these chips to finish a batch of wine or beer."),
                      [section("overview", self.t("制取木片", "Preparing chips"), self.links(obtain))], craft=True)
            summary = self.t(f"佳品及以上的酒带有{finish}，还可搭配{pairing}。", f"Adds a {finish.lower()} finish at Premium or Reserve grade. Also pairs with {pairing.lower()}.")
            method = self.t(
                f"在熔炉或烟熏炉里烘烤{self.link(raw)}。封桶前每批放一份，酿到佳品时可尝到桶香。酿到典藏时，下列原料风味还能形成复合香型。",
                f"Toast {self.link(raw)} in a furnace or smoker. Add one portion per batch before sealing. The finish develops at Premium grade. At Reserve, the following flavors form blends.",
            )
            combinations = []
            for note in notes:
                flavor = wine_lang.NOTES[note][self.i]
                name, effect = (wine_lang.BLENDS[note][k + self.i] for k in (0, 2))
                origins = self.join(self.link(k) for k, pair in FLAVORS.items() if note in pair)
                combinations.append(self.t(
                    f"{origins}的{flavor}可形成{name}。{effect}。",
                    f"{flavor} notes from {origins} produce {name}. {effect}.",
                ).replace("%%", "%"))
            self.page(toasted, "materials", summary, [
                section("overview", self.t("桶香与配餐", "Barrel finish and pairings"), method),
                section("blends", self.t("典藏组合", "Reserve blends"), *combinations)
            ], tags=[finish, *(wine_lang.BLENDS[note][self.i] for note in notes)])

    def tasting(self, drink_id, ingredients):
        notes = ()
        if drink_id == "dewberry_ale":
            notes = tuple(ALE)
        else:
            for name, _ in ingredients:
                crop = local(name)
                crop = {"late_grape": "grape", "aromatic_hops": "hops"}.get(crop, crop)
                if crop in FLAVORS:
                    notes = FLAVORS[crop]
                    break
        for note in notes:
            name, effect = (wine_lang.NOTES[note][k + self.i] for k in (0, 2))
            meal = wine_lang.MEALS[PAIRINGS[note]][self.i]
            if note in ALE:
                a, b = [wine_lang.NOTES[k][self.i] for k in ALE[note]]
                heading = self.t(f"{a}青露果配{b}金香穗，酿出{name}风味。", f"{a} dewberries and {b.lower()} golden hops yield {name.lower()} notes. ")
            else:
                heading = self.t(f"{name}风味可配{self.link('toasted_' + BLEND_WOOD[note] + '_chips')}酿成典藏复合香型。",
                                 f"For a Reserve blend, pair {name.lower()} notes with {self.link('toasted_' + BLEND_WOOD[note] + '_chips')}. ")
            yield (heading + effect + self.t(f"，推荐搭配{meal}。", f". Pairs with {meal.lower()}.")).replace("%%", "%")

    def wine(self, row):
        key = row["bottle"]
        drink_id, grade = key.split("/")[-2:]
        drink = self.drinks[drink_id]
        module = self.supplier(drink["requires"])
        route = drink["route"]
        n = next(i for i, g in enumerate(GRADES, 1) if g[0] == grade)
        grade_name = GRADES[n - 1][1 + self.i]
        seconds = row["buff_ticks"] // 20
        benefit = BUFFS[drink_id][self.i]
        summary = self.t(f"饮用后获得{benefit}，持续 {seconds} 秒。", f"Drinking this grants {benefit} for {seconds} seconds.")
        input_row = self.drinks[route] if route not in ("ferment", "mash") else drink
        ingredients = [part.split("@") for part in input_row["ingredients"].split()]
        ing_text = self.join([self.quantity(raw, count) for raw, count in ingredients])
        wood_dur = self.duration(int(self.machines["barrel"]["ticks"]) * n)
        iron_dur = self.duration(int(self.machines["iron_barrel"]["ticks"]) * n)
        rounds = self.t(f"{n} 轮", f"{n} round" if n == 1 else f"{n} rounds")
        process = self.t(
            f"每批投入 {ing_text}，并配 4 个空玻璃瓶和 1,000 mB 水。目标品质选“{grade_name}”，共酿 {rounds}。用{{barrel}}需要 {wood_dur}，用{{iron_barrel}}需要 {iron_dur}。",
            f"Use {ing_text}, 4 empty glass bottles and 1,000 mB of water per batch. Set the grade to {grade_name} and ferment for {rounds}. A {{barrel}} takes {wood_dur}. An {{iron_barrel}} takes {iron_dur}.",
        )
        if route == "ferment":
            output = self.t("达到目标品质后自动装成 4 瓶。", "The barrel fills four bottles at the selected grade.")
            target = next((r["id"] for r in self.drinks.values() if r["route"] == drink_id), "")
            if target:
                link = self.link(f"bottle/wine/{target}/{grade}")
                output += self.t(
                    f"也可把 4 瓶一起送进{{distiller}}，得到 2 瓶{link}和 2 个空玻璃瓶。",
                    f" Send all four to a {{distiller}} for two bottles of {link} and two empty glass bottles.",
                )
        else:
            base = f"bottle/mash/{drink_id}/{grade}" if route == "mash" else f"bottle/wine/{route}/{grade}"
            output = self.t(
                f"把 4 瓶{self.link(base)}送进{{distiller}}，得到 2 瓶烈酒和 2 个空玻璃瓶。四瓶原料的品质、风味和工艺必须完全相同，蒸馏时都会保留。",
                f"Distill four bottles of {self.link(base)} in the {{distiller}} for two bottles of spirits and two empty glass bottles. Grade, flavor and finish must match and carry over.",
            )
        if drink_id == "sorghum_spirit":
            process += self.t(
                "每批也可以改用 3 份{brewing_sorghum}。两种高粱不能混用，用水量和产出的酒醪都相同。",
                " You can also replace the ordinary grain with three portions of {brewing_sorghum}. Keep the two types separate. Both recipes use the same amount of water and produce the same mash.",
            )
        if drink_id in ("tea_rice_wine", "rice_wine"):
            module = module or MODULES["farmersdelight"][self.i]
            process += self.t(
                "农夫乐事和森罗厨房的大米都能用，但同一批里只能用同一个模组的大米。",
                " Rice from either Farmer's Delight or Kaleidoscope Cookery works, as long as each batch uses only one mod's rice.",
            )
        if drink_id == "corn_whiskey":
            process += self.t(
                "也可改用 4 份{waxy_corn}或 4 份{popping_corn}。同一批只用一种玉米，风味随酒醪保留到蒸馏后。",
                " You can also use four portions of {waxy_corn} or {popping_corn}. Use one variety per batch. Its flavor survives distillation.",
            )
        if input_row["id"] == "red_wine":
            process += self.t(
                "也可改用 4 份{juicy_grape}或森罗酒馆的普通葡萄。同一批只用一种葡萄。",
                " Four portions of {juicy_grape} or regular grapes from Kaleidoscope Tavern also work. Use one variety per batch.",
            )
        if route == "mash":
            self.page(base, "wine", self.t("不可直接饮用，四瓶酒醪可蒸馏成两瓶烈酒。", "Undrinkable mash. Four bottles yield two bottles of spirits."),
                      [section("overview", self.t("酿造与蒸馏", "Brewing and distilling"),
                               self.links(process),
                               self.links(self.t(f"取出 4 瓶品质、风味和工艺一致的酒醪，用{{distiller}}制成 2 瓶{self.link(key)}并收回 2 个空瓶。",
                               f"Use a {{distiller}} to turn four bottles of matching mash into two bottles of {self.link(key)} and recover two empty bottles.")))])
        amount = 3 if route != "ferment" else 1 if drink_id.endswith(("_beer", "_ale")) else 2
        serving = self.t(
            f"每瓶增加 {amount} 点酒意，喝完退回空瓶。酒类共享 5 秒冷却，换酒会替换原来的持续效果。酒意达到 7 点后，暂时不能继续饮酒。",
            f"Each bottle adds {amount} alcohol point{'s' if amount != 1 else ''} and returns an empty bottle. All drinks share a 5-second cooldown. Switching drinks replaces the previous lasting effect. You cannot drink alcohol at 7 or more points.",
        )
        tasting = list(self.tasting(drink_id, ingredients))
        if tasting:
            tasting.insert(0, self.t("在饮酒前 30 秒内或酒效期间吃一份相配的食物，即可增强一次风味效果。对应罐头也适用。",
                                     "Eat a matching dish or its canned equivalent within 30 seconds before drinking or during the effect. Each bottle grants the bonus once."))
        variants = self.join(
            self.link("bottle/wine/" + drink_id + "/" + g[0])
            for g in GRADES
            if g[0] != grade
        )
        related = self.t(
            f"同种酒还可以酿成{variants}。",
            f"This drink also comes in {variants}.",
        )
        self.page(
            key,
            "wine",
            summary,
            [
                section(
                    "overview",
                    self.t("单批酿造", "Brewing one batch"),
                    self.links(process),
                    self.links(output),
                ),
                section(
                    "serving",
                    self.t("饮用与配餐", "Drinking and pairings"),
                    self.links(serving),
                    *tasting,
                    related,
                ),
            ],
            tags=filter(
                None,
                [
                    grade_name,
                    module,
                    *[self.ingredient_name(raw) for raw, _ in ingredients],
                ],
            ),
            optional=bool(module),
        )

    def build(self):
        import cellar_wiki
        self.basics()
        self.equipment()
        self.chips()
        cans, liquids = food_products(self.foods.values())
        self.alternatives = defaultdict(list)
        for row in cans:
            self.alternatives[row["source"]].append(row["id"])
        for row in liquids:
            if row["source"] and row["type"] != "porridge":
                self.alternatives[row["source"]].append(row["package"])
        for row in cans:
            self.canned(row)
        for row in liquids:
            self.liquid(row)
        for row in wine_grades(self.drinks.values()):
            self.wine(row)
        field_wiki.pages(self)
        cellar_wiki.pages(self)
        industrial_wiki.pages(self)


def generate(save, zh, en):
    save(
        "book",
        dict(
            id="cvera",
            required_mod="cvera",
            order=60,
            icon="cvera:grape",
            accent_color="#7CB060",
            title=dict(zh_cn="农厨纪元", en_us="Cultivera"),
            subtitle=dict(
                zh_cn="田间杂交、厨房烹饪与酿造工艺", en_us="Field breeding, cooking, barrel aging and industrial brewing"
            ),
            landing_entry="cvera:field",
        ),
    )
    for n, (key, (cn, us, icon)) in enumerate(CATEGORIES.items(), 1):
        save(
            "categories/" + key,
            dict(
                id=key,
                parent="",
                order={"field_guides": 12, "cellar_guides": 14}.get(key, n * 10),
                icon="cvera:" + icon,
                title=dict(zh_cn=cn, en_us=us),
            ),
        )
    books = []
    for lang, strings in zip(LANGS, [zh, en]):
        book = Book(lang, strings, save)
        book.build()
        books.append(book)
    if (
        books[0].conditional != books[1].conditional
        or books[0].pages.keys() != books[1].pages.keys()
    ):
        raise ValueError("Missing wiki translation")
    for key, first in books[0].pages.items():
        other = books[1].pages[key]
        if (first["item_bindings"] != other["item_bindings"]
                or first["category"] != other["category"]
                or [sec["id"] for sec in first["sections"]] != [sec["id"] for sec in other["sections"]]):
            raise ValueError(f"Wikiera translation changes anchors or bindings for {key}")
    save(
        "conditional/index",
        {key: entry_id(key) for key in sorted(books[0].conditional)},
    )
    return books


def documents():
    result = {}

    def add(path, data):
        result[path + ".json"] = json.dumps(data, indent=2, ensure_ascii=False) + "\n"

    generate(
        add,
        *(
            json.loads((ASSETS / "lang" / (lang + ".json")).read_text(encoding="utf8"))
            for lang in LANGS
        ),
    )
    return result


def validate_assets():
    wiki = ASSETS / "era_wiki"
    models = ASSETS / "models/item"
    items = {
        "cvera:" + p.relative_to(models).with_suffix("").as_posix()
        for p in models.rglob("*.json")
    }
    generated = documents()
    paths = {p.relative_to(wiki).as_posix() for p in wiki.rglob("*.json")}
    if paths != generated.keys():
        raise ValueError(
            f"Missing or retired Wikiera resources: {paths ^ generated.keys()}"
        )
    for path, value in generated.items():
        if (wiki / path).read_text(encoding="utf8") != value:
            raise ValueError(f"Stale article {path}. Run python3 tools/wiki_book.py")
    index = json.loads(generated["conditional/index.json"])
    aliases = field_wiki.block_bindings()
    block_ids = {k for group in aliases.values() for k in group}
    available = {"cvera:" + p.stem for p in (ASSETS / "blockstates").glob("*.json")}
    if len(block_ids) != 18 or not block_ids.issubset(available):
        raise ValueError("Expected 13 planted crops and five wild plants")
    for lang in LANGS:
        bindings = {}
        fluids = {"cvera:" + key for key in INDUSTRIAL_FLUIDS}
        anchors = set()
        pages = {}
        for folder in ("entries", "conditional"):
            for path in (wiki / folder / lang).glob("*.json"):
                page = json.loads(generated[path.relative_to(wiki).as_posix()])
                key = page["id"]
                if key in pages or key != path.stem or page["category"] not in CATEGORIES:
                    raise ValueError(f"Invalid or duplicate Wikiera page: {path}")
                pages[key] = page
                for part in page["sections"]:
                    anchor = key + "#" + part["id"]
                    if not part["blocks"] or anchor in anchors:
                        raise ValueError(f"Empty or duplicate Wikiera section {anchor}")
                    anchors.add(anchor)
                item = page["icon"]
                if item not in items or key + "#overview" not in anchors:
                    raise ValueError(f"Invalid icon or missing overview: {path}")
                if key == "field" or page["category"] in GUIDES:
                    expected = ["cvera:" + key] if key in INDUSTRIAL_FLUIDS else []
                    if page["item_bindings"] != expected or item in index or folder != "entries":
                        raise ValueError(f"Guide claimed an item or optional icon: {path}")
                elif page["item_bindings"] != [item, *aliases.get(local(item), ())]:
                    raise ValueError(f"Wrong Wikiera binding: {path}")
                if (folder == "conditional") != (index.get(item) == key):
                    raise ValueError(f"Wrong Wikiera provider for {item}")
                for binding in page["item_bindings"]:
                    if binding in bindings:
                        raise ValueError(f"Duplicated Wikiera binding: {binding}")
                    bindings[binding] = key
        delta = bindings.keys() ^ (items | block_ids | fluids)
        if delta:
            raise ValueError(f"Missing or unknown {lang} bindings: {delta}")
        bridge = json.loads(generated[f"bridges/{lang}/cultivera_fields.json"])
        for key, page in [*pages.items(), ("mhera:cultivera_fields", bridge)]:
            targets = set(re.findall(r"§<link;([^;]+);", json.dumps(page, ensure_ascii=False)))
            for part in page["sections"]:
                for block in part["blocks"]:
                    if block["type"] == "item_showcase":
                        for card in block["items"]:
                            item = card["item"]
                            if item not in items or (item in index and key not in index.values()):
                                raise ValueError(f"Unavailable showcase item on {key}: {item}")
                            if card.get("target"):
                                targets.add(card["target"])
                    if block["type"] == "table" and any(len(row) != len(block["headers"]) for row in block["rows"]):
                        raise ValueError(f"Wrong table width on {key}")
            for target in targets:
                if target.startswith("mhera:"):
                    continue  # Validated against the loaded Machinera book by test_wiki.py.
                anchor = local(target)
                if not target.startswith("cvera:") or anchor not in anchors:
                    raise ValueError(f"Broken Wikiera link {key} -> {anchor}")
                if key not in index.values() and anchor.split("#")[0] in index.values():
                    raise ValueError(f"Base page {key} requires optional {anchor}")
    print(f"Checked {len(items)} item pages, {len(block_ids)} plant bindings, "
          f"{len(pages)-len(items)} guides including four industrial fluids and the Machinera bridge in {len(LANGS)} languages.")


if __name__ == "__main__":
    wiki = ASSETS / "era_wiki"
    for name, value in documents().items():
        path = wiki / name
        path.parent.mkdir(exist_ok=True, parents=True)
        path.write_text(value, encoding="utf8")
    ledger = ASSETS.parent / "SOURCES.md"
    existing = ledger.read_text(encoding="utf8").splitlines()
    source = {s.split(" | ")[0][2:]: s for s in existing[2:]}
    for path in wiki.rglob("*.json"):
        name = path.relative_to(ASSETS.parent).as_posix()
        source.setdefault(
            name, "| " + name + " | new | Alex9125 / Era Ecosystem | CC BY-SA 4.0 |"
        )
    ledger.write_text(
        "\n".join(
            existing[:2]
            + [
                source[path.relative_to(ASSETS.parent).as_posix()]
                for path in sorted(ASSETS.parent.glob("*/**/*"))
                if path.is_file() and not path.name.startswith(".")
            ]
        )
        + "\n",
        encoding="utf8",
    )
