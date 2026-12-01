# MC 工程开发日志

> 记录时间：2026-11-30
> 项目路径：`/Users/easyo/Documents/Trae-CN/mc`

---

## 一、项目目标

搭建一个基于 **NeoForge 21.1.268**（对应 Minecraft 1.21.1）的模组开发环境，使用 **HMCL 启动器**管理实例。

---

## 二、最终目录结构

```
mc/
├── Scripts/
│   └── hmcl.sh              # 🚀 启动入口（唯一启动方式）
├── docs/
│   └── DEVLOG.md            # 本文件
├── logs/                    # 安装器/调试日志
└── client/
    ├── launcher/            # HMCL User Home（用户级配置）
    │   ├── config/          # 账号、游戏目录、启动器设置
    │   ├── state/           # 启动器状态
    │   ├── dependencies/    # JavaFX 运行时（自动下载）
    │   └── logs/            # 启动器日志
    │
    ├── .hmcl/               # HMCL Local Home（项目级配置，自动生成）
    │   ├── config/          # 覆盖 User Home 的本地配置
    │   └── logs/            # 启动器运行日志
    │
    ├── game/                # 🎮 Minecraft 游戏本体
    │   ├── versions/        # 游戏版本
    │   │   ├── 1.21.1/              # 原版 MC（NeoForge 依赖）
    │   │   ├── 1.21.11/
    │   │   ├── 26.3/
    │   │   └── neoforge-21.1.268/   # 🦊 小狐狸加载器
    │   ├── libraries/      # 依赖库（47 个，含 NeoForge FML 框架）
    │   ├── assets/         # 资源索引
    │   ├── mods/           # 📦 模组/插件放这里
    │   ├── config/         # 模组配置文件
    │   ├── saves/          # 🗺 存档目录（每个子文件夹是一个世界）
    │   ├── resourcepacks/  # 🎨 材质包
    │   ├── logs/           # 游戏运行日志
    │   └── options.txt     # 游戏选项
    │
    ├── neoforge/            # NeoForge 安装器（备用）
    │   ├── neoforge-21.1.268-installer.jar
    │   ├── neoforge-21.1.265-installer.jar
    │   └── neoforge-26.3.0.95-installer.jar
    │
    └── HMCL/                # 解压的 HMCL（可删）
```

---

## 三、启动方式

```bash
# 唯一正确的启动方式
bash Scripts/hmcl.sh
```

**禁止**直接 `java -jar HMCL-xxx.jar`，因为：
1. HMCL 默认会在 **CWD** 生成 `.hmcl/`（Local Home）
2. HMCL 默认会使用系统目录 `~/Library/Application Support/minecraft/` 作为游戏目录
3. 启动脚本通过 `cd client/` + `-Dhmcl.home=client/launcher` 把一切收进项目内

---

## 四、HMCL 两层配置体系（重要）

HMCL 有**两层独立配置**，这是本次踩坑最多的地方：

| 层级 | 位置 | 作用 | 指定方式 |
|------|------|------|----------|
| **User Home** | 可自定义 | 用户级配置（跨项目共享的账号、偏好） | `-Dhmcl.home=<path>` |
| **Local Home** | 永远在 CWD | 项目级配置（游戏目录、版本选择） | 硬编码在 `./.hmcl/` |

本次通过把启动脚本的 `cd` 设为 `client/`，让 Local Home 的 `.hmcl` 也被收进了 client 目录。

两层都必须配置正确的游戏目录路径 `client/game`，否则会出问题。

---

## 五、踩坑记录

### 坑 1：neoforge-21.1.268 没有 primary jar

**现象**：HMCL 启动时报 `Cannot find out game version of neoforge-21.1.268, primary jar: ..., jar exists: false`

**原因**：NeoForge 版本 JSON 的 `downloads.client` 字段为空（它继承原版 jar，不自带）。HMCL 找不到 primary jar 就跳过这个版本。

**解决**：手动复制 `versions/1.21.1/1.21.1.jar` 为 `versions/neoforge-21.1.268/neoforge-21.1.268.jar`。

### 坑 2：游戏目录不对

**现象**：HMCL 识别不到我们安装的版本，日志里一直在扫 `~/Library/Application Support/minecraft/`。

**原因**：HMCL User Home 的默认配置指向了系统 Minecraft 目录，而我们的版本在工程目录里。

**解决**：改 `game-directories.json` 里的 path 为绝对路径 `/Users/easyo/Documents/Trae-CN/mc/client/game`。

### 坑 3：HMCL 自动覆盖配置 + UUID 格式

**现象**：手动写的 `game-directories.json` 被 HMCL 启动时覆盖，或报错 `Invalid UUID string: project-game`。

**原因**：HMCL 会在启动时自动保存配置，且 `id` 字段必须是标准 UUID 格式（如 `550e8400-e29b-41d4-a716-446655440000`），不能是普通字符串。

**解决**：两层配置都使用真实 UUID，且在启动前确保文件存在。

### 坑 4：两个隐藏目录 `.hmcl` 和 `.minecraft` 在根目录

**现象**：每次启动 HMCL，根目录就会冒出隐藏文件夹。

**原因**：Local Home 永远在 CWD。直接在根目录运行 → 根目录生成 `.hmcl`；如果 CWD 是 `client/` → `.hmcl` 在 `client/.hmcl`。

**解决**：启动脚本里 `cd client/`，让 Local Home 自然生成在 client 下。`.minecraft` 通过版本 JSON 的 `inheritsFrom` 机制被废弃（改成 `game/` 了）。

---

## 六、NeoForge 21.1.268 依赖关系

### JSON 继承链

```
neoforge-21.1.268.json  (inheritsFrom: "1.21.1")
    │ 覆盖 mainClass, arguments, jvm, libraries
    │
    ▼
1.21.1.json  (原版 MC)
    │ 提供 assetIndex, assets, javaVersion, 原版 jar
```

### 类启动链

```
HMCL 启动器
  │ exec mainClass
  ▼
cpw.mods.bootstraplauncher.BootstrapLauncher  ← 🔑 NeoForge 入口（替换原版 Main）
  │ --fml.neoForgeVersion 21.1.268 --launchTarget forgeclient
  ▼
🦊 net.neoforged.fancymodloader.loader.Loader  ← FML 框架
  ├─ ModLauncher 11.0.5      (扫描 classpath / mods/)
  ├─ SecureJarHandler 3.0.8  (模组 JAR 签名校验)
  ├─ AccessTransformers 10.0.1 (修改原版类访问权限)
  ├─ CoreMods 7.0.3          (字节码层面修改原版类)
  ├─ bus 8.0.5               (事件总线)
  └─ neoforge-universal.jar  (3.4MB, 956 个 NeoForge API 类)
  ▼
net.minecraft.client.main.Main  ← 原版游戏引擎（继承自 1.21.1）
  ▼
🎮 游戏启动
```

### 版本 JSON 核心差异

| 字段 | 原版 1.21.1 | neoforge-21.1.268 |
|------|-------------|-------------------|
| mainClass | `net.minecraft.client.main.Main` | `cpw.mods.bootstraplauncher.BootstrapLauncher` |
| inheritsFrom | 无 | `"1.21.1"` |
| arguments.game | 用户名、UUID、资源目录等 | `--fml.neoForgeVersion 21.1.268 --launchTarget forgeclient` |
| arguments.jvm | 无 | `--add-opens`, `-p module path`, `ALL-MODULE-PATH` |
| libraries | 97 个（原版依赖） | 47 个（含 36 个 NeoForge 新增的） |
| downloads.client | 指向官方 1.21.1.jar | 指向原版 1.21.1.jar（继承） |

---

## 七、环境信息

| 项 | 值 |
|---|---|
| 操作系统 | macOS Tahoe 26.6.2 (Apple M3 Pro) |
| Java | OpenJDK 21.0.13.1 (Homebrew) |
| HMCL | 3.18.0.369（开发版） |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268（FML 4.0.45） |
| JavaFX | 21.0.8+2（HMCL 自动下载） |

---

## 八、后续开发指引

### 放模组

把 `.jar` 格式的模组文件丢进 `client/game/mods/`，然后运行 `bash Scripts/hmcl.sh`，启动游戏时自动加载。

### 开发新模组

参考 [NeoForge 官方文档](https://docs.neoforged.net/)，使用 Gradle + NeoForm 构建。构建产物（`.jar`）丢进 `mods/` 即可。

### 清理重装

如果版本坏了，删 `client/game/versions/neoforge-21.1.268/` 和 `client/game/libraries/net/neoforged/`，然后用 `client/neoforge/neoforge-21.1.268-installer.jar` 重新安装。

---

## 九、关键文件速查

| 文件 | 作用 |
|------|------|
| `Scripts/hmcl.sh` | 启动 HMCL（唯一入口），日志输出到 `logs/hmcl-*.log` |
| `Scripts/build-hello.sh` | 一键构建 hello 模组（编译 → 打 jar → 部署） |
| `dev/hello/src/main/java/.../HelloMod.java` | hello 模组主类 |
| `dev/hello/src/main/resources/META-INF/neoforge.mods.toml` | hello 模组元数据 |
| `client/launcher/config/user-game-directories.json` | User Home 游戏目录配置（UUID 必须与 Local Home 一致） |
| `client/.hmcl/config/game-directories.json` | Local Home 游戏目录配置 |
| `client/.hmcl/config/launcher-settings.json` | HMCL 默认选中的版本 |
| `client/game/versions/neoforge-21.1.268/neoforge-21.1.268.json` | NeoForge 版本 JSON（核心配置文件） |
| `client/game/mods/` | 模组/插件放这里 |

---

# 2026-12-01 开发日志 — hello 模组从零到运行

> 目标：用纯 JDK 工具链（javac + jar）开发第一个 NeoForge 模组，进入世界时在聊天栏显示 "X 来到了这个世界"

---

## 十、新增目录结构

```
mc/
├── Scripts/
│   ├── hmcl.sh           # 启动器（日志落盘）
│   └── build-hello.sh    # 🆕 hello 模组构建脚本
├── docs/
│   └── DEVLOG.md
├── logs/
│   ├── hmcl-*.log        # 🆕 HMCL 每次启动自动生成
│   └── build-*.log       # 🆕 每次构建自动生成
├── dev/
│   └── hello/            # 🆕 模组源码根目录
│       ├── src/main/java/com/oeasyo/hello/HelloMod.java
│       ├── src/main/resources/META-INF/neoforge.mods.toml
│       └── build/        # 构建产物（自动生成）
│           ├── classes/  # .class 文件
│           └── hello-1.0.0.jar
└── client/
    ├── launcher/
    ├── .hmcl/
    ├── game/
    │   └── mods/
    │       └── hello-1.0.0.jar  # 🆕 部署后的模组
    └── neoforge/
```

---

## 十一、NeoForge 模组开发契约（21.1.268 版）

### 模组描述文件

| 版本 | 路径 |
|------|------|
| 旧版 Forge / 早期 NeoForge | `META-INF/neoforge/mods.toml`（子目录） |
| **NeoForge 21.1+** | `META-INF/neoforge.mods.toml`（根级文件） |

路径错了 → FML 完全跳过整个 jar，不报具体错误只说 "not a valid mod file"。

### 主类注解和构造器

```java
@Mod("hello")
public class HelloMod(IEventBus modBus) {   // 必须有参数！
    // modBus 只用来注册 DeferredRegister 等 IModBusEvent
}
```

| 错误写法 | 正确写法 |
|---------|---------|
| `HelloMod()` 无参 | `HelloMod(IEventBus modBus)` |
| 不注册事件 | 手动 `NeoForge.EVENT_BUS.register(this)` |

### 双事件总线（最关键！）

```
┌───────────────────────────────┬────────────────────────────────────┐
│ 构造器 IEventBus (模组总线)     │ NeoForge.EVENT_BUS (游戏总线)       │
│                               │                                    │
│ 只接受 IModBusEvent 子类       │ 接受所有游戏事件                     │
│ ✅ DeferredRegister.register   │ ✅ ClientTickEvent.Post            │
│ ✅ RegisterEvent 系列          │ ✅ ClientPlayerNetworkEvent         │
│ ✅ FMLCommonSetupEvent         │ ✅ 渲染事件、输入事件...             │
│ ❌ ClientTickEvent.Post        │ ❌ 不能注册 DeferredRegister        │
└───────────────────────────────┴────────────────────────────────────┘
```

**`NeoForge.EVENT_BUS` 的完整 import：**
```java
import net.neoforged.neoforge.common.NeoForge;
```
（不是根包 `NeoForge`，那个类不存在！在 `common` 子包下）

### 玩家进入事件选择

| 事件 | 适用场景 | 问题 |
|------|---------|------|
| `ClientPlayerNetworkEvent$LoggingIn` | 多人联机（需要网络 Connection） | **单人世界不触发！** |
| `ClientTickEvent.Post` + flag | ✅ 所有场景 | 每帧触发一次，配合 boolean flag 只跑一次 |

---

## 十二、构建流水线（纯 JDK，无 Gradle）

### 5 步流水线

```
源码 (.java + .toml)
  → Step 0: 准备 classpath（扫 125 个 jar）
  → Step 1: javac 编译（.java → .class）
  → Step 2: 复制资源文件到 build/classes/
  → Step 3: jar 打包（从 mods.toml 自动读版本号命名）
  → Step 4: 部署到 client/game/mods/
```

### 一键命令

```bash
# 构建 hello 模组
bash Scripts/build-hello.sh

# 启动游戏
bash Scripts/hmcl.sh
```

### 为什么不用 Gradle？

开发单个模组时 Gradle + NeoForm 太重量级（几百 MB 依赖、需要联网）。纯 JDK 工具链：
- 只用 `javac` + `jar`（Homebrew JDK 21 自带）
- 依赖已经在 `client/game/libraries/` 里了（游戏自己用的那 125 个 jar）
- classpath 自动扫描，不用手动维护

### 构建日志

每次构建和启动都会在 `logs/` 下生成带时间戳的日志：
```
logs/
├── hmcl-20261201-171000.log    # HMCL 启动日志
├── build-20261201-170633.log   # 构建日志
```

---

## 十三、今日踩坑记录

### 坑 5：mods.toml 路径错误（新版契约）

**现象**：`Skipping jar. File mods/hello-1.0.0.jar is not a valid mod file`

**原因**：写的是 `META-INF/neoforge/mods.toml`（子目录），但 NeoForge 21.1 要求 `META-INF/neoforge.mods.toml`（根级文件）。

**解决**：移动文件到正确位置，jar 内部结构变成：
```
hello-1.0.0.jar
├── com/oeasyo/hello/HelloMod.class
└── META-INF/neoforge.mods.toml    ← 正确位置
```

### 坑 6：主类构造器无参

**现象**：模组加载后事件完全没反应，控制台无报错。

**原因**：旧版 Forge 主类是无参构造器，NeoForge 21.1 改成有参 `(IEventBus modBus)`，FML 会自动注入事件总线。

**解决**：加参数 + 手动注册游戏事件。

### 坑 7：事件注册到了错误的总线（直接导致崩溃）

**现象**：游戏直接崩溃，crash report：
```
has @SubscribeEvent annotation, but takes an argument that is not valid for this bus
This bus only accepts subclasses of interface net.neoforged.fml.event.IModBusEvent
```

**原因**：`eventBus.register(this)` 把 `@SubscribeEvent` 方法注册到了**模组总线**，但 `ClientTickEvent.Post` 不是 `IModBusEvent` 子类。

**解决**：游戏事件必须注册到 `NeoForge.EVENT_BUS`（游戏总线），构造器传进来的 `modBus` 只用来注册 DeferredRegister。

### 坑 8：LoggingIn 事件在单人世界不触发

**现象**：用 `ClientPlayerNetworkEvent$LoggingIn` 监听玩家登录，进单人世界没反应。

**原因**：这个事件检查的是 `Connection`（网络连接对象），单人世界没有。

**解决**：改用 `ClientTickEvent.Post` + boolean flag，第一次检测到 `minecraft.player != null` 时触发。

---

## 十四、hello 模组完整源码

### HelloMod.java

```java
package com.oeasyo.hello;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("hello")
public class HelloMod {
    public static final Logger LOGGER = LogManager.getLogger();
    private boolean greeted = false;

    public HelloMod(IEventBus modBus) {
        // modBus 只用来注册 IModBusEvent（DeferredRegister 等）
        // 游戏事件必须注册到 NeoForge.EVENT_BUS
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (greeted) return;
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player != null) {
            greeted = true;
            String name = minecraft.player.getName().getString();
            minecraft.player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§e" + name + " 来到了这个世界")
            );
        }
    }
}
```

### neoforge.mods.toml

```toml
modLoader = "javafml"
loaderVersion = "[4,)"
license = "MIT"

[[mods]]
modId = "hello"
version = "1.0.0"
displayName = "Hello World"
authors = ["oeasyo"]
description = '''进入世界时在聊天栏打招呼。'''

[[dependencies.hello]]
modId = "neoforge"
mandatory = true
versionRange = "[21.1,)"
side = "CLIENT"

[[dependencies.hello]]
modId = "minecraft"
mandatory = true
versionRange = "[1.21.1,1.22)"
side = "CLIENT"
```

---

## 十五、后续模组开发指南

### 快速开始

```bash
# 1. 新建模组目录 dev/xxx
mkdir -p dev/xxx/src/main/java/com/oeasyo/xxx
mkdir -p dev/xxx/src/main/resources/META-INF

# 2. 复制 hello 的源码做模板
cp dev/hello/src/main/java/com/oeasyo/hello/HelloMod.java dev/xxx/src/main/java/com/oeasyo/xxx/XxxMod.java
cp dev/hello/src/main/resources/META-INF/neoforge.mods.toml dev/xxx/src/main/resources/META-INF/

# 3. 改包名、类名、modId、显示名

# 4. 复制构建脚本
cp Scripts/build-hello.sh Scripts/build-xxx.sh
#   把脚本里的默认模组目录从 dev/hello 改成 dev/xxx

# 5. 构建 + 部署
bash Scripts/build-xxx.sh
```

### 开发资源

| 资源 | 链接 |
|------|------|
| NeoForge 官方文档 | https://docs.neoforged.net/ |
| NeoForge API（直接在 universal jar 里查） | `client/game/libraries/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-universal.jar` |
| 原版 MC API | `client/game/versions/1.21.1/1.21.1.jar` |

### 调试技巧

- **类结构探查**：`javap -p classname.class`（注意用 Homebrew JDK 路径）
- **字符串搜索**：`strings some.jar | grep "EVENT_BUS"`
- **崩溃报告**：`client/game/crash-reports/` 里的 txt 文件（最权威的错误源）
- **游戏日志**：`client/game/logs/latest.log` + `debug.log`
- **构建日志**：`logs/build-*.log`
