"""Cellar notes, cask names and tasting hints for the shared item tooltips."""

NOTES = {
    "floral": ("花香", "Floral", "恢复 2 点生命，配餐共 4 点", "Heals 2 HP, or 4 HP with food"),
    "honey_sweet": ("蜜甜", "Honeyed", "获得 2 点伤害吸收，配餐共 4 点", "2 absorption HP, or 4 with food"),
    "tart": ("青酸", "Tart", "水下呼吸 20 秒，配餐共 40 秒", "Water Breathing for 20 s, or 40 s with food"),
    "fresh": ("清甜", "Fresh", "游泳速度提高 15%%，配餐提高 30%%", "Swim speed +15%%, or +30%% with food"),
    "night": ("幽香", "Delicate", "夜视 45 秒，配餐共 90 秒", "Night Vision for 45 s, or 90 s with food"),
    "crisp": ("清冽", "Crisp", "移速提高 8%%，配餐提高 15%%", "Movement speed +8%%, or +15%% with food"),
    "tropical": ("热带果香", "Tropical", "跳跃提升 I 持续 20 秒，配餐升为 II", "Jump Boost I for 20 s, or II with food"),
    "nectar": ("蜜香", "Nectar", "缓降 10 秒，配餐共 20 秒", "Slow Falling for 10 s, or 20 s with food"),
    "herbal": ("草本香", "Herbal", "新中毒和饥饿效果缩短 25%%，配餐缩短 50%%", "New Poison and Hunger effects last 25%% less, or 50%% less with food"),
    "spicy": ("辛香", "Spiced", "攻击速度提高 5%%，配餐提高 10%%", "Attack speed +5%%, or +10%% with food"),
    "citrus": ("柑香", "Citrus", "击退抗性增加 0.1，配餐增加 0.2", "Knockback resistance +0.1, or +0.2 with food"),
    "peach": ("桃香", "Peach", "挖掘速度提高 10%%，配餐提高 20%%", "Mining speed +10%%, or +20%% with food"),
    "grain": ("粮香", "Grain", "挖掘速度提高 10%%，配餐提高 20%%", "Mining speed +10%%, or +20%% with food"),
    "cellar": ("窖香", "Cellar", "近战伤害减免 5%%，配餐减免 10%%", "Take 5%% less melee damage, or 10%% less with food"),
    "milky": ("奶香", "Creamy", "恢复 1 点饱和度，配餐共 3 点", "Restores 1 saturation, or 3 with food"),
    "caramel": ("焦糖香", "Caramel", "抗火 8 秒，配餐共 16 秒", "Fire Resistance for 8 s, or 16 s with food"),
    "molasses": ("蜜糖香", "Molasses", "疾跑消耗减少 20%%，配餐减少 40%%", "Sprint exhaustion −20%%, or −40%% with food"),
    "rice": ("米香", "Rice", "饥饿消耗减少 10%%，配餐减少 20%%", "Exhaustion −10%%, or −20%% with food"),
    "nutty": ("坚果香", "Nutty", "击退抗性增加 0.1，配餐增加 0.2", "Knockback resistance +0.1, or +0.2 with food"),
    "green_citrus": ("青柑", "Green citrus", "水下挖掘速度翻倍，配餐提高至五倍", "Double underwater mining speed, or fivefold with food"),
    "green_peach": ("青桃", "Green peach", "跳跃提升 I 持续 10 秒，配餐共 20 秒", "Jump Boost I for 10 s, or 20 s with food"),
    "orange": ("蜜橙", "Sweet orange", "抗火 8 秒，配餐共 16 秒", "Fire Resistance for 8 s, or 16 s with food"),
    "honey_peach": ("蜜桃", "Honey peach", "缓降 10 秒，配餐共 20 秒", "Slow Falling for 10 s, or 20 s with food"),
}

BLENDS = {
    "floral": ("春樱花香", "Spring blossom", "随后每 3 秒恢复 1 点生命，共两次", "Heals 1 more HP after 3 s and again after 6 s"),
    "honey_sweet": ("香草蜜香", "Vanilla honey", "伤害吸收延长至 90 秒", "Absorption lasts 90 s"),
    "tart": ("海风清香", "Sea breeze", "酒中水下呼吸生效时游泳速度额外提高 15%%", "Swim 15%% faster during this drink's Water Breathing"),
    "fresh": ("清泉果香", "Spring fruit", "水下氧气消耗减少 25%%", "Uses 25%% less air underwater"),
    "night": ("幽夜沉香", "Midnight", "酒中夜视生效时潜行速度提高 25%%", "Sneak 25%% faster during this drink's Night Vision"),
    "crisp": ("松雪清香", "Snowy pine", "疾跑消耗减少 25%%", "Sprint exhaustion −25%%"),
    "tropical": ("百果香", "Orchard", "灯笼果酒的摔落减伤提高至 40%%", "Lantern Fruit Wine reduces fall damage by 40%%"),
    "nectar": ("雨林蜜香", "Jungle honey", "缓降结束后 15 秒内，摔落伤害减半", "Halves fall damage for 15 s after Slow Falling ends"),
    "herbal": ("森林清香", "Woodland", "同样缩短新获得的虚弱与缓慢效果", "Also shortens new Weakness and Slowness effects"),
    "spicy": ("烈焰辛香", "Flame spice", "对燃烧目标的近战伤害增加 1 点，每个目标每秒一次", "+1 melee damage to burning targets, once per target per second"),
    "citrus": ("海盐柑香", "Salted citrus", "受到的弹射物伤害减少 15%%", "Take 15%% less projectile damage"),
    "peach": ("白桃香", "White peach", "用斧、锄和锹挖掘时额外提速 10%%", "+10%% mining speed with axes, hoes and shovels"),
    "grain": ("烟熏谷香", "Smoked grain", "挖掘方块消耗减半", "Halves mining exhaustion"),
    "cellar": ("暖窖陈香", "Warm cellar", "生命不到一半时击退抗性额外增加 0.2", "+0.2 knockback resistance below half health"),
    "milky": ("香草奶香", "Vanilla cream", "额外恢复 2 点饥饿值", "Restores 2 extra hunger points"),
    "caramel": ("焦糖烘香", "Toasted caramel", "抗火时长增加一半，单饮 12 秒，配餐 24 秒", "Fire Resistance lasts 12 s, or 24 s with food"),
    "molasses": ("烟熏蜜香", "Smoked honey", "疾跑时移速提高 5%%", "+5%% movement speed while sprinting"),
    "rice": ("新米清香", "Fresh rice", "额外恢复 2 点饱和度", "Restores 2 more saturation"),
    "nutty": ("烤坚果香", "Roasted nuts", "潜行时击退抗性额外增加 0.15", "+0.15 knockback resistance while sneaking"),
}

WOODS = {
    "oak": ("香草木香", "Vanilla oak"), "spruce": ("松脂香", "Pine resin"),
    "birch": ("清木香", "Fresh wood"), "jungle": ("热带木香", "Tropical wood"),
    "acacia": ("烟熏香", "Smoked"), "dark_oak": ("焦木香", "Charred oak"),
    "mangrove": ("咸鲜木香", "Briny wood"), "cherry": ("樱花香", "Cherry blossom"),
    "crimson": ("炽烈香", "Fiery"), "warped": ("幽木香", "Dusky wood"),
    "cold": ("冷浸", "Cold steep"),
}

MEALS = {
    "fruit": ("水果", "Fruit"), "sweet": ("甜点和蜂蜜", "Desserts and honey"),
    "fish": ("鱼类和海带", "Fish and kelp"), "vegetable": ("蔬菜", "Vegetables"),
    "mushroom": ("菌菇", "Mushrooms"), "porridge": ("粥和米饭", "Porridge and rice"),
    "meat": ("熟肉", "Cooked meat"), "bread": ("面包和糕点", "Bread and pastries"),
    "stew": ("炖肉和汤", "Stews and soups"), "baked": ("烘烤食品", "Baked foods"),
    "grain": ("谷物食品", "Grain dishes"), "hot": ("辛辣料理或熟猪排", "Spicy dishes or pork chops"),
    "special": ("发光浆果和紫颂果", "Glow berries and chorus fruit"),
}


def translations():
    out = {
        "effect.cvera.tipsy": ("酒意", "Alcohol"),
        "effect.cvera.cellar_work": ("酒香提神", "Cellar Vigor"),
        "tooltip.cvera.flavor": ("风味　%s", "Flavor · %s"),
        "tooltip.cvera.wood": ("工艺　%s", "Finish · %s"),
        "tooltip.cvera.pairing": ("配餐　%s", "Pairs with %s"),
        "tooltip.cvera.cold": ("冷浸直接获得配餐效果，风味时长减半", "Cold steep grants the paired effect at half flavor duration"),
        "tooltip.cvera.alcohol": ("酒意 +%s", "Alcohol +%s"),
        "tooltip.cvera.preview": ("酒意 %s → %s（%s）", "Alcohol %s → %s (%s)"),
        "tooltip.cvera.sober_juice": ("清醒速度加快，酒意每 %s 秒减少 1 点", "Lowers alcohol by 1 every %s s"),
        "message.cvera.alcohol": ("%s　酒意 %s/9　还有 %s 秒清醒", "%s · Alcohol %s/9 · Sober in %s s"),
        "message.cvera.drunk": ("醉酒时无法继续饮酒，移速降低 10%%", "Too drunk to drink again. Movement speed −10%%"),
        "message.cvera.paired": ("配餐生效　%s", "Paired · %s"),
        "cvera.alcohol.sober": ("清醒", "Sober"),
        "cvera.alcohol.sip": ("小酌", "Light"),
        "cvera.alcohol.merry": ("微醺", "Tipsy"),
        "cvera.alcohol.drunk": ("醉酒", "Drunk"),
    }
    for name, values in (("wood", WOODS), ("meal", MEALS)):
        for key, item in values.items():
            out[f"cvera.{name}.{key}"] = item
    for name, values in (("flavor", NOTES), ("blend", BLENDS)):
        for key, item in values.items():
            out[f"cvera.{name}.{key}"] = item[:2]
            out[f"cvera.{'note' if name == 'flavor' else 'blend_effect'}.{key}"] = item[2:]
    for key, item in GUIDE.items():
        out[f"cvera.guide.{key}"] = item
    for key, item in HINTS.items():
        out[f"cvera.guide.hint.{key}"] = item
    return out

GUIDE = {
    "pair_count": ("「十九席」已配餐 %s/%s，翻到各作物页可核对香型。", "A Table for Nineteen · %s/%s paired. Check the crop pages for each blend."),
    "served": ("已配餐", "Paired"),
    "serve": ("待配餐", "Needs pairing"),
    "tasted": ("已品尝", "Tasted"),
    "taste": ("待品尝", "Not yet tasted"),
    "seed_saved": ("已收取%s杂交种子", "Harvested %s hybrid seed"),
    "seed_missing": ("待收取%s杂交种子", "Still need %s hybrid seed"),
    "header": ("酿酒手册　%s/%s　%s　已发现 %s/%s", "Cellar journal  %s/%s · %s · %s/%s found"),
    "basics": ("封桶与开阀", "Filling and opening a barrel"),
    "entry": ("主手持普通书右击酒桶，查阅酿酒手册。", "Use a book on a barrel to open the cellar journal."),
    "start": ("放入配方原料、4 个玻璃瓶和 1,000 mB 水。铁皮酒桶按批数备料。", "Add the ingredients, 4 glass bottles and 1,000 mB water per batch."),
    "rounds": ("第一轮出标准酒，第二轮有桶香，第三轮能形成复合香型。", "The first round yields Standard bottles, the second brings out wood notes and the third can form a blend."),
    "loss": ("首轮未满就中止，只退玻璃瓶。其后提前开阀会保留已完成的品质。", "Abort before round one to recover only the bottles. Opening later keeps the last completed grade."),
    "chips": ("每批可加一片烘烤木片。改放一块冰可冷浸，直接获得配餐强度，风味时长减半。", "Use one toasted chip per batch. One block of ice instead gives the paired strength at half flavor duration."),
    "more": ("取出或饮用成酒可记录发现。持书再次右击翻页，潜行右击返回上一页。", "Take or drink a bottle to record it. Use the book again for the next page, or sneak to go back."),
    "hint": ("%s　先用这个品系酿一桶，取出成酒后再来查阅。", "%s · Brew this line and collect the bottle for a clue."),
    "try": ("%s　%s", "%s · %s"),
    "refine": ("将木片加入酒桶，陈酿至少两轮再开阀。", "Use a chip and let the barrel age for at least two rounds."),
    "finish": ("试试 %s，陈酿至典藏品质。", "Try %s and wait for Reserve grade."),
    "discovered": ("新发现　%s　已记入酿酒手册。", "Discovered %s. Added to the cellar journal."),
    "recipe": ("%s + %s → %s", "%s + %s → %s"),
    "food": ("餐酒搭配与酒意", "Pairings and alcohol"),
    "serving": ("饮用前 30 秒内或酒效期间吃一道合适的菜，风味增强一次。罐头也可以配餐。", "Eat a matching dish in the 30 s before drinking or during the wine effect. Cans count too. Each bottle pairs once."),
    "alcohol": ("啤酒每瓶增加 1 点酒意，果酒与谷物酒增加 2 点，烈酒增加 3 点。达到 7 点后暂停饮酒，移速降低 10%%。", "Beer adds 1 point, fruit and grain wines 2, spirits 3. At 7 points or more, you cannot drink alcohol and move 10%% slower."),
    "sober": ("每 20 秒消退 1 点。喝青露果汁缩短到 15 秒，蜜露果饮缩短到 10 秒，睡过整夜清空酒意。", "One point fades every 20 s. Dewberry juice shortens this to 15 s, dewberry punch to 10 s. Sleep through the night to sober up."),
    "mash": ("蒸馏机每次投入 4 瓶同品质、同风味的原酒或酒醪，取回 2 瓶烈酒和 2 个空瓶。", "Distill 4 identical bottles of wine or mash for 2 bottles of spirits and 2 empty bottles."),
    "hybrid": ("青露白啤", "Dewberry Ale"),
    "mixed": ("先放 2 份青露果，再加 3 份小麦和 1 份金香穗，最后放 4 个玻璃瓶。漏放青露果会先封桶酿成果香啤酒。", "Add 2 dewberries first, then 3 wheat and 1 Golden Hops. Add 4 glass bottles last. Without the berries the barrel can seal as Fruit Beer."),
    "unknown": ("未品鉴", "Untasted"),
}

HINTS = {
    "cherry": ("寻找粉色花瓣飘落的地方。", "Look for falling pink petals."),
    "oak": ("最常见的林木也会结出苹果。", "A familiar woodland tree can also drop apples."),
    "spruce": ("试试生长在针叶林里的树。", "Look among the conifers of the taiga."),
    "birch": ("留意白色树皮上的深色横纹。", "Look for dark stripes on white bark."),
    "jungle": ("试试能攀附可可豆的木材。", "Look for a tree that bears cocoa pods."),
    "acacia": ("稀树草原的树干里藏着橙色的木心。", "Look for orange heartwood in the savanna."),
    "dark_oak": ("到黑森林寻找四棵树苗才能长成的大树。", "Look in the dark forest for a tree that needs four saplings."),
    "mangrove": ("沿着沼泽水面的树根找。", "Follow the roots at the surface of a swamp."),
    "crimson": ("到下界赤红的菌林里找找。", "Search the red fungal forests of the Nether."),
    "warped": ("下界里蓝绿色的菌林藏着合适的材料。", "Try the turquoise fungal forests of the Nether."),
}
