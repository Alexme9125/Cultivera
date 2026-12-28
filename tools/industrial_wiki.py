"""Wikiera field guide to ungraded industrial fluids, indexed separately from bottles."""

from catalog_data import industrial_routes


def pages(book):
    from wiki_book import section

    t = book.t
    ids, batches, passes = industrial_routes()
    names = {key: book.strings["fluid.cvera." + path] for key, path in ids.items()}
    routes = {(a, b): (int(dose), int(amount), int(cycles)) for a, dose, b, amount, cycles in passes}
    icons = {"FRUIT": "juicy_grape", "GRAIN": "brewing_sorghum", "MOLASSES": "sorghum_syrup", "SPIRIT": "rectifier"}
    external = {
        "kaleidoscope_cookery:rice": t("大米（森罗厨房）", "Rice (Kaleidoscope Cookery)"),
        "farmersdelight:rice": t("大米（农夫乐事）", "Rice (Farmer's Delight)"),
        "minecraft:sugar": t("糖", "Sugar"),
    }
    rectifier = book.machines["rectifier"]
    time = int(rectifier["ticks"])
    energy = time * int(rectifier["fe_per_tick"])
    guide = book.topic("brewing_industrial", t("工业酿酒与发电", "Industrial brewing and power"))
    spirit = book.topic(ids["SPIRIT"], names["SPIRIT"])
    ethanol = book.link("mhera:ethanol")
    final_dose, final_yield, _ = routes["SPIRIT", "ETHANOL"]
    inputs = []
    for kind in ("FRUIT", "GRAIN", "MOLASSES"):
        raw = []
        tags = [t("工业原酒", "Industrial brew"), names[kind], ids[kind]]
        local = []
        for source, count, output, amount in batches:
            if output != kind:
                continue
            if source not in external:
                label = book.ingredient_name(source)
                if source.startswith("cvera:"):
                    local.append(book.link(source))
            else:
                label = external[source]
            tags.append(label)
            raw.append([label + " × " + count, f"{int(amount):,} mB", f"{int(amount) * 6 // 5:,} mB"])
        direct_dose, direct, _ = routes[kind, "ETHANOL"]
        base, concentrate, cycles = routes[kind, "SPIRIT"]
        simple = base // direct_dose * direct
        advanced = concentrate // final_dose * final_yield
        inputs.append(book.topic(ids[kind], names[kind]) + f" · {base:,} mB → {concentrate} mB")
        recipe = section("overview", t("每批任选一行原料", "Choose one row per batch"),
            book.links(t("把原料和 1,000 mB 水送入{industrial_brewer}。安装环保纪元后，开工时有 50 mB 培养液就能增产 20%。",
                         "Feed the ingredients and 1,000 mB of water into the {industrial_brewer}. With Ecolera, 50 mB of culture medium at the start increases the yield by 20%.")))
        recipe["blocks"].append(dict(type="table", headers=t(
            ["原料", "普通产量", "加培养液"], ["Ingredients", "Normal", "With culture"]), rows=raw))
        if local:
            recipe["blocks"].append(dict(type="paragraph", text=" · ".join(local)))
        refiner = book.link("rectifier")
        book.guide(ids[kind], "cellar_guides", names[kind],
            t(f"供精馏使用的原酒。每 {base:,} mB 直接精馏可得 {simple} mB 乙醇，先提浓再精馏可得 {advanced} mB。",
              f"An industrial brew. Each {base:,} mB yields {simple} mB of ethanol directly or {advanced} mB after concentration."),
            icons[kind], [recipe,
                section("rectify", t("怎样精馏", "Rectification"),
                    t(f"将{refiner}设为精馏。每 {time} 刻消耗 {direct_dose} mB 原酒，产出 {direct} mB {ethanol}。不足一次的余液会留在槽里。",
                      f"Set the {refiner} to Rectify. Every {time} ticks, {direct_dose} mB of brew yields {direct} mB of {ethanol}. Any remainder stays in the tank."),
                    t(f"若想多收乙醇，先切到提浓。每 {cycles * time} 刻消耗 {base:,} mB 原酒，得到 {concentrate} mB {spirit}。再把工业烈酒送入精馏模式的机器。",
                      f"To recover more ethanol, select Concentrate. In {cycles * time} ticks, {base:,} mB of brew yields {concentrate} mB of {spirit}. Feed this into a rectifier in Rectify mode."), guide),
            ], tags)

    book.guide(ids["SPIRIT"], "cellar_guides", names["SPIRIT"],
        t("提浓工业原酒得到的中间产物。只能继续精馏，不能再次提浓或装瓶饮用。",
          "Concentrated industrial brew. Rectify it into ethanol. It cannot be concentrated again or bottled for drinking."),
        icons["SPIRIT"], [
            section("overview", t("提浓模式", "Concentrate mode"),
                book.links(t("将{rectifier}切到提浓，三类原酒都能制成工业烈酒。用管道连接两台精馏机时，前一台提浓，后一台精馏。",
                             "Set a {rectifier} to Concentrate for any of the three brews. For two machines in series, concentrate in the first and rectify in the second.")),
                *inputs),
            section("ethanol", t("精馏模式", "Rectify mode"),
                t(f"每次投入 {final_dose} mB 工业烈酒，耗时 {time} 刻，消耗 {energy:,} FE，得到 {final_yield} mB {ethanol}。提浓路线比直接精馏多得 25% 乙醇，额外工序也要耗电。",
                  f"Each {final_dose} mB of concentrate yields {final_yield} mB of {ethanol} in {time} ticks at a cost of {energy:,} FE. Concentration adds 25% more ethanol and costs additional power."),
                guide),
        ], [t("提浓", "Concentrate"), t("精馏", "Rectify"), t("乙醇", "Ethanol"), ids["SPIRIT"]])
