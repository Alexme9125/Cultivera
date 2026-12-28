"""Shared names and field notes for the two Cultivera localizations."""

from catalog_data import HYBRIDS

ITEMS = {
    "juicy_grape": ("多汁葡萄", "Juicy Grapes"),
    "late_grape": ("晚收葡萄", "Late Harvest Grapes"),
    "aromatic_hops": ("芳香啤酒花", "Aromatic Hops"),
    "waxy_corn": ("糯玉米", "Waxy Corn"),
    "popping_corn": ("爆裂玉米", "Popping Corn"),
    "flour_sorghum": ("粉用高粱", "Flour Sorghum"),
    "brewing_sorghum": ("酿造高粱", "Brewing Sorghum"),
    "millet_grain": ("脱粒粟米", "Threshed Millet"),
    "pumpkin_millet_mix": ("南瓜粟米粥料", "Pumpkin Millet Mix"),
    "sorghum_syrup": ("蜜秆粱糖浆", "Sweet Sorghum Syrup"),
    "waxy_batter": ("糯玉米糕糊", "Waxy Corn Batter"),
    "waxy_corn_cake": ("糯玉米糕", "Waxy Corn Cake"),
    "popcorn": ("爆米花", "Popcorn"),
    "pollination_brush": ("采粉刷", "Pollination Brush"),
    "silk_brush": ("蜜绒刷", "Honey Flax Brush"),
    "seed_tape": ("播种带", "Seed Tape"),
    "hanging_lantern_fruit": ("灯笼果串", "Hanging Lantern Fruit"),
}
FORMS = {
    "grape": (("多汁", "Juicy"), ("耐挂", "Late Ripening")),
    "hops": (("芳香", "Aromatic"), ("丰花", "Many Cones")),
    "sorghum": (("粉用", "Milling"), ("酿造", "Brewing")),
    "corn": (("糯质", "Waxy"), ("爆裂", "Popping")),
    "flax": (("长纤维", "Long Fiber"), ("多籽", "Extra Seeds")),
    **{name: (("丰产", "High Yield"), ("多籽", "Extra Seeds")) for name in sorted(HYBRIDS)},
}
FLAVORS = {
    "grape": (("花香", "Floral"), ("蜜甜", "Honeyed")),
    "hops": (("草本香", "Herbal"), ("辛香", "Spiced")),
    "sorghum": (("粮香", "Grain"), ("窖香", "Cellar")),
    "corn": (("奶香", "Creamy"), ("焦糖香", "Caramel")),
    "dewberry": (("青酸", "Tart"), ("清甜", "Fresh")),
    "golden_hops": (("柑香", "Citrus"), ("桃香", "Peach")),
    "moon_grape": (("幽香", "Delicate"), ("清冽", "Crisp")),
    "lantern_fruit": (("热带果香", "Tropical"), ("蜜香", "Nectar")),
    "honey_sorghum": (("蜜糖香", "Molasses"), ("焦糖香", "Caramel")),
    "pearl_millet": (("米香", "Rice"), ("坚果香", "Nutty")),
}
MESSAGES = {
    "flavor": ("风味　%s　稳定进度 %s/3", "Flavor  %s  Stability %s/3"),
    "guide_flavor": ("两株同种亲本都未选出风味时，在耕地下放苔藓块可选%s，放蜂蜜块可选%s。", "For two unselected parents of the same crop, put moss under the farmland for %s or a honey block for %s."),
    "donor": ("花粉来自%s。成熟后空手收种，用剪刀留种会放弃这次杂交的后代。", "Pollen from %s. Collect seeds with an empty hand when ripe. Using shears saves the parent line and discards this cross."),
    "busy": ("这株已保留为亲本或用于制种。潜行使用作物分析器，切回生产后再授粉。", "This plant is reserved for breeding or seed production. Sneak and use the Cropnalyzer to return it to production before pollinating."),
    "guide_grape": ("试试让葡萄和啤酒花配对。在母株旁立一段木栅栏，留意棚顶的材料。", "Try crossing grapes and hops. Place a wooden fence beside the mother plant and experiment with different canopy materials."),
    "guide_grain": ("玉米和高粱可以互相授粉。看看耕地下方垫了什么方块。", "Corn and sorghum can pollinate each other. Check the block beneath the farmland."),
    "guide_flax": ("两种亚麻的来源不同。试试从作物架上采粉。", "The two kinds of flax come from different sources. Try collecting pollen from crop sticks."),
    "guide_glow": ("作物架上会发光的作物也能给葡萄授粉。试着更换耕地下方的方块。", "Pollen from a glowing crop on crop sticks can fertilize grapes. Try changing the block beneath the farmland."),
    "guide_line": ("同种授粉也能培育新品系。母株成熟后空手收取后代种子，再种到作物架上逐代选育。", "Pollinate within one species to start a new line. Collect the offspring with an empty hand when the parent ripens, then select traits on crop sticks."),
    "guide_lamp": ("用剪刀取下整串，潜行使用剪刀则留种。", "Use shears to take the cluster. Sneak while shearing to save seeds instead."),
    "guide_tape": ("在耕地上潜行使用。副手拿种子袋时装入，副手留空时取出。", "Sneak and use on farmland. Hold seed bags in your off hand to load, or leave it empty to unload."),
    "guide_brush": ("潜行采粉可替换刷上的花粉。", "Sneak while collecting to replace the pollen on the brush."),
    "guide_late": ("耐挂葡萄成熟后再留一段时间，可以收获晚收葡萄。", "Leave late-ripening grapes on the vine a little longer for a late harvest."),
    "stats": ("生长 %s　产量 %s　抗性 %s", "Growth %s   Gain %s   Resistance %s"),
    "stored": ("已授粉，花粉来自%s。", "Pollinated with pollen from %s."),
    "flower": ("等到开花或成熟时再采粉、授粉", "Wait for the plant to flower or ripen before collecting or applying pollen."),
    "wild": ("野生植株只能采粉", "Wild plants can only donate pollen."),
    "pollen": ("已采集%s的花粉，还能用 %s 次", "Pollen from %s, %s uses left"),
    "marked": ("母株已授粉，成熟后空手采种", "Pollinated. Pick the seeds with an empty hand once ripe."),
    "pending": ("这株已授粉，成熟后空手采种", "Already pollinated. Collect seeds with an empty hand once ripe."),
    "pair": ("这两株不能杂交", "These plants cannot be crossed."),
    "trellis": ("在藤蔓旁立一段木栅栏，再给藤蔓搭个棚", "Place a wooden fence beside the vine and build a canopy over it."),
    "roof": ("试着换成树叶棚或玻璃棚", "Try a canopy of leaves or glass."),
    "soil": ("看看耕地下方垫了什么方块", "Check the block beneath the farmland."),
    "wait": ("植株还没成熟", "This plant is still growing."),
    "stable": ("需要稳定的品系", "This requires a stable line."),
    "unavailable": ("该品系暂不可用", "This line is currently unavailable."),
    "status": ("%s，生长阶段 %s/7，%s", "%s, stage %s/7, %s"),
    "line": ("%s，已选育 %s/3 代", "%s, selected for %s/3 generations"),
    "normal": ("生产", "Growing for harvest"),
    "protected": ("保留亲本", "Reserved as a parent"),
    "seed": ("批量制种", "Growing for seed"),
    "late": ("已到晚收期", "Ready for late harvest"),
    "tape": ("播种带已种下 %s 株", "Planted %s crops with the seed tape."),
    "tape_load": ("已装入%s，还剩 %s 份。副手留空，潜行使用可取出", "Loaded %s, %s left. Sneak and use with your off hand empty to unload."),
    "tape_mix": ("播种带只能装同一品系的种子", "A seed tape only holds seeds of one line."),
    "load": ("将同一稳定品系的种子袋放在副手，沿面朝方向播种", "Hold seed bags of a single stable line in your off hand. Sow in the direction you face."),
    "brush": ("右键采粉，再右键母株授粉", "Right-click to collect pollen, then right-click the mother plant."),
}


def strings(loc):
    loc("block.cvera.hanging_lantern_fruit", *ITEMS["hanging_lantern_fruit"])
    loc("crop.cvera.condition.leaf_canopy", "木栅栏和树叶棚", "Wooden fence and leaf canopy")
    loc("crop.cvera.condition.glass_canopy", "木栅栏和玻璃棚", "Wooden fence and glass canopy")
    for key, texts in MESSAGES.items():
        loc("message.cvera.field." + key, *texts)
    for species, lines in FORMS.items():
        for number, names in enumerate(lines, 1):
            loc(f"crop.cvera.{species}.form.{number}", *names)
    for species, lines in FLAVORS.items():
        for number, names in enumerate(lines, 1):
            loc(f"crop.cvera.{species}.flavor.{number}", *names)


# Field articles describe how to try a cross without giving away unexplored sites in the index.
NOTES = {
    "pollination_brush": (
        "橙色花标表示母株已授粉。空手采种能得到这次杂交的后代，改用剪刀则保留母株的品系，放弃这次杂交。潜行采粉可以换掉刷上的花粉。",
        "An orange flower marks a pollinated mother. Pick with an empty hand for the offspring. Using shears saves the mother's line and discards that cross. Sneak while collecting to replace the pollen on the brush.",
    ),
    "seed_tape": (
        "对田里的植株潜行使用作物分析器，蓝色标记表示保留亲本。稳定品系再切换一次，绿色标记表示批量制种。制种时每株收两袋种子，多籽品系收四袋。",
        "Sneak and use a Cropnalyzer on a field crop to reserve it as a parent. A blue marker appears. On a stable line, repeat to switch to seed production, marked in green. Harvest two bags per plant, or four from an extra-seed line.",
    ),
    "field": (
        "想试试育种，可以用木棍、羽毛和线做一把{pollination_brush}。在两株葡萄旁立好木栅栏，分别搭上不同的棚。等葡萄和{hops}开花后，从啤酒花采粉给葡萄授粉，每株采一次。葡萄成熟后空手收种。",
        "Make a {pollination_brush} from a stick, a feather and string. Grow two grape vines beside wooden fences and put a different canopy over each one. Once the vines and {hops} flower, collect fresh hops pollen for each vine. Brush it onto the flowers and collect seeds with an empty hand when ripe.",
    ),
    "grape": (
        "选育多汁品系可收获{juicy_grape}。耐挂品系可以留在藤上，等晚收标记出现再摘取{late_grape}。",
        "Select a juicy line for {juicy_grape}. Leave a late-ripening line on the vine until the late harvest marker appears to pick {late_grape}.",
    ),
    "hops": (
        "丰花品系能多收花穗。想酿风味不同的啤酒，可以改选芳香品系，收获{aromatic_hops}。",
        "Select for more cones to increase the harvest, or grow an aromatic line for {aromatic_hops}.",
    ),
    "corn": (
        "选育糯质品系可收获{waxy_corn}，适合煮粥、做糕。想烤爆米花，则要留{popping_corn}。",
        "Grow {waxy_corn} for porridge and cakes, or select {popping_corn} to roast over a campfire.",
    ),
    "sorghum": (
        "专门磨粉可选{flour_sorghum}，每次多出一份粉。选用{brewing_sorghum}后，每批酒醪能少用一份高粱。直接播种普通高粱只能得到普通植株。",
        "Choose {flour_sorghum} for an extra portion of flour per grind. {brewing_sorghum} saves one grain per batch of mash. Planting ordinary sorghum grows the ordinary crop.",
    ),
    "flax": (
        "长纤维品系多产亚麻茎，多籽品系制种时能收获更多种子。农厨纪元和机电纪元各有一种亚麻，试试把作物架上的花粉带到田里。",
        "Long-fiber flax yields extra stems. The extra-seed line is useful when starting a larger field. Cultivera and Machinera each have their own flax. Try bringing pollen from a crop stick to the field.",
    ),
    "organic_chamber": (
        "培育仓能复制野外五种基础作物的普通种源和收成。杂交作物、品系专用食材和种子袋需要靠育种和制种补充。",
        "The chamber accepts ordinary seeds and produce from the five wild crops. Use breeding and seed production to replenish hybrid crops, specialty ingredients and seed bags.",
    ),
    "porridge_cooker": (
        "煮珍珠粟粥用 2 份{millet_grain}，煮糯玉米粥用 2 根{waxy_corn}。南瓜粟米粥要先合成{pumpkin_millet_mix}，每锅只需放 1 份粥料，再通入 500 mB 水。",
        "For plain millet or waxy corn porridge, use two portions of {millet_grain} or {waxy_corn}. For pumpkin millet porridge, add one {pumpkin_millet_mix} and 500 mB of water.",
    ),
    "food_processor": (
        "干磨 1 份{flour_sorghum}能得到 2 份{sorghum_flour}。切到制酱模式后，可以把{dewberry}打成{bottle/sauce/cvera/dewberry|青露果酱}。",
        "Mill one portion of {flour_sorghum} for two portions of {sorghum_flour}. Switch to Purée mode to blend {dewberry} into {bottle/sauce/cvera/dewberry|dewberry purée}.",
    ),
}


def article(zh, en, zh_detail, en_detail):
    return ((zh, zh_detail), (en, en_detail))


ARTICLES = {
    "pollination_brush": article(
        "采集一份花粉，给另一株作物授粉。", "Carries enough pollen for one plant.",
        "用刷子从开花或成熟的作物上采粉，野生植株也能供粉。把带花粉的刷子放在副手，主手用作物分析器检查母株，就能查看具体环境提示。对母株使用刷子授粉，成熟后空手采种。用作物分析器鉴定种子袋，在作物架上选育，稳定后再种回田里。",
        "Collect pollen from a flowering or ripe crop, including wild plants. Put the loaded brush in your off hand and inspect the mother plant with a Cropnalyzer in your main hand for a more specific hint. Brush the mother plant to pollinate it, then collect the offspring with an empty hand when ripe. Scan the seed bag with a Cropnalyzer. Select traits on crop sticks, then return stable lines to farmland.",
    ),
    "silk_brush": article(
        "一次采粉可以给四株母株授粉。", "One sample can pollinate four plants.",
        "用{honey_flax}作刷毛，配上木棍和线制成。刷上保留同一亲本的花粉，工具提示会显示来源和剩余次数。副手拿带花粉的刷子，主手用作物分析器检查母株，可查看具体环境提示。",
        "Use {honey_flax} for the bristles and bind them to a stick with string. The tooltip shows which plant supplied the pollen and how many uses remain. Hold the loaded brush in your off hand and inspect the mother plant with a Cropnalyzer for a more specific hint.",
    ),
    "seed_tape": article(
        "把同一稳定品系的种子沿直线播下。", "Sows a row of seeds from one stable line.",
        "副手拿种子袋时可以直接播种。对着耕地潜行使用播种带，可以预先装入最多 16 份种子。朝着要播种的方向使用，每种成一株才消耗一份。副手留空，潜行使用可以取回余种。",
        "Sow from seed bags held in your off hand, or sneak and use the tape on farmland to load up to 16 seeds. Face along the row and use the tape. Each successful planting costs one seed. Sneak and use with your off hand empty to unload the rest.",
    ),
    "hanging_lantern_fruit": article(
        "挂在方块底面的果串，开始时有四颗果子。", "A cluster of four glowing fruits that hangs beneath a block.",
        "在生产田用剪刀从成熟植株上取下果串，挂到结实的方块底下。想留种时，潜行使用剪刀。每次可以摘一颗{lantern_fruit}。果实越少，光越暗，摘完最后一颗就会熄灭。",
        "Shear a ripe production plant and hang the cluster under a solid block. Sneak while shearing to save seeds. Pick one {lantern_fruit} at a time. The light fades with each fruit and goes out when the last one is picked.",
    ),
    "juicy_grape": article(
        "多汁品系成熟时结出的葡萄，出汁率更高，也适合酿酒。", "Fruit from a grape vine selected for higher juice yield and brewing.",
        "把一串放进{juicer}，不加水就能榨出 250 mB {bottle/juice/cvera/grape|葡萄汁}，与两串普通{grape}的出汁量相同。用 4 串可在{barrel}中酿造{bottle/wine/red_wine/young|红葡萄酒}，用 3 串加 1,000 mB 水可在{industrial_brewer}中酿出 1,000 mB {industrial_fruit_wine}。",
        "One bunch yields 250 mB of {bottle/juice/cvera/grape|grape juice} in a {juicer} without water, the same as two bunches of ordinary {grape}. Four bunches ferment into {bottle/wine/red_wine/young|red wine} in a {barrel}, and three bunches with 1,000 mB of water yield 1,000 mB of {industrial_fruit_wine} in an {industrial_brewer}.",
    ),
    "late_grape": article(
        "把耐挂品系的葡萄留在藤上，等晚收标记出现再采。", "Leave late-ripening grapes on the vine until the late harvest marker appears.",
        "晚收时果实会少一些。用 4 串晚收葡萄、4 个玻璃瓶和 1,000 mB 水在{barrel}里酿出一批{bottle/wine/late_harvest_wine/young|晚收葡萄酒}，陈酿轮数决定成酒的品质。",
        "Late picking gives a smaller harvest. Ferment four bunches with four empty glass bottles and 1,000 mB of water in a {barrel} for {bottle/wine/late_harvest_wine/young|late harvest wine}. Aging rounds determine the grade.",
    ),
    "aromatic_hops": article(
        "芳香品系的花穗，适合酿啤酒。", "Fragrant cones from aromatic hops.",
        "把 1 份花穗和 3 份小麦放进{barrel}，再配 4 个玻璃瓶和 1,000 mB 水，可以酿出{bottle/wine/aromatic_beer/young|芳香啤酒}。",
        "Ferment one portion with three wheat, four glass bottles and 1,000 mB of water in a {barrel} for {bottle/wine/aromatic_beer/young|aromatic beer}.",
    ),
    "waxy_corn": article(
        "糯质品系的玉米，适合煮粥、做糕或酿酒。", "Sticky kernels selected for porridge, cakes, and whiskey mash.",
        "把两根糯玉米和 500 mB 水放进{porridge_cooker}，可以盛出两碗{bowl/waxy_corn_porridge}，也可以加糖拌成{waxy_batter}。用 4 根也能替代普通{corn}在{barrel}中酿造{bottle/mash/corn_whiskey/young|玉米酒醪}，但同一批只用一种玉米。",
        "Cook two ears with 500 mB of water in a {porridge_cooker} for two servings of {bowl/waxy_corn_porridge}, or mix with sugar for {waxy_batter}. Four ears can also replace ordinary {corn} in a {barrel} to brew {bottle/mash/corn_whiskey/young|corn mash}. Keep one corn variety per batch.",
    ),
    "popping_corn": article(
        "爆裂品系的玉米，适合烤爆米花，也能酿造玉米酒醪。", "Corn selected for popping over a fire or brewing whiskey mash.",
        "在营火上烤一根爆裂玉米，可以得到一份{popcorn}，普通{corn}烤出来是{roasted_corn}。用 4 根也能替代普通玉米在{barrel}中酿造{bottle/mash/corn_whiskey/young|玉米酒醪}，同一批只用一种玉米。",
        "Roast an ear on a campfire for {popcorn}, whereas ordinary {corn} gives {roasted_corn}. Four ears can also replace ordinary corn in a {barrel} for {bottle/mash/corn_whiskey/young|corn mash}. Keep one corn variety per batch.",
    ),
    "flour_sorghum": article(
        "适合磨粉的高粱，每次能磨出两份粉。", "Sorghum that yields two portions of flour per grind.",
        "把{food_processor}切换到干磨模式，放入一份粉用高粱，便能磨出两份{sorghum_flour}。",
        "Switch the {food_processor} to Mill mode and load one portion for two portions of {sorghum_flour}.",
    ),
    "brewing_sorghum": article(
        "每批酿酒只用三份的高粱品系。", "A brewing line that needs only three grains per batch.",
        "在{barrel}中加入 3 份酿造高粱、4 个玻璃瓶和 1,000 mB 水，产出与 4 份普通{sorghum}相同，两种高粱不能混用，陈酿后用{distiller}制成{bottle/wine/sorghum_spirit/young|高粱烧}。在{industrial_brewer}中，3 份酿造高粱加 1,000 mB 水也能产出 1,000 mB {industrial_grain_wine}。",
        "Use three grains with four glass bottles and 1,000 mB of water in a {barrel} for as much mash as four ordinary {sorghum}. Keep the grain types separate, then run the aged mash through a {distiller} for {bottle/wine/sorghum_spirit/young|sorghum spirit}. In an {industrial_brewer}, three grains with 1,000 mB of water also produce 1,000 mB of {industrial_grain_wine}.",
    ),
    "pearl_millet": article(
        "穗上结着浅黄色的小粒，可直接酿酒，也能脱粒后煮粥或工业酿酒。", "A pale grain that can be brewed directly or threshed for porridge and industrial brewing.",
        "在{barrel}中放入 4 份珍珠粟、4 个玻璃瓶和 1,000 mB 水，可酿出{bottle/wine/millet_wine/young|珍珠粟酒}，继续用{distiller}蒸馏可得{bottle/wine/millet_spirit/young|珍珠粟烧}。在合成栏中把谷穗脱粒可得到{millet_grain}，用于煮粥或在{industrial_brewer}中酿酒。要扩大种植面积，请保留品系的种子袋。",
        "Ferment four portions with four empty glass bottles and 1,000 mB of water in a {barrel} for {bottle/wine/millet_wine/young|pearl millet wine}, which a {distiller} turns into {bottle/wine/millet_spirit/young|pearl millet spirit}. Thresh the heads in the crafting grid for {millet_grain} to cook porridge or brew in an {industrial_brewer}. Save seed bags of the line to expand the field.",
    ),
    "honey_sorghum": article(
        "成熟的甜秆可以榨汁、熬糖浆，也能酿造蜜秆甜酒或工业糖蜜酒。", "Ripe stalks can be pressed for juice and syrup, or brewed into sweet wine and industrial molasses wine.",
        "把两份甜秆放进{juicer}，不加水就能榨出 250 mB {bottle/juice/cvera/honey_sorghum|蜜秆粱甜汁}，攒到 500 mB 就能熬{sorghum_syrup}。用 4 份甜秆配 4 个玻璃瓶和 1,000 mB 水在{barrel}中可酿出{bottle/wine/sweet_wine/young|蜜秆甜酒}，蒸馏后成为{bottle/wine/sorghum_rum/young|蜜秆朗姆酒}。在{industrial_brewer}中投入 8 份甜秆和 1,000 mB 水，可酿出 1,000 mB {industrial_molasses_wine}。",
        "Press two stalks in a {juicer} without added water for 250 mB of {bottle/juice/cvera/honey_sorghum|sweet sorghum juice}, and save 500 mB to cook into {sorghum_syrup}. Ferment four stalks with four glass bottles and 1,000 mB of water in a {barrel} for {bottle/wine/sweet_wine/young|sweet sorghum wine}, which distills into {bottle/wine/sorghum_rum/young|sweet sorghum rum}. Eight stalks with 1,000 mB of water in an {industrial_brewer} produce 1,000 mB of {industrial_molasses_wine}.",
    ),
    "dewberry": article(
        "可以鲜食、榨汁或做成果酱，也能酿造青露果酒和青露白啤。", "A soft green berry to eat fresh, press, blend, or brew into wine and white ale.",
        "两份青露果可在{juicer}中榨出 250 mB {bottle/juice/cvera/dewberry|青露果汁}，加{sorghum_syrup}调成{bottle/juice/cvera/dewberry_punch}；把{food_processor}切到制酱模式则能打成{bottle/sauce/cvera/dewberry|青露果酱}。在{barrel}中放入 4 份青露果、4 个玻璃瓶和 1,000 mB 水可酿成{bottle/wine/dewberry_wine/young|青露果酒}；改放 2 份青露果、3 份小麦和 1 份{golden_hops}则可合酿{bottle/wine/dewberry_ale/young|青露白啤}（先放青露果，避免提前封桶成果香啤酒）。",
        "Press two portions in a {juicer} for 250 mB of {bottle/juice/cvera/dewberry|dewberry juice} and add {sorghum_syrup} for {bottle/juice/cvera/dewberry_punch}, or use Purée mode in the {food_processor} for {bottle/sauce/cvera/dewberry|dewberry purée}. Four berries with four glass bottles and 1,000 mB of water ferment into {bottle/wine/dewberry_wine/young|dewberry wine} in a {barrel}. Load two berries first with three wheat and one portion of {golden_hops} to brew {bottle/wine/dewberry_ale/young|dewberry white ale}.",
    ),
    "golden_hops": article(
        "成熟的金色花穗能酿出果香啤酒，与青露果合酿可得青露白啤。", "The golden cones brew fruit beer on their own or dewberry white ale with dewberries.",
        "把 1 份花穗和 3 份小麦放进{barrel}，再配 4 个玻璃瓶和 1,000 mB 水，可酿成{bottle/wine/fruit_beer/young|果香啤酒}。先放入 2 份{dewberry}再加入上述原料，则能合酿{bottle/wine/dewberry_ale/young|青露白啤}。要酿佳品或典藏酒，可在开酿前选好陈酿轮数。",
        "Ferment one portion with three wheat, four glass bottles, and 1,000 mB of water in a {barrel} to brew {bottle/wine/fruit_beer/young|fruit beer}. Load two {dewberry|dewberries} first with the same ingredients to co-ferment {bottle/wine/dewberry_ale/young|dewberry white ale}. Select the aging target before starting a premium or reserve batch.",
    ),
    "honey_flax": article(
        "柔软的绒毛能留住更多花粉。", "Soft fibers that hold extra pollen.",
        "用一份蜜绒麻、一根木棍和一根线做成{silk_brush}。一次采粉就能给四株母株授粉。",
        "Bind one portion to a stick with string for a {silk_brush}. One sample can pollinate four plants.",
    ),
    "long_flax": article(
        "纤维长而韧，适合编成播种带。", "Long fibers for weaving seed tape.",
        "用两份长缕麻和一根线合成一条{seed_tape}，再装入稳定品系的种子袋。",
        "Combine two portions and one string to make a {seed_tape}, then load seed bags from a stable line.",
    ),
    "lantern_fruit": article(
        "会发光的果实，可直接食用、整串悬挂照明，或酿造灯笼果酒。", "A glowing fruit to eat fresh, hang in clusters for light, or brew into wine.",
        "想把果实挂起来照明，等植株成熟时用剪刀取下整枝{hanging_lantern_fruit}，已经摘下的散果不能再拼回去。把 4 颗灯笼果、4 个玻璃瓶和 1,000 mB 水放入{barrel}，可以酿造{bottle/wine/lantern_wine/young|灯笼果酒}。",
        "Use shears on a ripe plant to collect a {hanging_lantern_fruit} for lighting; loose fruits cannot be reassembled into a new cluster. Ferment four fruits with four glass bottles and 1,000 mB of water in a {barrel} to brew {bottle/wine/lantern_wine/young|lantern fruit wine}.",
    ),
    "moon_grape": article(
        "一串月露葡萄可榨出夜视果汁，四串也能酿造月露葡萄酒。", "Press one bunch for night vision juice, or ferment four bunches into moon grape wine.",
        "在{juicer}中放入一串，榨出 250 mB {bottle/juice/cvera/moon_grape|月露葡萄汁}，装瓶饮用后获得 30 秒夜视，直接吃葡萄没有这个效果。在{barrel}中放入 4 串月露葡萄、4 个玻璃瓶和 1,000 mB 水，还能酿造{bottle/wine/moon_wine/young|月露葡萄酒}。",
        "Press a bunch in a {juicer} for 250 mB of {bottle/juice/cvera/moon_grape|moon grape juice}; drinking the bottled juice grants 30 seconds of Night Vision, while eating the fruit gives no effect. Four bunches with four glass bottles and 1,000 mB of water ferment into {bottle/wine/moon_wine/young|moon grape wine} in a {barrel}.",
    ),
    "millet_grain": article(
        "珍珠粟脱粒后得到的粟米，用于煮粥或酿造工业谷物酒。", "Grains threshed from pearl millet for porridge or industrial grain wine.",
        "两份粟米加 500 mB 水在{porridge_cooker}中可煮出两碗{bowl/pearl_millet_porridge}，也可以用一份粟米和一个南瓜合成{pumpkin_millet_mix}。在{industrial_brewer}中放入 4 份粟米和 1,000 mB 水，可酿出 1,000 mB {industrial_grain_wine}。",
        "Cook two portions with 500 mB of water in a {porridge_cooker} for two servings of {bowl/pearl_millet_porridge}, or combine one portion with a pumpkin for {pumpkin_millet_mix}. Four portions with 1,000 mB of water in an {industrial_brewer} produce 1,000 mB of {industrial_grain_wine}.",
    ),
    "pumpkin_millet_mix": article(
        "南瓜和粟米配成的粥料，一锅用一份。", "A single batch of millet and pumpkin, ready to cook.",
        "在{porridge_cooker}中放入一份粥料，通入 500 mB 水，可煮出两碗{bowl/pumpkin_millet_porridge}。",
        "Combine one portion with 500 mB of water in a {porridge_cooker} for two servings of {bowl/pumpkin_millet_porridge}.",
    ),
    "sorghum_syrup": article(
        "将蜜秆粱的甜汁熬浓，可用于调制果饮或酿造工业糖蜜酒。", "Concentrated sweet sorghum juice for blending drinks or brewing industrial molasses wine.",
        "将 500 mB {bottle/juice/cvera/honey_sorghum|蜜秆粱甜汁}送入{mhera:chemical_reaction_pool}，耗时 8 秒，消耗 2,560 FE。把所得的一份糖浆和 250 mB {bottle/juice/cvera/dewberry|青露果汁}送回反应池，就能调成{bottle/juice/cvera/dewberry_punch}。在{industrial_brewer}中投入 1 份糖浆和 1,000 mB 水，可产出 1,000 mB {industrial_molasses_wine}，相比直接投入{honey_sorghum}可省去一半甜秆。",
        "Cook 500 mB of {bottle/juice/cvera/honey_sorghum|sweet sorghum juice} in a {mhera:chemical_reaction_pool} for 8 seconds at a total cost of 2,560 FE. Mix one portion with 250 mB of {bottle/juice/cvera/dewberry|dewberry juice} in the same machine for {bottle/juice/cvera/dewberry_punch}. One portion with 1,000 mB of water in an {industrial_brewer} yields 1,000 mB of {industrial_molasses_wine}, which takes half as many {honey_sorghum} stalks as loading stalks directly.",
    ),
    "waxy_batter": article(
        "糯玉米加糖拌成的糕糊。", "A batter made with waxy corn and sugar.",
        "把一根{waxy_corn}和一份糖放入合成栏，拌好后放上营火烤成{waxy_corn_cake}。",
        "Mix an ear of {waxy_corn} with sugar in the crafting grid and cook it over a campfire for {waxy_corn_cake}.",
    ),
    "waxy_corn_cake": article(
        "在营火上烤熟的糯玉米糕。", "A sweet, chewy corn cake cooked over a campfire.",
        "把一份{waxy_batter}放在营火上烤熟。吃一块恢复 6 点饱食度和 6 点饱和度。",
        "Cook a portion of {waxy_batter} over a campfire. Each cake restores 6 hunger and 6 saturation.",
    ),
    "popcorn": article(
        "爆裂玉米加热后绽开的米花。", "A handful of kernels popped over a fire.",
        "把一根{popping_corn}放在营火上烤成一份爆米花。吃掉后恢复 4 点饱食度和 3 点饱和度。",
        "Roast one ear of {popping_corn} over a campfire for a serving that restores 4 hunger and 3 saturation.",
    ),
}
ARTICLES.update({
    "dewberry_seeds": article(
        "青露果的杂交种子，野生植株不会掉落，种回耕地后需要藤蔓支架。",
        "Hybrid seeds for dewberries. Wild plants never drop these, and the vine needs a support on farmland.",
        "培育{dewberry}要先用{pollination_brush}在田间授粉，再把得到的{mhera:crop_seed_bag}种到作物架上选育稳定。种回耕地或沃土耕地后，需在旁边紧挨着立一格木栅栏，或在正上方架一根农夫乐事的绳索，否则藤蔓会停在第 3 阶段。成熟后空手右键反复采摘，植株会退回第 4 阶段继续结果，留种或扩种请保留稳定品系的种子袋。",
        "To breed {dewberry}, pollinate a mother plant in the field with a {pollination_brush} and stabilize a line from the resulting {mhera:crop_seed_bag} on crop sticks. Once planted on farmland or rich soil farmland, place a wooden fence directly beside it or hang a Farmer's Delight rope above it, or the vine stalls at stage 3. Pick ripe fruit with an empty hand to let the vine regrow from stage 4, and keep stable seed bags to expand.",
    ),
    "golden_hops_seeds": article(
        "金香穗的杂交种子，需通过田间授粉与选育获得，藤蔓需要栅栏或绳索支撑。",
        "Hybrid seeds for golden hops. Obtain them through field breeding, and give the vine a fence or rope.",
        "通过田间授粉得到后代{mhera:crop_seed_bag}并在作物架上选育稳定后，才能种回耕地培育{golden_hops}。它是爬藤作物，根部旁边要有木栅栏，或正上方挂农夫乐事的绳索，否则长到第 3 阶段就会停住。成熟后空手采收花穗，根部留在原位退回第 4 阶段；需要更多种子时用剪刀留种或切到批量制种。",
        "Breed {golden_hops} through field pollination and stabilize the {mhera:crop_seed_bag} on crop sticks before planting on farmland. Place a wooden fence beside the root or a Farmer's Delight rope overhead so the vine can grow past stage 3. Pick mature cones with an empty hand and the vine regrows from stage 4; use shears or seed production mode when you need more bags.",
    ),
    "lantern_fruit_seeds": article(
        "灯笼果的杂交种子，需在藤蔓旁立木栅栏或架绳索，留种时要潜行剪取。",
        "Hybrid seeds for lantern fruit. Support the vine with a fence or rope, and sneak while shearing to save seed.",
        "先在田间授粉并把{mhera:crop_seed_bag}放上作物架选育稳定，再种回耕地培育{lantern_fruit}。植株旁边需要紧挨木栅栏，或正上方架农夫乐事的绳索，缺少支撑会停在第 3 阶段。成熟后空手采散果，站直用剪刀会取下{hanging_lantern_fruit}，想留下一袋种子必须潜行使用剪刀。",
        "Obtain {lantern_fruit} through field pollination, then stabilize its {mhera:crop_seed_bag} on crop sticks before planting on farmland. Put a wooden fence beside the plant or a Farmer's Delight rope above it so growth does not stall at stage 3. Pick loose fruit by hand, shear while standing for a {hanging_lantern_fruit}, and sneak while shearing when you want to save a seed bag.",
    ),
    "moon_grape_seeds": article(
        "月露葡萄的杂交种子，野生葡萄不会掉落，种植时需搭藤蔓支架。",
        "Hybrid seeds for moon grapes. Wild vines never drop these, and the plant needs a fence or rope.",
        "培育{moon_grape}要先用{pollination_brush}在田间授粉，在作物架上把品系选育稳定后再用{mhera:crop_seed_bag}种回耕地。同其他葡萄藤一样，旁边需立一格木栅栏或在正上方挂农夫乐事的绳索，否则会停在第 3 阶段。成熟后空手采摘果实，植株退回第 4 阶段继续生长。",
        "Breed {moon_grape} with a {pollination_brush} in the field, stabilize the line on crop sticks, and plant its {mhera:crop_seed_bag} on farmland. Like regular grapevines, it needs a wooden fence beside it or a Farmer's Delight rope overhead to grow past stage 3. Pick ripe bunches with an empty hand and the vine regrows from stage 4.",
    ),
    "pearl_millet_seeds": article(
        "珍珠粟的杂交种子，成熟时会长到两格高，种植时正上方要留出一格空位。",
        "Hybrid seeds for pearl millet. The crop grows two blocks tall, so leave one empty block above the farmland.",
        "通过田间授粉获得{pearl_millet}的后代{mhera:crop_seed_bag}，在作物架上稳定后即可种回耕地或沃土耕地。植株从第 4 阶段起占两格高度，正上方有方块阻挡时会卡在第 3 阶段。这种高秆作物不需要木栅栏，成熟空手采收后留在原地重新生长，扩种需要靠剪刀留种或批量制种。",
        "Breed {pearl_millet} in the field and stabilize its {mhera:crop_seed_bag} on crop sticks before planting on farmland or rich soil farmland. Starting at stage 4 it grows two blocks tall, and any block overhead stalls it at stage 3. No fence is needed. Harvesting with an empty hand leaves the bred plant in the soil to regrow, so use shears or seed production mode to multiply seed bags.",
    ),
    "honey_sorghum_seeds": article(
        "蜜秆粱的杂交种子，高秆占两格高度，正上方需留一格空位。",
        "Hybrid seeds for honey sorghum. This tall stalk needs one empty block overhead.",
        "先经田间授粉并在作物架上稳定品系，再用{mhera:crop_seed_bag}种回耕地培育{honey_sorghum}。植株不需支架，但从第 4 阶段起会长出上半株，正上方被挡住就会停在第 3 阶段。收获时不会掉落普通散种，想扩大田块请通过剪刀留种、批量制种或{mhera:seed_producer}补充种子袋。",
        "Breed {honey_sorghum} in the field, stabilize the line on crop sticks, and plant the {mhera:crop_seed_bag} on farmland. It needs no trellis, but from stage 4 onward it occupies two blocks vertically and stalls at stage 3 if blocked overhead. Harvesting yields no loose seeds, so expand your plot with shears, seed production mode, or a {mhera:seed_producer}.",
    ),
    "honey_flax_seeds": article(
        "蜜绒麻的杂交种子，种在普通耕地上即可，不需要搭支架或预留额外高度。",
        "Hybrid seeds for honey flax. Plant stable bags on regular farmland with no trellis or extra headroom.",
        "野生亚麻不会掉落这种种子。通过田间授粉获得后代{mhera:crop_seed_bag}，在作物架上选育稳定后再种回耕地或沃土耕地，就能收获{honey_flax}。植株只占一格高度，不需要木栅栏或绳索。扩种时请保留稳定品系的种子袋，或切换为批量制种。",
        "Wild flax never drops these seeds. Obtain an offspring {mhera:crop_seed_bag} through field pollination, stabilize the line on crop sticks, and plant it on farmland or rich soil farmland to grow {honey_flax}. It grows one block tall and needs no fence or rope. Keep stable seed bags or switch to seed production mode to expand your plot.",
    ),
    "long_flax_seeds": article(
        "长缕麻的杂交种子，只需种在耕地上，不用搭架，也不占两格高度。",
        "Hybrid seeds for long flax. It grows on regular farmland without a trellis or extra vertical space.",
        "培育{long_flax}要先经田间授粉，再将{mhera:crop_seed_bag}放上作物架稳定品系。种回耕地或沃土耕地后，植株只占一格高度，无需木栅栏或绳索支撑。稳定后可用剪刀留种、切换批量制种或配合{seed_tape}成行补种。",
        "Obtain {long_flax} by field pollination and stabilize its {mhera:crop_seed_bag} on crop sticks before planting on farmland or rich soil farmland. It stays one block tall and requires no fence or rope. Once stable, save bags with shears, switch to seed production mode, or sow rows with a {seed_tape}.",
    ),
})
