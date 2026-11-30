#!/bin/bash
# HMCL 启动脚本 - 统一工程目录版本
# 用法: cd 到 mc 根目录后执行: bash Scripts/hmcl.sh
#
# 目录布局:
#   client/launcher/  ← HMCL User Home（启动器配置、账号）
#   client/game/       ← Minecraft 游戏本体（版本、模组、存档）
#   client/.hmcl/      ← HMCL Local Home（自动生成，Local Home 的配置）

set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAVA21="/opt/homebrew/opt/openjdk@21/bin/java"
HMCL_JAR="$HOME/Downloads/HMCL-3.18.0.369.jar"

# 关键：把 CWD 设为 client/，这样 Local Home 的 .hmcl 会在 client/.hmcl
# 同时 -Dhmcl.home 指定 User Home 为 client/launcher
cd "$PROJECT_ROOT/client"

echo "🚀 启动 HMCL..."
echo "   当前目录 (Local Home): $(pwd)"
echo "   User Home: $PROJECT_ROOT/client/launcher"
echo "   Java: $( "$JAVA21" -version 2>&1 | head -1 )"

exec "$JAVA21" \
  -Dhmcl.home="$PROJECT_ROOT/client/launcher" \
  -jar "$HMCL_JAR"
