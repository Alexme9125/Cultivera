"""System guides for the cellar, published without claiming any item-page binding."""

import wine_lang as wine
from catalog_data import GRADES, industrial_routes


def _section(anchor, title, *blocks):
    return dict(id=anchor, title=title, blocks=list(blocks))


def _table(headers, rows):
    return dict(type="table", headers=list(headers), rows=[list(row) for row in rows])


def pages(book):
    """Build the same eight stable, cross-linked articles for each client language."""
    # The item writer imports this module too. Defer the shared lookup tables until publication.
    from wiki_book import ALE, FINISHES, FLAVORS, PAIRINGS

    t = book.t
    i = book.i
    titles = {
        "guide": t("酿造指南", "Brewing guide"),
        "barrels": t("封桶、陈酿与蒸馏", "Aging and distilling"),
        "flavors": t("风味选育与采收", "Breeding for flavor"),
        "casks": t("烘烤木片与复合香型", "Wood and Reserve blends"),
        "ale": t("青露白啤的四种合酿风味", "Dewberry White Ale"),
        "pairings": t("餐酒搭配与风味效果", "Flavors and pairings"),
        "alcohol": t("酒意与醒酒", "Alcohol and sobering up"),
        "industrial": t("工业酿酒、精馏与发电", "Brewing for power"),
    }

    def topic(key):
        return book.topic("brewing_" + key, titles[key])

    def text(cn, en):
        return dict(type="paragraph", text=book.links(t(cn, en)))

    def card_label(key):
        # Cards have only 70 pixels for the label. The linked page has the full item name.
        if key.startswith("bottle/wine/dewberry_ale/"):
            return next(g[i + 1] for g in GRADES if key.endswith("/" + g[0]))
        if key == "industrial_brewer" and i:
            return "Brewer"
        return book.name(key)

    def shelf(title, keys):
        return dict(
            type="item_showcase",
            title=title,
            items=[dict(item="cvera:" + key, label=card_label(key),
                        target="cvera:" + key.replace("/", "_") + "#overview") for key in keys],
        )

    def publish(key, summary, icon, sections, tags, refs):
        sections.append(_section("related", t("相关条目", "Related guides"),
                                 dict(type="bullets", items=[topic(k) for k in refs])))
        book.guide("brewing_" + key, "cellar_guides", titles[key], summary, icon,
                   sections, list(dict.fromkeys(tags)))

    def flavor(note):
        return wine.NOTES[note][i]

    def benefit(note):
        return wine.NOTES[note][2 + i].replace("%%", "%")

    def meal(note):
        return wine.MEALS[PAIRINGS[note]][i]

    def batch_cost(machine):
        spec = book.machines[machine]
        return int(spec["fe_per_tick"]) * int(spec["ticks"])

    field = book.topic("field_breeding", t("田间杂交", "Field pollination"))
    frames = book.link("mhera:crop_breeding", t("作物架育种", "Breeding on crop sticks"))
    crops = list(FLAVORS)
    notes = list(dict.fromkeys(note for pair in FLAVORS.values() for note in pair))

    publish(
        "guide",
        t("同样四串葡萄，酒桶能酿四瓶红葡萄酒，工业酿酒机能酿一桶原酒供精馏。投料前先选好用途。",
          "Four bunches of grapes yield four bottles of red wine in a barrel or a bucket of industrial brew for ethanol. Choose the route before loading."),
        "barrel",
        [
            _section(
                "overview", t("第一批葡萄怎么用", "Your first grape harvest"),
                text("想喝酒，先给{barrel}注入 1,000 mB 水，把目标设为标准。放入 4 串{grape}，最后放 4 个玻璃瓶。封桶后等 5 分钟，取出 4 瓶{bottle/wine/red_wine/young}。",
                     "For a drink, fill a {barrel} with 1,000 mB of water and select Standard. Add four bunches of {grape|grapes}, then four glass bottles. Five minutes after sealing, collect four bottles of {bottle/wine/red_wine/young}."),
                text("想发电，把同样的葡萄和水送入{industrial_brewer}。用管道把工业果酒送到{rectifier}，直接精馏可得 160 mB {mhera:ethanol}。这条路线不需要瓶子。",
                     "For power, feed the same grapes and water into an {industrial_brewer}. Pipe the industrial fruit wine to a {rectifier} for 160 mB of {mhera:ethanol} by direct rectification. No bottles are required."),
                text("食用酒和酒醪按物品运输。工业酒按流体运输，不能饮用。酒桶和蒸馏机都不会向管道输出食用酒。",
                     "Transport wine for drinking and mash as bottled items. Industrial brews travel through fluid pipes and cannot be drunk. Barrels and distillers never export drinkable wine as a fluid."),
            ),
            _section(
                "choices", t("挑酒、选种与配餐", "Choosing a drink and a crop"),
                text(f"酒款决定基础增益，品质决定它持续多久。要让同一种酒适合不同用途，先看{field}和{frames}，再挑带风味的收获物。酿酒时可加木片扩展配餐，或用冰冷浸。",
                     f"The drink sets the base bonus and its grade sets the duration. For different uses of the same drink, see {field} and {frames} to select flavorful produce. Toasted chips add food pairings, while ice allows a cold steep."),
                text("只安装机电纪元和农厨纪元可以制作 18 款酒。农夫乐事或森罗厨房的大米可酿清米酒，森罗厨房的干茶叶还能用来酿茶香米酒。森罗酒馆另有冰葡萄可酿冰葡萄酿。",
                     "Machinera and Cultivera provide 18 drinks. Rice from Farmer's Delight or Kaleidoscope Cookery adds rice wine. Dried tea leaves from Kaleidoscope Cookery allow tea rice wine, and ice grapes from Kaleidoscope Tavern allow ice wine."),
                shelf(t("酒庄与工厂", "Cellar and factory"),
                      ["barrel", "iron_barrel", "distiller", "industrial_brewer", "rectifier"]),
            ),
            _section(
                "journal", t("随身查阅酿酒手册", "Reading the cellar journal"),
                text("主手拿普通书右击酒桶或铁皮酒桶，在聊天栏查阅手册。再次右击翻页，潜行右击返回上一页。全书 13 页，翻页不消耗书。",
                     "Use a regular book in your main hand on either barrel to read the journal in chat. Use it again to turn the page or sneak to go back. The journal has 13 pages and does not consume the book."),
                text("从设备取出成酒或亲自饮用，就能记录风味。尝过带桶香的佳品后，手册会提示匹配的木片。酿出并取走典藏组合后，手册会写出香型和效果。第一次酿造就能直接试用正确的搭配。",
                     "Collect a finished bottle from the machine or drink it to record the flavor. A Premium bottle with a wood finish reveals which chips to try. Collect a successful Reserve blend to see its name and effect. All combinations work even before you discover them."),
            ),
        ],
        [t("酿酒手册", "Cellar journal"), t("酿酒", "Brewing"), t("酒庄", "Winery"), t("工业酒", "Industrial brews"),
         t("酒醪", "Mash"), t("酒瓶", "Bottles"), t("乙醇", "Ethanol")],
        ["barrels", "flavors", "casks", "ale", "pairings", "alcohol", "industrial"],
    )

    rounds = []
    for n, grade in enumerate(GRADES, 1):
        times = []
        for machine in ("barrel", "iron_barrel"):
            seconds = n * int(book.machines[machine]["ticks"]) // 20
            times.append(f"{seconds // 60}:{seconds % 60:02d}")
        rounds.append([grade[i + 1] + t(f" · {grade[3] // 20} 秒", f" · {grade[3] // 20} s"), *times])
    publish(
        "barrels",
        t("每批备齐 4 个玻璃瓶、1,000 mB 水和配方原料。开阀时只结算已经完成的轮次。",
          "Supply four bottles, 1,000 mB of water and the ingredients per batch. Only completed rounds count when opening the valve."),
        "iron_barrel",
        [
            _section(
                "overview", t("先选品质和批数", "Set the grade and batch count"),
                text("{barrel}一次酿一批，{iron_barrel}可同时酿同一配方的 1 至 4 批。四批红葡萄酒共需 16 串葡萄、16 个玻璃瓶和 4,000 mB 水。要加木片，四批需要 4 份同种烘烤木片。",
                     "A {barrel} runs one batch. An {iron_barrel} runs one to four batches of a single recipe together. Four batches of red wine take 16 bunches of grapes, 16 bottles and 4,000 mB of water. A wood finish needs four portions of the same toasted chips for this run."),
                text("两种酒桶都不耗电。下表列出从封桶算起的累计时间（分:秒）和基础酒效时长。铁皮酒桶增加批数不增加耗时。",
                     "Neither barrel needs power. The table gives base effect duration and total brewing time from sealing in minutes and seconds. Extra batches in an iron barrel take no extra time."),
                _table(t(("品质与酒效", "酒桶", "铁皮酒桶"), ("Grade and effect", "Barrel", "Iron barrel")), rounds),
            ),
            _section(
                "opening", t("提前开阀会得到什么", "Opening the valve early"),
                text("原料到齐后自动封桶。达到目标品质会自动装瓶。以酒桶酿典藏为例，第 8 分钟开阀取标准，第 12 分钟开阀取佳品。想继续陈酿，要在开阀前决定。",
                     "The barrel seals once all inputs are ready and bottles automatically at the target grade. For a Reserve batch in a wooden barrel, opening at minute eight yields Standard and opening at minute twelve yields Premium. Opening ends aging."),
                dict(type="callout", style="warning", title=t("首轮未满", "Before the first round ends"),
                     text=t("中止只退玻璃瓶。已投入的水、原料和木片或冰都会损失。", "Aborting returns only the glass bottles. Water, ingredients and any chips or ice are lost.")),
            ),
            _section(
                "finish", t("原酿、冷浸或木片熟成", "Plain, cold-steeped or wood-finished"),
                text("工艺槽留空也能酿到典藏。每批加 1 块冰做冷浸，单饮即可获得配餐加成，风味时长减半，基础酒效时长不变。冷浸和木片共用同一格，只能选一种。",
                     "An empty finish slot still allows Reserve grade. One block of ice per batch grants paired strength immediately and halves flavor duration without shortening the base effect. Ice and chips share a slot, so choose one."),
                text(f"使用烘烤木片时，第二轮才有桶香。第三轮时木片与原料风味相配，必定酿出对应的复合香型。查阅{topic('casks')}选择木材。",
                     f"Toasted chips add a wood finish in round two. In round three a matching flavor and wood always form the corresponding blend. See {topic('casks')} to choose a wood."),
            ),
            _section(
                "distilling", t("四瓶原料蒸成两瓶烈酒", "Four bottles in, two spirits out"),
                text(f"{{distiller}}每次收 4 瓶同种且品质、风味和工艺一致的原酒或酒醪，退回 2 个空瓶。两瓶烈酒继承品质、风味和桶香。每次消耗 {batch_cost('distiller'):,} FE，耗时 200 刻。酒醪不能直接喝。",
                     f"The {{distiller}} takes four bottles of the same wine or mash with matching grades, flavors and finishes. It returns two empty bottles and two spirits that retain those traits. Each run costs {batch_cost('distiller'):,} FE over 200 ticks. Mash cannot be drunk."),
                _table(t(("原酒或酒醪", "蒸馏成品"), ("Wine or mash", "Spirit")), [
                    [book.name("bottle/" + source + "/young"), book.name("bottle/wine/" + product + "/young")]
                    for source, product in (
                        ("mash/sorghum_spirit", "sorghum_spirit"), ("mash/corn_whiskey", "corn_whiskey"),
                        ("wine/red_wine", "brandy"), ("wine/sweet_wine", "sorghum_rum"),
                        ("wine/millet_wine", "millet_spirit"),
                    )
                ]),
                text("表中以标准品质为例。要做{bottle/wine/brandy/reserve}，先酿足 4 瓶{bottle/wine/red_wine/reserve}。",
                     "The examples use Standard grade. For {bottle/wine/brandy/reserve}, first brew four bottles of {bottle/wine/red_wine/reserve}."),
            ),
        ],
        [t("提前开阀", "Early opening"), t("冷浸", "Cold steep"), t("中止", "Abort"),
         t("目标品质", "Target grade"), t("蒸馏机", "Distiller"), t("铁皮酒桶", "Iron barrel")],
        ["guide", "flavors", "casks", "ale", "alcohol"],
    )

    publish(
        "flavors",
        t("十种酿酒作物各有两种风味。首次同种选育时，苔藓块与蜂蜜块可以分别引导两个方向。",
          "Ten crops each have two possible flavors. Moss and honey blocks guide the first selection between two unflavored parents of the same species."),
        "pollination_brush",
        [
            _section(
                "overview", t("先选品种，再选风味", "Select the crop, then the flavor"),
                text(f"想酿花香红葡萄酒，先在母株的耕地下放苔藓块，再用{{pollination_brush}}给两株无风味的葡萄做同种授粉。收下后代种子袋，种到作物架上，就能收获带花香的葡萄。要蜜甜风味，另取两株无风味亲本，把底块换成蜂蜜块。操作见{field}。",
                     f"For floral red wine, cross two unflavored grapevines with a {{pollination_brush}}. Put moss below the mother's farmland. Plant the offspring seed bag on a crop stick to grow floral grapes. For honeyed grapes, use a fresh pair of unflavored vines over a honey block. See {field}."),
                text("其他底块会随机选出一种风味。亲本已有风味后，换底块不会改香。品种间杂交可获得青露果等新作物，随后再用两株同种后代选育风味。",
                     "Other substrates give a random first flavor. Changing the block cannot rewrite a selected flavor. A cross between species may produce a new crop such as a dewberry. Breed two plants of that species to select its flavor."),
            ),
            _section(
                "directions", t("首次同种选育的底块", "First selection by substrate"),
                _table(t(("作物", "苔藓块", "蜂蜜块"), ("Crop", "Moss block", "Honey block")),
                       ([book.name(crop), flavor(first), flavor(second)]
                        for crop, (first, second) in FLAVORS.items())),
                text("玉米和蜜秆粱都能选出焦糖香，合计有 19 种原料风味。风味与多汁、耐挂等分型独立，同一株葡萄可以兼有耐挂和花香。",
                     "Corn and honey sorghum share caramel, so there are 19 distinct ingredient flavors in total. Flavor is independent of traits such as Juicy and Late Ripening. A vine can be both late-ripening and floral."),
            ),
            _section(
                "line", t("固定风味与扩种", "Stabilizing a line"),
                text(f"未稳定的植株已经能收获带风味的作物。想批量制种，在{frames}中连续保留目标风味三代，并分别固定生长、产量和抗性以及分型。",
                     f"Harvest flavored produce as soon as the trait appears. For bulk seed production, retain the desired flavor for three generations on crop sticks. Stabilize growth, gain, resistance and form as well. See {frames}."),
                text("只有一方稳定时，后代优先继承该亲本的风味。两个不同风味都稳定时，以主亲本为准。田间授粉以母株为主亲本。两种风味都没稳定时，记得逐株检查后代。",
                     "A stable flavor takes priority. If both parents have different stable flavors, the primary parent decides. The mother is primary in the field. Inspect the offspring individually when neither flavor is stable."),
                shelf(t("十种可选育风味的作物", "Crops with flavor traits"), crops),
            ),
            _section(
                "harvest", t("收获物会改变酒方", "Which harvest belongs in the barrel"),
                text("耐挂葡萄成熟后在田间再等 1,200 刻（1 分钟）可采{late_grape}，每茬会少一些。想要普通红葡萄酒，也可每批放 4 串{juicy_grape}。将同种、同风味的果实攒够一批再投料。",
                     "Leave a mature late-ripening vine in the field for 1,200 more ticks (one minute) to pick {late_grape|late harvest grapes} at a lower yield. Four bunches of {juicy_grape|juicy grapes} can make regular red wine. Collect enough of one product and flavor for the entire batch."),
                text("酿酒用 4 份普通高粱或 3 份{brewing_sorghum}都能得到 4 瓶高粱酒醪。珍珠粟酿饮用酒时直接投入{pearl_millet}，送工业酿酒机时则先脱粒成{millet_grain}。",
                     "Four ordinary sorghum grains or three {brewing_sorghum|brewing sorghum grains} yield four bottles of mash. Put {pearl_millet} straight into the barrel for a drink. For the industrial brewer, thresh it into {millet_grain} first."),
            ),
        ],
        [t("风味遗传", "Flavor inheritance"), t("稳定", "Stability"), t("苔藓块", "Moss block"),
         t("蜂蜜块", "Honey block"), *(book.name(k) for k in crops), *(flavor(n) for n in notes)],
        ["guide", "barrels", "casks", "ale", "pairings"],
    )

    casks = [
        _section(
            "overview", t("先查原料风味，再选木片", "Match the flavor to a wood"),
            text("把一根原木或菌柄合成 8 份木片，再用熔炉或烟熏炉烘烤。1.19.2 版可用 1 份{birch_chips}和 1 朵粉红色郁金香合成 1 份{cherry_chips}，仍需烘烤。",
                 "Craft a log or stem into eight portions of chips, then toast them in a furnace or smoker. On 1.19.2, combine {birch_chips} with a pink tulip for one portion of {cherry_chips}, then toast those chips."),
            text("封桶前每批放 1 份烘烤木片。满两轮后，即使没有形成复合香型，桶香也能让更多食物触发原料的配餐效果。满三轮时，下面列出的组合还会获得额外效果。",
                 "Add one portion of toasted chips per batch before sealing. After two rounds the finish expands the range of foods that can trigger the ingredient's bonus. After three rounds the combinations below also grant a blend effect."),
            text("例如，花香葡萄加{toasted_cherry_chips}，酿到佳品时可用水果或甜点配餐。酿到典藏会形成春樱花香，饮用后第 3 秒和第 6 秒还能各恢复 1 点生命。",
                 "For example, floral grapes and {toasted_cherry_chips} pair with fruit or desserts at Premium grade. At Reserve grade, Spring blossom heals an extra 1 health after three seconds and again after six."),
        )
    ]
    casks[0]["blocks"].append(dict(type="paragraph", text=" · ".join(
        book.topic("brewing_casks#wood_" + wood, wine.WOODS[wood][i]) for wood in FINISHES
    )))
    for wood, (families, partners) in FINISHES.items():
        chip = "toasted_" + wood + "_chips"
        finish = wine.WOODS[wood][i]
        foods = book.join(wine.MEALS[k][i] for k in families)
        casks.append(_section(
            "wood_" + wood, finish,
            text(f"{book.link(chip)}可增加配餐选择，包括{foods}。",
                 f"{book.link(chip)} also allow pairings with {foods.lower()}."),
            _table(t(("原料风味", "典藏香型", "额外效果"), ("Flavor", "Blend", "Extra effect")),
                   ([flavor(note), wine.BLENDS[note][i], wine.BLENDS[note][2 + i].replace("%%", "%")]
                    for note in partners)),
        ))
    publish(
        "casks",
        t("十种烘烤木片对应 19 种典藏组合。第二轮增加配餐选择，第三轮才形成复合香型。",
          "Ten woods give 19 Reserve blends. Round two adds food pairings. Round three brings out a matching blend."),
        "toasted_oak_chips", casks,
        [t("木片", "Wood chips"), t("桶香", "Finish"), t("复合香型", "Blend"),
         *(wine.WOODS[wood][i] for wood in FINISHES), *(wine.BLENDS[n][i] for n in notes)],
        ["guide", "flavors", "barrels", "pairings"],
    )

    publish(
        "ale",
        t("青露果与金香穗都来自葡萄和啤酒花。两种收获物的风味搭配决定青露白啤的四种结果。",
          "Dewberries and Golden Hops come from the same parents. Their two flavors apiece give four possible notes in Dewberry White Ale."),
        "bottle/wine/dewberry_ale/young",
        [
            _section(
                "overview", t("同一对亲本，两种棚顶", "One pair of parents, two canopies"),
                text(f"在母株旁放木栅栏，用葡萄与啤酒花做{field}。树叶棚下得到{{dewberry}}，玻璃棚下得到{{golden_hops}}。再分别做同种选育，挑出想要的两种风味。",
                     f"Put a wooden fence beside the mother and cross grapes with hops using {field}. A leaf canopy gives {{dewberry|dewberries}} and a glass canopy gives {{golden_hops}}. Select a flavor within each species before harvesting."),
                text("先放 2 份青露果，再放 3 份小麦和 1 份金香穗，备好 1,000 mB 水，最后放 4 个玻璃瓶。封桶后锁定青露白啤配方，自动投料时就会等齐三种原料。",
                     "Load two dewberries first, followed by three wheat and one portion of Golden Hops. Supply 1,000 mB of water and add four glass bottles last. Lock the ale recipe once the barrel seals so automation waits for all three ingredients."),
                text("如果先备齐小麦和金香穗，并放好水与玻璃瓶，未锁定配方的酒桶可能会提前酿成{bottle/wine/fruit_beer/young}。",
                     "If wheat, Golden Hops, water and bottles arrive before the berries, an unlocked barrel can seal with the recipe for {bottle/wine/fruit_beer/young}."),
            ),
            _section(
                "combinations", t("两种原料都有风味时", "When both ingredients have a flavor"),
                _table(t(("青露果", "金香穗", "合酿风味"), ("Dewberry", "Golden Hops", "Ale flavor")),
                       ([flavor(berry), flavor(hops), flavor(result)]
                        for result, (berry, hops) in ALE.items())),
                text("只有一种原料带风味时，酒会保留它的风味。四种合酿风味仍可搭配木片扩展配餐，但不会再形成典藏复合香型。",
                     "If just one ingredient has a flavor, the ale keeps that note. Chips can add food pairings to the four combined notes, but none forms a further Reserve blend."),
            ),
            _section(
                "tasting", t("单饮与配餐", "Drinking with or without food"),
                _table(t(("风味", "配餐", "效果"), ("Flavor", "Food", "Effect")),
                       ([flavor(note), meal(note), benefit(note)] for note in ALE)),
                shelf(t("各档酒效与酿造时间", "Effects and brewing times by grade"),
                      ["bottle/wine/dewberry_ale/" + g[0] for g in GRADES]),
            ),
        ],
        [book.name("dewberry"), book.name("golden_hops"), t("合酿", "Co-fermentation"),
         t("果香啤酒", "Fruit Beer"), *(flavor(n) for n in ALE)],
        ["guide", "flavors", "barrels", "pairings"],
    )

    pairs = [
        _section(
            "overview", t("先吃后喝，或先喝后吃", "Pairing before or after a drink"),
            text("单饮就有酒款和原料风味的效果。饮酒前 30 秒内，或饮酒后基础酒效仍在时，吃一道相配的食物即可增强风味。罐头沿用原食材的类别。每瓶只增强一次，后吃只补差额。",
                 "The drink and its flavor take effect on their own. Eat a matching food in the 30 seconds before drinking or while the base bonus lasts. Cans count as their original ingredient. Each bottle pairs once. Eating afterwards grants only the difference."),
            text("花香红葡萄酒单饮恢复 2 点生命。先吃苹果再喝酒，一次恢复 4 点。先喝酒再吃{can/minecraft/apple}，会补回另外 2 点。再吃水果不会重复触发。",
                 "A floral red wine heals 2 health. Eat an apple first and it heals 4 health at once. If you drink first, {can/minecraft/apple} supplies the other 2 health. Another fruit will not trigger the bonus again."),
            text(f"表内列出各风味相配的食物。佳品和典藏还可按{topic('casks')}搭配其他料理。冷浸直接按配餐强度结算，风味时长减半，进食不会再次增强。",
                 f"These lists give the original food matches. For extra matches at Premium and Reserve grades, see {topic('casks')}. Cold steeping gives paired strength for half the flavor duration and cannot be enhanced again by eating."),
        )
    ]
    for key, title, group in (
        ("orchard", t("葡萄和果实", "Grapes and fruit"), ("grape", "dewberry", "moon_grape", "lantern_fruit")),
        ("hops", t("啤酒花和金香穗", "Hops and Golden Hops"), ("hops", "golden_hops")),
        ("grain", t("谷物与蜜秆粱", "Grains and honey sorghum"), ("sorghum", "corn", "honey_sorghum", "pearl_millet")),
    ):
        selected = dict.fromkeys(note for crop in group for note in FLAVORS[crop])
        pairs.append(_section(
            key, title,
            _table(t(("风味", "配餐", "单饮与配餐效果"), ("Flavor", "Food", "Alone and paired")),
                   ([flavor(note), meal(note), benefit(note)] for note in selected)),
        ))
    pairs.append(_section(
        "examples", t("带什么出门", "Packing for a trip"),
        text("下矿前可以用{bowl/sorghum_porridge}搭配粮香高粱烧，挖掘速度提高 20%。准备潜水时，带上熟鳕鱼和青酸青露果酒，水下呼吸可持续 40 秒。",
             "Before mining, pair {bowl/sorghum_porridge} with a grain-flavored sorghum spirit for 20% faster mining. For a dive, pack cooked cod and tart dewberry wine for 40 seconds of Water Breathing."),
        text(f"查找青柑和青桃，以及蜜橙和蜜桃的配餐，见{topic('ale')}。",
             f"For green citrus, green peach, sweet orange and honey peach pairings, see {topic('ale')}."),
    ))
    publish(
        "pairings",
        t("查阅 19 种原料风味的配餐与效果。饮酒前后都可以配餐，同一瓶酒只增强一次。",
          "Look up foods and bonuses for 19 ingredient flavors. Pair a meal before or after a drink, once per bottle."),
        "bowl/sorghum_porridge", pairs,
        [t("单饮", "Unpaired"), t("罐头", "Cans"), t("料理", "Meals"), *(flavor(n) for n in notes)],
        ["guide", "flavors", "casks", "ale", "alcohol"],
    )

    publish(
        "alcohol",
        t("酒意在 0 至 9 点之间累积。达到 7 点进入醉酒状态，降到 6 点就可以再次饮酒。",
          "Alcohol ranges from 0 to 9 points. At 7 points you become drunk. You can drink again at 6."),
        "bottle/juice/cvera/dewberry_punch",
        [
            _section(
                "overview", t("一瓶增加多少酒意", "Alcohol per bottle"),
                text("所有酒共用 5 秒饮用冷却。换酒会替换上一瓶的持续效果，酒意则继续累加。木片和冰，以及风味与品质，都不改变每瓶的酒意。可在酒瓶提示里查看饮用后的预计点数。",
                     "All alcoholic drinks share a five-second cooldown. Switching drinks replaces the previous lasting bonus, but alcohol accumulates. Grade, flavor, wood and ice do not change the points per bottle. Check the bottle tooltip before drinking."),
                _table(t(("酒类", "每瓶酒意"), ("Drink", "Points per bottle")), [
                    [t("啤酒，含青露白啤", "Beer, including Dewberry White Ale"), "+1"],
                    [t("果酒与未蒸馏的谷物酒", "Fruit wine and undistilled grain wine"), "+2"],
                    [t("蒸馏烈酒", "Distilled spirits"), "+3"],
                ]),
                text("例如，连续喝两瓶{bottle/wine/brandy/young}会累积 6 点酒意。此时再喝 1 瓶啤酒，啤酒照常生效，同时进入醉酒状态。",
                     "For example, two bottles of {bottle/wine/brandy/young} in quick succession give 6 points. Another beer still grants its effects and brings you to 7."),
            ),
            _section(
                "threshold", t("酒意状态", "Thresholds"),
                _table(t(("点数", "状态", "影响"), ("Points", "State", "Effect")), [
                    ["0", t("清醒", "Sober"), t("无惩罚", "None")],
                    [t("1 至 3", "1 to 3"), t("小酌", "Light"), t("无惩罚", "None")],
                    [t("4 至 6", "4 to 6"), t("微醺", "Tipsy"), t("不改变属性", "No attribute changes")],
                    [t("7 至 9", "7 to 9"), t("醉酒", "Drunk"), t("移速降低 10%，暂停饮酒", "Move 10% slower. No more alcohol.")],
                ]),
                text("酒意降至 6 点时，减速与饮用限制同时解除。牛奶可清除酒类增益，但不会降低酒意。",
                     "At 6 points, movement returns to normal and the drinking restriction ends. Milk can clear a drink's bonuses but cannot lower alcohol points."),
            ),
            _section(
                "recovery", t("缩短清醒时间", "Sobering up faster"),
                text("最后一次饮酒后，每过 20 秒减少 1 点。喝{bottle/juice/cvera/dewberry}后每点只要 15 秒，喝{bottle/juice/cvera/dewberry_punch}后只要 10 秒。两种饮料取较快的一种，再次饮酒会恢复原速并重新计时。",
                     "After your last alcoholic drink, one point fades every 20 seconds. {bottle/juice/cvera/dewberry} shortens this to 15 seconds and {bottle/juice/cvera/dewberry_punch} to 10. Only the faster rate applies. The next alcoholic drink restarts the timer at the normal rate."),
                _table(t(("从 9 点开始", "降至 6 点", "完全清醒"), ("From 9 points", "To 6", "To 0")),
                       ([label, t(f"{3 * seconds} 秒", f"{3 * seconds} s"), t(f"{9 * seconds} 秒", f"{9 * seconds} s")]
                        for label, seconds in ((t("自然消退", "Unaided"), 20), (t("青露果汁", "Juice"), 15),
                                               (t("蜜露果饮", "Punch"), 10)))),
                text("离线期间酒意不会消退。睡过整夜或死亡后酒意清零。要制作蜜露果饮，可用{juicer}加工青露果，再用{mhera:chemical_reaction_pool}加入{sorghum_syrup}。",
                     "Going offline pauses the timer. Sleeping through the night or dying clears all points. To make punch, press dewberries in a {juicer}, then add {sorghum_syrup} in a {mhera:chemical_reaction_pool}."),
            ),
        ],
        [t("微醺", "Tipsy"), t("醉酒", "Drunk"), t("冷却", "Cooldown"),
         book.name("bottle/juice/cvera/dewberry"), book.name("bottle/juice/cvera/dewberry_punch")],
        ["guide", "pairings", "barrels"],
    )

    ids, batches, passes = industrial_routes()
    types = ("FRUIT", "GRAIN", "MOLASSES")
    fluids = [ids[k] for k in (*types, "SPIRIT")]
    fluid_labels = [book.strings["fluid.cvera." + key] for key in fluids]
    kinds = t(("果酒", "谷物酒", "糖蜜酒"), ("Fruit", "Grain", "Molasses"))
    outputs = {(base, product): int(amount) for base, _, product, amount, _ in passes}
    direct = [outputs[k, "ETHANOL"] for k in types]

    # Both rice integrations use the same quantity. Keep a single row here and link to
    # the per-fluid articles above for the precise sources and optional boosted volumes.
    labels = {
        "minecraft:apple": t("苹果", "apples"),
        "minecraft:sugar": t("糖", "sugar"),
        "cvera:grape": t("葡萄", "grapes"),
        "cvera:millet_grain": t("脱粒粟米", "millet grains"),
        "kaleidoscope_cookery:rice": t("大米", "rice"),
    }
    grouped = {}
    for item, count, kind, amount in batches:
        name = labels[item] if item in labels else book.ingredient_name(item)
        choice = t(f"{name} ×{count}", f"{count} {name.lower()}")
        choices = grouped.setdefault((kind, amount), [])
        if choice not in choices:
            choices.append(choice)
    supplies = []
    for (kind, amount), choices in grouped.items():
        if len(choices) == 1:
            label = choices[0]
        elif len(choices) == 2:
            label = t(" 或", " or ").join(choices)
        else:
            label = t("、", ", ").join(choices[:-1]) + t(" 或", " or ") + choices[-1]
        supplies.append([kinds[types.index(kind)], label, f"{int(amount):,}"])
    brew = batch_cost("industrial_brewer")
    pass_cost = batch_cost("rectifier")
    cost = brew + 4 * pass_cost

    publish(
        "industrial",
        t("工业酿酒机将作物酿成原酒。发电可直接精馏，想从同一批作物多回收四分之一乙醇可先提浓。",
          "The Industrial Brewer turns crops into liquid brews. Rectify directly for power, or concentrate first for 25% more ethanol per crop."),
        "industrial_brewer",
        [
            _section(
                "overview", t("接通第一条产线", "Connecting the first line"),
                text("给{industrial_brewer}供电、供水，把工业酒用管道送进{rectifier}。选择精馏模式，将产出的{mhera:ethanol}送入{mhera:semifluid_generator}。工业酒不分品质，也不用木片和玻璃瓶。",
                     "Supply the {industrial_brewer} with water and power. Pipe its brew to the {rectifier} in Rectify mode and feed the {mhera:ethanol} into a {mhera:semifluid_generator}. Industrial brews have no grades and require neither chips nor bottles."),
                text(f"每批耗水 1,000 mB，酿酒机以 8 FE/t 运行 320 刻，耗电 {brew:,} FE。换原料前先确认输出槽有足够空间装下整批酒。更换酒种时要先排空原有酒液。",
                     f"Each batch takes 1,000 mB of water and {brew:,} FE over 320 ticks at 8 FE/t. Leave room for a whole batch in the output tank. Drain the previous brew before switching to another kind."),
                dict(type="bullets", items=[book.topic(key, label) for key, label in zip(fluids, fluid_labels)]),
            ),
            _section(
                "supplies", t("每批任选一种原料", "Choose one input per batch"),
                _table(t(("工业酒", "原料与数量", "产量 mB"), ("Brew", "Input per batch", "Output mB")), supplies),
                text("大米来自农夫乐事或森罗厨房。想省耕地，可以把 4 份{honey_sorghum}先榨成 500 mB 甜汁，再制成 1 份{sorghum_syrup}。这两步合计多用 5,120 FE，原料用量减半。",
                     "Rice comes from Farmer's Delight or Kaleidoscope Cookery. To save farmland, press four portions of {honey_sorghum} for 500 mB of juice and make one {sorghum_syrup}. These steps cost an extra 5,120 FE and halve the crop requirement."),
            ),
            _section(
                "concentrate", t("按乙醇用途选择模式", "Choosing the rectifier mode"),
                text(f"精馏机以 16 FE/t 运行。直接精馏每次用 250 mB 原酒，耗时 80 刻，耗电 {pass_cost:,} FE。提浓每次用 1,000 mB 原酒，耗时 480 刻，耗电 {6 * pass_cost:,} FE。",
                     f"The rectifier draws 16 FE/t. A direct pass takes 250 mB of brew and {pass_cost:,} FE over 80 ticks. Concentrating takes 1,000 mB and {6 * pass_cost:,} FE over 480 ticks."),
                _table(t(("每桶原酒", "直接精馏得乙醇", "提浓得工业烈酒"), ("Per bucket", "Ethanol directly", "Spirit first")),
                       ([kind, f"{dose * 4} mB", f"{outputs[key, 'SPIRIT']} mB"]
                        for kind, dose, key in zip(kinds, direct, types))),
                text("工业烈酒只能精馏，不能再次提浓。每 125 mB 工业烈酒经 80 刻精馏得到 100 mB 乙醇。以谷物酒为例，1,000 mB 原酒先提浓成 375 mB 工业烈酒，再精馏三次得 300 mB 乙醇，比直接精馏多 60 mB。",
                     "Industrial spirit can only be rectified. A pass takes 125 mB of spirit and gives 100 mB of ethanol in 80 ticks. For example, 1,000 mB of grain wine yields 375 mB of spirit. Three more passes give 300 mB of ethanol, 60 mB more than the direct route."),
            ),
            _section(
                "power", t("一套设备能供多少电", "Power from one line"),
                text(f"按普通配方每批 1,000 mB 原酒计算，酿造和四次直接精馏合计耗电 {cost:,} FE。半流质发电机每刻消耗 1 mB 乙醇，发出 96 FE。下表按各一台未升级的设备连续生产计算，农场、抽水和物流另计。",
                     f"For a standard 1,000 mB batch, brewing plus four direct passes costs {cost:,} FE. The generator burns 1 mB of ethanol per tick for 96 FE. These figures assume one unupgraded machine per stage running continuously, before farming, pumping and transport."),
                _table(t(("原料", "每批净电量", "平均净功率"), ("Input", "Net per batch", "Net output")),
                       ([item, f"{dose * 4 * 96 - cost:,} FE", f"{(dose * 4 * 96 - cost) / 320:g} FE/t"]
                        for item, dose in zip(t(("葡萄 ×4", "高粱 ×4", "蜜秆粱 ×8"),
                                               ("4 grapes", "4 sorghum", "8 honey sorghum")), direct))),
                text("原料不足时可以先提浓。如果只为发电，多回收的乙醇最多只能抵消额外耗电。直接精馏更省设备。",
                     "Concentrate when crops are scarce. For power alone, the extra ethanol at best covers the extra electricity spent, and direct rectification uses fewer machines."),
            ),
            _section(
                "medium", t("环保纪元的培养液", "Culture medium from Ecolera"),
                text("安装环保纪元后，酿酒机开工时会检查培养液槽。有足够的培养液时会为本批预留 50 mB，原酒增产 20%。不足 50 mB 时按普通配方生产并保留余液。中途补液从下一批生效，精馏和提浓都不会重复增产。",
                     "With Ecolera installed, the brewer reserves 50 mB of culture medium at the start for 20% more brew. If less is available, the batch runs normally and leaves the remainder. Refills during a run apply to the next batch. Neither rectification nor concentration repeats this bonus."),
                text("增产后每批葡萄酿出 1,200 mB 工业果酒。直接精馏四次先得 160 mB 乙醇，剩下的 200 mB 原酒可留到下一批。连续酿五批，正好能直接精馏 24 次，合计得到 960 mB 乙醇。",
                     "A boosted grape batch produces 1,200 mB of fruit wine. Four direct passes yield 160 mB of ethanol and leave 200 mB of brew for the next batch. Five batches supply 24 passes for 960 mB of ethanol in total."),
                text("增产后要持续烧满 6 台半流质发电机，可用 5 台工业酿酒机加工蜜秆粱，再接 6 台精馏机。每 320 刻共需 40 份蜜秆粱、5,000 mB 水和 250 mB 培养液，最终产出 1,920 mB 乙醇。按菌种培育机每 100 mB 耗 800 FE 计，平均净功率为 433.75 FE/t。",
                     "For six generators at full load, run five boosted brewers on honey sorghum with six rectifiers. Every 320 ticks the line takes 40 stalks, 5,000 mB of water and 250 mB of medium for 1,920 mB of ethanol. At the culture incubator's default 800 FE per 100 mB, net output averages 433.75 FE/t."),
            ),
        ],
        [*fluid_labels, t("工业酿酒", "Industrial brewing"), t("精馏", "Rectification"), t("提浓", "Concentration"), t("发电", "Power generation"),
         t("培养液", "Culture medium"), t("乙醇", "Ethanol"), t("净功率", "Net power")],
        ["guide", "flavors", "barrels"],
    )
