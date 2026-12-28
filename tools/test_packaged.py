"""Run an installed loader with the distributable mod, reload twice and stop cleanly."""

import argparse
import hashlib
import json
from pathlib import Path
import queue
import shutil
import subprocess
import tempfile
import threading
import time
import zipfile

from advancements import available
from catalog_data import FOUNDERS, HYBRIDS, INDUSTRIAL_FLUIDS, SPECIAL_HARVESTS

ROOT = Path(__file__).resolve().parents[1]
TARGETS = {
    "1.19.2": ("forge", "1.19.2-43.5.0", "1.2.4"),
    "1.20.1": ("forge", "1.20.1-47.4.28", "1.3.4"),
    "1.21.1": ("neoforge", "21.1.265", "1.3.4"),
    "26.1.2": ("neoforge", "26.1.2.128", None),
    "26.2": ("neoforge", "26.2.0.95", None),
}


def check_advancements(archive, mc, loader, folder):
    prefix = f"data/cvera/{folder}/"
    entries = {key[len(prefix):-5]: json.loads(archive.read(key)) for key in archive.namelist()
               if key.startswith(prefix) and key.endswith(".json")}
    modern = mc.startswith("26.")
    wanted = available(modern)
    assert len(entries) == (22 if modern else 25) and entries.keys() == {n.key for n in wanted}, mc
    labels = [json.loads(archive.read(f"assets/cvera/lang/{locale}.json")) for locale in ("zh_cn", "en_us")]
    challenge = {n.key for n in wanted if n.frame == "challenge" and n.xp}
    assert challenge == {"field/full_row", "field/herbarium", "brew/flights", "brew/cellar_book", "industry/dry"}
    assert sum(n.xp for n in wanted) == 690
    for n in wanted:
        row = entries[n.key]
        display = row["display"]
        assert row.get("parent", "") == ("cvera:" + n.parent if n.parent else ""), n.key
        assert display["frame"] == n.frame and row.get("rewards", {}).get("experience", 0) == n.xp
        icon = display["icon"]["item" if loader == "forge" else "id"]
        assert icon == (n.icon if ":" in n.icon else "cvera:" + n.icon)
        if icon.startswith("cvera:"):
            model = "items" if modern else "models/item"
            assert f"assets/cvera/{model}/{n.icon}.json" in archive.namelist(), icon
        for part, expected in (("title", n.title), ("description", n.description)):
            key = display[part]["translate"]
            assert tuple(table[key] for table in labels) == expected, (mc, key)
        criteria = row["criteria"]
        assert row["requirements"] == [[key] for key in criteria], n.key
        if n.criteria:
            assert criteria == {key: {"trigger": "minecraft:impossible"} for key in n.criteria}, n.key
        else:
            assert all(c["trigger"] == "minecraft:inventory_changed" for c in criteria.values())
        gate = row.get("conditions" if loader == "forge" else "neoforge:conditions", [])
        assert gate == ([{"type": loader + ":mod_loaded", "modid": n.requires}] if n.requires else []), n.key
    unlock = entries["root"]["criteria"]["seed"]["conditions"]["items"][0]["items"]
    assert {"cvera:barrel", "cvera:iron_barrel", "cvera:industrial_brewer", "cvera:pollination_brush",
            "cvera:silk_brush"} <= set(unlock)


def inspect(mc):
    loader, version, fd = TARGETS[mc]
    jar = ROOT / "src" / loader / mc / "build/libs" / f"cvera-{loader}-{mc}-4.1.0.jar"
    metadata = "META-INF/" + ("neoforge." if loader == "neoforge" else "") + "mods.toml"
    with zipfile.ZipFile(jar) as archive:
        names = archive.namelist()
        assert not any(p.endswith("/EthanolCell.class") or
                       p.startswith(("assets/cvera/models/item/ethanol_", "assets/cvera/blockstates/ethanol.",
                                     "assets/cvera/textures/block/liquid/ethanol_")) for p in names)
        for lang in ("en_us", "zh_cn"):
            wiki = "assets/cvera/era_wiki"
            assert f"{wiki}/bridges/{lang}/cultivera_fields.json" in names
            for guide in ("field_breeding", "field_pollination", "field_crosses", "field_selection",
                          "field_seed_farm", "field_harvest", "brewing_guide", "brewing_barrels",
                          "brewing_flavors", "brewing_casks", "brewing_ale", "brewing_pairings",
                          "brewing_alcohol", "brewing_industrial", *INDUSTRIAL_FLUIDS):
                article = json.loads(archive.read(f"{wiki}/entries/{lang}/{guide}.json"))
                assert article["id"] == guide and article["sections"]
                expected = ["cvera:" + guide] if guide in INDUSTRIAL_FLUIDS else []
                assert article["item_bindings"] == expected
            page = archive.read(f"{wiki}/entries/{lang}/rectifier.json")
            assert b"mhera:ethanol#overview" in page and b"cvera:ethanol" not in page
        assert archive.testzip() is None and len(names) == len(set(names))
        for key in (
            metadata,
            "com/cultivera/cvera/Cultivera.class",
            "cvera/catalog.json",
            "cvera_layouts.json",
            "META-INF/services/com.cultivera.cvera.api.CultiveraExtensionProvider",
            "assets/cvera/lang/zh_cn.json",
            "assets/cvera/era_wiki/book.json",
            "assets/cvera/sounds.json",
            "META-INF/services/com.wikiera.core.api.EraRecipeProvider",
            "META-INF/services/com.wikiera.core.api.EraWikiProvider",
            "com/cultivera/cvera/compat/viewer/CultiveraJei.class",
            "com/cultivera/cvera/compat/viewer/CultiveraEmi.class",
            "com/cultivera/cvera/compat/viewer/RecipeTransfer.class",
            "com/cultivera/cvera/compat/curios/HeadFeeding.class",
            "com/cultivera/cvera/compat/curios/CuriosSlots.class",
            "com/cultivera/cvera/compat/curios/FlaskHeadset.class",
            "com/cultivera/cvera/compat/curios/FlaskRenderer.class",
            "assets/cvera/textures/item/meal_flask.png",
            "assets/cvera/textures/entity/meal_flask.png",
            "com/cultivera/cvera/compat/probe/TopProcess.class",
            "com/cultivera/cvera/compat/probe/JadeProcess.class",
            "com/cultivera/cvera/compat/probe/JadeDisplay$Client.class",
            "com/cultivera/cvera/compat/probe/WthitProcess.class",
            "com/cultivera/cvera/compat/probe/WthitDisplay.class",
            "waila_plugins.json",
            "cvera_curios/pack.mcmeta",
            "com/cultivera/cvera/machine/MachineNode.class",
            "com/cultivera/cvera/machine/MachinePreset.class",
            "com/cultivera/cvera/machine/PresetPage.class",
            "com/cultivera/cvera/client/screen/PresetPanel.class",
            "LICENSE",
            "COPYING",
            "NOTICE.md",
        ):
            if key not in names:
                raise ValueError("Missing " + key)
        if mc == "1.19.2":
            # This Curios API binds the slot using an IMC registration, before entity JSON existed.
            assert b"SlotTypeMessage" in archive.read(
                "com/cultivera/cvera/compat/curios/CuriosSlots.class"
            )
        else:
            entity = json.loads(
                archive.read("cvera_curios/data/cvera/curios/entities/meal_flask.json")
            )
            assert "minecraft:player" in entity["entities"] and "head" in entity["slots"]
        tags = "items" if loader == "forge" else "item"
        head = json.loads(archive.read(f"cvera_curios/data/curios/tags/{tags}/head.json"))
        assert "cvera:meal_flask" in head["values"]
        probe = json.loads(archive.read("waila_plugins.json"))["cvera:process"]["entrypoints"]
        assert all(
            probe[key].replace(".", "/") + ".class" in names for key in ("common", "client")
        )
        folder = "advancements" if loader == "forge" else "advancement"
        check_advancements(archive, mc, loader, folder)
        root = json.loads(archive.read(f"data/cvera/{folder}/root.json"))
        # Minecraft also uses the root advancement's title for the tab.
        title = root["display"]["title"]["translate"]
        for locale, name in (("zh_cn", "农厨纪元"), ("en_us", "Cultivera")):
            labels = json.loads(archive.read(f"assets/cvera/lang/{locale}.json"))
            assert labels[title] == labels["itemGroup.cvera"] == name, (mc, locale, title)
            assert labels["config.jade.plugin_cvera.process"]
            assert labels["config.waila.plugin_cvera"]
        forbidden = {p.stem for p in (ROOT / "src/qa").rglob("*.java")}
        for name in names:
            if name.endswith(".class"):
                if Path(name).stem.split("$", 1)[0] in forbidden:
                    raise ValueError("QA class in packaged JAR: " + name)
                if not fd and b"vectorwing/" in archive.read(name):
                    raise ValueError("Unexpected Farmer's Delight linkage in " + name)
                if not name.startswith("com/cultivera/cvera/"):
                    raise ValueError("Bundled external class " + name)
            if (
                name.startswith("META-INF/services/")
                and not name.endswith("/")
                and b".qa." in archive.read(name)
            ):
                raise ValueError("Test provider in packaged JAR")
            if (
                name.startswith(
                    (
                        "com/machinera/",
                        "vectorwing/",
                        "design/",
                        "tasks/",
                        "orchard/",
                        "data/orchard/",
                    )
                )
                or name.endswith(
                    (
                        ".jar",
                        ".py",
                        ".html",
                        "KitchenChecks.class",
                        "MachineChecks.class",
                        "FarmChecks.class",
                        "RouteTest.class",
                    )
                )
                or "/qa/" in name
            ):
                raise ValueError("Unexpected archive entry " + name)
        contents = archive.read("com/cultivera/cvera/Cultivera.class")
        if int.from_bytes(contents[6:8], "big") != (
            69 if not fd else 65 if loader == "neoforge" else 61
        ):
            raise ValueError("Incorrect class file level")
        prefix = "data/cvera/recipe/" if loader == "neoforge" else "data/cvera/recipes/"

        catalog = json.loads(archive.read("cvera/catalog.json"))
        ids = {r["id"] for r in catalog["profiles"]}
        assert {r["id"].removeprefix("cvera:crop/") for r in catalog["profiles"] if r["kind"] == "crop"} == FOUNDERS | HYBRIDS
        assert "cvera:press/juicy_grape" in ids
        for recipe in ("late_harvest_wine", "aromatic_beer", "fruit_beer"):
            assert "cvera:wine/" + recipe in ids
        texts = {
            locale: json.loads(archive.read(f"assets/cvera/lang/{locale}.json"))
            for locale in ("en_us", "zh_cn")
        }
        for species in FOUNDERS | HYBRIDS:
            entry = f"data/cvera/mhera_crops/species/{species}.json"
            crop = json.loads(archive.read(entry))
            assert crop["harvest"]["gain_step"] == 8
            assert crop["stages"] == len(crop["appearance"]["textures"]) == 8
            for texture in crop["appearance"]["textures"]:
                namespace, sprite = texture.split(":", 1)
                assert f"assets/{namespace}/textures/{sprite}.png" in names
            for locale, labels in texts.items():
                assert labels[crop["name_key"]]
                for form in (1, 2):
                    assert labels[f"crop.cvera.{species}.form.{form}"]
                assert f"assets/cvera/era_wiki/entries/{locale}/{species}.json" in names
            assert f"assets/cvera/blockstates/{species}_crop.json" in names
            assert (f"data/cvera/worldgen/placed_feature/wild_{species}.json" in names) == (species in FOUNDERS)
        samples = {r["input"] for r in catalog["profiles"] if r["kind"] == "sample"}
        assert "mhera:crop_seed_bag" not in samples
        assert set(catalog["chamber_samples"]) == {k for k in samples if k.startswith("cvera:")}
        for harvest in HYBRIDS | SPECIAL_HARVESTS:
            for locale in texts:
                assert f"assets/cvera/era_wiki/entries/{locale}/{harvest}.json" in names
            assert "cvera:" + harvest not in samples
            assert "cvera:" + harvest + "_seeds" not in samples
            assert f"assets/cvera/models/item/{harvest}.json" in names
            if not fd:
                assert f"assets/cvera/items/{harvest}.json" in names
        for key in ("pollination_brush", "silk_brush", "seed_tape", "millet_grain",
                    "pumpkin_millet_mix", "waxy_batter", "waxy_corn_cake", "popcorn"):
            recipe = json.loads(archive.read(prefix + key + ".json"))
            assert "farmersdelight" not in str(recipe)
        visuals = json.loads(archive.read("cvera/fluid_visuals.json"))
        assert not any(k.startswith(("mash/", "wine/")) for k in visuals)
        assert {"industrial_fruit_wine","industrial_grain_wine","industrial_molasses_wine","industrial_spirit"} <= set(visuals)
        assert prefix+"toasted_cherry_chips_smoking.json" in names
        cherry=archive.read(prefix+"cherry_chips.json")
        assert (b"minecraft:cherry_log" in cherry) == (mc!="1.19.2")
        assert (b"minecraft:pink_tulip" in cherry) == (mc=="1.19.2")
        assert prefix+"toasted_oak_chips_smelting.json" in names
        machines = json.loads(archive.read("cvera_layouts.json"))
        if len(machines) != 15:
            raise ValueError("Machine layout count")
        for part in ("KitchenMotion", "KitchenFrame", "KitchenRenderer"):
            assert f"com/cultivera/cvera/machine/{part}.class" in names
        for appliance in machines:
            cookware = appliance in ("electric_board", "electric_pot", "electric_skillet")
            if cookware:
                assert machines[appliance]["outline"]
                assert any(g["role"] == "presets" for g in machines[appliance]["gauges"])
                count = sum(slot["cols"] * slot["rows"] for slot in machines[appliance]["slots"]
                            if slot["role"] == "ingredient")
                assert count == (1 if appliance == "electric_board" else 9)
            for variant in ("", "_active"):
                model = json.loads(
                    archive.read(f"assets/cvera/models/block/{appliance}{variant}.json")
                )
                if cookware:
                    assert model["elements"]
                    top = appliance + (variant or "_top")
                    assert model["textures"]["top"] == "cvera:block/" + top
                else:
                    assert model["textures"]["front"] == "cvera:block/" + appliance + variant
                for texture in set(model["textures"].values()):
                    assert "assets/cvera/textures/" + texture.split(":")[1] + ".png" in names
            sprite = f"assets/cvera/textures/block/{appliance}_active.png"
            assert json.loads(archive.read(sprite + ".mcmeta"))["animation"]["frametime"] > 0
            png = archive.read(sprite)
            width = int.from_bytes(png[16:20], "big")
            height = int.from_bytes(png[20:24], "big")
            assert height > width > 0 and height % width == 0
        kitchen = {
            "soil_enricher",
            "kitchen_base",
            "electric_board",
            "electric_pot",
            "electric_skillet",
        }
        fallback = {
            "food_processor": "minecraft:shears",
            "porridge_cooker": "minecraft:cauldron",
        }
        supported = mc in ("1.20.1", "1.21.1")
        assert ("com/cultivera/cvera/kitchen/CookeryRecipes.class" in names) == supported
        for machine in machines:
            if machine in kitchen - {"soil_enricher"}:
                alt = prefix + machine + "_cookery.json"
                assert (alt in names) == supported
                if supported:
                    rule = json.loads(archive.read(alt))
                    assert rule["conditions" if loader=="forge" else "neoforge:conditions"][0]["modid"]=="kaleidoscope_cookery"
            path = prefix + machine + ".json"
            if not fd and machine in kitchen:
                assert path not in names
                continue
            recipe = json.loads(archive.read(path))
            if fd and (machine in kitchen or machine in fallback):
                conditions = "conditions" if loader == "forge" else "neoforge:conditions"
                assert recipe[conditions] == [
                    {"type": loader + ":mod_loaded", "modid": "farmersdelight"}
                ]
            if machine in fallback:
                other = (
                    json.loads(archive.read(prefix + machine + "_standalone.json"))
                    if fd
                    else recipe
                )
                if fd:
                    assert other[conditions] == [
                        {"type": loader + ":not", "value": recipe[conditions][0]}
                    ]
                assert fallback[machine] in json.dumps(other["key"])
            if not fd:
                assert "assets/cvera/items/" + machine + ".json" in names
            if recipe["type"] != "cvera:assembly":
                raise ValueError("Missing assembly checks for " + machine)
        text = archive.read(metadata).decode()
        # These metadata files use one simple key=value pair per line (Python 3.9+).
        header, *parts = text.split("[[dependencies.cvera]]")
        assert 'modId="cvera"' in header and 'version="4.1.0"' in header
        deps = {}
        for section in parts:
            fields = dict(line.split("=", 1) for line in section.splitlines() if "=" in line)
            deps[fields["modId"].strip('"')] = fields

        def required(name):
            return (
                deps[name]["mandatory"] == "true"
                if loader == "forge"
                else deps[name]["type"] == '"required"'
            )

        assert all(required(name) for name in ("mhera", "minecraft", loader))
        assert not any(
            required(name)
            for name in ("curios", "theoneprobe", "jade", "wthit", "jei", "emi", "wikiera")
            if name in deps
        )
        assert deps["minecraft"]["versionRange"] == f'"[{mc}]"'
        assert deps["mhera"]["versionRange"] == '"[4.1.0,5.0.0)"'
        for mod in ("wikiera", "ecera"):
            assert deps[mod]["versionRange"] == '"[4.0.0,5.0.0)"'
        if fd:
            flag = "mandatory" if loader == "forge" else "type"
            assert deps["farmersdelight"][flag] == (
                "false" if loader == "forge" else '"optional"'
            )
            assert fd in deps["farmersdelight"]["versionRange"]
        else:
            assert "farmersdelight" not in deps
        assert b"orchard:" not in archive.read("cvera/catalog.json")
        # One recipe is conditionally registered by CatalogLifecycle. The normal
        # data scanner must never see a second copy of the same recipe.
        folder = "data/cvera/chemical_reaction/"
        farmer = {"corn_beef", "grape_roll", "knead_wheat", "tomato_noodles", "tomato_sauce"}
        bundled = {folder + name + ".json" for name in farmer | {"knead_sorghum", "sorghum_syrup", "dewberry_punch"}}
        assert {s for s in names if s.startswith(folder) and s.endswith(".json")} == bundled
        for entry in bundled | {"cvera/knead_cookery.json"}:
            recipe = json.loads(archive.read(entry))
            name = Path(entry).stem
            required_mods = ["cvera"]
            if name in farmer:
                required_mods.append("farmersdelight")
            elif name == "knead_cookery":
                required_mods.append("kaleidoscope_cookery")
            assert recipe["required_mods"] == required_mods, entry
            assert recipe["fe_per_tick"] == (24 if name in {"corn_beef", "tomato_sauce"} else 16)
            assert "energy_per_tick" not in recipe and "eu_per_tick" not in recipe
            source = ROOT / "src/datagen/chemical_reaction" / Path(entry).name
            assert recipe == json.loads(source.read_text(encoding="utf8")), entry
    print(mc, jar.name, hashlib.sha256(jar.read_bytes()).hexdigest(), flush=True)
    return [
        jar,
        ROOT / ".deps" / f"mhera-{loader}-{mc}-4.1.0.jar",
    ] + ([ROOT / ".deps" / f"FarmersDelight-{mc}-{fd}.jar"] if fd else [])


def launch(opts):
    mc = opts.mc
    kitchen = TARGETS[mc][2] is not None and opts.omit != "farmersdelight"
    if opts.processes and opts.omit == "mhera":
        raise ValueError("Production fixtures need Machinera")
    if opts.processes:
        import packaged_lines
    mods = inspect(mc)
    if opts.wikiera:
        loader = TARGETS[mc][0]
        wiki = ROOT.parent / "WikiEra/src" / loader / mc / "build/libs" / f"wikiera-{loader}-{mc}-4.1.0.jar"
        if not wiki.is_file():
            raise FileNotFoundError(wiki)
        mods.append(wiki)
    if opts.inspect:
        return
    if (
        not opts.loader
        or not opts.eula
        or "eula=true" not in opts.eula.read_text().splitlines()
    ):
        raise SystemExit(
            "Supply an installed server directory and the already accepted EULA of the test environment."
        )
    loader, version, _ = TARGETS[mc]
    group = "minecraftforge" if loader == "forge" else "neoforged"
    launcher = Path(f"libraries/net/{group}/{loader}/{version}/unix_args.txt")
    if not (opts.loader / launcher).is_file():
        raise FileNotFoundError(opts.loader / launcher)
    out = ROOT / "build/evidence/packaged" / mc
    out.mkdir(parents=True, exist_ok=True)
    base = Path(tempfile.mkdtemp(prefix="test-", dir=out))
    print("Server output", base, flush=True)
    (base / "libraries").symlink_to(
        (opts.loader / "libraries").resolve(), target_is_directory=True
    )
    shutil.copyfile(opts.eula, base / "eula.txt")
    (base / "server.properties").write_text(
        "server-ip=127.0.0.1\nserver-port=0\nonline-mode=true\nlevel-seed=20261212\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\n"
    )
    (base / "mods").mkdir()
    for file in mods:
        if opts.omit and file.name.lower().startswith(opts.omit):
            continue
        shutil.copy2(file, base / "mods" / file.name)
    cmd = [opts.java, "-Xmx2G", "@" + str(launcher), "nogui"]
    q = queue.Queue()
    proc = subprocess.Popen(
        cmd,
        cwd=base,
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        encoding="utf8",
        errors="replace",
    )

    def stream():
        for line in proc.stdout:
            q.put(line)
        q.put(None)

    threading.Thread(target=stream, daemon=True).start()
    text = []
    expected = (40 if kitchen else 33) if mc == "1.19.2" else (42 if kitchen else 35)
    counts = (
        "45 cans, 88 meal fluids and 57 wine grades"
        if kitchen
        else "27 cans, 57 meal fluids and 54 wine grades"
    )
    action = 0
    end = time.monotonic() + 220

    def send(command):
        with (base / "console.txt").open("a", encoding="utf8") as record:
            print(command, file=record)
        proc.stdin.write(command + "\n")
        proc.stdin.flush()

    try:
        with (base / "launch.log").open("w", encoding="utf8") as log:
            while True:
                line = q.get(timeout=max(1, end - time.monotonic()))
                if line is None:
                    break
                text.append(line)
                log.write(line)
                log.flush()
                if "Done (" in line and action == 0:
                    if opts.omit == "mhera":
                        send("stop")
                    else:
                        if opts.processes:
                            send("forceload add 0 0")
                        send("reload")
                    action = 1
                elif "Cultivera active catalog" in line and 1 <= action <= 2:
                    action += 1
                    if action == 3 and opts.processes:
                        time.sleep(2)
                        packaged_lines.install(mc, send, kitchen)
                    else:
                        send("reload" if action == 2 else "stop")
                elif (
                    opts.processes
                    and action == 3
                    and "[Server] CVERA_PRODUCTION_READY" in line
                ):
                    # The longest batch takes 480 actual game ticks. Do not accelerate it.
                    time.sleep(28)
                    packaged_lines.check(mc, send, kitchen)
                elif opts.processes and "[Server] CVERA_PRODUCTION_FINISHED" in line:
                    send("stop")
                if time.monotonic() > end:
                    raise TimeoutError("server did not finish")
        result = proc.wait(timeout=30)
    finally:
        if proc.poll() is None:
            proc.terminate()
            proc.wait(timeout=20)
    body = "".join(text)
    if opts.omit == "mhera":
        # Both launchers can report a dependency failure and exit with status zero.
        diagnostic = f"Mod ID: '{opts.omit}', Requested by: 'cvera'"
        assert any(diagnostic in line and "[MISSING]" in line for line in text)
        assert "Done (" not in body and "Cultivera ready" not in body
        print("Confirmed missing dependency", opts.omit)
        return
    assert (
        result == 0
        and action == 3
        and "Stopping server" in body
        and "Machinera first server tick" in body
    )
    assert body.count(f"has {expected} samples, {counts}") >= 3
    failures = [
        s
        for s in text
        if any(
            flag in s
            for flag in (
                "ERROR",
                "FATAL",
                "Skipping invalid chemical reaction",
                "Cultivera catalog observer failed",
                "Retained Cultivera catalog",
                "Missing data pack",
            )
        )
    ]
    if failures:
        raise ValueError("".join(failures[:8]))
    if opts.processes:
        packaged_lines.verify(mc, body, kitchen)
        print(
            "Verified",
            len(packaged_lines.fixtures(mc, kitchen)),
            "in-world block results for",
            mc,
        )
    print("Verified packaged startup, two reloads and shutdown for", mc)


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("mc", choices=TARGETS)
    p.add_argument("--loader", type=Path)
    p.add_argument("--eula", type=Path)
    p.add_argument("--java", default="java")
    p.add_argument(
        "--processes",
        action="store_true",
        help="Run live processing fixtures in the disposable world",
    )
    p.add_argument("--inspect", action="store_true")
    p.add_argument("--wikiera", action="store_true", help="Include the matching local Wikiera build")
    p.add_argument("--omit", choices=["farmersdelight", "mhera"])
    launch(p.parse_args())
