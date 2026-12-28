"""Pixel art for the cellar. Palettes run from the cut edge to the top-left highlight."""

from PIL import Image, ImageDraw

from food_art import raster

WOODS = {
    "oak": ("橡木", "56331c 88552b b88349 d3a968 f5d99c"),
    "spruce": ("云杉木", "301e17 573821 855934 a9784a cd9e6b"),
    "birch": ("白桦木", "6c5436 987b4d c2ac78 e6d69e fff7cd"),
    "jungle": ("丛林木", "503021 895239 b47651 d8946b f6c598"),
    "acacia": ("金合欢木", "642f1d 92391e be5227 e78041 ffa877"),
    "dark_oak": ("深色橡木", "241715 382318 513420 73502c 9f7245"),
    "mangrove": ("红树木", "42191b 71232b 9b3434 b75a48 ea8970"),
    "cherry": ("樱花木", "69323f 995360 d68e93 f0b3ae ffdbd3"),
    "crimson": ("绯红菌柄", "362036 522136 7c334e ab4d67 de8da0"),
    "warped": ("诡异菌柄", "142830 1b4245 256965 319689 61c3b8"),
}

MASH_LABELS = {
    "sorghum_spirit": ("瓶装高粱酒醪", "Bottled Sorghum Mash"),
    "corn_whiskey": ("瓶装玉米酒醪", "Bottled Corn Mash"),
}

# Shape, label and palette all distinguish the new brews, even at native inventory scale.
WINES = {
    "dewberry_wine": ("Dewberry Wine", "flask", "143532 216153 438c82 70ccb3 c1ffe6", ("eaee", "adad", "eabe")),
    "moon_wine": ("Moon Grape Wine", "flask", "211d51 49448e 7879cf a5c2ff f4fbff", ("eaae", "eaae", "deed")),
    "lantern_wine": ("Lantern Fruit Wine", "bulb", "6b2c23 a54d21 ef9740 ffd468 fff5aa", ("aeea", "adde", "aeea")),
    "sweet_wine": ("Sweet Sorghum Wine", "flask", "693024 a9541e e99c3e fdc854 fff6ab", ("dbea", "edba", "aadb")),
    "millet_wine": ("Pearl Millet Wine", "bulb", "704020 bc8838 ecd697 fbe4af fff6dc", ("baba", "abeb", "aeba")),
    "dewberry_ale": ("Dewberry White Ale", "ale", "1d482c 387956 82c4a3 b8e0b6 fff6d0", ("gbge", "eige", "ghgi")),
    "sorghum_rum": ("Sweet Sorghum Rum", "square", "452525 75402d a8692b d99439 ffd079", ("eeea", "acea", "eaea")),
    "millet_spirit": ("Pearl Millet Spirit", "square", "555057 90826f eedfba f9eccc fffff0", ("aeea", "eaae", "aeea")),
}
MASHES = {
    "sorghum_spirit": ("652834 a34b36 c78254 e5b777 fde3b0", ("aaba", "dbbb", "baad")),
    "corn_whiskey": ("693826 a8682b e2ae3e f2c759 fff5ac", ("deab", "dbdb", "edab")),
}

SEAL = {
    "young": "6a4435 b67d48 ddb475",
    "aged": "37515c 80a6be caeffc",
    "reserve": "a46420 f9c224 fff29a",
}

# Glass highlights are kept outside the coloured part of the neck.
SHAPES = {
    "flask": (
        ".....xxxxxx", ".....x3221x", ".....x1111x", "......xzyx", "......xeax",
        "......xdax", ".....xzdcbx", "....xzecccbx", "....xzddddbx", "....xzdeedax",
        "....xzcddbax", "....xzcddbax", "....xybccbax", "....xyabbaby", ".....xxxxxx",
    ),
    "bulb": (
        ".....xxxxxx", ".....x3221x", ".....x1111x", "......xzyx", "......xeax",
        ".....xyddyx", "....xzddddbx", "...xzeccccbbx", "..xzeccdddcbax", "..xzdcddddcbax",
        "..xydcbbbbcbax", "..xyccddddbbax", "...xybbbbbbax", "....xyyaaaax", ".....xxxxxx",
    ),
    "ale": (
        ".....xxxxxx", ".....x3221x", ".....x1111x", "......xzyx", "......xeyx",
        ".....xzeedx", "....xzeeeedx", "...xzddddddbx", "...xzbbbbbbax", "...xzdceedbax",
        "...xzdceedbax", "...xydceebbax", "...xybbbbbbax", "...xycabbaayx", "....xxxxxxxx",
    ),
    "square": (
        ".....xxxxxx", ".....x3221x", ".....x1111x", "......xzyx", "......xeax",
        "....xxzddaxx", "...xyzeeeedax", "..xzddddddddax", "..xzeccccccbax", "..xzdcededcbax",
        "..xydceeedcbax", "..xydcebdbcbax", "..xybcccccbbax", "..xyyaaabbabyx", "...xxxxxxxxxx",
    ),
    "mash": (
        "................", "....xxxxxxxx", "....x322221x", "....x111111x", ".....xzyyyx",
        "....xeeeedbx", "...xzzdeeedbx", "..xzdecdcedbax", "..xzcdedcccbax", "..xydcbbbbdbax",
        "..xyccdaccbbax", "..xydbddcdbbax", "..xybdbcbcbabx", "..xyybaaabbayx", "...xxxxxxxxxx",
    ),
}


def tint(name):
    return "#" + WINES[name][2].split()[2]


def bottle(name, grade):
    if name in MASHES:
        shape = "mash"
        liquid, crest = MASHES[name]
    else:
        _, shape, liquid, crest = WINES[name]
    palette = {
        **dict(zip("abcde", liquid.split())), **dict(zip("123", SEAL[grade].split())),
        "x": "1c1c2e", "y": "59908c", "z": "eafefd", "g": "265a3d", "h": "609c31", "i": "b1d960",
    }
    rows = list(SHAPES[shape])
    for i, line in enumerate(crest, 9):
        rows[i] = rows[i][:6] + line + rows[i][10:]
    if grade != "young":
        rows[4] = "......3211"
        if grade == "reserve":
            rows[4] = "......3221"
            rows[5] = rows[5][:7] + "21" + rows[5][9:]
    return raster(tuple(rows), palette)


def chips(code, toasted):
    # Break the golden end-grain with dark char on the leading edges of toasted chips.
    colors = dict(zip("abcde", WOODS[code][1].split()))
    if toasted:
        colors.update(x="261618", y="522625", z="da7132")
        colors.update(c=colors["b"], b=colors["a"], d=colors["c"])
        rows = (
            "....z...z", "...z...z..a", "..aaz...aaeaa", ".axea.aaeddcbx",
            ".axdcaaeddcbxa", "..axecdcbbxa", "..axdcbxa..aaa", ".axcyxaa.aaeedxa",
            "axeccaaeeddccbx", ".axcaeddccbyxx", "..aaxccbyxxaaa", ".aedcxyaaeeddcx",
            "axccyxaaedcbbyx", ".ayxx..axbyxx", "........axx",
        )
    else:
        rows = (
            "...........", "..........aaa", "..aa....aaedda", ".aeea.aaedccba",
            ".adccaeeccbaa", "..adceedbaa", "..aecdbaa..aaa", ".accbaa.aaeedda",
            "aedcbaaeedccbaa", ".abeaeddccbaa", "..aacccbbaaaaa", ".aeedbbaaeedcca",
            "adcbbaaacccbaaa", ".aaa...aabba", "........aa",
        )
    return raster(rows, colors)


def slot_markers():
    """Ghosts for two visually similar wells in the passive barrel panel."""
    image = Image.new("RGBA", (32, 16))
    draw = ImageDraw.Draw(image)
    ink, highlight = "#515c67", "#a2afb8"
    draw.line([(5, 2), (10, 2), (10, 4), (9, 4), (9, 7), (12, 9), (12, 12),
               (10, 14), (5, 14), (3, 12), (3, 9), (6, 7), (6, 4), (5, 4), (5, 2)], ink)
    draw.line([(4, 11), (4, 9), (7, 7), (7, 5)], highlight)
    for x, y in ((18, 7), (21, 11)):
        draw.polygon([(x, y), (x+8, y-4), (x+10, y-2), (x+2, y+2)], highlight, outline=ink)
    return image


def effect_icon(name):
    if name == "tipsy":
        return raster((
            ".......xxx", "...xxxxzzzxx.x", "..xzzzzzzzzzx", "..xzyzzzyzzyx", "..xddddydcdax",
            "..xedezcczzaxxx", "..xedczccbcaxyyx", "..xedczccbcax.yx", "..xedczccbcax.yx",
            "..xedczccbcaxyyx", "..xedczccbcaxxx", "..xeddbbbbba", "..xyccccbbbyx",
            "..xzzzyyyyyxx", "...xxxxxxxxx",
        ), dict(zip("xyzabcde", "291b2a 9dc4cc fff6df 80391c b96123 e19523 ffca53 ffedbd".split())))
    return raster((
        "......xxxx", "....xxzzzyxx", "...xyyyzyyxbcx", "....xxxxbbxyxx", ".......xcbxxyx",
        "......xcbx.xyx", ".....xcbx...xx", "....xcbx", "...xcbx", "..xcbx", ".xcbx",
        "xcbx", ".xx",
    ), dict(zip("xyzbc", "253045 96b5cc f3fbff 924922 f4b146".split())))
