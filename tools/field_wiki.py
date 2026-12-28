"""Field breeding articles and block lookups for Wikiera."""

from collections import defaultdict
from catalog_data import FOUNDERS, HYBRIDS, SPECIAL_HARVESTS, read
from breeding_book import FLAVORS, FORMS

CROPS = {c["id"]: c for c in read("crops")}
SOURCES = {c[k]: c["id"] for c in CROPS.values() for k in ("produce", "seed")}
VINES = {"grape", "hops", "dewberry", "golden_hops", "moon_grape", "lantern_fruit"}
TALL = {"corn", "sorghum", "pearl_millet", "honey_sorghum"}
# FieldVarieties.branches checks the two field pairs in either direction. Pollen
# taken from Machinera always travels from a mature crop stick to a field plant.
PAIRS = {
    "vines": ("grape", "hops", (
        ("dewberry", "树叶棚", "Leaf canopy"),
        ("golden_hops", "玻璃棚", "Glass canopy"),
    )),
    "grain": ("corn", "sorghum", (
        ("pearl_millet", "黏土块", "Clay block"),
        ("honey_sorghum", "砂岩", "Sandstone"),
    )),
    "fiber": ("flax", "mhera:crop_flax", (
        ("honey_flax", "蜂蜜块", "Honey block"),
        ("long_flax", "干草捆", "Hay bale"),
    )),
    "light": ("grape", "mhera:crop_shining", (
        ("lantern_fruit", "玻璃", "Glass block"),
        ("moon_grape", "紫水晶块", "Amethyst block"),
    )),
}
ROUTE = {child: group for group, (_, _, routes) in PAIRS.items() for child, _, _ in routes}
if set(ROUTE) != HYBRIDS or set(CROPS) != FOUNDERS | HYBRIDS:
    raise ValueError("Check the Wikiera field breeding routes against the crop catalog")


def block_bindings():
    result = defaultdict(list)
    for key, crop in CROPS.items():
        result[crop["produce"]].append("cvera:" + key + "_crop")
        if key in FOUNDERS:
            result[crop["seed"]].append("cvera:wild_" + key)
    return result


def paragraph(text):
    return dict(type="paragraph", text=text)


def section(key, title, *blocks):
    return dict(id=key, title=title, blocks=[
        paragraph(b) if isinstance(b, str) else b for b in blocks
    ])


def table(headers, rows):
    return dict(type="table", headers=list(headers), rows=[list(r) for r in rows])


def related(book, key, sections):
    """Send the actual plant, its seeds and its ingredients to the appropriate guide."""
    t, topic = book.t, book.topic
    intro = sections[0]["blocks"]
    if key == "field":
        intro.insert(0, paragraph(" · ".join([
            topic("field_breeding", t("田间杂交", "Field breeding")),
            topic("field_selection", t("选育品系", "Selecting a line")),
            topic("field_seed_farm", t("留种与扩种", "Saving and multiplying seed")),
        ])))
        return
    special = {
        "pollination_brush": "field_pollination", "silk_brush": "field_pollination",
        "seed_tape": "field_seed_farm", "organic_chamber": "field_seed_farm",
        "hanging_lantern_fruit": "field_harvest",
    }
    if key in special:
        intro.append(paragraph(topic(special[key], t("查看田间操作", "Field instructions"))
                               + " · " + topic("field_breeding", t("田间杂交", "Field breeding"))))
        return
    if key in SPECIAL_HARVESTS:
        intro.append(paragraph(topic("field_selection#forms", t("选育这种品系", "Selecting this form"))
                               + " · " + topic("field_harvest", t("采收时机", "Harvest timing"))))
        return
    if key not in SOURCES:
        return
    species = SOURCES[key]
    links = []
    if species in ROUTE:
        links.append(topic("field_crosses#" + ROUTE[species],
                           t("查看亲本与环境", "Show parents and site")))
    else:
        links.append(topic("field_pollination", t("采粉与授粉", "Pollination")))
    if key != species:
        links.append(topic("field_seed_farm", t("繁殖与播种", "Seed production")))
    else:
        links.append(topic("field_selection#forms", t("品系选择", "Plant forms")))
        if key in FLAVORS:
            flavors = [pair[book.i] for pair in FLAVORS[key]]
            intro.append(paragraph(t(
                f"同种选育时可以保留{flavors[0]}或{flavors[1]}。作物的分型和风味可以分别选育。",
                f"Select for {flavors[0].lower()} or {flavors[1].lower()} notes within the species. Form and flavor are inherited separately.",
            )))
            links.append(topic("brewing_flavors", t("酿酒风味", "Brewing flavors")))
    intro.append(paragraph(" · ".join(links)))


def pages(book):
    t, link, topic, inline = book.t, book.link, book.topic, book.links

    def add(key, title, summary, icon, sections, tags):
        if key != "field_breeding":
            sections[-1]["blocks"].append(paragraph(topic(
                "field_breeding", t("返回田间杂交", "Back to field breeding"))))
        book.guide(key, "field_guides", title, summary, icon, sections, tags)

    def cards(items):
        return dict(type="item_showcase", items=[
            dict(item="cvera:" + item, label=t(zh, en), target="cvera:" + page + "#overview")
            for item, page, zh, en in items
        ])

    add("field_breeding", t("田间杂交", "Field breeding"),
        t("用刷子采粉，给田里的作物授粉。收获第一袋后代种子后，就能在作物架上选育。",
          "Carry pollen to a field plant with a brush. Pick its offspring and start selecting on crop sticks."),
        "pollination_brush", [
            section("overview", t("第一袋杂交种子", "Your first cross"),
                inline(t("先种一株{grape}和一株{hops}，两株旁边都要有木栅栏。在葡萄上方留一格空气，再搭树叶棚。两株都开花后，用{pollination_brush}右击啤酒花，再右击葡萄。",
                         "Grow {grape} and {hops}. Place wooden fences beside both vines. Leave one air block above the grapevine and cover it with leaves. Once both plants flower, use a {pollination_brush} on the hops, then on the vine.")),
                inline(t("看到橙色花标后，等葡萄成熟再空手右击，收下一袋后代种子。下一次换成玻璃棚试试。用剪刀会留下母株的品系，放弃这次杂交。",
                         "An orange flower marks the pollinated vine. When ripe, right-click with an empty hand to collect a bag of offspring. Try glass overhead for the next cross. Shearing saves the mother's line and discards this cross.")),
                cards([("pollination_brush", "field_pollination", "人工授粉", "Pollination"),
                       ("grape", "field_selection", "作物架选育", "Selection"),
                       ("seed_tape", "field_seed_farm", "扩种", "Seed plots"),
                       ("hanging_lantern_fruit", "field_harvest", "田间采收", "Harvest")])),
            section("next", t("选育还是查阅配方", "Choose your next step"),
                inline(t("把{mhera:crop_seed_bag}种到{mhera:crop_stick}上。鉴定能看出性状，想让性状稳定，还要挑选后代继续育种。稳定后才能把种子袋里的品系种回普通耕地。",
                         "Plant the {mhera:crop_seed_bag} on a {mhera:crop_stick}. Scanning reveals traits. Select offspring for further crosses to stabilize the line before returning it to farmland.")),
                topic("mhera:crop_breeding", t("机电纪元的作物架育种", "Breeding on Machinera crop sticks"))
                + " · " + topic("brewing_flavors", t("选出酿酒风味", "Selecting flavors"))
                + " · " + topic("brewing_guide", t("酿造指南", "Brewing guide")),
                topic("field_crosses", t("查看全部八种杂交作物的亲本和环境（含答案）",
                                          "Show all eight crosses, including parents and sites"))),
        ], t(["育种", "田间授粉", "杂交种子", "农厨纪元"], ["breeding", "pollination", "hybrids", "Cultivera"]))

    add("field_pollination", t("采粉与人工授粉", "Collecting and applying pollen"),
        t("认准花期和母株。副手拿带花粉的刷子，可以用作物分析器查条件。",
          "Check flowering stage and the mother plant. A loaded brush in the off hand lets the Cropnalyzer suggest sites."),
        "silk_brush", [
            section("overview", t("花粉从哪里来", "Pollen sources"),
                inline(t("普通田里的作物从第 4 阶段到成熟的第 7 阶段都能采粉和授粉。野生植株只能供粉。作物架上的植株要等成熟才能采粉，杂草不能供粉。",
                         "Field plants can donate and receive pollen from stage 4 through maturity at stage 7. Wild plants can only donate. Wait for crops on sticks to ripen before collecting pollen. Weeds cannot donate.")),
                inline(t("{pollination_brush}采一次能授粉一株。用{honey_flax}制成的{silk_brush}一次能授粉四株。潜行采粉会换掉刷上剩余的花粉。",
                         "One loaded {pollination_brush} covers one plant. A {silk_brush} made with {honey_flax} covers four. Sneak while collecting to replace any pollen left on the brush."))),
            section("site", t("检查母株", "Inspect the mother plant"),
                inline(t("把带花粉的刷子放到副手，主手拿{mhera:cropnalyzer}，站直右击母株。分析器会列出可用的棚顶或底块。只检查母株所在的位置，供粉株附近的布置不影响结果。",
                         "Hold the loaded brush in your off hand and the {mhera:cropnalyzer} in your main hand. Use it on the mother without sneaking to check canopy or soil options. Only the mother's site counts.")),
                t("换回刷子授粉。母株一旦出现橙色花标，后代就已确定。再换棚顶或底块，只会影响以后的授粉。",
                  "Switch back to the brush to pollinate. Once the orange flower appears, the offspring is fixed. Later changes to the canopy or soil only affect future crosses.")),
            section("blocked", t("刷子没有生效", "If the brush has no effect"),
                t("先看生长阶段，再看母株标记。蓝色保留株和绿色制种株要用分析器潜行右击，切回生产后才能授粉。已授粉的植株要先收种。",
                  "Check the growth stage and marker. Sneak and use the analyzer on blue reserved parents or green seed plants to cycle back to production. Collect any pending offspring first."),
                topic("field_crosses", t("核对亲本、棚顶和底块", "Check the parents and the site"))),
        ], t(["花粉", "采粉刷", "母株", "开花"], ["pollen", "brush", "mother plant", "flowering"]))

    sections = [section("overview", t("看母株的位置", "Read the mother's site"),
        t("以下四组亲本各有两种结果。底块放在紧贴耕地的正下方。棚顶在植株正上方一格，或中间留一格空气。普通玻璃块既能做棚顶，也能做底块，位置取决于亲本。",
          "The following sections reveal all outcomes. Put the base block directly under the farmland. Place a canopy above the plant with at most one air block in between. Plain glass can be either a canopy or a base, depending on the parents."))]
    for group, (mother, pollen, results) in PAIRS.items():
        site = t(CROPS[mother]["zh"], book.name(mother))
        title = site + " × " + book.name(pollen)
        if group == "vines":
            rule = t("两种藤蔓都能做母株。母株旁边的东南西北四个方向中，至少有一格必须立着木栅栏。平时能支撑藤蔓的绳索不能代替这段栅栏。",
                     "Either vine can be the mother. A wooden fence must be directly north, south, east or west of it. A supporting rope alone does not satisfy this cross.")
        elif group == "grain":
            rule = t("玉米和高粱都能做母株。给高秆留出头顶一格，把底块放在母株的耕地下方。",
                     "Either grain can be the mother. Leave room above for the upper stalk and put the base block under the mother's farmland.")
        else:
            rule = t("从作物架上成熟的" + link(pollen) + "采粉，再给普通田里的" + link(mother, site) + "授粉。看母株的底块。",
                     "Collect pollen from mature " + link(pollen) + " on a crop stick. Apply it to " + link(mother) + " in the field. Check the base block under that plant.")
        sections.append(section(group, title, rule, *[
            t(zh + " → ", en + " → ") + link(key) + " · " + link(CROPS[key]["seed"])
            for key, zh, en in results]))
    add("field_crosses", t("田间杂交对照表", "Field cross reference"),
        t("四组亲本各有两种结果。本页列出所有杂交条件，想自己试种可以先查人工授粉。",
          "Each of four parent pairs has two outcomes. This reference reveals the sites for every cross."),
        "dewberry", sections, t(["杂交配方", "树叶棚", "玻璃棚", "底块"], ["crosses", "canopies", "base blocks"]))

    rows = [(t(CROPS[key]["zh"], book.name(key)), *[pair[book.i] for pair in FORMS[key]]) for key in CROPS if key in FOUNDERS]
    rows.append((t("八种杂交作物", "All eight hybrids"), *[pair[book.i] for pair in FORMS["dewberry"]]))
    add("field_selection", t("从田间到作物架", "From farmland to crop sticks"),
        t("田间收种能找到新品系。选留后代，逐项固定生长、产量和抗性，以及分型与风味。",
          "Field pollination starts a line. Select offspring to stabilize growth, gain, resistance, form and flavor independently."),
        "grape_seeds", [
            section("overview", t("保住选中的植株", "Save the chosen line"),
                inline(t("用{mhera:cropnalyzer}鉴定田里收来的种子袋。在空交叉架两侧各放一座作物架，种下两株相同品种的作物。亲本不足时，可以先用剪刀对成熟的架上植株留种，再栽下第二株。",
                         "Scan the new bags with a {mhera:cropnalyzer}. Plant two bags of the same species on opposite sides of an empty crossing stick. If you have only one plant, use shears on it when ripe and plant the saved seed beside the crossing.")),
                t("从交叉架选出合意的后代，让它接替亲本。每项性状连续保留三代就会稳定。田间再次授粉得到的是新一轮候选种，稳定进度从头计算。",
                  "Choose an offspring on the crossing stick to replace a parent. Each trait stabilizes after three generations of selection. Pollinating a field plant again starts the offspring's counters from zero."),
                topic("mhera:crop_selection", t("查看性状继承与主亲本规则", "Inheritance and the main parent"))),
            section("forms", t("同一作物的两个分型", "Two forms of each crop"),
                table(t(["作物", "分型一", "分型二"], ["Crop", "First form", "Second form"]), rows),
                inline(t("丰产型每茬多收一份，丰花型多收一份花穗。多籽型的优势要在制种时才能看到。酿酒可以选{brewing_sorghum}，磨粉则留{flour_sorghum}。",
                         "High Yield adds one unit per harvest. Many Cones adds one hops cone. Extra Seeds matters when producing seed. Choose {brewing_sorghum} for mash or {flour_sorghum} for milling.")),
                topic("brewing_flavors", t("用苔藓块或蜂蜜块引导风味", "Selecting flavors with moss or honey"))
                + " · " + topic("field_seed_farm", t("品系稳定后扩种", "Multiplying a stable line"))),
        ], t(["品系", "性状", "分型", "三代", "稳定"], ["line", "traits", "form", "stability"]))

    add("field_seed_farm", t("留种、制种与播种带", "Saving seed and sowing rows"),
        t("从一株留一袋，或用稳定品系一次收多袋。播种带最多能装 16 份种子。",
          "Save one bag by hand or multiply a stable line. A seed tape carries up to 16 seeds."),
        "seed_tape", [
            section("overview", t("田间标记", "Field markers"),
                inline(t("对成熟植株使用剪刀，放弃这一茬收成，保留母株品系的一袋种子。灯笼果要潜行剪取才能留种。已授粉的母株若要收取后代，务必空手采收。",
                         "Shear a ripe crop to trade the harvest for one bag of the mother's seed. Sneak while shearing lantern fruit to save seed. To take the offspring of a pollinated plant, pick with an empty hand.")),
                table(t(["标记", "手动收获", "收割机"], ["Marker", "Hand harvest", "Harvester"]),
                      t([["橙色花标", "空手收后代", "跳过"], ["蓝色保留株", "可采粉", "跳过"],
                         ["绿色制种株", "2 袋，多籽型 4 袋", "收种"], ["晚收葡萄", "等晚收标记再摘", "等到晚收"]],
                        [["Orange flower", "Empty hand for offspring", "Skips"], ["Blue parent", "Collect pollen", "Skips"],
                         ["Green seed plant", "2 bags, 4 with Extra Seeds", "Collects seed"], ["Late grapes", "Wait for late harvest", "Waits"]]))),
            section("scale", t("品系稳定后", "After stabilization"),
                inline(t("把稳定的种子袋种回耕地。潜行用{mhera:cropnalyzer}把生产株切到保留亲本，再切到制种。给{mhera:crop_harvester}打开农田选项，它才会进入普通田。",
                         "Plant a stable seed bag on farmland. Sneak and use the {mhera:cropnalyzer} to cycle from production through reserved parent to seed production. Enable field harvesting on the {mhera:crop_harvester} to cover farmland.")),
                inline(t("也可以用{mhera:seed_sorter}筛出合适的种子袋，再放入{mhera:seed_producer}。机器保留样本，每批产四袋。{organic_chamber}只接受基础作物的普通样本。",
                         "Use the {mhera:seed_sorter} to pick out suitable bags. The {mhera:seed_producer} keeps the sample and makes four bags per batch. The {organic_chamber} only copies ordinary samples of founding crops."))),
            section("tape", t("沿一行耕地播种", "Planting a row"),
                inline(t("主手拿{seed_tape}，副手拿同一稳定品系的种子袋。朝着要播种的方向右击耕地，最多播 16 格，遇到非耕地就停。潜行右击耕地可预装种子，副手留空时同样操作可取回余种。",
                         "Hold the {seed_tape} in your main hand and bags of one stable line in the other. Face along a row and use it on farmland. It covers up to 16 blocks, stopping at a gap in the farmland. Sneak and use the tape on farmland to load seed. Repeat with an empty off hand to unload."))),
        ], t(["留种", "制种", "播种带", "种子袋", "分选"], ["seed bag", "seed production", "seed tape", "sorting"]))

    add("field_harvest", t("田间生长与采收", "Field growth and harvest"),
        t("藤蔓不再生长、收割机跳过葡萄或剪刀只收种子时，可以按田里的状态逐项检查。",
          "Check plant height, supports, harvest timing and tool choice when a field stops producing."),
        "late_grape", [
            section("overview", t("停在第 3 阶段", "Stuck at stage 3"),
                t("先检查根部的光照，普通品系需要亮度至少为 9。藤蔓旁立木栅栏，或在正上方挂能支撑藤蔓的绳索。高秆要留出上半株的位置。",
                  "Keep light at the roots at 9 or higher. Set a wooden fence beside a vine or suspend a compatible rope above it. Tall crops need room for the upper stalk."),
                t("藤蔓　", "Vines · ") + book.join(link(k) for k in CROPS if k in VINES),
                t("高秆　", "Tall crops · ") + book.join(link(k) for k in CROPS if k in TALL)),
            section("late", t("晚收与多汁", "Late or juicy grapes"),
                inline(t("耐挂葡萄在成熟后再等 1,200 刻（60 秒），出现标记后可摘{late_grape}。提前采收得到普通葡萄，晚收时少一串，最少留一串。收割机在生产田里会等到晚收。",
                         "Leave late-ripening grapes for 1,200 ticks (60 seconds) after maturity to get {late_grape}. Picking early yields ordinary grapes. A late harvest yields one fewer bunch, with a minimum of one. Harvesters wait for the late crop.")),
                inline(t("{juicy_grape}无需等待，一串可榨出 250 mB 葡萄汁。四串可酿成一批{bottle/wine/red_wine/young|红葡萄酒}。",
                         "Pick {juicy_grape} as soon as they ripen. Press one bunch for 250 mB of juice or use four to make {bottle/wine/red_wine/young|red wine}."))),
            section("cluster", t("整串灯笼果", "Lantern fruit clusters"),
                inline(t("生产株成熟后，空手摘散果，站直用剪刀取{hanging_lantern_fruit}，潜行使用剪刀留种。果串可以挂在方块底面，摘完四颗果实后熄灭。",
                         "Pick a ripe production plant by hand for loose fruit. Shear it standing up for a {hanging_lantern_fruit}, or sneak and shear to save seed. Hang the cluster from a block. Its light goes out after you pick all four fruits."))),
        ], t(["采收", "晚收", "灯笼果串", "支架"], ["harvest", "late grapes", "lantern fruit", "trellis"]))

    # Contributed by Cultivera's provider only, so Machinera never links to a missing book.
    book.save("bridges/" + book.lang + "/cultivera_fields", dict(
        id="cultivera_fields", category="crop_farming", order=20,
        title=t("农厨纪元的育种与酿造", "Cultivera breeding and brewing"),
        summary=t("把作物架上的花粉带到田里，再把新收的种子袋带回架上选育。",
                  "Take pollen from a mature crop stick to farmland and bring the new seed back for selection."),
        icon="cvera:pollination_brush", tags=t(["田间杂交", "授粉", "风味"], ["pollination", "field breeding", "flavor"]),
        item_bindings=[], sections=[
            section("overview", t("从作物架到田间", "From sticks to fields"),
                inline(t("用{pollination_brush}从成熟的{mhera:crop_flax}或{mhera:crop_shining}采粉。带到普通田里给相配的母株授粉，等母株成熟后空手收种。把新得到的{mhera:crop_seed_bag}种到架上。",
                         "Use a {pollination_brush} on mature {mhera:crop_flax} or a {mhera:crop_shining}. Pollinate a compatible field plant and collect its offspring with an empty hand when ripe. Plant the new {mhera:crop_seed_bag} on a stick.")),
                cards([("pollination_brush", "field_breeding", "田间杂交", "Breeding"),
                       ("dewberry", "field_crosses", "亲本对照", "Crosses"),
                       ("seed_tape", "field_seed_farm", "制种播种", "Seed plots")])),
            section("cellar", t("收获后", "After harvest"),
                topic("brewing_flavors", t("选育酿酒风味", "Select brewing flavors")) + " · "
                + topic("brewing_guide", t("酿造指南", "Brewing guide")) + " · "
                + topic("brewing_industrial", t("工业酿酒与发电", "Industrial brewing and power"))),
        ]))
