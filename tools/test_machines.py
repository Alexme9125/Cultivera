"""Run the live network and machine extension fixtures, or capture a disposable client."""

import argparse
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import uuid
import zipfile

ROOT = Path(__file__).resolve().parents[1]
VERSIONS = {
    "1.20.1": ("forge", 3465),
    "1.19.2": ("forge", 3120),
    "1.21.1": ("neoforge", 3955),
}


STANDALONE = {**VERSIONS, "26.1.2": ("neoforge", 4790), "26.2": ("neoforge", 4903)}


def verify_advancement_save(home, ecolera):
    """Compare the integrated server's saved criteria against the 1.21.1 test inputs."""
    from advancements import MILESTONES

    entries = list(home.glob("saves/CveraProgress-*/advancements/*.json"))
    if len(entries) != 1:
        raise ValueError(f"Expected one advancement record in the disposable world, got {entries}")
    saved = json.loads(entries[0].read_text(encoding="utf-8"))
    expected = {
        "cvera:" + n.key: set(n.criteria)
        for n in MILESTONES
        if n.key.startswith(("field/", "brew/", "industry/")) and (not n.requires or ecolera)
    }
    prefix = "data/mhera/advancement/industry/crops/"
    version = next(line.split("=", 1)[1].strip() for line in (ROOT / "gradle.properties").read_text().splitlines()
                   if line.startswith("mhera_version="))
    with zipfile.ZipFile(ROOT / ".deps" / f"mhera-neoforge-1.21.1-{version}.jar") as jar:
        for key in jar.namelist():
            if key.startswith(prefix) and key.endswith(".json"):
                expected["mhera:industry/crops/" + Path(key).stem] = set(json.loads(jar.read(key))["criteria"])
    if len(expected) != 26 + int(ecolera) or ("cvera:industry/culture" in saved) != ecolera:
        raise ValueError("Wrong set of advancements for the installed mods")
    for key, criteria in expected.items():
        record = saved.get(key, {})
        if not record.get("done") or set(record.get("criteria", {})) != criteria:
            raise ValueError(f"Missing or incomplete saved advancement {key}")
    print(f"Verified {len(expected)} saved advancements and {sum(map(len, expected.values()))} criteria")


def diagnostics(text, mc, cookery, viewer):
    # Both pinned NeoForge jars reference the same nine absent Quark furniture variants
    # even on a Cookery-only server. Keep reporting them and fail on any other error.
    lines = text.splitlines()
    known = {
        f"kaleidoscope_cookery:kalc/quark/{piece}_{wood} (from mod/kaleidoscope_cookery)"
        for piece in ("chair", "table", "cook_stool")
        for wood in ("ancient", "azalea", "blossom")
    }
    errors = []
    for i, line in enumerate(lines):
        if "/ERROR]" not in line and "/FATAL]" not in line:
            continue
        if (
            mc == "1.21.1"
            and cookery
            and "/ERROR]" in line
            and any(
                f"[minecraft/TagLoader]: Couldn't load tag {tag} as it is missing following references:"
                in line
                for tag in (
                    "carryon:block_blacklist",
                    "kaleidoscope_cookery:cookery_mod_items",
                )
            )
        ):
            refs = set()
            for ref in lines[i + 1 :]:
                if not ref.startswith("\t"):
                    break
                refs.add(ref.strip())
            if refs == known:
                print("Upstream Cookery tag diagnostic:", line, flush=True)
                continue
        if viewer == "emi" and "/ERROR] [EMI/]: [EMI] " in line:
            description = line.split("[EMI] ", 1)[1]
            if (
                description.startswith("Untranslated tag #")
                and "#cvera:" not in description
            ) or (
                description.startswith("Recipe emi:brewing/item/minecraft/")
                and "not present in recipe manager" in description
            ):
                continue  # EMI's own development diagnostics, preserved in the complete client log.
        errors.append(line)
    return errors


def run(mc, capture, language, standalone=False, cookery=None, viewer=None, fields=False, ecolera=False, advancements=False):
    loader, data_version = STANDALONE[mc]
    token = uuid.uuid4().hex[:12]
    folder = ROOT / "build" / "machine-qa" / token
    logs = (
        ROOT
        / "build"
        / "evidence"
        / (("client-en" if language == "en_us" else "client") if capture else "network")
        / mc
    )
    if standalone:
        logs = (
            ROOT
            / "build/evidence/standalone"
            / mc
            / (language if capture else "server")
        )
    logs.mkdir(parents=True, exist_ok=True)
    mode = "client" if capture else "gameTestServer"
    task = "runClient" if capture else "runGameTestServer"
    home = folder / loader / mc / "run" / mode
    home.mkdir(parents=True, exist_ok=False)
    launch = [
        "./gradlew",
        "--offline",
        "--project-cache-dir",
        str(folder / "cache"),
        "-I",
        "tools/machine-tests.gradle",
        "-Pcvera.qa=true",
        "-Pcvera.machineRun=" + token,
    ]
    env = dict(os.environ)
    if standalone:
        launch.append("-Pcvera.omit=farmersdelight")
    if ecolera:
        version = next(line.split("=",1)[1].strip() for line in (ROOT/"gradle.properties").read_text().splitlines() if line.startswith("mhera_version="))
        jar = ROOT.parent/"Ecolera/src"/loader/mc/"build/libs"/f"ecera-{loader}-{mc}-{version}.jar"
        if not jar.is_file():
            raise FileNotFoundError(jar)
        launch.append("-Pcvera.ecolera=" + str(jar))
        logs = logs / "ecolera"
        logs.mkdir(exist_ok=True)
    if cookery:
        from optional_dependencies import obtain

        jar = obtain(mc, "cookery18" if cookery == "1.8" else "cookery")
        launch.append("-Pcvera.cookery=" + str(jar))
        logs = logs / ("cookery-" + cookery)
        logs.mkdir(parents=True, exist_ok=True)
    if viewer:
        from test_viewers import TARGETS, viewer_jar

        ver = TARGETS[mc][3 if viewer == "jei" else 4]
        launch.append(f"-Pcvera.{viewer}={viewer_jar(viewer, ver)}")
        logs = logs / viewer
        logs.mkdir(parents=True, exist_ok=True)
    if capture:
        if advancements:
            env["CVERA_ADVANCEMENT_CAPTURE"] = "1"
            logs = logs / "advancements"
            logs.mkdir(exist_ok=True)
        else:
            env["CVERA_BASE_CAPTURE" if standalone else "CVERA_CAPTURE"] = "1"
        if fields:
            env["CVERA_FIELD_CAPTURE"] = "1"
        launch.append("-Pcvera.capture=true")
        if mc == "26.2":
            # The paired host uses logoFile. Keep its warning in the log without
            # blocking this unattended disposable client on the warning dialog.
            (home / "config").mkdir()
            # The 26.2 splash can poll keyboard events before the client has a
            # framerate tracker. Disable only that window in the temporary fixture.
            (home / "config/fml.toml").write_text("earlyWindowControl = false\n")
            (home / "config/neoforge-client.toml").write_text(
                "showLoadWarnings = false\n"
            )
        options = (
            f"version:{data_version}\nlang:{language}\nguiScale:3\n"
            "pauseOnLostFocus:false\nonboardAccessibility:false\ntutorialStep:none\n"
            "renderDistance:3\nsimulationDistance:5\nfullscreen:false\n"
            "maxFps:45\nenableVsync:false\nnarrator:0\nsoundCategory_master:0.0\n"
        )
        (home / "options.txt").write_text(options, encoding="utf-8")
    else:
        (home / "server.properties").touch()
    launch.append(f":{loader}:{mc}:{task}")
    log = folder / (task + ".log")
    print("Running", mc, log, flush=True)
    with log.open("w", encoding="utf-8") as out:
        result = subprocess.run(
            launch, cwd=ROOT, env=env, stdout=out, stderr=subprocess.STDOUT
        )
    text = log.read_text(encoding="utf-8", errors="replace")
    for line in text.splitlines():
        if any(
            mark in line
            for mark in (
                "CVERA ",
                "required tests passed",
                "error:",
                "failed!",
                "failed at ",
            )
        ):
            print(line, flush=True)
    expected = (
        [
            "CVERA CAPTURE OK 15",
            "CVERA CAPTURE client control acknowledged",
            "CVERA PRESET CLIENT OK",
        ]
        if capture
        else ["CVERA LIVE NETWORK", "CVERA MACHINE SPI OK", "required tests passed"]
    )
    if standalone:
        expected = (
            ["CVERA BASE CLIENT OK"]
            if capture
            else ["CVERA BASE OK", "required tests passed"]
        )
        expected.append(
            "48 cans, 96 meal fluids" if cookery else "27 cans, 57 meal fluids"
        )
        if not cookery and not capture:
            expected.append("CVERA BASE OK 57")
    if advancements:
        expected = ["CVERA ADVANCEMENT CLIENT OK native tabs", "CVERA FRAME PROGRESS OK",
                    "CVERA WINE PROGRESS OK", "CVERA BREWER PROGRESS OK"]
    if fields:
        expected.append("CVERA FIELD CLIENT OK 13 crops")
    if standalone and not capture:
        expected.append("CVERA BREEDING KITCHEN OK")
        expected.extend(["CVERA CELLAR OK", "CVERA FLAVORS OK 19", "CVERA WINE OK",
                         "CVERA JOURNAL OK 13"])
        expected.extend(["CVERA FIELD OK 13 crops", "CVERA FRAME PROGRESS OK 33",
                         "CVERA WINE PROGRESS OK 19 paired blends, 4 ale flavors, 2 field criteria",
                         "CVERA BREWER PROGRESS OK", "CVERA PROGRESS OK field, frame, and cellar",
                         "CVERA RESPAWN OK 41"])
    if standalone or cookery:
        errors = diagnostics(text, mc, cookery, viewer)
        if errors:
            print(*errors[:10], sep="\n")
            return False
    if capture and not standalone and cookery:
        expected.append("CVERA COOKERY CLIENT OK")
    if not capture:
        if cookery:
            expected.append(
                "CVERA COOKERY OK " + ("393" if cookery == "1.8" else "391")
            )
        if not standalone:
            expected.extend(["CVERA FARMER PRESETS OK", "CVERA KITCHEN HOPPERS OK"])
    if result.returncode or not all(mark in text for mark in expected):
        return False
    if capture:
        shots = (
            [home / "screenshots/base.png"]
            if standalone
            else list((home / "screenshots/cvera").glob("*.png"))
        )
        if advancements:
            verify_advancement_save(home, ecolera)
            shots = [home / "screenshots" / (name + ".png") for name in ("machinera", "cultivera", "upper", "lower")]
        if fields:
            shots.append(home / "screenshots/field.png")
        if (
            len(shots) != (4 if advancements else 2 if fields else 1 if standalone else 16)
            or any(not p.is_file() for p in shots)
            or any(p.stat().st_size < 1024 for p in shots)
        ):
            return False
        for file in shots:
            shutil.copy2(file, logs / file.name)
    shutil.copy2(log, logs / log.name)
    print("Evidence", logs, flush=True)
    return True


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--client",
        action="store_true",
        help="Open a development client in a new test directory",
    )
    parser.add_argument("--language", choices=["zh_cn", "en_us"], default="zh_cn")
    parser.add_argument(
        "--standalone",
        action="store_true",
        help="Omit Farmer's Delight and run the independent five-target fixtures",
    )
    parser.add_argument("--fields", action="store_true", help="Also capture a synchronized field in a disposable base client")
    parser.add_argument("--advancements", action="store_true", help="Capture the two native tabs on 1.21.1")
    parser.add_argument("--mc", choices=STANDALONE)
    parser.add_argument("--ecolera", action="store_true", help="Load Ecolera and enable the culture tank")
    parser.add_argument("--cookery", choices=["1.7", "1.8"])
    parser.add_argument("--viewer", choices=["jei", "emi"])
    args = parser.parse_args()
    if args.advancements:
        if args.fields or args.mc not in (None, "1.21.1"):
            parser.error("Advancement captures use a dedicated 1.21.1 test world")
        args.mc = "1.21.1"
    if args.fields or args.advancements:
        args.client = args.standalone = True
    if args.viewer and not args.client:
        parser.error("--viewer needs --client")
    if args.cookery and args.mc not in ("1.20.1", "1.21.1"):
        parser.error("--cookery needs --mc 1.20.1 or 1.21.1")
    if args.mc and args.mc.startswith("26."):
        args.standalone = True
    selected = [args.mc] if args.mc else (STANDALONE if args.standalone else VERSIONS)
    passed = [
        run(mc, args.client, args.language, args.standalone, args.cookery, args.viewer, args.fields, args.ecolera, args.advancements)
        for mc in selected
    ]
    sys.exit(0 if all(passed) else 1)
