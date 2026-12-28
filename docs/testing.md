# 构建与游戏测试

先按[构建说明](../README.md)准备精确匹配的依赖。所有涉及世界的测试都应使用临时目录或存档副本。不要将开发测试模组放入玩家的整合包。

## 数据与跨端构建

```bash
./gradlew spotlessCheck check build :forge:1.19.2:reobfJar :forge:1.20.1:reobfJar
python3 tools/test_packaged.py 1.19.2 --inspect
python3 tools/test_packaged.py 1.20.1 --inspect
python3 tools/test_packaged.py 1.21.1 --inspect
python3 tools/test_packaged.py 26.1.2 --inspect
python3 tools/test_packaged.py 26.2 --inspect
```

`check` 会校验公共层导入、素材来源、配方、菜单布局和能量收支，并执行 JUnit 测试。成品检查核对 JAR 内的元数据、Java 版本、装配配方、化学反应池和服务声明，也检查是否混入了测试代码。

## 自动厨房回归

在两个支持森罗厨房的目标上分别测试 1.7 和 1.8 的单装与双装。脚本按 `tools/kaleidoscope-lock.json` 校验依赖，使用临时世界。每条原生菜板、炒锅、汤锅配方都要实际完成一批，另测分面供料、品质、断电、满输出和存档读回。

```bash
for mc in 1.20.1 1.21.1; do
  for line in 1.7 1.8; do
    python3 -B tools/test_machines.py --mc "$mc" --cookery "$line"
    python3 -B tools/test_machines.py --mc "$mc" --cookery "$line" --standalone
  done
done
python3 -B tools/test_machines.py --mc 1.21.1 --cookery 1.8 --client --viewer jei
python3 -B tools/test_machines.py --mc 1.20.1 --cookery 1.7 --client --viewer emi
python3 -B tools/test_kitchen_upgrade.py 1.21.1 --from-jar "$OLD_JAR" --loader "$SERVER" --eula "$ACCEPTED_EULA" --java "$JAVA"
```

升级脚本先用旧农厨成品包和森罗 1.7 创建世界，停服后复制世界。新农厨成品包和森罗 1.8 只读取副本。两次启动使用相同的游戏版本和加载器，核对厨具、端口、品级、容器、升级及未完成的番茄酱配方。

NeoForge 1.21.1 的两版森罗厨房在单独启动时也会报两个家具标签缺少九个 Quark 条目。脚本逐项比对这两组已知引用并在输出中标记，保留完整日志。EMI 的开发模式会记录其他模组未翻译的标签和原版酿造展示配方，这些单列处理，农厨标签和重复配方仍需通过检查。

## 游戏内验证

```bash
./gradlew -Pcvera.qa=true :forge:1.19.2:runGameTestServer :forge:1.20.1:runGameTestServer :neoforge:1.21.1:runGameTestServer
python3 tools/test_machines.py --standalone
python3 tools/test_machines.py --standalone --client
python3 tools/test_viewers.py 1.20.1 both --standalone --wikiera
python3 tools/test_matrix.py --jobs 3
python3 tools/test_viewers.py 1.20.1 both --wikiera --transfer
python3 tools/test_viewers.py 26.1.2 both --wikiera --transfer
python3 tools/test_viewers.py 26.2 both --wikiera --transfer
```

`--standalone` 在不安装农夫乐事的全新目录中运行，默认测试五端。用 `--mc 26.2` 可单独选端。服务端逐一加工有直接配方的 56 种食品流体，另核对蜜露果饮的调制配方和灌装量，以及 27 种罐头、54 个酒品等级、机器装配配方和存档读回。26.x 还会校验物品与流体的事务回滚。客户端进入临时世界，核对目录同步、榨汁机液量和背包，再把截图及日志保存到 `build/evidence/standalone/`。26.2 仅在测试目录中关闭加载警告弹窗和早期加载窗口，避免初始化完成前的键盘事件中断测试。脚本遇到错误日志或缺少测试标记时会失败。

运行 `python3 tools/test_machines.py --standalone --ecolera` 可以在五端装入环保纪元，检查工业酿酒机在培养液 49 和 50 mB 时的表现、开工后补液、读档、断电与整批容量。去掉 `--ecolera` 后会验证普通产量和拒绝培养液。两组都要核对酒桶的三级装瓶、提前开阀、锁定合酿、蒸馏返瓶、19 种复合香型、配餐、酒意和手册。

用 `python3 -B tools/brewing_preview.py` 从配方和贴图重新生成独立的 [4.1 酿造手册](Brewing.html)。有 Playwright 和 Chromium 时，可运行 `python3 -B tools/test_brewing_preview.py` 核对交互与收支。

育种加工用例 `CVERA BREEDING KITCHEN OK` 在两类安装组合中共用。它检查有机培育仓能否拒绝 8 种杂交作物及种源、7 种专用品系食材和 1 袋带性状的种子，逐项核对榨汁、磨粉和三轮陈酿，再比较配方页面上的产量和实际用量。

每端的 `runGameTestServer.log` 应有 13 条 `CVERA LINE OK`，分别记录亲本、授粉环境、子代、稳定后的分型、收成和机收费用。五种基础作物分别自交，八个新品种按分支逐一验证。每个品种都从人工授粉开始，在作物架上选育三代，拆架取种后回田复种，再检查种子袋、母株、机收和存档读回。每次机收应为 124 FE。另测缺少栅栏、错误底块、重复授粉、预览过期和副手花粉刷提示是否误扣花粉。

运行 `python3 tools/test_machines.py --fields --mc 1.20.1` 会在新建的测试世界里摆放 13 种成熟作物、4 种田间标记和 5 种灯笼果串。客户端收到全部作物状态后，把田间画面和装有新增物品的背包分别保存为 `field.png` 和 `base.png`。去掉 `--mc` 参数可以逐端检查。

三个 1.x 版本默认带农夫乐事的 GameTest 覆盖机器、作物、灌装与饮用、管道、供电和附属接口。独立脚本使用 Gradle 离线模式。运行 [36 组安装组合](../src/test/fixtures/installations.csv)前，先备好相邻环保纪元仓库的三端 4.1.0 构建。联动、探针和卸载复验详见[联动说明](optional.md)。

配方查看器脚本分别启动 JEI 与 EMI。加 `--wikiera` 前准备好对应平台的百科纪元构建。1.x 的 JEI 测试使用 MezzConfig 0.7.3，26.1.2 使用 0.7.1，可传 `--mezz-config /path/to/file.jar` 或放入 `.deps/mezz_config-DbkwO49N.jar`。26.2 使用 JEI 内置的 MezzConfig。脚本用数据包暂时关闭葡萄样本，核对配方减少两条及恢复。启用 `--wikiera` 后，每轮都核对普通葡萄与多汁葡萄的榨汁用量、粉用高粱的磨粉产量、单份南瓜粟米粥料和两种高粱酒醪在两个酒桶里的用量。另加 `--transfer` 时，测试会点击配方加号，核对转移前后的背包与机器槽位。文件版本见[联动说明](optional.md)。

## 育种和酿酒进度

`python3 tools/test_machines.py --standalone` 和 `python3 tools/test_machines.py --standalone --ecolera` 都会用临时生存玩家读取服务端的原版进度记录。作物架测试逐条走完 33 条杂交路线，核对不同金属品种、取种与移苗、手持鉴定、稳定性状和特殊采收。专用制种机的测试把稳定种子袋放进产物槽，检查正常取出和快速移动，生产时间另见机电纪元的机器测试。

田间测试让同一名玩家采粉、收八种杂交种子、回种、剪取灯笼果串并播满一行。重复播种时检查经验没有变化。测试玩家死亡重生并从末地返回后，还会逐项核对 33 条作物架记录、8 条田间记录和酿酒手册，确认无关的临时标记没有随死亡转移。酿酒测试读取同一份记录，分别检查配餐和冷浸、四种合酿、19 种典藏复合香型、醒酒条件、提前开阀、蒸馏保香和五种工业产物。培养液进度只在环保纪元加载时出现。

`python3 tools/test_machines.py --advancements --ecolera` 在 1.21.1 临时客户端运行育种和酿酒操作，等服务端将进度同步给客户端，再依次打开农厨纪元和机电纪元的原版进度页。测试日志与截图保存在 `build/evidence/standalone/1.21.1/zh_cn/ecolera/advancements/`。可加 `--language en_us` 检查英文显示。

## 包装食品

运行 `python3 tools/test_optional.py 26.2 ecolera --standalone` 可在临时世界逐个检查有机发酵机的输入、返壳、堵塞保护和产气量。换成其他四个游戏版本也可运行。需要相邻环保纪元仓库中对应版本的 4.1.0 构建。

在 Forge 1.20.1 或 NeoForge 1.21.1 上，可在独立 GameTest 中用 AppleSkin 的查询接口逐项检查营养值。例如用下列命令运行 NeoForge 1.21.1，把路径替换为本机的 AppleSkin 文件。测试专用依赖不会写入发行包。

```bash
./gradlew --offline -Pcvera.qa=true -Pcvera.omit=farmersdelight \
  -Pcvera.appleskin=/path/to/appleskin-neoforge-mc1.21-3.0.9.jar \
  :neoforge:1.21.1:runGameTestServer
```

## 成品专服

把加载器目录、测试环境已接受的 EULA 文件和对应 Java 路径替换为本机路径。Forge 使用 Java 17，NeoForge 1.21.1 使用 Java 21，26.x 使用 Java 25。以下示例适合 macOS 与 Linux。

```bash
python3 tools/test_packaged.py 1.20.1 --loader /path/to/server --eula /path/to/server/eula.txt --java /path/to/java17/bin/java --processes
```

脚本会在 `build/evidence/packaged/` 下新建世界，只监听本机回环地址。脚本加载农厨与配套机电成品，执行两次重载，用控制台准备输入并复核游戏刻推进后的库存、液体与电量。三个 1.x 版本默认加载农夫乐事，检查 13 项。其中两组厨锅分别按格配料和按预设连续制作番茄酱，检查碗、缓存、成品及底座耗电。追加 `--omit farmersdelight` 或运行 26.x 时检查 9 项基础加工。将 `--processes` 改为 `--omit mhera` 可核对机电纪元缺失时的加载器提示。

## 双语界面

```bash
python3 tools/test_machines.py --client --language zh_cn
python3 tools/test_machines.py --client --language en_us
python3 tools/gallery.py
```

这组完整厨房用例在三个 1.x 版本上运行，每种语言、每端各保存创造栏和 15 台机器的截图。添加 `--mc 1.21.1 --ecolera` 可单独检查工业酿酒机的培养液槽与增产显示。完成后在浏览器打开本地 `build/evidence/index.html`。测试世界、构建产物和日志仅留在本地。项目画廊中的酿酒设备图取自这组联动测试。

## 百科纪元的物品词条和专题

`python3 tools/test_wiki.py --mc 26.2` 会在没有农夫乐事的临时世界逐项核对 225 件可见物品的词条和正文链接，打开 34 个代表页面并截图，包括工业酿酒机、酒桶、烘烤橡木片、瓶装高粱酒醪和典藏青露白啤。乙醇单元和乙醇桶归入机电纪元的乙醇词条。26.1.2 同样适用，三个 1.x 版本可用 `--standalone` 选择这套测试。

`python3 tools/wiki_book.py` 从中英文物品名、配方参数、食品效果和[独立正文](../tools/wiki_articles.py)更新百科资源与署名表。完整素材生成也会执行同一套词条生成逻辑。`python3 tools/check_assets.py` 检查每个物品模型是否有中英文独立词条、链接是否有效、实际资源与生成结果是否一致。

本地测试需要对应版本的 Wikiera 4.1.0。默认读取相邻 WikiEra 仓库的构建，也可以用 `--wikiera` 指定同一游戏版本的 JAR。添加 `--full` 前准备好对应版本的森罗厨房和森罗酒馆依赖。

```bash
python3 tools/test_wiki.py --mc 1.19.2 --language zh_cn
python3 tools/test_wiki.py --mc 1.20.1 --language zh_cn --full
python3 tools/test_wiki.py --mc 1.21.1 --language en_us --full
```

客户端会在一次性世界中检查创造栏物品的独立入口、正文语言和关联词条，随后打开代表性页面并将截图和日志保存到 `build/evidence/wiki/`。安装农夫乐事的基础组合预期有 288 个物品与机器入口，截图 36 张。同时加载森罗厨房和森罗酒馆时有 368 个入口，截图 38 张。农厨纪元有 19 篇独立说明，包括种植入门、田间杂交、酿造工艺和四种工业酒。另在机电纪元的作物育种目录中提供一个跨书入口。

检查涵盖 13 种田间植株、5 种野生植株、4 种工业酒的查询绑定，机电纪元 33 种杂交作物的目录，搜索结果、跨书链接与段落跳转。插图卡片指向物品页或专题，手册图标不会抢占物品绑定。机电纪元仓库也可单独运行 `python3 -B tools/generate_crop_wiki.py --check` 核对品种页和资源登记。

在 NeoForge 1.21.1 上用以下两种组合检验百科的酿酒配方查询。两次重载前后，检查玻璃瓶与酒醪的去向、蒸馏返瓶、可选木片和冰、各类工业酒、乙醇容器及培养液剂量。添加 `--ecolera` 时需要相邻环保纪元的同版构建。专服脚本 `tools/test_packaged.py` 可加 `--wikiera` 装入相邻百科纪元的同版 JAR。

```bash
python3 tools/test_viewers.py 1.21.1 both --wikiera --transfer --language en_us
python3 tools/test_viewers.py 1.21.1 both --wikiera --transfer --ecolera
```
