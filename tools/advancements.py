"""Native advancement contracts. Every action criterion is awarded on the server."""

from dataclasses import dataclass

from catalog_data import HYBRIDS
from wine_lang import BLENDS


@dataclass(frozen=True)
class Milestone:
    key: str
    parent: str
    icon: str
    title: tuple
    description: tuple
    frame: str = "task"
    xp: int = 0
    criteria: tuple = ("done",)
    requires: str = ""

    def translation(self):
        return "advancements.cvera." + self.key.replace("/", ".")


FARMER = "farmersdelight"
# Keep the eight established IDs. Anchors are explicit so an optional dependency
# cannot remove a parent of a field, beverage or industrial advancement.
MILESTONES = (
    Milestone("root", "", "grape_seeds", ("农厨纪元", "Cultivera"),
              ("获得农厨纪元的种子、采粉工具、酒桶或工业酿酒机",
               "Obtain Cultivera seeds, a brush, a barrel or an industrial brewer."), criteria=()),
    Milestone("soil", "root", "farmersdelight:rich_soil", ("沃土", "Rich soil"),
              ("获得一块沃土", "Obtain rich soil."), criteria=(), requires=FARMER),
    Milestone("kitchen", "soil", "electric_pot", ("接上电厨锅", "Electric cooking"),
              ("备好厨房机器供电底座和全自动电厨锅", "Collect an electric pot and its powered base."),
              criteria=(), requires=FARMER),
    Milestone("first_meal", "kitchen", "farmersdelight:tomato_sauce", ("开饭了", "Dinner is served"),
              ("取出全自动电厨锅做好的番茄酱", "Collect tomato sauce from an electric pot."),
              criteria=("meal",), requires=FARMER),
    Milestone("can", "root", "can/minecraft/golden_carrot", ("留着空罐", "Keep the can"),
              ("用农厨空罐封装一根金胡萝卜", "Can a golden carrot in a reusable can."), criteria=()),
    Milestone("flask", "can", "meal_flask", ("随身一餐", "A meal to go"),
              ("制作一只餐瓶", "Craft a meal flask."), criteria=()),

    Milestone("field/pollen", "root", "pollination_brush", ("沾花惹草", "Pollen courier"),
              ("用采粉刷或蜜绒刷采到花粉", "Collect pollen with either brush."), xp=5),
    Milestone("field/offspring", "field/pollen", "dewberry", ("花开两家", "A new sprout"),
              ("空手从授过异种花粉的母株上收取一袋杂交种子",
               "Use an empty hand to collect hybrid seed from a field cross."), xp=10),
    Milestone("field/return", "field/offspring", "long_flax", ("衣锦还田", "Back to the field"),
              ("用种子袋或播种带把稳定的农厨品系种回耕地",
               "Plant a stable Cultivera line on farmland with a seed bag or seed tape."), "goal", 25),
    Milestone("field/lights_out", "field/offspring", "hanging_lantern_fruit",
              ("谁把灯吃了？", "Who ate the light?"),
              ("用剪刀收获一整串灯笼果，再亲手摘下悬挂果串的最后一颗果实",
               "Shear a lantern fruit cluster and pluck the last fruit from a hanging cluster."),
              "goal", 30, ("shear", "last_fruit")),
    Milestone("field/full_row", "field/return", "seed_tape", ("一气呵成", "A perfect row"),
              ("用播种带一次种下整整 16 株，不能留空",
               "Sow 16 plants in one use of a seed tape, without gaps."), "challenge", 60),
    Milestone("field/herbarium", "field/offspring", "moon_grape", ("八方来种", "Field collection"),
              ("亲手从授粉母株上收齐八种田间杂交作物的后代种子",
               "Harvest offspring of all eight field hybrids from pollinated plants."),
              "challenge", 100, tuple(sorted(HYBRIDS))),

    Milestone("brew/first_batch", "root", "barrel", ("开坛", "Unsealed"),
              ("从酒桶或铁皮酒桶取出第一瓶酒或酒醪",
               "Take a bottle of wine, beer or mash from either barrel."), xp=5),
    Milestone("cellar", "brew/first_batch", "bottle/wine/red_wine/reserve",
              ("三轮成典藏", "Reserve vintage"),
              ("取得一瓶典藏品质的红葡萄酒", "Obtain a bottle of Reserve Red Wine."), criteria=()),
    Milestone("brew/early", "brew/first_batch", "iron_barrel", ("还差一轮", "One round short"),
              ("把目标设为典藏，在第二轮结束后、第三轮结束前手动开阀，装出佳品",
               "Set the target to Reserve and open the valve during the third round for Premium bottles."),
              "goal", 20),
    Milestone("brew/cold", "brew/first_batch", "bottle/wine/moon_wine/aged",
              ("加冰，免配餐", "On the rocks"),
              ("喝一瓶用冰冷浸、带作物风味的酒", "Drink a flavored bottle cold-steeped with ice."), xp=10),
    Milestone("brew/paired", "brew/first_batch", "bottle/wine/sweet_wine/aged",
              ("有酒有菜", "A perfect pairing"),
              ("饮酒前后吃一道相配的食物，实际触发风味加成",
               "Eat a matching food before or after drinking to activate a pairing."), xp=10),
    Milestone("brew/clear_head", "brew/paired", "bottle/juice/cvera/dewberry_punch",
              ("明早还要下地", "Up at dawn"),
              ("酒意达到 4 点或更高时，喝蜜露果饮加快醒酒",
               "At 4 or more alcohol points, speed up recovery with Dewberry Punch."), "goal", 20),
    Milestone("brew/distill", "cellar", "distiller", ("余香未散", "A lingering finish"),
              ("从蒸馏机取出一瓶保留复合香型的典藏烈酒",
               "Take a Reserve spirit with a matching wood and flavor blend from the distiller."),
              "goal", 35),
    Milestone("brew/flights", "field/offspring", "bottle/wine/dewberry_ale/reserve",
              ("一棚四味", "Four ways to brew"),
              ("收取青露果和金香穗的杂交种子，再尝遍青柑、青桃、蜜橙、蜜桃四种青露白啤",
               "Harvest dewberry and golden hops hybrid seeds and taste all four co-fermented Dewberry White Ale flavors."),
              "challenge", 100, ("dewberry", "golden_hops", "green_citrus", "green_peach", "orange", "honey_peach")),
    Milestone("brew/cellar_book", "brew/paired", "toasted_cherry_chips",
              ("十九席", "A table for nineteen"),
              ("为全部 19 种典藏复合香型各成功配餐一次",
               "Pair all 19 distinct Reserve blends with matching foods."),
              "challenge", 150, tuple(sorted(BLENDS))),

    Milestone("industry/draw", "root", "industrial_brewer", ("这一桶不装瓶", "Straight to the tank"),
              ("手持流体容器从工业酿酒机取出工业原酒",
               "Use a fluid container to collect brew from an industrial brewer."), xp=10),
    Milestone("ethanol", "industry/draw", "mhera:ethanol_cell",
              ("一单元的收成", "Fuel from the harvest"),
              ("收集一整单元乙醇，供半流质发电机使用",
               "Collect a full ethanol cell for the semifluid generator."), "challenge", criteria=()),
    Milestone("industry/dry", "industry/draw", "rectifier", ("滴酒未沾", "A dry distillery"),
              ("用容器从工业酿酒机取出果酒、谷物酒和糖蜜酒，从精馏机取出工业烈酒和乙醇",
               "Draw fruit, grain and molasses brews from a brewer, and industrial spirit and ethanol from a rectifier."),
              "challenge", 80, ("fruit", "grain", "molasses", "spirit", "ethanol")),
    Milestone("industry/culture", "industry/draw", "mhera:fluid_cell", ("多酿两成", "A little goes a long way"),
              ("用容器给工业酿酒机补足一批增产所需的 50 mB 培养液",
               "Use a container to bring the industrial brewer up to at least 50 mB of culture medium."),
              "goal", 20, requires="ecera"),
)


def available(modern):
    return [node for node in MILESTONES if not (modern and node.requires == FARMER)]


def validate():
    nodes = {node.key: node for node in MILESTONES}
    if len(nodes) != len(MILESTONES) or len(BLENDS) != 19 or len(HYBRIDS) != 8:
        raise ValueError("Duplicate milestone or incomplete collection")
    for node in MILESTONES:
        if not all((*node.title, *node.description)) or len(node.criteria) != len(set(node.criteria)):
            raise ValueError("Incomplete advancement " + node.key)
        seen = set()
        current = node
        while current.key != "root":
            if current.key in seen:
                raise ValueError("Advancement cycle " + node.key)
            seen.add(current.key)
            current = nodes[current.parent]
            if current.requires and current.requires != node.requires:
                raise ValueError("Unavailable advancement parent for " + node.key)


validate()
