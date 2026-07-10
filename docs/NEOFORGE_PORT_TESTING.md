# clientcommands → NeoForge 21.11.42 / MC 1.21.11 移植测试文档

> 移植方式:基础优先 + Fabric API 兼容垫片层(命令文件基本零改动编译)。
> 构建/启动:`JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStoreType=Windows-ROOT" ./gradlew runClient`

## 状态图例
✅ 已验证可用 ｜ ⬜ 待测试 ｜ ⚠️ 已知问题/降级 ｜ 🔒 需两个客户端 ｜ ❌ 1.21.11 上不注册

## 全局前提(重要)
- **所有命令都是客户端命令,必须已进入世界/已连服务器**才能用(主菜单打不开聊天栏)。
- **`/cbook`(仅协议<1.15)和 `/cfish`(仅协议<1.20)在 1.21.11 上不会注册**——游戏里找不到属正常(除非配合 ViaFabricPlus 降协议)。
- 部分命令需**创造模式**(cgive、ckit load、chotbar restore)、**旁观模式**(ctp)、或**多人服务器**(cping、ctp、C2C 游戏、cwe)。

---

## ★ 最小冒烟测试集(时间有限就测这些)
一条命令覆盖一类能力(命令分发 / 各参数类型 / 关键 mixin / 配置 / GUI)。建议进**创造模式单人世界**逐条粘贴:

| # | 命令 | 验证点 |
|---|---|---|
| 1 | `/ccalc 2+2` | 命令分发 + 表达式参数 ✅ |
| 2 | `/cpos` | 玩家坐标 ✅ |
| 3 | `/ctellraw "Hello"` | 文本组件参数 |
| 4 | `/cgamma 5` | double 参数 + 客户端选项 |
| 5 | `/cfov 90` | int 参数(已修卡死)✅ |
| 6 | `/ctime set day` | 客户端时间(mixin)|
| 7 | `/cweather clear` | 客户端天气(mixin)|
| 8 | `/clook cardinal north` | 玩家朝向 |
| 9 | `/cparticle minecraft:flame` | 粒子参数 |
| 10 | `/cgive diamond 5` | 物品参数(需创造)✅ |
| 11 | `/cglow block ~ ~ ~` | 发光渲染(mixin)|
| 12 | `/crender disable entities @e` | 渲染队列画线(mixin)|
| 13 | `/cfindblock stone` | 方块搜索(mixin)|
| 14 | `/cfinditem diamond` | 容器搜索 |
| 15 | `/cghostblock set ~ ~ ~ stone` | 幽灵方块 |
| 16 | `/cgetdata entity @s` | 实体选择器 + NBT |
| 17 | `/cconfig clientcommands enchantingPrediction set true` | 配置系统 ✅ |
| 18 | `/csnake` | 客户端 GUI |

**交互触发**(触发 in-world mixin,重点看崩不崩):开各种容器、打怪、剪羊毛、钓鱼、放南瓜、砂砾坠落。

---

## 完整命令清单(语法 + 最小测试 + 前提)

### A. 基础 / 客户端选项
- ✅ `/ccalc [--parse|-p] <表达式>` — 最小:`/ccalc 2+2`(解析树:`/ccalc -p 2+2`)
- ⬜ `/ccalcstack <数量:int> [物品]` — 最小:`/ccalcstack 100`(省略物品则读主手)
- ✅ `/cpos [to <维度>] [from <维度>] [坐标]` — 最小:`/cpos`(换算:`/cpos from minecraft:the_nether to minecraft:overworld 16 64 16`)
- ⬜ `/cping [玩家]` — 最小:`/cping`（**需多人服务器**,单人会报错）
- ⬜ `/cuuid <实体>` — 实体=`@s`/`@p`/玩家名/UUID — 最小:`/cuuid @s`
- ⬜ `/clook block <坐标>` \| `angles <yaw pitch>` \| `cardinal <方向>` — 最小:`/clook cardinal north`
- ⬜ `/cgamma <double>` — 最小:`/cgamma 1.0`(全亮:`/cgamma 5`)
- ⬜ `/cfov <1-179>` \| `normal` \| `quakePro` — 最小:`/cfov 90` ⚠️已修(0/180/360 会卡死,已限制范围)
- ⬜ `/cfps [<最大fps>|unlimited|reset]` — 最小:`/cfps 120`
- ⬜ `/cwindowsize <宽:int> <高:int>` — 最小:`/cwindowsize 1280 720`
- ⬜ `/cgamemode query <玩家>` \| `list <模式>` — 最小:`/cgamemode list survival`
- ⬜ `/ctime query <day|daytime|gametime>` \| `set <day|noon|night|midnight|时间>` \| `reset` — 最小:`/ctime set day`
- ⬜ `/cweather <clear|rain|thunder|reset>` — 最小:`/cweather clear`
- ⬜ `/ctp <实体>` — 最小:`/ctp @p`（**需旁观模式 + 多人**）
- ⬜ `/ctitle <title|subtitle|actionbar> <文本组件>` \| `times <int int int>` \| `clear` \| `reset` — 最小:`/ctitle title "Hello"`
- ⬜ `/ctellraw <文本组件>` — 最小:`/ctellraw "Hello"`
- ✅ `/cplaysound <声音id> <音源> [坐标] [音量] [音调]` — 音源=master/music/block/player/ambient… — 最小:`/cplaysound minecraft:entity.experience_orb.pickup master`(已修提示崩溃)
- ⬜ `/cstopsound <音源|*> [声音id]` — 最小:`/cstopsound *`
- ⬜ `/cparticle <粒子> [坐标] [delta] [速度] [数量] [normal|force]` — 最小:`/cparticle minecraft:flame`
- ⬜ `/cshrug` — 最小:`/cshrug`（发 `¯\_(ツ)_/¯`）
- ⬜ `/cmote <表情树…>` — 纯字面量 — 最小:`/cmote shrug`

### B. 实用工具 / 本地数据
- ⬜ `/cnote <文本>` — 最小:`/cnote hello`(仅本地显示)
- ⬜ `/cvar add|edit <名> <值>` \| `remove|parse <名>` \| `list` — 最小:`/cvar add foo bar` 然后 `/cvar list`
- ⬜ `/calias add <键> <命令>` \| `list` \| `remove <键>` — 最小:`/calias add hi /cshrug` 然后 `/hi`
- ⬜ `/ckit create|delete|edit|preview <名>` \| `load <名> [--override]` \| `list` — 最小:`/ckit create mykit`(load 需创造)
- ⬜ `/chotbar save <1-9>` \| `restore <1-9>` — 最小:`/chotbar save 1`(restore 需创造)
- ⬜ `/cstartup <local|global> add <命令>` \| `<local|global> edit` — 最小:`/cstartup local add /cfov 90`
- ⬜ `/ctask list` \| `stop-all` \| `stop <模式>` — 最小:`/ctask list`
- ⬜ `/cusagetree [命令] [--all|-a]` — 最小:`/cusagetree`
- ⬜ `/cbuildinfo` — 最小:`/cbuildinfo`（分支/commit 显示 unknown 属正常,非 git 仓库)
- ⬜ `/cplugins [partial <串>|dispatcher]` — 最小:`/cplugins`
- ⬜ `/cpermissionlevel` — 最小:`/cpermissionlevel`
- ⬜ `/ccallback <UUID>` — 通常点击聊天里生成的按钮,不手输
- ⬜ `/cauditmixins` — ❌仅开发环境注册(或设 `-Dclientcommands.enableAuditMixins=true`)
- ⬜ `/ctooltip held` \| `stack <物品>` \|(旗标 `--advanced|-a`)— 最小:`/ctooltip held`
- ⬜ `/ctranslate <"文本"> [from <码>] [to <码>]` — 最小:`/ctranslate "Hola"`（**需联网**,Google 翻译）
- ⬜ `/cwiki <页面>` — 最小:`/cwiki diamond`（**需联网**,minecraft.wiki）
- ⬜ `/csnap [坐标]` — 最小:`/csnap`(切换点击传送;`/csnap ~ ~ ~` 需 1 格内)
- ⬜ `/cmap export [缩放:1-64]` — 最小:`/cmap export`(需手持地图)

### C. 物品 / 方块 / 搜索(参数类型重点)
- ✅ `/cgive <物品> [数量]` — 最小:`/cgive diamond 5`（**需创造**）
- ⬜ `/cenchant <物品 with <附魔> <等级> …>` [--simulate|-s] — 最小:`/cenchant diamond_sword with sharpness *`(需破解 RNG + 开 enchantingPrediction 才有实效)
- ⬜ `/cfinditem <物品谓词>` [--click-inventories|-c] [-s] [-k] — 最小:`/cfinditem diamond`
- ⬜ `/cfind <实体选择器>` [--keep-searching|-k] — 最小:`/cfind @e`
- ⬜ `/cfindblock [-k] <方块谓词>` — 最小:`/cfindblock stone`
- ⬜ `/careastats <角1> <角2> [方块谓词列表]` — 最小:`/careastats ~ ~ ~ ~5 ~5 ~5`(区块需加载)
- ⬜ `/csignsearch text|regex <查询>` [--keep-searching] — 最小:`/csignsearch text hello`
- ⬜ `/cgetdata entity <选择器> [nbt路径]` \| `block <坐标> [路径]` — 最小:`/cgetdata entity @s`
- ⬜ `/cghostblock set <坐标> <方块>` \| `fill <从> <到> <方块> [replace <谓词>]` — 最小:`/cghostblock set ~ ~ ~ stone`
- ⚠️ `/ccreativetab add <名> <图标物品>` \| `remove <名>` \| `modify <名> <add|remove|set|icon|rename> …` — 最小:`/ccreativetab add mytab stone`(⚠️注册表冻结,标签页大概率不生效)
- ⬜ `/cposteffect <着色器id>` \| `reset` — 最小:`/cposteffect minecraft:invert`(已修提示崩溃)
- ❌ `/cbook <fill|random|ascii> …` — **1.21.11 不注册**(仅协议<1.15)
- ⬜ `/cpredictbrushables [--keep-searching|-k]` — 最小:`/cpredictbrushables`(附近有可疑沙/砾)

### D. 渲染 / RNG(依赖 in-world mixin,重点观察崩溃)
- ⬜ `/cglow entities <选择器> [秒] [color <色>|colorCode <int>]` \| `area <从> <到> …` \| `block <坐标> …` — 最小:`/cglow block ~ ~ ~`
- ⬜ `/crender <enable|disable> entities <选择器>` — 最小:`/crender disable entities @e`
- ⬜ `/ccrackrng` — 最小:`/ccrackrng`(会先发 RNG 警告)
- ⬜ `/cdebug [overlay|fps|network|profiler]` — 最小:`/cdebug`
- ⬜ `/crelog` — 最小:`/crelog`(重连当前世界/服务器)
- ❌ `/cfish list-goals \| add-goal … \| remove-goal <i>` — **1.21.11 不注册**(仅协议<1.20)

### E. 游戏 / 网络
- ⬜ `/csnake` — 单机 — 最小:`/csnake`
- ⬜ `/cminesweeper [beginner|intermediate|expert|custom <宽> <高> <雷>]` — 单机 — 最小:`/cminesweeper`
- 🔒 `/cchess start <对手>` \| `stop <对手>` \| `open <对手>` — 需两客户端 — `/cchess start <玩家名>` → 对方接受 → `/cchess open <玩家名>`
- 🔒 `/cconnectfour start|stop|open <对手>` — 需两客户端
- 🔒 `/ctictactoe start|stop|open <对手>` — 需两客户端
- ⬜ `/creply <消息>`(别名 `/cr`)— 最小:`/creply hi`(需最近有人私聊过你)
- 🔒 `/cwe <玩家> <消息>` — 加密私聊,需两客户端 — 最小:`/cwe <玩家名> hello`
- ⬜ `/clisten add|remove <包类型>` \| `list` \| `clear` — 最小:`/clisten list`(字段名可读性受 mappings 降级影响,见已知问题 2b)

### F. 配置
- ✅ `/cconfig clientcommands <配置项> <get|set <值>|reset>` — 最小:`/cconfig clientcommands enchantingPrediction set true`

---

## 已知问题 & 后续方向(优先级从高到低)

### 1. in-world mixin 注入点漂移(当前 `defaultRequire=0`)⭐最高优先
1.21.11 改了方法签名/局部变量,部分 mixin 的 `@At`/`@Local`/`@Expression` 注入点失配。为让你能正常游玩,`mixins.clientcommands.json` 的 `defaultRequire` 临时设为 `0`(注入失败只警告不崩)。
- 已修:`events.LevelRendererMixin`(`@Local` 加 `ordinal=0`)
- 待查:`rngevents.*`、`commands.fish.FishingHookMixin`、`debug.*`、`PumpkinBlockMixin` 等
- 方法:进世界触发类加载 → 读日志注入警告 → 对照反编译源码(`build/moddev/artifacts/neoforge-21.11.42-sources.jar`)修 `ordinal`/表达式 → 全修完恢复 `defaultRequire=1`。

### 2. `TranslatableContents` 只接受 Component/Number/Boolean/String
1.21.11 收紧规则:传 Identifier/枚举会崩(**命令执行成功,只是提示消息报红**)。已修:`ItemAndEnchantmentsPredicateArgument`、`ClientCommandFunctions`、`CPlaySoundCommand`、`PostEffectCommand`、`PostEffectArgument`、`PacketTypeArgument`。剩余同类触发时逐个 `String.valueOf(...)`。

### 2b. `MappingsHelper` 找不到 `mappings.tiny`(功能降级)
影响 `/clisten` 抓包字段名可读性。非致命(已 try/catch + HTTP 兜底)。NeoForge 运行时本就是 Mojang 名,可考虑直接用运行时名。

### 3. `/ccreativetab` 创造标签页在冻结注册表阶段注册 → 不生效。需改到 NeoForge 注册事件。

### 4. 剪羊毛/蘑菇牛/雪傀儡 RNG:NeoForge 改走 `IShearable`,`MushroomCowSheepAndSnowGolemMixin` 注入 0 目标(已 `require=0`)。需重挂到 `IShearable#onSheared`。

### 5. 路径点(simplewaypoints)目前是桩,`/cwaypoint` 未实现。

### 6. C2C 加密对战(cchess/cconnectfour/ctictactoe/cwe)需两客户端联机实测。

### 7. 收尾:恢复 `defaultRequire=1`、开回 checkstyle、移植 `src/test`、接入 DevAuth-neoforge。

---

## 给测试者的操作说明
1. 让我跑 `runClient`,窗口弹到你屏幕。
2. 进**创造模式**单人世界。
3. 先过 ★最小冒烟集,再按 A→F 逐条测,重点留意:**崩溃 / 断开 / 红字 / 命令不存在**。
4. 交互触发(开容器/打怪/剪羊毛/钓鱼/放南瓜)以暴露 in-world mixin 问题。
5. 把现象告诉我(命令名 + 现象),我读日志定位并修,重启客户端再测。
6. 全部稳定后恢复严格模式并收尾。
