# BetterDynFirework

**BetterDynFirework** 是面向 Minecraft **1.21.11** 与 **26.4** 的高性能服务端烟花/粒子系统，由 **Paper 服务端插件** 与 **Fabric 客户端伴侣 Mod** 组成：

- 服务端只负责解析命令、编码协议并广播 payload，不做任何粒子计算；
- 客户端伴侣接管粒子物理、颜色渐变与渲染，网络数据量较原版粒子命令减少 99% 以上；
- 配套可视化演出编辑器 **[BetterDynFirework Studio](https://github.com/shengww123/BetterDynFirework-Studio)** 可图形化编排整场烟花并一键导出可直接部署的数据包。

> 本项目基于 GPL-3.0 开源的 DynFirework / DynFirework Mod 改造并扩展为「Paper 插件 + Fabric 客户端伴侣」混合架构。
>
> **下载发布包**：[GitHub Releases · v2.2.0](https://github.com/shengww123/BetterDynFirework/releases/tag/v2.2.0)

---

## 特性

- **双版本支持**：同一个 Paper 插件 jar 同时支持 Paper 1.21.11 与 Paper 26.4；客户端按 MC 版本提供两个 Fabric 伴侣 jar（1.21.11 / 26.4）。
- **20 种客户端 payload**：单层/双层球形、集束、扩散球面、定向喷射、星云、光束、持续喷射、双螺旋、旋转光环、二次爆炸、组合球、粒子、批量粒子、发射轨迹、火星轨迹、螺旋轨迹、恒定尺寸粒子等。
- **22 条命令路径**：`/df <type>` 烟花命令、`/dfp`、`/dfparticle`、`/dfpbatch` 和 `/betterdynfirework` 管理命令；数据包函数在开服首次加载与 `/reload` 后都能直接调用 `/df*`。
- **纯烟花演出友好**：`/df*` 成功提示只回显给玩家命令源；由 `/schedule` 调度数据包函数时不会向控制台刷 `spawned` 消息，配合 `debug: false` 演出期间控制台零烟花日志。
- **精准广播控制**：按特效坐标计算半径、同世界过滤、仅向声明了 `better_dynfirework:*` 通道的客户端发送。
- **性能优化**：客户端粒子物理运算与 26.4 `ParticleGroup` 上限 Mixin；支持大场面密集烟花。
- **可配置客户端**：`/dfconfig` 调整粒子间距与粒子上限（26.4）；详见下文。

---

## 目录结构

```
BetterDynFirework/
├── paper-plugin/                     Paper 服务端插件（Java 21 字节码，兼容 Paper 1.21.11 / 26.4）
│   ├── build.gradle / settings.gradle / gradle.properties
│   └── src/
│       ├── main/java/com/betterdynfirework/paper/
│       │   ├── BetterDynFireworkBootstrap.java    Paper bootstrapper：启动早期注册命令
│       │   ├── BetterDynFireworkRuntime.java      命令执行时懒查找插件实例
│       │   ├── BetterDynFireworkPlugin.java       入口：注册 20 个 outgoing 通道、配置、调度器
│       │   ├── protocol/                          20 个 payload record + PayloadWriter + Channels
│       │   ├── command/                           DfParticleCommand / DfBatchCommand / DfShowCommand / DfAdminCommand
│       │   ├── dispatch/PayloadDispatcher.java    世界/半径/Mod 通道过滤与广播
│       │   └── config/PluginSettings.java
│       ├── main/resources/paper-plugin.yml, config.yml
│       └── test/java/com/betterdynfirework/paper/protocol/ProtocolLayoutTest.java  （11 个单元测试）
├── fabric-client/                    Minecraft 26.4 客户端伴侣（Loom 非重映射 / 官方名 / Java 25）
├── fabric-client-1.21.11/            Minecraft 1.21.11 客户端伴侣（Loom remap / Yarn / Java 21）
├── tools/adapt_datapack.py           可选：把原版 DynFirework 数据包命令适配为插件命令的工具
├── release/                          构建好的发布文件（2.2.0）
├── LICENSE                           GPL-3.0
└── README.md
```

---

## 环境要求

| 项 | 要求 |
|---|---|
| 构建 JDK | **JDK 25**（`JAVA_HOME` 指向 JDK 25；1.21.11 客户端虽然产出 Java 21 字节码，但 Loom 1.19 自身要求 Gradle 运行在 JVM 25） |
| Gradle | 9.8.x（各子项目自带 wrapper） |
| 服务端 26.4 | Paper 26.4（Java 25） |
| 服务端 1.21.11 | Paper 1.21.11（Java 21+） |
| 客户端 26.4 | Minecraft 26.4 + Fabric Loader ≥ 0.20.1 + Fabric API 0.169.4+26.4 |
| 客户端 1.21.11 | Minecraft 1.21.11 + Fabric Loader ≥ 0.18.2（编译用 0.18.4）+ Fabric API 0.139.5+1.21.11（更新版本如 0.141.x 亦可） |

---

## 安装与使用

发布文件位于 [`release/`](release/)：

| 文件 | 用途 |
|---|---|
| `BetterDynFirework-2.2.0.jar` | Paper 服务端插件（1.21.11 + 26.4 通用） |
| `better-dynfirework-client-2.2.0-26.4.jar` | Minecraft 26.4 客户端伴侣（Fabric） |
| `better-dynfirework-client-2.2.0-1.21.11.jar` | Minecraft 1.21.11 客户端伴侣（Fabric） |
| `BetterDynFirework-2.2.0-release.zip` | 上述三个 jar + `安装说明.txt` 的打包文件 |

1. **服务端**：删除服务器 `plugins/` 中旧的 `DynFireworkPaper-*.jar`（或旧版 `BetterDynFirework-*.jar`），放入 `BetterDynFirework-2.2.0.jar` 后重启。插件会生成配置 `plugins/BetterDynFirework/config.yml`。
2. **客户端**（按 MC 版本二选一，**不要把两个客户端 jar 放进同一个 `mods` 文件夹**）：
   - 26.4：`better-dynfirework-client-2.2.0-26.4.jar`
   - 1.21.11：`better-dynfirework-client-2.2.0-1.21.11.jar`
3. **数据包**：使用 [BetterDynFirework Studio](https://github.com/shengww123/BetterDynFirework-Studio) 打开/编排演出并导出对应 MC 版本的数据包 zip，放入世界 `datapacks/`，在游戏内执行：
   ```
   /function <namespace>:0
   ```
   数据包内的 `/df*` 命令与插件 2.2.0 完全兼容；`world/datapacks/` 中同命名空间只保留一个数据包。
4. 可选：在服务端执行 `/betterdynfirework status` 查看插件配置、已握手伴侣客户端数量与最近广播统计；`/betterdynfirework reload` 热重载配置。

> **从旧版迁移**：2.2.0 起插件名、Java 包名、mod id 与插件通道命名空间统一为 `BetterDynFirework` / `com.betterdynfirework` / `better_dynfirework` / `better_dynfirework:*`，权限节点改为 `betterdynfirework.use`，管理命令为 `/betterdynfirework`。**升级客户端 Mod 时请先从 `mods/` 删除旧版 `dynfirework-client-2.0.0-*.jar`**（旧 mod id `dynfirework` 与新版同时存在会导致 `ParticleGroup` Mixin 冲突而崩溃；新版 `fabric.mod.json` 已声明 `breaks.dynfirework`，加载器会提前拦截并提示）。**`/df`、`/dfp`、`/dfparticle`、`/dfpbatch` 命令名保持不变**，因此旧数据包命令无需修改；但插件与客户端 Mod **必须同时升级到 2.2.0**，不能与旧版 `DynFireworkPaper 2.1.x` / `dynfirework-client 2.0.x` 混用。旧配置 `plugins/DynFirework/config.yml` 不会自动读取，请复制到 `plugins/BetterDynFirework/config.yml`。

---

## 命令速查

玩家/数据包命令（权限节点 `betterdynfirework.use`，默认 OP）：

```
/dfp <position> <r1> <g1> <b1> <r2> <g2> <b2> <vx> <vy> <vz> <lifetime>
/dfp constant <position> <r1> <g1> <b1> <r2> <g2> <b2> <vx> <vy> <vz> <lifetime> <size> <mass> <airResistance> <gravity>
/dfparticle <position> <r1> <g1> <b1> <r2> <g2> <b2> <vx> <vy> <vz> <lifetime>
/dfpbatch <json>          # [[x,y,z,r1,g1,b1,r2,g2,b2,vx,vy,vz,lifetime,delay], ...]
/df <type> ...            # 16 种烟花，参数与原 DynFirework Mod 兼容
/betterdynfirework status # 配置、伴侣客户端数、自身通道数、最近广播统计
/betterdynfirework reload # 热重载 config.yml
```

`/df` 子命令：
`clustered`、`expanding`、`singlelayer`、`doublelayer`、`launch`、`launchspark`、`doublehelix`、`rotatingring`、`directional`、`expandingtraj`、`secondaryexplosion singlelayer ... (expanding|singlelayer) ...`、`nebula`、`spiral`、`beam`、`spray`、`combo_ec`。

- 带 `position` 的命令支持 `~ ~1 ~` 与 `^ ^ ^` 相对/局部坐标（Paper `ArgumentTypes.finePosition()`）。
- `launch` / `launchspark` / `doublehelix` / `rotatingring` / `expandingtraj` / `spiral` 与原版一致，只接受绝对坐标。
- 完整参数定义见 `paper-plugin/src/main/java/com/betterdynfirework/paper/command/DfShowCommand.java` / `DfParticleCommand.java`。

示例：

```
/df singlelayer ~ ~10 ~ 255 0 0 255 255 255 20 80 3.0 1.0 true
/df doublehelix 0 0 64 6 1.5 0.4 4 0.5 2.0 1.0 100 255 0 0 255 255 0 0 0 255 255 0 255
/dfp ~ ~2 ~ 255 0 0 0 0 255 0 0.5 0 60
```

### 客户端配置

26.4 客户端使用 `/dfconfig` 命令或编辑 `.minecraft/config/better-dynfirework-client.json`：

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `particleSpacing` | `0.1` | 轨迹粒子间距（格）；越小越密集，建议 `0.05 ~ 0.5` |
| `maxParticles` | `65536` | 26.4 客户端粒子上限（通过 `ParticleGroup` Mixin 提升） |

1.21.11 客户端已移除失效的粒子上限 Mixin（原版 1.21.9+ 已无全局 16384 上限），`particlespacing` 仍然生效。

---

## 构建

需要 **JDK 25** 作为 `JAVA_HOME`（见“环境要求”）。

```powershell
# 1) Paper 插件（默认构建为 1.21.11 + 26.4 通用 jar：Paper 1.21.11 API / Java 21 字节码）
cd paper-plugin
.\gradlew.bat test        # 11 个协议布局/广播过滤单元测试
.\gradlew.bat build       # 产物: build/libs/BetterDynFirework-2.2.0.jar
# 可选：仅针对 26.4 编译（Paper 26.4 API / Java 25 / api-version 26.4）
# .\gradlew.bat build -PpaperApi=io.papermc.paper:paper-api:26.4.build.70-alpha -PjavaRelease=25 -PapiVersion=26.4

# 2) Fabric 26.4 客户端伴侣（Loom 1.19 非重映射）
cd ..\fabric-client
.\gradlew.bat build       # 产物: build/libs/better-dynfirework-client-2.2.0-26.4.jar

# 3) Fabric 1.21.11 客户端伴侣（Loom 1.19.7 remap / Yarn 1.21.11+build.6）
cd ..\fabric-client-1.21.11
.\gradlew.bat build       # 产物: build/libs/better-dynfirework-client-2.2.0-1.21.11.jar
```

版本与工具链参数位于各自的 `gradle.properties`，可用 `-P` 覆盖。

---

## 配置（`plugins/BetterDynFirework/config.yml`）

| 键 | 默认 | 说明 |
|---|---|---|
| `broadcast.radius` | `0.0` | 以**特效坐标**为球心的最大接收距离（格）；`<= 0` 不限距离（默认） |
| `broadcast.same-world-only` | `true` | 只发送给命令源所在世界的玩家（payload 不含维度字段，避免跨维度串影） |
| `broadcast.require-companion-channel` | `true` | 只向已声明 `better_dynfirework:*` 通道的客户端发送（即安装了伴侣 Mod 的玩家） |
| `limits.max-batch-particles` | `4096` | `/dfpbatch` 单次最大粒子数（每粒子 124 字节，协议上限约 8450） |
| `debug` | `false` | 每次广播在控制台打印发送统计（演出时建议保持 `false`） |

---

## 协议概览

所有 payload body 只包含大端 `double`(8) / `int`(4) / `boolean`(1)，无 VarInt/String/注册表对象。`player.sendPluginMessage(plugin, channel, body)` 的 `byte[]` 即 body 本身，无长度前缀。1.21.11 与 26.4 客户端使用同一套通道名与字节布局。

| 通道 | 字节 | 通道 | 字节 |
|---|---|---|---|
| `better_dynfirework:particle` | 76 | `better_dynfirework:launch_trajectory` | 133 |
| `better_dynfirework:particle_batch` | 4 + 124×N | `better_dynfirework:expanding_trajectory` | 137 |
| `better_dynfirework:constant_particle` | 108 | `better_dynfirework:double_helix` | 128 |
| `better_dynfirework:clustered` | 89 | `better_dynfirework:rotating_ring` | 96 |
| `better_dynfirework:expanding_sphere` | 77 | `better_dynfirework:directional_firework` | 101 |
| `better_dynfirework:single_layer` | 77 | `better_dynfirework:secondary_explosion_type1` | 105 |
| `better_dynfirework:double_layer` | 113 | `better_dynfirework:secondary_explosion_type2` | 129 |
| `better_dynfirework:launch_spark` | 97 | `better_dynfirework:nebula_firework` | 76 |
| `better_dynfirework:spiral_trajectory` | 161 | `better_dynfirework:beam_firework` | 104 |
| `better_dynfirework:continuous_spray` | 100 | `better_dynfirework:combo_expanding_clustered` | 117 |

服务端细节（与原 Mod 保持一致）：
- `/dfp constant` 命令参数顺序是 `size, mass, airResistance, gravity`，payload 顺序是 `mass, airResistance, gravity, size`。
- `/df doublehelix` 参数顺序为 `center_x, center_z, base_y`。
- `/df spiral` 注入隐藏常量 `microOffsetStrength=0.08, rangeX/Y/Z=0.15`。
- `/dfpbatch` 固定填充 `mass=0.02, airResistance=3.0, gravity=9.8, particleType=0, size=0.3, trajectoryTime=0.0`。
- `secondaryexplosion` 树形结构：`/df secondaryexplosion singlelayer <主参数...> (expanding|singlelayer) <副参数...>`。

---

## 可选工具：`tools/adapt_datapack.py`

用于把原版 DynFirework 的旧版数据包（`particle minecraft:dust_color_transition` / `end_rod` / `playsound` / `schedule`）转换为本插件命令的新数据包；新项目通常直接用 BetterDynFirework Studio 生成数据包即可。

```powershell
python tools\adapt_datapack.py path\to\DynFirework\dist ..\dist-adapted --overwrite
python tools\adapt_datapack.py path\to\DynFirework\dist ..\dist-adapted-1.21.11 --pack-major 94 --pack-minor 1 --overwrite
```

---

## 发布文件校验（2.2.0）

```
879ec818bd361a51b9129b4aba594e627c3f3b48505cd5c2a23fa7a71a586e76  release/BetterDynFirework-2.2.0.jar
c815759daba9e02ee8091b69d6fb551f971cc96e06dbef3277b6b40da47e37fe  release/better-dynfirework-client-2.2.0-1.21.11.jar
e09aa78508f7673b6be82744319783e70f84c2e72caf4465474f59ce7d2d219e  release/better-dynfirework-client-2.2.0-26.4.jar
cf6a7b7654d4af9c3b480a6e6d137a35f53a2429dc68ddc69e58d3345accd61f  release/BetterDynFirework-2.2.0-release.zip
```

---

## 验证状态

- `paper-plugin`：`gradlew test build` 通过（11/11 单元测试，覆盖 20 个 payload 字节布局、通道名与广播过滤逻辑）。
- `fabric-client`（MC 26.4）：`gradlew build` 通过（JDK 25）。
- `fabric-client-1.21.11`（MC 1.21.11）：`gradlew build` 通过（remap / Yarn；Gradle JVM 使用 JDK 25）。
- 重命名 / 2.2.0 之后尚未重新在图形客户端中实机联调画面；上机前请确保服务端插件与客户端伴侣均为 2.2.0。

## 已知限制

- Paper 26.4 处于 ALPHA 通道，API/构建号可能变化。
- 不安装客户端伴侣 Mod 的玩家收不到自定义粒子（原版客户端会静默忽略未知通道），但不会报错掉线。
- 依赖 Fabric API 在非 Fabric 服务端自动发送 `minecraft:register` 声明 `better_dynfirework:*` 通道。
- Paper 每玩家默认 128 个插件通道上限可能影响重度整合包客户端（可通过 Paper 启动参数调整，详见对应 Paper 文档）。

---

## 许可证与致谢

- 本项目以 **GPL-3.0** 许可证发布，详见 [LICENSE](LICENSE)。
- 感谢原 **DynFirework**（数据包/烟花设计，作者 TianKong_y）与 **DynFirework Mod**（Fabric 粒子物理与渲染实现）的开源工作；BetterDynFirework 在其基础上完成 Paper 插件化与双 MC 版本适配。
- 配套可视化编辑器：[BetterDynFirework Studio](https://github.com/shengww123/BetterDynFirework-Studio)
