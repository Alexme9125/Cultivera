"""Editorial copy for Wikiera. A braced item path becomes a checked link to its article."""

# Each pair contains a search summary and one or more paragraphs on the entry page.
# Use {path} for the localized item name, or {path|label} for natural in-sentence link text.
ARTICLES = {
    "field": (
        (
            "先在野外找到野生作物或向村民换取种子，再从种葡萄、榨汁和酿酒开始上手农厨纪元。",
            "你可以去森林里找野生葡萄，或者直接向学徒级农民村民购买{grape_seeds}。把种子种在耕地上后，记得在旁边紧挨着立一格木栅栏，藤蔓才能继续往上长。成熟后右键采摘就能收果，根部会留在原地，不用重种就能等下一茬。",
            "摘到的第一批{grape}建议先留一串，放进{organic_chamber}当样本来复制。凑够两串就可以放进{juicer}榨出{bottle/juice/cvera/grape|葡萄汁}，攒到四串后，配上一桶水和 4 个玻璃瓶，在{barrel}里酿出 4 瓶{bottle/wine/red_wine/young|标准红葡萄酒}。",
            "还有四种作物能在野外采到。河边和沼泽附近长着野生啤酒花，挖采就能拿到{hops_rhizome}，草甸和向日葵平原则分布着带{flax_seeds}的野生亚麻。平原上可以找到野生玉米来获取{corn_kernels}，热带草原上的{sorghum}采下来后不用再拆种子，直接就能种。",
        ),
        (
            "Gather wild crops or trade with a farmer villager, then follow grapes from planting to juicing and brewing.",
            "Look for wild grapes in forests, or buy {grape_seeds} from an apprentice farmer villager. Plant them on farmland and place a wooden fence right next to the block so the vine can keep growing. Once it ripens, right-click to pick the fruit while leaving the roots in place for the next harvest.",
            "Set one {grape} aside to use as a sample in the {organic_chamber}. Press two grapes in a {juicer} for {bottle/juice/cvera/grape|grape juice}, or use four with a bucket of water and four glass bottles for {bottle/wine/red_wine/young|Standard Red Wine} in a {barrel}.",
            "Four more crops grow in the wild. Wild hops grow near rivers and swamps for {hops_rhizome|hops rhizomes}, while meadows and sunflower plains have wild flax for {flax_seeds}. Search plains for wild corn to get {corn_kernels}, and look in savannas for {sorghum}, which can be planted directly without turning it into separate seeds.",
        ),
    ),
    "grape_seeds": (
        (
            "种葡萄用的种子，既能从野生葡萄和村民处获得，也能用一串葡萄直接合成。",
            "把一串{grape}放进合成栏，就能拆出 1 粒葡萄籽。播种到耕地后，需要在旁边紧挨着放一格木栅栏，或者在正上方架一根农夫乐事的绳索。如果没有支撑物，藤蔓长到第 3 生长阶段就会停住，没法继续结果。",
            "成熟后右键就能采摘葡萄，藤蔓会保留在原位继续生长。如果想把植株挪到别的地方，直接挖掉根部就能收回葡萄籽。",
        ),
        (
            "Grow grape vines from seeds found on wild plants, traded from apprentice farmers, or crafted from a grape.",
            "Place one {grape} in the crafting grid to get a single grape seed. After planting it on farmland, put a wooden fence next to it or hang a Farmer's Delight rope directly above it. Without a support, the vine stops growing at stage 3.",
            "Right-click a ripe vine to pick its fruit without removing the plant. If you want to move the vine somewhere else, break the root block to get the seed back.",
        ),
    ),
    "grape": (
        (
            "成熟葡萄藤可以反复采摘，每次能收 2 到 3 串，既能直接吃，也能榨汁、制酱或酿酒。",
            "用{grape_seeds}种出藤蔓后，等成熟了右键采摘，每次会收获 2 到 3 串葡萄。采完后植株会退回第 4 阶段，不用重新播种，过一段时间还会再次结果。直接吃一串可以恢复 2 点饱食度和 1.2 点饱和度。",
            "2 串葡萄可以放进{juicer}榨出 250 mB {bottle/juice/cvera/grape|葡萄汁}，或者在{food_processor}里打成{bottle/sauce/cvera/grape|葡萄酱}，葡萄酱还能用来制作{grape_roll_dough}。攒够 4 串葡萄，配上 4 个玻璃瓶和 1,000 mB 水送进{barrel}，就能酿出一批{bottle/wine/red_wine/young|红葡萄酒}。",
        ),
        (
            "A ripe grape vine can be picked repeatedly for 2 to 3 grapes at a time, and the fruit works for eating, juicing, pureeing, or brewing.",
            "Grow a vine from {grape_seeds} and right-click it once ripe to pick 2 to 3 grapes. Picking drops the vine back to stage 4 so it can fruit again later. Eating a fresh grape restores 2 hunger and 1.2 saturation.",
            "Two grapes press into 250 mB of {bottle/juice/cvera/grape|grape juice} in a {juicer}, or blend into {bottle/sauce/cvera/grape|grape purée} in a {food_processor} for making {grape_roll_dough}. Four grapes, 1,000 mB of water and four glass bottles make {bottle/wine/red_wine/young|red wine} in a {barrel}.",
        ),
    ),
    "hops_rhizome": (
        (
            "啤酒花的种植材料，可以在河流和沼泽附近采集野生啤酒花获得，也能向学徒级农民村民购买。",
            "在河岸或沼泽边找到野生啤酒花并挖采，就能拿到啤酒花根茎，也可以直接找学徒级农民村民购买。种在耕地上后，需要在旁边立一格木栅栏，或在正上方架一根农夫乐事的绳索。藤蔓长到第 3 阶段后必须有支撑物才能继续生长，就算撒骨粉也绕不过这个限制。",
            "成熟后右键可以反复采收{hops}。如果想回收根茎另找地方种，直接挖掉根部方块即可。",
        ),
        (
            "Planting stock for hops, gathered from wild vines near rivers and swamps or bought from apprentice farmers.",
            "Gather wild hops near rivers and swamps to get a rhizome, or buy one from an apprentice farmer villager. Plant it on farmland next to a wooden fence or beneath a Farmer's Delight rope. Past stage 3 the vine needs that support to grow, and bone meal cannot bypass this requirement.",
            "Right-click the mature vine to pick {hops} repeatedly. Break the root block if you want to recover the rhizome and replant it elsewhere.",
        ),
    ),
    "hops": (
        (
            "酿造麦香啤酒的必备原料，每一批只需要 1 份。",
            "用{hops_rhizome}种出藤蔓后，成熟时右键能摘到 1 到 3 份啤酒花。采完后植株会退回第 4 阶段，等它再次成熟又能继续采收。",
            "在{barrel}里放入 1 份啤酒花和 3 份小麦，配 4 个玻璃瓶和 1,000 mB 水，就能开始酿造。完成第一轮发酵后，就可以取出{bottle/wine/wheat_beer/young|标准品质的麦香啤酒}。",
        ),
        (
            "The flavoring ingredient for wheat beer, with one portion covering a full batch.",
            "Grow a vine from a {hops_rhizome} and right-click it when ripe to harvest 1 to 3 hops. The vine drops back to stage 4 afterward and grows back on its own.",
            "Seal one portion of hops, three wheat, four empty bottles and 1,000 mB of water inside a {barrel}. After the first round of fermentation, you can draw out {bottle/wine/wheat_beer/young|Standard Wheat Beer}.",
        ),
    ),
    "flax_seeds": (
        (
            "亚麻的种子，可以在草甸和向日葵平原采集野生亚麻获得，也能找学徒级农民村民购买。",
            "把亚麻籽种在普通耕地或沃土耕地上即可，它不需要搭架子。成熟后收割一株，可以得到 2 到 3 根{flax}以及 1 到 2 粒亚麻籽，留出一粒接着种就行。",
        ),
        (
            "Find wild flax in meadows and sunflower plains, or buy flax seeds from an apprentice farmer.",
            "Plant flax seeds on regular farmland or rich soil farmland. Flax grows without any trellis or fence. Harvesting a mature plant drops 2 to 3 {flax|flax stalks} and 1 to 2 seeds, so save one seed to replant.",
        ),
    ),
    "flax": (
        (
            "收割成熟亚麻得到的茎秆，手工能剥出 1 份纤维，用刀切则能得到双倍。",
            "种下{flax_seeds}并收割成熟植株，就能得到亚麻茎。把 1 根亚麻茎放进合成栏可以直接剥出 1 份{flax_fiber}。如果装了农夫乐事，用刀在砧板上切，或者交给装了刀的{electric_board}处理，每根亚麻茎能切出 2 份纤维。",
        ),
        (
            "Harvested from mature flax plants; strip it by hand for one fiber, or cut it with a knife for two.",
            "Grow {flax_seeds} and harvest the mature plants for flax stalks. Crafting one stalk by hand gives 1 {flax_fiber}. With Farmer's Delight installed, cutting a stalk with a knife on a cutting board or in an {electric_board} doubles the yield to 2 fibers.",
        ),
    ),
    "flax_fiber": (
        (
            "处理亚麻茎得到的纤维材料，2 份能搓成线，3 份能编成亚麻带。",
            "把{flax}放进合成栏手剥，或者用刀切割，都能获得亚麻纤维。在合成栏任意位置放 2 份纤维可以合成 1 根线，把 3 份纤维横向排成一排则能合成 1 条{linen_strap}。",
        ),
        (
            "Processed from flax stalks; craft two into string or three into a linen strap.",
            "Strip {flax} in a crafting grid or cut it with a knife to get flax fiber. Place 2 fibers anywhere in the crafting grid to make string, or line up 3 fibers in a horizontal row to weave a {linen_strap}.",
        ),
    ),
    "linen_strap": (
        (
            "用 3 份亚麻纤维横向合成的背带，用来装配餐瓶。",
            "在工作台把 3 份{flax_fiber}横排成一行就能合成亚麻带。制作{meal_flask}时，把亚麻带放在工作台第一行正中间，正下方放一只完全清空的{mhera:fluid_cell}。",
        ),
        (
            "A woven strap crafted from three flax fibers, used when assembling a meal flask.",
            "Place 3 {flax_fiber|flax fibers} in a horizontal row to craft a linen strap. When making a {meal_flask}, put the strap in the top center slot directly above a completely empty {mhera:fluid_cell}.",
        ),
    ),
    "corn_kernels": (
        (
            "玉米的种子，除了野外采集和交易，也能把一根玉米直接拆成两粒。",
            "在平原和向日葵平原可以采集野生玉米，也能向学徒级农民村民购买玉米粒，或者把 1 根{corn}放进合成栏拆成 2 粒。",
            "玉米种在耕地上，长到第 4 阶段后会变成两格高的作物。如果正上方有方块挡住，植株就会卡在第 3 阶段不再继续长。成熟后收割一株，能拿到 1 到 2 根{corn}和 1 到 2 粒玉米粒。",
        ),
        (
            "Seeds for growing corn, gathered from wild plants, traded from farmers, or split from an ear of corn.",
            "Look for wild corn in plains and sunflower plains, trade with an apprentice farmer, or place one ear of {corn} in a crafting grid to get 2 kernels.",
            "Plant kernels on farmland with at least one empty block above them. Starting at stage 4, corn grows two blocks tall, and anything overhead will stall it at stage 3. A mature plant yields 1 to 2 ears of {corn} and 1 to 2 kernels.",
        ),
    ),
    "corn": (
        (
            "既能直接啃、烤着吃或煮玉米粥，也能拿去拌肉饼馅和酿造玉米威士忌。",
            "种下{corn_kernels}并在成熟后收割就能拿到玉米。生吃 1 根恢复 2 点饱食度和 1.2 点饱和度，架在营火上烤成{roasted_corn}后管饱得多。",
            "2 根玉米加 500 mB 水能在{porridge_cooker}里煮出两碗{bowl/corn_porridge|玉米粥}，1 根玉米还能和面团、牛肉酱一起拌出两份{corn_beef_patty_mix}。如果攒够 4 根，配一桶水和 4 个空玻璃瓶放进{barrel}发酵成酒醪，再经过{distiller}蒸馏，就能酿出{bottle/wine/corn_whiskey/young|玉米威士忌}。",
        ),
        (
            "Eat corn raw, roast it over a campfire, cook porridge, mix patty filling, or ferment mash for whiskey.",
            "Grow corn from {corn_kernels}. Eating a fresh ear restores 2 hunger and 1.2 saturation, while roasting it over a campfire turns it into much more filling {roasted_corn}.",
            "Two ears and 500 mB of water cook into two bowls of {bowl/corn_porridge|corn porridge} in a {porridge_cooker}, and one ear goes into a batch of two {corn_beef_patty_mix|corn beef patty mixes}. Four ears, four glass bottles and a bucket of water make mash in a {barrel} so a {distiller} can turn it into {bottle/wine/corn_whiskey/young|Corn Whiskey}.",
        ),
    ),
    "sorghum": (
        (
            "高粱不需要单独拆种子，采下来就能直接种，每株成熟后能收 3 到 5 粒。",
            "在热带草原可以找到野生高粱，也能向学徒级农民村民购买。高粱和玉米一样会长到两格高，种在耕地上时记得给正上方留出一格空位，收割后留 1 粒接着种就行。",
            "在干磨模式的{food_processor}里可以把高粱磨成{sorghum_flour}，用 2 粒还能在{porridge_cooker}里煮出两碗{bowl/sorghum_porridge|高粱粥}。攒够 4 粒，配一桶水和 4 个空玻璃瓶放进{barrel}发酵成酒醪，再经{distiller}蒸馏，就能得到{bottle/wine/sorghum_spirit/young|高粱烧}。",
        ),
        (
            "Plant sorghum directly without separate seeds; each mature stalk yields 3 to 5 grains.",
            "Gather wild sorghum in savannas or buy it from an apprentice farmer villager. Like corn, sorghum grows two blocks tall, so leave one empty block above the farmland and keep one grain after harvest to replant.",
            "Mill sorghum in a {food_processor} to make {sorghum_flour}, or cook 2 grains in a {porridge_cooker} for two bowls of {bowl/sorghum_porridge|sorghum porridge}. Four grains, four glass bottles and a bucket of water make mash in a {barrel}, which a {distiller} turns into {bottle/wine/sorghum_spirit/young|Sorghum Spirit}.",
        ),
    ),
    "empty_can": (
        (
            "可以重复使用的食品空罐，装入一件食材做成罐头，吃完后空罐会退回背包。",
            "在{can_shaper}中放入锡质外壳或铁质外壳，就能压出空罐头。把空罐头和一件支持的食材一起放进{mhera:solid_canner}，或者使用{mhera:canner}的固体装罐模式，就能封装成对应的罐头。",
            "这种空罐头和机电纪元原有的空锡罐各自走不同的配方。以金胡萝卜为例，用农厨纪元的空罐头时，1 根金胡萝卜配 1 个空罐头，产出 1 份{can/minecraft/golden_carrot}；如果改用机电纪元的空锡罐，机器则会走机电纪元原本的配方，消耗 6 个空锡罐，产出 6 个满锡罐。",
        ),
        (
            "A reusable food can that seals one ingredient and returns to your inventory after you eat it.",
            "Press a tin casing or an iron casing in the {can_shaper} to make an empty can. Put the can and a supported food item into a {mhera:solid_canner}, or use solid canning mode in a {mhera:canner}, to seal it.",
            "This can is separate from Machinera's tin cans. One golden carrot with one Cultivera empty can makes one {can/minecraft/golden_carrot}, while using Machinera tin cans runs Machinera's original recipe and fills 6 tin cans from a single golden carrot.",
        ),
    ),
    "meal_flask": (
        (
            "随身餐瓶可装 8,000 mB 果蔬汁、酱料或粥，每次喝下去都会把饱食度和饱和度一次性补满。",
            "合成餐瓶时必须使用完全排空的{mhera:fluid_cell}。做好后，用{mhera:canner}的灌装模式往里注入一种果汁、酱料或粥就能使用。想换别的食物时必须先把瓶里剩下的液体排空，各种酒类也不能装进餐瓶。",
            "只要饱食度低于 20，长按右键就能喝。餐瓶会分别计算补满饱食度和补满饱和度所需的液体量，按较多的一项一次性扣除，并按整数 mB 向上取整。如果里面的液体带有特殊效果（比如粥或金苹果汁），用量会按 250 mB 一整份向上取整。比如饱食度 14、饱和度 5 时，喝苹果汁要消耗 1,563 mB。剩下的液体不够一次性补满时不会饮用；饱食度已经满到 20 时，就算饱和度见底也不能单独补。",
            "安装 Curios 后，把餐瓶放进“首饰”栏的功能槽就能自动进食。外观槽只显示餐瓶。手持餐瓶时，潜行右键可开关自动进食。原料的增益和负面效果都会保留。",
        ),
        (
            "Holds 8,000 mB of juice, purée, or porridge, and refills both hunger and saturation to full in one drink.",
            "Use a completely empty {mhera:fluid_cell} when crafting the flask. Fill it with one kind of juice, purée, or porridge using the filling mode of a {mhera:canner}. Empty the flask before switching to another food. Alcohol cannot be loaded into it.",
            "Hold right-click whenever your hunger is below 20. The flask checks how much liquid it takes to fill your hunger and how much it takes to fill your saturation, then draws the larger amount rounded up to the next mB. If the liquid has a special effect, such as porridge or golden apple juice, the dose rounds up to full 250 mB servings instead. For example, at 14 hunger and 5 saturation, apple juice costs 1,563 mB. If not enough liquid remains for a full refill, it drinks nothing, and you cannot drink at 20 hunger just to top up saturation.",
            "With Curios installed, equip the flask in a functional Head slot for automatic feeding. Cosmetic slots only display the flask. Sneak and right-click with the flask in hand to toggle automatic feeding. Both beneficial and harmful food effects still apply.",
        ),
    ),
}

ARTICLES.update(
    {
        "wheat_flour": (
            (
                "把小麦干磨得到的面粉，加水混合就能做成面团。",
                "把{food_processor}切到干磨模式后放入小麦，每份小麦能磨出 1 份小麦面粉，这个过程不需要加水。",
                "装有农夫乐事时，可以在{mhera:chemical_reaction_pool}里放入 2 份小麦面粉和 250 mB 水，合成 2 份面团，之后就能继续拿去做{grape_roll_dough}或{corn_beef_patty_mix}。",
            ),
            (
                "Dry-milled from wheat; mix it with water to make dough.",
                "Switch a {food_processor} to Mill mode and load wheat. Each wheat yields 1 flour with no water required.",
                "When Farmer's Delight is installed, combine 2 wheat flour and 250 mB of water in a {mhera:chemical_reaction_pool} to get 2 wheat dough, ready for {grape_roll_dough} or {corn_beef_patty_mix}.",
            ),
        ),
        "sorghum_flour": (
            (
                "用高粱干磨出来的粉，是做高粱饼的第一步。",
                "把{sorghum}放进干磨模式的{food_processor}，每粒高粱能磨出 1 份高粱粉。攒够 2 份后，连同 250 mB 水一起送进{mhera:chemical_reaction_pool}，就能和出 2 份{sorghum_dough}。",
            ),
            (
                "Milled from sorghum grain as the first step toward sorghum flatbread.",
                "Mill {sorghum} in a {food_processor} at one grain per portion of flour. Combine 2 flour and 250 mB of water in a {mhera:chemical_reaction_pool} to make 2 portions of {sorghum_dough}.",
            ),
        ),
        "sorghum_dough": (
            (
                "由高粱粉和水在化学反应池里和成的面团，烤熟就能变成高粱饼。",
                "在{mhera:chemical_reaction_pool}里用 2 份{sorghum_flour}和 250 mB 水可以做出 2 份高粱面团。把面团放上营火烤熟，每份能做成一块{sorghum_flatbread}。",
            ),
            (
                "Dough mixed from sorghum flour and water, ready to bake into flatbread.",
                "Combine 2 {sorghum_flour} and 250 mB of water in a {mhera:chemical_reaction_pool} to make 2 portions of dough. Bake each portion over a campfire to get a {sorghum_flatbread}.",
            ),
        ),
        "tomato_noodle_mix": (
            (
                "用番茄汁、洋葱和生意面配好的半成品料包，下锅煮熟就是番茄汤面。",
                "需要安装农夫乐事。在{mhera:chemical_reaction_pool}里放入 1 份生意面、1 个洋葱和 250 mB 用农夫乐事番茄榨出的番茄汁，就能配出 1 份番茄面料包。这里必须用榨出来的番茄汁，不能拿番茄酱顶替。",
                "把料包放进农夫乐事厨锅或{electric_pot}里煮，同时准备 1 只空碗，煮好就能盛出{tomato_noodles}。",
            ),
            (
                "A prepared mix of tomato juice, onion, and raw pasta, ready to cook into tomato noodles.",
                "Requires Farmer's Delight. Combine 1 raw pasta, 1 onion, and 250 mB of fresh juice pressed from Farmer's Delight tomatoes in a {mhera:chemical_reaction_pool}. Tomato sauce will not substitute for the juice.",
                "Cook the mix in a cooking pot or an {electric_pot} with an empty bowl ready to serve {tomato_noodles}.",
            ),
        ),
        "corn_beef_patty_mix": (
            (
                "由玉米、小麦面团和牛肉酱拌出的肉饼馅，一批能做两份。",
                "先用{food_processor}把牛排打成{bottle/sauce/minecraft/cooked_beef|牛肉酱}，再把 250 mB 牛肉酱、1 根{corn}和 1 份农夫乐事面团一起送进{mhera:chemical_reaction_pool}，一次可以拌出 2 份肉饼馅。把肉饼馅放上营火烤熟，每份能烤出一块{corn_beef_patty}。",
            ),
            (
                "A filling mixed from corn, wheat dough, and beef purée. One batch makes two patties.",
                "Blend steak into {bottle/sauce/minecraft/cooked_beef|beef purée} in a {food_processor}. Combine 250 mB of that purée, 1 ear of {corn}, and 1 Farmer's Delight wheat dough in a {mhera:chemical_reaction_pool} for two portions of mix. Cook each portion over a campfire to make a {corn_beef_patty}.",
            ),
        ),
        "grape_roll_dough": (
            (
                "把葡萄酱揉进面团做成的生坯，每批产出两个，烤熟就是葡萄面包卷。",
                "先用{food_processor}把两串葡萄打成 250 mB {bottle/sauce/cvera/grape|葡萄酱}，再连同 2 份农夫乐事面团送进{mhera:chemical_reaction_pool}，就能得到 2 个生坯。把每个生坯放在营火上烤熟，就能做出{grape_roll}。",
            ),
            (
                "Wheat dough folded with grape purée. One batch makes two rolls.",
                "Blend 2 grapes into 250 mB of {bottle/sauce/cvera/grape|grape purée} in a {food_processor}. Combine the purée with 2 Farmer's Delight wheat dough in a {mhera:chemical_reaction_pool} to prepare two portions of roll dough, then bake each one over a campfire for a {grape_roll}.",
            ),
        ),
        "roasted_corn": (
            (
                "烤熟的玉米，每根恢复 5 点饱食度和 6 点饱和度。",
                "把{corn}架在营火上烤 600 刻（30 秒）就能得到烤玉米；装有农夫乐事或森罗厨房时，也可以放进{electric_skillet}里快速煎熟。烤玉米还能封装成{can/cvera/roasted_corn}，要是拿去榨汁，由于食材偏干，每份需要额外补 125 mB 水。",
            ),
            (
                "Roasted corn that restores 5 hunger and 6 saturation.",
                "Roast an ear of {corn} over a campfire for 600 ticks (30 seconds), or cook it faster in an {electric_skillet} with Farmer's Delight or Kaleidoscope Cookery installed. You can also seal it into {can/cvera/roasted_corn}, or press it for juice by adding 125 mB of water per ear.",
            ),
        ),
        "sorghum_flatbread": (
            (
                "用高粱面团烤成的饼，每块恢复 5 点饱食度和 5 点饱和度。",
                "把{sorghum_dough}放到营火上烤 600 刻（30 秒）就能做成高粱饼。烤好后除了直接吃，还可以装成{can/cvera/sorghum_flatbread}，或者送进{food_processor}打成{bottle/sauce/cvera/sorghum_flatbread|高粱饼酱}。",
            ),
            (
                "Flatbread baked from sorghum dough. Each piece restores 5 hunger and 5 saturation.",
                "Bake {sorghum_dough} over a campfire for 600 ticks (30 seconds) to make a flatbread. You can eat it as is, seal it into {can/cvera/sorghum_flatbread}, or blend it into {bottle/sauce/cvera/sorghum_flatbread|sorghum flatbread purée} in a {food_processor}.",
            ),
        ),
        "tomato_noodles": (
            (
                "煮熟的番茄汤面，每碗恢复 8 点饱食度和 6 点饱和度，吃完会退回空碗。",
                "把 1 份{tomato_noodle_mix}放进农夫乐事厨锅或{electric_pot}，煮 200 刻（10 秒）就能做好。如果界面显示面已经煮熟却取不出来，检查一下餐具格里有没有放空碗。",
            ),
            (
                "Restores 8 hunger and 6 saturation per bowl, and returns the empty bowl after eating.",
                "Cook 1 {tomato_noodle_mix} for 200 ticks (10 seconds) in a Farmer's Delight cooking pot or an {electric_pot}. If the finished noodles stay inside the pot, make sure there is an empty bowl in the container slot.",
            ),
        ),
        "corn_beef_patty": (
            (
                "煎烤熟的玉米牛肉饼，每块恢复 6 点饱食度和 7 点饱和度。",
                "把{corn_beef_patty_mix}放在营火上加热 600 刻（30 秒），或者交给{electric_skillet}煎熟，就能得到玉米牛肉饼。每份馅烤出 1 块，拌一次馅一共能做 2 块。",
            ),
            (
                "A savory patty that restores 6 hunger and 7 saturation.",
                "Cook {corn_beef_patty_mix} over a campfire for 600 ticks (30 seconds) or in an {electric_skillet}. Each portion of mix cooks into one patty, for two patties per batch.",
            ),
        ),
        "grape_roll": (
            (
                "烤熟的葡萄面包卷，每个恢复 5 点饱食度和 4 点饱和度。",
                "把{grape_roll_dough}放上营火烤 600 刻（30 秒），或者放进{electric_skillet}加热，就能烤出葡萄面包卷。一批生坯能烤 2 个，正好用掉两串葡萄打出的 250 mB 果酱。",
            ),
            (
                "A baked roll that restores 5 hunger and 4 saturation.",
                "Bake {grape_roll_dough} over a campfire for 600 ticks (30 seconds) or cook it in an {electric_skillet}. One batch produces two rolls from the 250 mB of purée made by two grapes.",
            ),
        ),
    }
)

MACHINES = {
    "organic_chamber": (
        (
            "不用消耗样本和泥土，只要通水和通电就能持续培育出更多作物。",
            "在两个保留格里各放 1 份普通样本（不能带附魔或自定义数据）和 1 块泥土，这两格里的物品不会被消耗。机器每轮消耗 250 mB 水产出 1 份作物；如果额外供入 100 mB {mhera:fertilizer_slurry}，单轮产量会提高到 3 份。装有环保纪元时，也可以用培养液代替肥浆，但两种增效液共用同一个储罐，更换增效液前要先排空。",
            "以{grape}为例，每轮耗时 300 刻（15 秒），普通批次耗电 19,200 FE，增效批次耗电 57,600 FE。界面里有三档模式可选。“自动”模式会在开工时判断增效液够不够，中途补充只会从下一批生效；“不增效”只用水运行普通批次，“等待增效”则会等到增效液凑够 100 mB 再开始。",
        ),
        (
            "Uses water and power to grow extra crops without consuming the sample or dirt.",
            "Place one plain sample (with no enchantments or custom data) and one dirt block in the two retained slots; neither one is consumed. Each cycle spends 250 mB of water to grow 1 extra copy. Supplying 100 mB of {mhera:fertilizer_slurry}, or Ecolera culture medium if installed, raises the output to 3 copies. Both boosters share the same tank, so drain it before switching fluids.",
            "Using {grape|grapes} as an example, one cycle takes 300 ticks (15 seconds) and costs 19,200 FE normally or 57,600 FE when boosted. In Auto mode, the machine checks whether enough booster is present when a batch begins, so refilling mid-cycle only affects the next batch. No boost runs on water alone, and Boosted waits until a full 100 mB dose is ready.",
        ),
    ),
    "soil_enricher": (
        (
            "消耗泥土和有机料，用电批量生产农夫乐事的沃土。",
            "放入 1 块泥土，再配 1 份腐肉或骨粉，机器每 1,800 刻（90 秒）会消耗它们产出 1 块沃土。如果开工时储罐里有 100 mB {mhera:fertilizer_slurry}或环保纪元的培养液，同一批就能产出 2 块沃土，而且不额外增加时间和耗电。",
            "育肥机不需要供水，但每次加工都会把泥土用掉。如果你想保留泥土来反复复制植物样本，应该改用{organic_chamber}。",
        ),
        (
            "Turns dirt and organic matter into Farmer's Delight rich soil using electricity.",
            "Load 1 dirt along with 1 rotten flesh or bone meal to produce 1 rich soil every 1,800 ticks (90 seconds). Having 100 mB of {mhera:fertilizer_slurry} or Ecolera culture medium available when the batch starts doubles the output to 2 rich soil with no extra time or power.",
            "This machine needs no water, and it consumes the dirt on each cycle. Use an {organic_chamber} instead if you want to duplicate plant samples while keeping the dirt.",
        ),
    ),
    "kitchen_base": (
        (
            "用来给正上方的一台电动厨具供电，并统一管理电池、升级和物品进出料。",
            "把{electric_pot}、{electric_board}或{electric_skillet}直接放在供电底座正上方，再把电网电缆接到供电底座的侧面或底面就能开工。实际配方和耗电量由上方厨具决定，拆掉底座后厨具会立刻暂停。",
            "电池槽和升级槽都集中在底座里。做自动化时，把漏斗或管道接在底座的底面或侧面，就能通过底座存取上方厨具里的物品。",
        ),
        (
            "Supplies power to one electric kitchen appliance placed on top and handles its battery, upgrades, and item transport.",
            "Place an {electric_pot}, {electric_board}, or {electric_skillet} directly on top of the base, then wire FE power to the sides or bottom of the base. The appliance on top determines the recipe and power draw, and removing the base pauses it immediately.",
            "Install batteries and upgrades inside the base. For automation, connect hoppers or item pipes to the base's bottom or sides to reach the slots of the appliance sitting above it.",
        ),
    ),
    "electric_pot": (
        (
            "把农夫乐事的厨锅菜和森罗厨房的汤菜煮好，按份盛出。",
            "把厨锅放在{kitchen_base}上，点选右侧的菜谱。同一种食材可以叠放。例如做农夫乐事的番茄酱，放 4 个番茄和 2 只碗就能连续做两锅。自由烹饪时，农夫乐事菜谱使用前两排，每格取一份。",
            "煮森罗厨房的汤菜时，从正面送入一桶汤底，或从厨锅左侧接入管道，每锅消耗 1,000 mB。鱼桶要放进汤底桶槽，空桶从右侧退回。做糖葫芦时，在餐具格放入对应的串，每份成品用一串。",
            "上方进食材，左侧送碗或花盆，底座下方出餐。预设会等原料、餐具和输出空间都足够再开工。自由烹饪时，未盛出的菜留在锅内。换菜谱前请先盛完。",
            "金色角标表示模糊配方。左键点用料图标增加一份，右键减少一份，最多九份。配比会随预设保存。森罗厨房 1.7 会把品质记在成品上，1.8 根据品质增加份数。多备几只碗可以避免停机。",
        ),
        (
            "Cooks Farmer's Delight meals and Kaleidoscope Cookery soups and serves them in portions.",
            "Place the pot on a {kitchen_base} and select a recipe on the right. A stack of four tomatoes and two bowls makes two batches of Farmer's Delight tomato sauce. In free cooking, use the first two rows for Farmer's Delight, one unit per slot.",
            "For Kaleidoscope Cookery soups, supply a bucket from the front or pipe 1,000 mB of the matching fluid into the left side of the pot per batch. Insert fish buckets directly. Empty buckets leave on the right. For candied skewers cooked in syrup, supply one matching skewer per portion in the container slot.",
            "Feed ingredients from above, bowls or flower pots from the left, and extract meals below the base. Presets wait for supplies and output space. Free cooking holds unserved meals in the pot. Serve them before changing recipes.",
            "Gold corners mark flexible recipes. Left-click an ingredient preview to add a unit or right-click to remove one, up to nine total. The pot saves your ratio. Kaleidoscope Cookery 1.7 stores quality on the meal. In 1.8 higher quality yields more servings, so keep extra bowls ready.",
        ),
    ),
    "electric_board": (
        (
            "按农夫乐事砧板或森罗厨房菜板的配方切配食材。",
            "把切割板放在{kitchen_base}上，先选成品，再从上方送食材、左侧送工具。比如同一块生牛肉，选农夫乐事能得到 2 份牛肉馅，选森罗厨房则得到 3 份生牛杂。自由模式优先沿用农夫乐事的配方。",
            "农夫乐事配方保留时运和概率副产物。森罗厨房菜刀的快刀附魔可以缩短工时。留足成品和副产物的空间，机器完成本批切割时才会结算耐久。",
        ),
        (
            "Cuts ingredients using Farmer's Delight and Kaleidoscope Cookery cutting board recipes.",
            "Place the board on a {kitchen_base}. Select the result, feed ingredients from above and tools from the left. One raw beef yields two minced beef with Farmer's Delight or three raw cow offal with Kaleidoscope Cookery. Free cooking prefers Farmer's Delight recipes.",
            "Farmer's Delight retains Fortune and chance drops. Quick Knife reduces cutting time for Kaleidoscope Cookery. Leave room for all byproducts. The machine applies durability costs when the batch finishes.",
        ),
    ),
    "electric_skillet": (
        (
            "逐件煎烤营火食材，也能加油翻炒森罗厨房的菜肴。",
            "把煎锅放在{kitchen_base}上。自由烹饪时，左上角放一份{corn}就能煎成{roasted_corn}，用时 120 刻。烟熏炉专用配方无法在煎锅里加工。",
            "炒菜时每锅用一份油脂，机器会自动翻炒。选好菜谱后，从上方供料，正面送油脂，左侧补碗，从底座下方取餐。金色角标表示模糊配方，左键和右键点击配料图标可以增减份数。",
        ),
        (
            "Cooks campfire recipes one item at a time and stir-fries Kaleidoscope Cookery dishes with oil.",
            "Place the skillet on a {kitchen_base}. In free cooking, put {corn} in the top left slot to make {roasted_corn} in 120 ticks. Smoker-only recipes are excluded.",
            "The machine stirs automatically and uses one unit of oil per batch. Select a recipe, feed ingredients from above, oil from the front and bowls from the left. Extract meals below the base. For flexible recipes marked in gold, left- or right-click the ingredient previews to adjust the ratio.",
        ),
    ),
    "can_shaper": (
        (
            "把锡质外壳或铁质外壳压制成可回收的空罐头。",
            "每次加工消耗 1 个锡质外壳或铁质外壳，耗时 80 刻（4 秒）产出 1 个{empty_can}。拿到空罐头后，把它和一件食材一起放进{mhera:solid_canner}就能装罐，比如放入金胡萝卜可以得到{can/minecraft/golden_carrot}。",
        ),
        (
            "Presses tin casings or iron casings into reusable empty cans.",
            "Each cycle consumes 1 tin or iron casing and takes 80 ticks (4 seconds) to press 1 {empty_can}. Load the empty can and a food item into a {mhera:solid_canner} to seal it, such as turning a golden carrot into {can/minecraft/golden_carrot}.",
        ),
    ),
    "juicer": (
        (
            "把水果、蔬菜等植物食材榨成果蔬汁，每批产出 250 mB。",
            "放入 2 串{grape}，就能榨出 250 mB {bottle/juice/cvera/grape|葡萄汁}，正好够装满一瓶。烤玉米、面包这类偏干的食材榨汁时还要额外加 125 mB 水。如果原料本身带着碗或木棍，机器会把它们退进余物格，记得留出空位。",
            "榨好的果汁可以送进{mhera:fluid_bottler}灌入玻璃瓶，或者通过{mhera:canner}直接装进{meal_flask}。",
        ),
        (
            "Presses fruit, vegetables, and other plant foods into 250 mB batches of juice.",
            "Pressing 2 {grape|grapes} produces 250 mB of {bottle/juice/cvera/grape|grape juice}, enough to fill one glass bottle. Dry foods such as roasted corn and bread also require 125 mB of water per batch. If an ingredient comes with a bowl or stick, leave room in the remainder slot for it.",
            "Route the juice to a {mhera:fluid_bottler} to fill glass bottles, or load it into a {meal_flask} using a {mhera:canner}.",
        ),
    ),
    "food_processor": (
        (
            "料理机能制酱和干磨。装有森罗厨房时，切到“石磨”还可以加工面粉、大米和油脂。",
            "切到“制酱”模式后，可以放入植物食材、熟肉或熟鱼来打酱，不需要加水。比如 2 串葡萄能打出 250 mB {bottle/sauce/cvera/grape|葡萄酱}，再送进{mhera:chemical_reaction_pool}就能做{grape_roll_dough}。",
            "切到“干磨”模式后同样不用加水，每份小麦能磨出 1 份{wheat_flour}，每粒{sorghum}能磨出 1 份{sorghum_flour}。磨好的粉料从物品输出格取出，打好的酱料则从流体输出面抽取。",
        ),
        (
            "Makes purée and grinds flour. With Kaleidoscope Cookery installed, Stone mill mode also produces its flour, rice, and oil.",
            "In Purée mode, load plant foods, cooked meat, or cooked fish with no water needed. For example, 2 grapes blend into 250 mB of {bottle/sauce/cvera/grape|grape purée}, which you can feed into a {mhera:chemical_reaction_pool} to make {grape_roll_dough}.",
            "In Mill mode, each wheat or {sorghum} grinds into 1 {wheat_flour} or {sorghum_flour} without water. Take flour from the item output slot and pipe purée out from the fluid port.",
        ),
    ),
    "porridge_cooker": (
        (
            "每锅用 500 mB 水搭配谷物或粥料，煮出 500 mB 粥，正好够盛两碗。",
            "放入 2 份{corn}、{sorghum}或农夫乐事的大米，再通入 500 mB 水，就能煮出 500 mB 粥。拿空碗右键出液面可以每次盛出 250 mB，也可以直接用管道把粥送去灌装{meal_flask}。",
            "如果装了森罗厨房，它的大米也能用来煮粥，但同一锅里的两份大米必须来自同一个模组，不能混放。切到“蒸制”模式后，每批用 250 mB 水，成品从下方取出。",
        ),
        (
            "Cook grain or a prepared mix with 500 mB of water for 500 mB of porridge, enough for two bowls.",
            "Add 2 {corn}, {sorghum}, or Farmer's Delight rice along with 500 mB of water to cook 500 mB of porridge. Right-click the fluid outlet with an empty bowl to scoop out 250 mB, or pipe the porridge out to fill a {meal_flask}.",
            "Rice from Kaleidoscope Cookery also works, as long as both portions in the batch come from the same mod. Steam mode uses 250 mB of water per batch. Collect the result below the cooker.",
        ),
    ),
    "barrel": (
        (
            "每批用 1,000 mB 水、4 个玻璃瓶和一份酒方的原料。达到目标品质后自动装瓶。",
            "先选品质，再把 4 串{grape}、4 个玻璃瓶和一桶水放进酒桶。每轮耗时 6,000 刻（5 分钟），完成一到三轮，分别得到标准、佳品和典藏品质的 4 瓶红葡萄酒。",
            "想保留原料风味，直接封桶即可。可选放一片{toasted_oak_chips}等烘烤木片，第二轮起可多搭配一类食物，第三轮能与指定风味形成复合香型。也可以用一块冰代替木片，冷浸酒直接获得配餐效果，风味持续时间减半。",
            "未满一轮时中止只退回空玻璃瓶，原料和水全部损失。满一轮后提前开阀，按已完成的最高品质装瓶。要一次酿几批，可以改用{iron_barrel}。",
            "啤酒每瓶增加 1 点酒意，果酒和谷物酿造酒增加 2 点，烈酒增加 3 点。4 至 6 点为微醺。达到 7 点后暂时不能喝酒，移速降低 10%。最后一口酒后每 20 秒退 1 点，{bottle/juice/cvera/dewberry|青露果汁}和{bottle/juice/cvera/dewberry_punch|蜜露果饮}可加快消退。",
        ),
        (
            "Each batch uses 1,000 mB of water and four empty glass bottles. The barrel bottles the result at the chosen grade.",
            "Choose a grade, then add four {grape|grapes}, four glass bottles and one bucket of water. Each round takes 6,000 ticks (5 minutes). One, two or three rounds yield four bottles of Standard, Premium or Reserve red wine.",
            "Leave the finish slot empty for the original flavor. A portion of toasted chips such as {toasted_oak_chips} adds food pairings from round two. Matching chips produce a special blend in round three. A block of ice instead grants the paired bonus right away but halves its duration.",
            "Aborting before the first round ends returns only the empty bottles. After that, opening the valve early bottles the last completed grade. The {iron_barrel} can run several batches at once.",
            "Beer adds 1 alcohol point, fruit and grain wines add 2, and spirits add 3. At 4 to 6 points you are tipsy. At 7 or more you move 10% slower and cannot drink alcohol. After the last drink, you lose 1 point every 20 seconds. {bottle/juice/cvera/dewberry} and {bottle/juice/cvera/dewberry_punch} speed up recovery.",
        ),
    ),
    "iron_barrel": (
        (
            "一次酿 1 至 4 批同种酒，每轮只需 4,500 刻（3 分 45 秒）。",
            "先选批数与目标品质，再按批数备料。四批红葡萄酒需要 16 串{grape}、16 个玻璃瓶和 4,000 mB 水，可一并加入 4 份同种烘烤木片或 4 块冰。各批同时发酵。",
            "开阀规则与{barrel}相同。未满一轮中止会损失原料和水，退回空瓶。提前取酒只能得到已完成的品质。",
        ),
        (
            "Ferments one to four matching batches in parallel. Each round takes 4,500 ticks (3 minutes 45 seconds).",
            "Set the batch count and grade first. Four batches of red wine require 16 {grape|grapes}, 16 empty glass bottles and 4,000 mB of water. Optionally add four portions of the same toasted chips or four blocks of ice.",
            "As with the {barrel}, aborting during the first round forfeits the ingredients and water and returns the empty bottles. Opening early after that bottles the last completed grade.",
        ),
    ),
    "distiller": (
        (
            "蒸馏 4 瓶品质、风味和工艺一致的酒醪或原酒，得到 2 瓶烈酒和 2 个空玻璃瓶。",
            "高粱酒醪可蒸成高粱烧，玉米酒醪可蒸成玉米威士忌。红葡萄酒、蜜秆甜酒和珍珠粟酒则分别蒸成葡萄白兰地、蜜秆朗姆酒和珍珠粟烧。",
            "蒸馏保留原酒的品质、风味和桶香。要做{bottle/wine/brandy/reserve}，先在{barrel}中把红葡萄酒陈酿到典藏。蒸馏机只收瓶装原料，工业酒液要送进{rectifier}。",
        ),
        (
            "Distills four bottles of the same grade, flavor and finish into two bottles of spirits and two empty glass bottles.",
            "Sorghum and corn mash yield sorghum spirit and corn whiskey. Red wine makes brandy, sweet sorghum wine makes rum, and pearl millet wine makes pearl millet spirit.",
            "Distillation preserves grade, flavor and finish. For {bottle/wine/brandy/reserve}, age red wine to Reserve in a {barrel} first. The distiller takes bottles only. Send industrial brews to a {rectifier}.",
        ),
    ),
    "industrial_brewer": (
        (
            "把农作物和水酿成工业果酒、工业谷物酒或工业糖蜜酒。可用管道把原酒送至精馏机。",
            "每批耗水 1,000 mB，基础耗时 320 刻（16 秒），共消耗 2,560 FE。4 个苹果或 6 颗甜浆果可酿 750 mB 工业果酒。4 串{grape}或 3 串{juicy_grape}可酿 1,000 mB。",
            "8 份小麦、4 根{corn}或 4 份大米各可酿 750 mB 工业谷物酒。4 份{millet_grain}、4 粒{sorghum}或 3 粒{brewing_sorghum}各可酿 1,000 mB。",
            "8 份糖可酿 500 mB 工业糖蜜酒。8 份{honey_sorghum}或 1 份{sorghum_syrup}可酿 1,000 mB。",
            "安装环保纪元后，开工时有 50 mB 培养液可使本批增产 20%，不足时照常生产。开工后补充的培养液从下一批生效。",
        ),
        (
            "Brews industrial fruit, grain or molasses wine from crops and water. Pipe the product to a rectifier.",
            "Each batch uses 1,000 mB of water and 2,560 FE over 320 ticks (16 seconds). Four apples or six sweet berries yield 750 mB of fruit wine. Four {grape|grapes} or three {juicy_grape|juicy grapes} yield 1,000 mB.",
            "Eight wheat, four ears of {corn}, or four rice yield 750 mB of grain wine. Four portions of {millet_grain}, four {sorghum}, or three {brewing_sorghum} yield 1,000 mB.",
            "Eight sugar yield 500 mB of molasses wine. Eight {honey_sorghum} or one {sorghum_syrup} yield 1,000 mB.",
            "With Ecolera, 50 mB of culture medium at the start raises yield by 20%. Otherwise the batch runs at normal yield. Medium supplied mid-cycle applies to the next batch.",
        ),
    ),
    "rectifier": (
        (
            "把工业酒精馏成乙醇，或先提浓为工业烈酒以提高每批乙醇产量。",
            "接入{industrial_brewer}的出液管。精馏模式每 80 刻处理 250 mB 工业果酒、工业谷物酒或工业糖蜜酒，依次产出 40、60 或 80 mB {mhera:ethanol}。",
            "提浓模式每 480 刻处理 1,000 mB 原酒，三类原酒依次得到 250、375 或 500 mB 工业烈酒。切回精馏模式，每 125 mB 工业烈酒可得 100 mB 乙醇。提浓能多回收四分之一乙醇，但需要更多加工时间和电力。",
            "用乙醇发电时可直接精馏。将 1,000 mB 乙醇送进{mhera:semifluid_generator}烧完，共能发出 96,000 FE。",
        ),
        (
            "Extracts ethanol from industrial brews. Concentrating first recovers more ethanol from the same crops.",
            "Connect the output of an {industrial_brewer}. Every 80 ticks, 250 mB of industrial fruit, grain or molasses wine yield 40, 60 or 80 mB of {mhera:ethanol}, respectively.",
            "Concentrate mode takes 480 ticks per 1,000 mB of the same three brews and produces 250, 375, or 500 mB of industrial spirit. Switch to Rectify to recover 100 mB of ethanol per 125 mB of spirit. Concentration yields 25% more ethanol at a higher processing cost.",
            "Use direct rectification for power. A {mhera:semifluid_generator} produces 96,000 FE from 1,000 mB of ethanol.",
        ),
    ),
}
