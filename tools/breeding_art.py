"""Cultivera breeding sprites. All shapes are drawn at the block atlas' native pixel scale."""

from PIL import Image, ImageDraw

from food_art import raster

# Dark outline, shadow, midtone, sunlit face and glint.
INK = {
    "pearl_millet": "67431e ae7228 e7aa44 f4d978 fff5c5",
    "honey_sorghum": "6a3525 ad6026 e49221 fbb734 fff69d",
    "dewberry": "143632 226553 25b18d 73e5ab daffd9",
    "golden_hops": "623710 ae6321 e6a92f f6db52 fff497",
    "honey_flax": "6d4134 a9683d e5995d fcd89d fff9da",
    "long_flax": "36445d 5d7394 9ab3c2 cee2dc fffeed",
    "lantern_fruit": "743224 bf4b18 f37e15 ffd65a fff5b2",
    "moon_grape": "262356 3e458e 587ede 9ed6ff f4fbff",
    "late_grape": "380e37 611b45 91254e d84a6e ffaf92",
    "juicy_grape": "342051 642591 a541c1 de74f6 ffcaff",
    "aromatic_hops": "224128 468334 88ae26 b8e948 f9ffa8",
    "waxy_corn": "824b21 b2814c e6ba7a ffe3a7 fffbe2",
    "popping_corn": "60212c a13233 d54d1f ff9849 fff2a0",
    "brewing_sorghum": "4d1933 892744 c34443 ef854f ffc780",
    "flour_sorghum": "7c4821 b05a36 d6874b f7c787 fff3d7",
}
GREEN = "153b2c 306531 5c982c 94be3e ccee76"
LEAF = dict(zip("ghijk", GREEN.split()))
WOOD = dict(zip("12345", "3a2020 78482a b8783c e4aa5b ffe5ac".split()))
TALL = {"corn", "sorghum", "honey_sorghum", "pearl_millet"}
BRUSHES = {"pollination_brush", "silk_brush"}


def ramp(key):
    return ["#" + c for c in INK[key].split()]


def stamp(draw, x, y, rows, colors):
    for dy, row in enumerate(rows):
        for dx, code in enumerate(row):
            if code != ".":
                draw.point((x + dx, y + dy), "#" + colors[code])


def tile(key, rows):
    return raster(rows, {**LEAF, **WOOD, **dict(zip("abcde", INK[key].split()))})


def leaf(draw, x, y, left=False):
    rows = (".hhgg", "hkjig", "gihg.", "gg...")
    if left:
        rows = tuple(row[::-1] for row in rows)
    stamp(draw, x, y, rows, LEAF)


def berry(draw, x, y, color, shape="round"):
    rows = {
        "round": (".aa.", "aeda", "adca", ".ab."),
        "cone": (".aa.", "adca", "aecb", "bdba", ".ba.", ".a.."),
        "lamp": (".hh.", "hijh", "adea", "adec", "adca", ".ba."),
        "seed": (".a.", "ade", "ab."),
        "tuft": (".cd.", "deeb", ".dc."),
    }[shape]
    stamp(draw, x, y, rows, {**LEAF, **dict(zip("abcde", color.split()))})


def harvest(name):
    image = Image.new("RGBA", (16, 16))
    draw = ImageDraw.Draw(image)
    if name.endswith("_seeds"):
        key = name.removesuffix("_seeds")
        for x, y in ((2, 6), (8, 4), (6, 8), (11, 9), (3, 11)):
            berry(draw, x, y, INK[key], "seed")
        stamp(draw, 8, 1, ("hg..h", ".i.jh", "..hh."), LEAF)
        return image
    if name == "lantern_fruit":
        return tile(name, (
            "........hgg", "....ghgghg", "...hjihhghig", "..hjkhgghkjhg", "..ghihaahhgg",
            "...aabdccba", "..acdeeedcba", ".acdeeddddcba", ".addeeddcddca",
            ".addddcccdcca", "..accddcccbba", "..abcccccbba", "...abccbbba",
            "....aabba", "......aa",
        ))
    if name in ("dewberry", "juicy_grape", "late_grape", "moon_grape"):
        draw.line((10, 1, 6, 7), "#724223", width=2)
        draw.line((9, 1, 5, 6), "#d4a162")
        leaf(draw, 2, 1, True)
        leaf(draw, 9, 2)
        points = [(3, 5), (7, 4), (10, 6), (2, 8), (6, 8), (9, 10), (5, 11)]
        if name == "dewberry":
            points = [(2, 4), (6, 5), (10, 5), (1, 8), (5, 9), (9, 9)]
        if name == "late_grape":
            points = [(2, 5), (6, 4), (9, 6), (4, 7), (7, 9), (5, 12)]
        for x, y in points:
            berry(draw, x, y, INK[name])
        if name == "moon_grape":
            stamp(draw, 11, 0, (".e.", "ede", ".e."), {"d": "bdedff", "e": "ffffff"})
        if name == "juicy_grape":
            stamp(draw, 0, 11, (".c.", ".d.", "dec", "aca"), dict(zip("abcde", INK[name].split())))
        return image
    if name in ("aromatic_hops", "golden_hops"):
        return tile(name, (
            "........ghg", "....ghg.hg", "...hjihggihhg", "..hkjhghijjig", "...gghaahhgg",
            "...aadcdbbaa", "..adeddccdba", "..adccbccdcba", ".acbcdeddccba", "..adeccbdcba",
            "...accdcdbba", "...abcddcba", "....abccba", ".....abba", "......aa",
        ))
    if name in ("waxy_corn", "popping_corn"):
        return tile(name, (
            "..........aa", ".........addea", ".......aadecca", "......aeddcdba",
            ".....acdbcecbag", "...h.adceccbahg", "...ghbcdccbahig", "...hjgccbahijg",
            "..ghijgbahjjhg", "..ghijhghijhg", "...hiihhjjhg", "...ghhhijhg",
            "..23ggghhg", ".2432gg", ".132", "..1",
        ))
    if name == "honey_sorghum":
        return tile(name, (
            "...........gbba", "......gbbahddcb", ".....hddcbcdcb", "....ghdcbacbb",
            "...hjhdcabdcag", "....ghbabbahig", "....acbdcdbig", "...acdcbdbag",
            "...dcdbbbag", "..bdabbca", "..cecbba...c", ".adcba....cdc", "abcbba....cec",
            ".beba.....aba", "..ba",
        ))
    if name in ("honey_flax", "long_flax"):
        for i in range(6):
            draw.line((1+i, 14 - i % 2, 8+i, 2 + (i % 3)), ramp(name)[(0, 3, 4, 2, 3, 0)[i]])
        if name == "honey_flax":
            for x, y in ((6, 3), (8, 0), (11, 2), (9, 4), (4, 6)):
                berry(draw, x, y, INK[name], "tuft")
        else:
            draw.line((2, 11, 1, 8, 1, 6, 5, 4, 9, 5), "#99bab4")
            draw.line((4, 13, 7, 13, 13, 9, 13, 6), "#587578")
        stamp(draw, 4, 7, ("12.....", "1331...", "..24321", "....121"), WOOD)
        return image
    if name == "pearl_millet" or name.endswith("_sorghum"):
        for i in range(3):
            x, y = ((4, 3), (9, 0), (12, 5))[i]
            draw.line((x, y + 2, 3 + i, 14), "#8b5428", width=2)
            draw.line((x, y + 2, 2 + i, 14), "#e8b64c")
            if name == "pearl_millet":
                stamp(draw, x - 2, y, ("..ba", ".adea", ".acca", ".aeda", "abca", ".aa"),
                      dict(zip("abcde", INK[name].split())))
            else:
                for dx, dy in ((0, 0), (-2, 2), (1, 2), (-1, 4)):
                    berry(draw, x + dx - 1, y + dy, INK[name], "seed")
        leaf(draw, 7, 10)
        return image
    raise KeyError(name)


def implement(name):
    if name in BRUSHES:
        colors = "47323e 9e6549 c0874a e4b376 fce9bb" if name == "pollination_brush" else INK["honey_flax"]
        metal = "264249 497a7a 8bc4bd c2e5d8 f5ffed" if name == "silk_brush" else "47362f 906343 c9903e e2ae47 fdeea1"
        return raster((
            "...........aaa", ".........aaedca", "........aeeddbb", ".......addccdba",
            "......abbcdcba", "......ghbccba", ".....2jighba", "....243jigh", "...24322ig",
            "..2432..g", ".2432", "1432", "132", ".1",
        ), {**WOOD, **dict(zip("abcde", colors.split())), **dict(zip("ghijk", metal.split()))})
    if name == "seed_tape":
        return tile("long_flax", (
            "", ".....aaaaaa", "...aadeeedbaa", "..adecccdddcca", "..acbaaaabddcba",
            ".acba1331abdcca", ".acba1411abdcca", ".abca111abcdbba", ".abcdaaaacdebba", "..abcdddeecaba",
            "...aabcccbadcba", ".....aaa.acdba", "....ghg.abdca", ".aadkjdcdcca", ".abccccbbaa", "..aaaaaa",
        ))
    if name == "hanging_lantern_fruit":
        return hanging(4)
    if name == "sorghum_syrup":
        return tile("honey_sorghum", (
            "", ".....111111", "....13444421", "....12222331", ".....3ddec2", "...11ceddc211",
            "..15edddddba21", "..15eeddcccba1", "..15eddcccbaa1", "..15dcbbbccba1",
            "..14cbaabdcba1", "..13cbabcccba1", "..12cbbbbbaaa1", "...123cccc321", "....11111111",
        ))
    if name in ("millet_grain", "pumpkin_millet_mix"):
        if name == "millet_grain":
            return tile("pearl_millet", (
                "", "", "", "", ".......aba", "......adeca", "....aaacdcbaa", "...addadcacedba",
                "....bcacacacba", "..adccceccdcbaa", ".acdcacbcaccbaa", "..ababccbbba", ".....aaabb...ba", "...ba",
            ))
        return tile("pearl_millet", (
            "", "........ghh", "......ghiijg", "...1223gih321", "..235554433321", ".14553455343321",
            ".13543344333321", ".124aaedbaaa321", ".12aedbdaedea21", ".1acddebbcdcba1", ".acbdeaedcbecca",
            "..abbbaccbbcba", "...1abbbbba21", "....12222221", "......1111",
        ))
    if name == "popcorn":
        return tile("waxy_corn", (
            "", "...aa....aaa", "..aeda..aeeea", "..accba.aedda", "...aaabaccbaa",
            ".aa..ada.a..aa", "aeedadda..aeeea", "aedeacbaaacddda", ".acbaaaeedabba",
            "...aadaeedea", "..aedeaddcea", "..aeeeaabaa", "..accba..aeda", "...aa....adca", "..........aa",
        ))
    if name == "waxy_corn_cake":
        return tile("pearl_millet", (
            "", "", "", "......aaaaaa", "....aadeeedcaa", "..aaeddcceddecaa", ".adecdeedcddccba",
            ".accecdceccdcbba", ".abcccdccdbccbaa", ".aadcbbbcbbbaaa", ".aedaabbbbcaba",
            "..acddaaaacba", "...aabccccba", ".....aaaaaa",
        ))
    if name == "waxy_batter":
        return tile("waxy_corn", (
            "", "", "", "", "......aaaa", "....aadeedaa", "...addedcedda", "..adeeeeeccdda",
            ".adcdeedceedcba", ".acccddcddddcba", "..abbbcccdccba", "...aabbbbbaa", "......aaa",
        ))
    return harvest(name)


def hanging(count):
    im = Image.new("RGBA", (16, 16))
    draw = ImageDraw.Draw(im)
    draw.line((7, 0, 7, 7, 9, 12), "#48662e", width=2)
    draw.line((7, 0, 7, 6), "#9cb447")
    leaf(draw, 3, 1, True)
    leaf(draw, 8, 0)
    draw.line((4, 5, 8, 3, 11, 4), "#74892e")
    draw.line((6, 9, 8, 6, 12, 8), "#708e38")
    for x, y in ((2, 4), (9, 3), (5, 8), (10, 8))[:count]:
        berry(draw, x, y, INK["lantern_fruit"], "lamp")
    return im


def flower(draw, tip):
    for x, y in ((4, tip + 1), (9, tip)):
        stamp(draw, x, y, (".a.", "aba", ".a."), {"a": "fff9ce", "b": "f2aa28"})


def field(name, stage, top):
    im = Image.new("RGBA", (16, 16))
    draw = ImageDraw.Draw(im)
    tall = name in TALL
    shift = 16 if top else 0
    tip = 15 - ((2, 4, 7, 11, 18, 21, 24, 29) if tall else (2, 4, 6, 8, 10, 11, 13, 15))[stage] + shift
    vine = name not in {"honey_flax", "long_flax"} and not tall
    color = INK[name] if stage == 7 else GREEN if stage == 6 else "4a5834 8ba13a dde16a f5ecd3 fffefd"
    stalk = "#528342" if stage < 7 else "#d1933e" if tall else "#48713a"
    for offset in ([0] if vine or stage < 2 else [-3, 0, 3]):
        base = 7 + offset
        here = tip + abs(offset)
        draw.line((base, 15 + shift, base, here), "#315434", 2)
        draw.line((base, 15 + shift, base, here), stalk)
        if vine:
            draw.line((base, here + 2, 12, here, 14, here + 2), stalk)
            draw.line((base, here + 3, 2, here + 2), "#498440")
        for idx, y in enumerate(range(14 + shift, here, -4)):
            sign = (-1, 1)[idx % 2]
            if vine and stage >= 3:
                leaf(draw, base + (1 if sign > 0 else -5), y - 3, sign < 0)
            else:
                dx = sign * min(5, stage + 2)
                draw.polygon([(base, y), (base + dx, y - 3), (base + dx, y - 1)], "#57952e")
                draw.point((base + dx, y - 3), "#a6d25b")
        if stage >= 5 and not vine:
            if name == "pearl_millet":
                for j in range(4 if stage == 7 else 2):
                    berry(draw, base - 1, here + j, color, "seed")
            elif name == "honey_sorghum":
                berry(draw, base - 1, here, color, "tuft")
                for start in range(here + 4, 15 + shift, 4):
                    draw.line((base, start, base + 1, start), "#ffe394")
            else:
                berry(draw, base - 1, here, color, "tuft")
                if stage == 7:
                    berry(draw, base - 2, here + 5, color, "tuft")
    if stage == 4:
        flower(draw, tip)
    if stage == 7 and tall and not top:
        # The frame renderer samples just the root tile. Carry some ripe kernels below the seam.
        for x, y in ((2, 3), (8, 7)):
            berry(draw, x, y, color, "seed" if name == "pearl_millet" else "tuft")
    if stage >= 5 and vine:
        shape = {"golden_hops": "cone", "lantern_fruit": "lamp"}.get(name, "round")
        for x, y in ((2, tip + 2), (6, tip + 4), (10, tip + 2)):
            berry(draw, x, y, color, shape)
            if stage == 7 and name == "moon_grape":
                berry(draw, x, y + 3, color, shape)
    return im


def marker(number):
    # Keep the stake to the right of the stem. Each badge has its own silhouette and colour.
    im = Image.new("RGBA", (16, 16))
    draw = ImageDraw.Draw(im)
    draw.line((12, 15, 12, 6), "#693d24", width=2)
    draw.line((12, 15, 12, 6), "#d89c51")
    draw.rectangle((10, 4, 14, 8), "#7b4e2c")
    shapes = {
        1: ((".aaa.", ".ada.", "adeea", ".ada.", ".aaa."), "e58133"),
        2: (("a...a", "dadad", "addda", "addda", ".aaa."), "68c7f6"),
        3: (("aaaaa", "adada", "addda", "adada", "aaaaa"), "88d338"),
        4: ((".aaa.", "aedda", "aeeea", "aeada", ".aaa."), "ef799d"),
    }
    rows, fill = shapes[number]
    stamp(draw, 10, 4, rows, {"a": "372c38", "d": fill, "e": "fffdd2"})
    return im


def marker_model(name):
    # Place the sign in the corner. A second cross at the plant's coordinates z-fights the crop.
    def cube(start, end, bitmap, lid):
        faces = {
            side: {"uv": lid if side in {"up", "down"} else bitmap, "texture": "#badge"}
            for side in ("north", "east", "south", "west", "up", "down")
        }
        return {"from": start, "to": end, "faces": faces}

    return {
        "textures": {"particle": "#badge", "badge": "cvera:block/" + name},
        "elements": [
            cube([11.5, 0, 11.5], [13.5, 9, 13.5], [12, 9, 14, 16], [12, 12, 14, 14]),
            cube([10, 9, 10], [15, 14, 15], [10, 4, 15, 9], [10, 4, 15, 9]),
        ],
    }


WINES = {
    "late_harvest_wine": "481727 7d2036 ae3654 ea6870 ffac9e",
    "aromatic_beer": "51251d 82412f bf8040 eabe6b ffefa0",
    "fruit_beer": "792b1b c1531f ef944e ffd975 fff9bc",
}


def vintage(name, grade):
    foil = {
        "young": "6a4435 b67d48 ddb475",
        "aged": "37515c 80a6be caeffc",
        "reserve": "a46420 f9c224 fff29a",
    }[grade]
    colors = {**LEAF, **dict(zip("abcde", WINES[name].split())), **dict(zip("123", foil.split())),
              "x": "1c1c2e", "y": "59908c", "z": "eafefd"}
    rows = (
        ".....xxxxxx", ".....x3221x", ".....x1111x", "......xzyx", "......xeax",
        ".....xzdcbx", "....xzdcccax", "...xzdccccbax", "...xzccaaabax", "...xzcededbax",
        "...xzcdeedbax", "...xzcbdcbbax", "...xybbbbbaax", "...xycaaaabay", "....xxxxxxxx",
    )
    image = raster(rows, colors)
    draw = ImageDraw.Draw(image)
    icons = {
        "late_harvest_wine": ("ebbb", "bcbe", "edbe"),
        "aromatic_beer": ("eghe", "ghig", "egge"),
        "fruit_beer": ("eige", "dbbd", "ebbe"),
    }
    stamp(draw, 6, 9, icons[name], colors)
    if grade == "reserve":
        stamp(draw, 6, 4, ("3221", ".21."), colors)
    if grade == "aged":
        stamp(draw, 6, 4, ("3211",), colors)
    return image
