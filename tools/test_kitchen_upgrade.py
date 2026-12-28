"""Upgrade a copy of a fresh kitchen world with the same loader and game version."""

import argparse
from pathlib import Path
import queue
import shutil
import subprocess
import tempfile
import threading
import time

from optional_dependencies import obtain
from test_packaged import ROOT, TARGETS, inspect


def run(args):
    mc = args.mc
    platform, version, _ = TARGETS[mc]
    neo = platform == "neoforge"
    group = "neoforged" if neo else "minecraftforge"
    launcher = Path(f"libraries/net/{group}/{platform}/{version}/unix_args.txt")
    if (
        not (args.loader / launcher).is_file()
        or "eula=true" not in args.eula.read_text().splitlines()
    ):
        raise ValueError(
            "Supply the installed test loader and its previously accepted EULA"
        )
    current, host, farmer = inspect(mc)
    out = ROOT / "build" / "evidence" / "kitchen-upgrade"
    out.mkdir(parents=True, exist_ok=True)
    root = Path(tempfile.mkdtemp(prefix=mc + "-", dir=out))
    print(root, flush=True)

    def stack(item, count, quality=False):
        key = f"count:{count}" if neo else f"Count:{count}b"
        extra = ""
        if quality:
            extra = (
                ',components:{"kaleidoscope_cookery:quality":"superb"}'
                if neo
                else ',tag:{"kaleidoscope_cookery:quality":0}'
            )
        return '{id:"' + item + '",' + key + extra + "}"

    def state(machine, items, other=""):
        inv = ",".join(f'"{slot}":{item}' for slot, item in items.items())
        return (
            '{cvera:{machine:"'
            + machine
            + '",version:2,inventory:{'
            + inv
            + "},"
            + other
            + "}}"
        )

    preset = 'preset:1b,filter:"farmersdelight:cooking/tomato_sauce"'
    meal = stack("kaleidoscope_cookery:beef_noodle", 1, True)
    jar = stack("cvera:can/kaleidoscope_cookery/tomato", 5)
    food = {3: stack("farmersdelight:tomato", 2), 7: stack("minecraft:bowl", 1)}
    stove = {
        0: stack("minecraft:beef", 3),
        1: stack("minecraft:cooked_beef", 2),
        2: stack("minecraft:bucket", 1),
    }
    cut = {
        0: stack("minecraft:beef", 3),
        1: stack("farmersdelight:iron_knife", 1),
        2: stack("farmersdelight:minced_beef", 2),
    }
    grain = stack("cvera:corn", 8)
    upgrade = stack("mhera:ejector_upgrade", 2)
    bowl = stack("minecraft:bowl", 1)
    # Supply exactly fifty of the hundred ticks. The second server pays the balance.
    devices = [
        ("1 295 1", "kitchen_base", {}, "fe:1200L"),
        ("1 296 1", "electric_pot", food, "fe:0L," + preset),
        ("2 295 1", "electric_skillet", stove, "fe:0L,ITEM:5517843"),
        ("3 295 1", "electric_board", cut, "fe:0L,ITEM:5517843"),
        ("4 295 1", "porridge_cooker", {0: grain, 5: upgrade}, "fe:0L,ITEM:2"),
        ("5 295 1", "electric_pot", {6: meal, 14: jar}, "fe:0L,serving:" + bowl),
    ]

    def launch(old):
        base = root / ("before" if old else "after")
        base.mkdir()
        (base / "libraries").symlink_to(
            (args.loader / "libraries").resolve(), target_is_directory=True
        )
        shutil.copyfile(args.eula, base / "eula.txt")
        (base / "server.properties").write_text(
            "server-ip=127.0.0.1\nserver-port=0\nonline-mode=true\nlevel-seed=201219\n"
            "view-distance=3\nsimulation-distance=3\nspawn-protection=0\n"
        )
        (base / "mods").mkdir()
        for file in [
            host,
            farmer,
            args.from_jar if old else current,
            obtain(mc, "cookery" if old else "cookery18"),
        ]:
            shutil.copy2(file, base / "mods" / file.name)
        if not old:
            shutil.copytree(
                root / "before" / "world",
                base / "world",
                ignore=shutil.ignore_patterns("session.lock"),
            )
        proc = subprocess.Popen(
            [args.java, "-Xmx2G", "@" + str(launcher), "nogui"],
            cwd=base,
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            errors="replace",
        )
        lines = queue.Queue()

        def read():
            for line in proc.stdout:
                lines.put(line)
            lines.put(None)

        threading.Thread(target=read, daemon=True).start()

        def send(cmd):
            with (base / "commands.txt").open("a") as record:
                print(cmd, file=record)
            print(cmd, file=proc.stdin, flush=True)

        def verify():
            for i, (pos, path, items, more) in enumerate(devices):
                if i == 0:
                    more = "fe:0L"
                if i == 1:
                    more += ",paid:50"
                if not old and i == 4:
                    items = {0: grain, 6: upgrade}
                    more += ",steamSlot:1b"
                send("data get block " + pos)
                send(
                    f"execute if block {pos} cvera:{path}{state(path, items, more)} run say KITCHEN_OK_{i}"
                )
            send("data get block 6 295 1")
            send(
                "execute if block 6 295 1 minecraft:barrel{Items:["
                + meal
                + ","
                + jar
                + "]} run say KITCHEN_OK_6"
            )
            send("say KITCHEN_INSPECTED")

        checks = set()
        end = time.monotonic() + 220
        try:
            with (base / "launch.log").open("w") as log:
                while True:
                    line = lines.get(timeout=max(1, end - time.monotonic()))
                    if line is None:
                        break
                    log.write(line)
                    log.flush()
                    if "Done (" in line:
                        send("forceload add 0 0")
                        time.sleep(2)
                        if old:
                            for pos, path, items, more in devices:
                                send(
                                    f"setblock {pos} cvera:{path}"
                                    + state(path, items, more)
                                )
                            send(
                                "setblock 6 295 1 minecraft:barrel{Items:[{Slot:0b,"
                                + meal[1:]
                                + ",{Slot:1b,"
                                + jar[1:]
                                + "]}"
                            )
                            time.sleep(4)
                        verify()
                    if "[Server] KITCHEN_OK_" in line:
                        checks.add(line.strip().split("_")[-1])
                    if "[Server] KITCHEN_INSPECTED" in line:
                        if not old:
                            send("data merge block 1 295 1 {cvera:{fe:1200L}}")
                            time.sleep(4)
                            send("data get block 1 296 1")
                            send(
                                "execute if block 1 296 1 cvera:electric_pot"
                                + state(
                                    "electric_pot",
                                    {8: stack("farmersdelight:tomato_sauce", 1)},
                                    preset,
                                )
                                + ' unless data block 1 296 1 cvera.inventory."3" unless data block 1 296 1 cvera.inventory."7" run say KITCHEN_OK_resume'
                            )
                        send("save-all flush")
                        send("stop")
                    if time.monotonic() > end:
                        raise TimeoutError(base)
            code = proc.wait(timeout=20)
        finally:
            if proc.poll() is None:
                proc.terminate()
                proc.wait(timeout=20)
        expected = set(map(str, range(7)))
        if not old:
            expected.add("resume")
        if code or checks != expected:
            raise RuntimeError(f"{base} status {code} missing {expected - checks}")
        print(base.name, "verified", sorted(checks), flush=True)

    launch(True)
    launch(False)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mc", choices=["1.20.1", "1.21.1"])
    parser.add_argument("--from-jar", type=Path, required=True)
    parser.add_argument("--loader", type=Path, required=True)
    parser.add_argument("--eula", type=Path, required=True)
    parser.add_argument("--java", default="java")
    run(parser.parse_args())
