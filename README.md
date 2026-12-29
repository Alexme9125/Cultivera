<h1><img src="assets/brand/icon.png" width="56" height="56" align="absmiddle" alt=""> 农厨纪元 (Cultivera)</h1>

**简体中文** · [English](README.en.md)

![农厨纪元 (Cultivera) 项目封面](assets/brand/cover.png)

> **酿酒重做与旧存档不兼容。** 请用新世界体验，原有世界请保留在旧版本。详见[更新说明](docs/BREWING_CHANGES.md)与[酿酒设计稿](docs/BREWING.md)。下载[离线酿造手册](docs/Brewing.html)后，可在浏览器里试配风味、核算乙醇产量和净发电量。

农厨纪元（Cultivera，`cvera`）把种植、烹饪和酿造接入机电纪元（Machinera）的 FE 电网与管道。当前版本为 `4.2.0`。农厨纪元包含 5 种野生作物、8 种杂交作物、10 台基础机器和配套容器。安装农夫乐事（Farmer's Delight）后可使用全部 15 台机器。

## 游戏画廊

酿酒设备截图来自装有环保纪元的 NeoForge 1.21.1 客户端。设备墙保留了改版前的外观，部分旧截图启用了 Modern UI。点击图片可查看原图。

<table>
  <tr>
    <td align="center">
      <a href="docs/gallery/01-machine-wall.png"><img src="docs/gallery/01-machine-wall.png" alt="设备墙（酿酒改版前）" width="260"></a><br>
      设备墙（酿酒改版前）
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/01-organic-chamber.png"><img src="docs/gallery/zh-cn/01-organic-chamber.png" alt="有机培育仓" width="260"></a><br>
      有机培育仓
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/02-electric-pot.png"><img src="docs/gallery/zh-cn/02-electric-pot.png" alt="全自动电厨锅" width="260"></a><br>
      全自动电厨锅
    </td>
  </tr>
  <tr>
    <td align="center">
      <a href="docs/gallery/zh-cn/07-barrel.png"><img src="docs/gallery/zh-cn/07-barrel.png" alt="酒桶" width="260"></a><br>
      酒桶
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/08-distiller.png"><img src="docs/gallery/zh-cn/08-distiller.png" alt="蒸馏机" width="260"></a><br>
      蒸馏机
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/09-industrial-brewer.png"><img src="docs/gallery/zh-cn/09-industrial-brewer.png" alt="工业酿酒机（环保纪元联动）" width="260"></a><br>
      工业酿酒机（环保纪元联动）
    </td>
  </tr>
</table>

<details>
<summary>更多截图</summary>

<table>
  <tr>
    <td align="center">
      <a href="docs/gallery/zh-cn/03-juicer.png"><img src="docs/gallery/zh-cn/03-juicer.png" alt="榨汁机" width="260"></a><br>
      榨汁机
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/04-iron-barrel.png"><img src="docs/gallery/zh-cn/04-iron-barrel.png" alt="铁皮酒桶" width="260"></a><br>
      铁皮酒桶
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/10-rectifier.png"><img src="docs/gallery/zh-cn/10-rectifier.png" alt="精馏机" width="260"></a><br>
      精馏机
    </td>
  </tr>
  <tr>
    <td align="center">
      <a href="docs/gallery/zh-cn/05-wiki-getting-started.png"><img src="docs/gallery/zh-cn/05-wiki-getting-started.png" alt="百科：从第一株葡萄开始" width="260"></a><br>
      百科：从第一株葡萄开始
    </td>
    <td align="center">
      <a href="docs/gallery/zh-cn/06-wiki-organic-chamber.png"><img src="docs/gallery/zh-cn/06-wiki-organic-chamber.png" alt="百科：有机培育仓" width="260"></a><br>
      百科：有机培育仓
    </td>
  </tr>
</table>

</details>

## 安装与兼容

客户端与专服均需安装匹配平台的农厨纪元与机电纪元 4.2.0 或更高的 4.x 版本。农夫乐事和森罗物语：厨房均为可选联动模组，联机时客户端与服务端需保持相同的选装组合与版本。配套依赖的 SHA-256 校验值见 [依赖锁](gradle/dependencies.properties)。

| 目标平台 | Java | 加载器版本 | 农夫乐事（可选） |
| --- | ---: | --- | --- |
| Forge 1.19.2 | 17 | 43.5.0 | [1.2.4](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/5051241) |
| Forge 1.20.1 | 17 | 47.4.28 | [1.3.4](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8765179) |
| NeoForge 1.21.1 | 21 | 21.1.265 | [1.3.4](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8765184) |
| NeoForge 26.1.2 | 25 | 26.1.2.128 | 暂未接入 |
| NeoForge 26.2 | 25 | 26.2.0.95 | 暂未接入 |

Forge 1.20.1 和 NeoForge 1.21.1 还支持[森罗物语：厨房](https://modrinth.com/mod/kaleidoscope-cookery) 1.7.x 和 1.8.x。两种烹饪模组任选其一就能制作底座和三台厨具，同时安装时可以在同一台机器里选择两边的菜谱。育肥机仍需农夫乐事。两者都不安装时，种植、有机培育、食品罐装、果汁、酱料、煮粥和果粮酒酿造仍可使用。

五端均可选兼容 JEI、EMI（26.x 使用 [EMI Port Forward](https://modrinth.com/mod/TfSvU3a3)）、Curios、Jade、The One Probe、WTHIT（需搭配对应版本 Bad Packets）、百科纪元与环保纪元。变更可选饮食联动模组前请先备份存档并清点容器物品，详见 [可选联动与存档说明](docs/optional.md)。

## 百科纪元

按默认键 `H` 打开百科。想从一袋杂交种子开始，先看机电纪元的「作物育种」，再看农厨纪元的「田间杂交与选育」。酿造时可以从酒瓶或烘烤木片查配方，在「酿造指南」对照桶香、配餐和酒意。工业酒另有原料与精馏表。手持《纪元百科全书》潜行右击植株，也可以直接打开对应的词条。

[作物育种入门](docs/gallery/zh-cn/11-wiki-crop-breeding.png) · [田间杂交](docs/gallery/zh-cn/12-wiki-field-breeding.png) · [酿造指南](docs/gallery/zh-cn/13-wiki-brewing.png)

[烘烤木片与复合香型](docs/gallery/zh-cn/14-wiki-casks.png) · [工业酿酒与培养液](docs/gallery/zh-cn/15-wiki-industrial.png) · [钻石蔗的两种分型](docs/gallery/zh-cn/16-wiki-diareed.png)

## 核心内容

1. 在野外寻找葡萄、啤酒花、玉米、高粱和亚麻。用木棍、羽毛和线合成采粉刷，从开花或成熟的植株采粉。副手拿带花粉的刷子，主手用作物分析器检查母株。按线索调整棚顶或耕地下方的方块，再给母株授粉。机电纪元作物架上的部分植株也能供粉。
2. 母株成熟后空手右击收取杂交种子袋。想保留母株原有性状，可用剪刀放弃本次收成并留种。灯笼果在生产田用剪刀采整串，留种时需潜行使用剪刀。把种子袋种上作物架逐代选育，带风味的品系需一并稳定风味，才能批量制种。作物收割机需开启农田模式才会收取田间作物。它会跳过已授粉或标记为亲本的植株。有机培育仓仍可复制普通样本。
3. 多汁葡萄一串能榨出 250 mB 果汁，耐挂葡萄留在藤上晚收后可酿酒。粉用高粱一次磨出两份粉，酿造高粱每批酒醪只用三份。谷物可以煮粥，甜秆和青露果可制成蜜露果饮。果汁、酱料和粥可灌入餐瓶，酒桶每批用四个玻璃瓶直接装酒。用烘烤木片熟成，品尝不同风味。主手持普通书右击酒桶或铁皮酒桶可查阅酿酒手册。再次右击翻页，潜行右击返回上一页。工业酿酒机和精馏机负责生产乙醇，不能使用饮用酒或酒醪。
4. 电厨锅、切割板和电煎锅放在供电底座上使用。选好预设后可通过管道送入食材、餐具、工具和辅料，成品从底座下方取出。[查看接管方式、汤底与配比](docs/optional.md)

[附属开发与数据包](docs/catalog.md) · [可选联动与存档说明](docs/optional.md) · [测试方法](docs/testing.md)

## 工程构建与测试

工程使用仓库自带的 Gradle 9.2.1 包装器与 ModDevGradle 2.0.148，需准备 JDK 17、JDK 21 与 JDK 25 及 Python 3.9 以上环境（推荐以 JDK 21 启动 Gradle）。`src/common` 为不依赖游戏与加载器的纯 Java 17 模块，美术与音效资源已随源码提交。

1. 在相邻的机电纪元仓库中，使用[构建工作流](.github/workflows/build.yml)为 `Alexme9125/Machinera` 指定的提交，构建五端并完成 Forge 重混淆打包。依赖准备脚本会校验 SHA-256。如果此前做过增量编译，调试信息可能影响校验值。可在机电纪元目录执行 `./gradlew --no-build-cache --rerun-tasks :forge:1.19.2:reobfJar :forge:1.20.1:reobfJar :neoforge:1.21.1:jar :neoforge:26.1.2:jar :neoforge:26.2:jar` 完整重建。
2. 在本仓库根目录执行下列命令拉取开发依赖（编译可选接口所需的农夫乐事和森罗厨房 JAR 会自动下载至 `.deps/`，也可通过 `--farmer-dir <目录>` 指定本地缓存；百科接口默认读取相邻 `WikiEra` 仓库或 `-Pwikiera_common_jar`）并完成构建。

```bash
python3 tools/setup_dependencies.py --machinera ../Machinera
./gradlew spotlessApply check
./gradlew build :forge:1.19.2:reobfJar :forge:1.20.1:reobfJar
python3 tools/test_packaged.py 1.20.1 --inspect
```

构建产物位于 `src/<加载器>/<游戏版本>/build/libs/`（Forge 端请使用 `reobfJar` 输出包）。如需重新生成音效或程序化纹理，可分别运行 `python3 tools/generate_sounds.py`（需带 `libvorbis` 的 FFmpeg）与 `python3 tools/generate_assets.py`（需 Pillow）。

可在仓库根目录运行以下命令启动开发环境或执行自动化测试（更多选装组合与专服复验步骤见 [测试方法](docs/testing.md)）。

```bash
./gradlew :forge:1.20.1:runClient
./gradlew :forge:1.20.1:runServer
python3 tools/test_machines.py --standalone
python3 tools/test_machines.py
```

## 开源协议与声明

- 源代码采用 `LGPL-3.0-only` 许可（见 [LICENSE](LICENSE)）。
- 原创美术与音效资源采用 `CC BY-SA 4.0` 许可（见 [LICENSE-ASSETS](LICENSE-ASSETS) 与 [assets/SOURCES.md](assets/SOURCES.md)）。
- 权利与生态维护说明见 [NOTICE.md](NOTICE.md)。
