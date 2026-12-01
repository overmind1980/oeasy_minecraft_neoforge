#!/bin/bash
# ============================================================================
# Minecraft NeoForge 模组构建脚本
# 用法: bash Scripts/build.sh dev/hello
# ============================================================================
set -euo pipefail

# === 路径 ===
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
MOD_DIR="${1:-dev/hello}"          # 第一个参数是模组目录，默认 dev/hello
MOD_DIR="$(cd "$PROJECT_ROOT/$MOD_DIR" && pwd)"
GAME_DIR="$PROJECT_ROOT/client/game"
LOG="$PROJECT_ROOT/logs/build-$(date +%Y%m%d-%H%M%S).log"

# === Java ===
export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"
JAVAC="javac"
JAR="jar"

# === 颜色 ===
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "==============================================" | tee -a "$LOG"
echo "  🔨 构建模组: $(basename $MOD_DIR)" | tee -a "$LOG"
echo "  📂 目录: $MOD_DIR" | tee -a "$LOG"
echo "==============================================" | tee -a "$LOG"

# ──────────────────────────────────────────────
# Step 0: 找 javac
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo -e "${YELLOW}[0/5] 检查 Java 工具链...${NC}" | tee -a "$LOG"

if ! command -v "$JAVAC" &>/dev/null; then
    echo -e "${RED}❌ javac 没找到！${NC}" | tee -a "$LOG"
    echo "     请确认 Homebrew JDK 21 已安装: brew install openjdk@21"
    exit 1
fi

JAVA_VER=$("$JAVAC" -version 2>&1 | head -1)
echo "  ✅ $JAVA_VER" | tee -a "$LOG"

# ──────────────────────────────────────────────
# Step 1: 拼 classpath（游戏运行时的所有依赖）
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo -e "${YELLOW}[1/5] 收集依赖 (classpath)...${NC}" | tee -a "$LOG"

CP=""
# 原版 MC jar
CP="$CP:$GAME_DIR/versions/1.21.1/1.21.1.jar"
# NeoForge universal + client
CP="$CP:$GAME_DIR/libraries/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-universal.jar"
CP="$CP:$GAME_DIR/libraries/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-client.jar"
# 扫 libraries 下所有其他 jar（FML、事件总线、Log4j、ASM 等）
for jar in $(find "$GAME_DIR/libraries" -name "*.jar" \
    ! -name "*sources*" ! -name "*javadoc*" ! -name "*.cache" 2>/dev/null); do
    CP="$CP:$jar"
done
CP="$(echo "$CP" | sed 's/^://' | tr ':' '\n' | sort -u | tr '\n' ':')"
CP="${CP%:}"

JAR_COUNT=$(echo "$CP" | tr ':' '\n' | wc -l | tr -d ' ')
echo "  ✅ $JAR_COUNT 个 jar" | tee -a "$LOG"

# ──────────────────────────────────────────────
# Step 2: javac 编译
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo -e "${YELLOW}[2/5] javac 编译...${NC}" | tee -a "$LOG"

BUILD_DIR="$MOD_DIR/build"
CLASSES_DIR="$BUILD_DIR/classes"
rm -rf "$BUILD_DIR"
mkdir -p "$CLASSES_DIR"

SRC_DIR="$MOD_DIR/src/main/java"
RES_DIR="$MOD_DIR/src/main/resources"

# 找到所有 .java 文件
JAVA_FILES=$(find "$SRC_DIR" -name "*.java" 2>/dev/null)

if [ -z "$JAVA_FILES" ]; then
    echo -e "${RED}❌ 找不到 .java 文件！${NC}" | tee -a "$LOG"
    echo "     期望路径: $SRC_DIR"
    exit 1
fi

# 先编译，捕获完整输出
JAVAC_OUTPUT=$($JAVAC -encoding UTF-8 -proc:none -d "$CLASSES_DIR" -cp "$CP" $JAVA_FILES 2>&1) || {
    echo "$JAVAC_OUTPUT" | tee -a "$LOG"
    echo -e "${RED}❌ 编译失败！详细日志: $LOG${NC}"
    exit 1
}
echo "$JAVAC_OUTPUT" | tee -a "$LOG" | grep -v "^注:" | grep -v "mixin\|supported obfuscation" | grep -v "^$" || true

CLASS_COUNT=$(find "$CLASSES_DIR" -name "*.class" | wc -l | tr -d ' ')
echo "  ✅ 编译成功 ($CLASS_COUNT 个 .class 文件)" | tee -a "$LOG"

# ──────────────────────────────────────────────
# Step 3: 复制资源文件
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo -e "${YELLOW}[3/5] 复制资源文件...${NC}" | tee -a "$LOG"

if [ -d "$RES_DIR" ]; then
    cp -r "$RES_DIR"/* "$CLASSES_DIR/"
    echo "  ✅ $(find "$RES_DIR" -type f | wc -l | tr -d ' ') 个资源文件" | tee -a "$LOG"
else
    echo "  ⚠️  没有 src/main/resources 目录" | tee -a "$LOG"
fi

# ──────────────────────────────────────────────
# Step 4: jar 打包
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo -e "${YELLOW}[4/5] jar 打包...${NC}" | tee -a "$LOG"

# 从 mods.toml 里读版本号（简化处理）
if [ -f "$CLASSES_DIR/META-INF/neoforge.mods.toml" ]; then
    MOD_VERSION=$(grep '^version\s*=' "$CLASSES_DIR/META-INF/neoforge.mods.toml" | head -1 | sed 's/.*"\(.*\)".*/\1/')
    MOD_ID=$(grep '^modId\s*=' "$CLASSES_DIR/META-INF/neoforge.mods.toml" | head -1 | sed 's/.*"\(.*\)".*/\1/')
else
    MOD_VERSION="unknown"
    MOD_ID="mod"
fi

JAR_NAME="$MOD_ID-$MOD_VERSION.jar"
JAR_OUT="$BUILD_DIR/$JAR_NAME"

cd "$CLASSES_DIR"
$JAR cf "$JAR_OUT" .

JAR_SIZE=$(du -h "$JAR_OUT" | cut -f1)
echo "  ✅ $JAR_NAME ($JAR_SIZE)" | tee -a "$LOG"

# ──────────────────────────────────────────────
# Step 5: 部署到游戏 mods/
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo -e "${YELLOW}[5/5] 部署到 mods/...${NC}" | tee -a "$LOG"

MODS_DIR="$GAME_DIR/mods"
mkdir -p "$MODS_DIR"
cp "$JAR_OUT" "$MODS_DIR/"
echo "  ✅ 已复制到 $MODS_DIR/" | tee -a "$LOG"
ls -lh "$MODS_DIR/"*.jar 2>/dev/null | tee -a "$LOG"

# ──────────────────────────────────────────────
# 完成
# ──────────────────────────────────────────────
echo "" | tee -a "$LOG"
echo "==============================================" | tee -a "$LOG"
echo -e "  ${GREEN}🎉 构建完成！${NC}" | tee -a "$LOG"
echo "  产物: $JAR_OUT" | tee -a "$LOG"
echo "  部署: $MODS_DIR/$JAR_NAME" | tee -a "$LOG"
echo "  日志: $LOG" | tee -a "$LOG"
echo "==============================================" | tee -a "$LOG"
echo ""
echo "👉 现在可以启动游戏测试了: bash Scripts/hmcl.sh"
