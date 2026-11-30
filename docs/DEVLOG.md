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
| `Scripts/hmcl.sh` | 启动 HMCL（唯一入口） |
| `client/launcher/config/user-game-directories.json` | User Home 游戏目录配置（UUID 必须与 Local Home 一致） |
| `client/.hmcl/config/game-directories.json` | Local Home 游戏目录配置 |
| `client/.hmcl/config/launcher-settings.json` | HMCL 默认选中的版本 |
| `client/game/versions/neoforge-21.1.268/neoforge-21.1.268.json` | NeoForge 版本 JSON（核心配置文件） |
| `client/game/mods/` | 模组/插件放这里 |
