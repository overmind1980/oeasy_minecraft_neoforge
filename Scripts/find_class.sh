#!/bin/bash
# 用法: bash Scripts/find_class.sh Sheep
#       bash Scripts/find_class.sh cga
#       bash Scripts/find_class.sh net.minecraft.world.entity.animal.Sheep
MAPPING="client/game/libraries/net/neoforged/neoform/1.21.1-20240808.144430/neoform-1.21.1-20240808.144430-mappings-merged.txt"
if [ -z "$1" ]; then
  echo "用法:"
  echo "  bash Scripts/find_class.sh Sheep          找实体类"
  echo "  bash Scripts/find_class.sh cga            找混淆名对应的真实类"
  echo "  bash Scripts/find_class.sh SummonCommand  找命令类"
  exit 1
fi
QUERY="$1"
echo "🔍 搜索: $QUERY"
echo "────────────────────────────────"
# 尝试 1: 按真实名搜（最后一段）
result1=$(grep " $QUERY$" "$MAPPING" 2>/dev/null)
if [ -n "$result1" ]; then
  echo "✅ 真实名 → 混淆名:"
  echo "$result1" | while read obf real; do
    echo "   $obf → $real"
  done
fi
# 尝试 2: 按完整路径搜
result2=$(grep "net/minecraft.*$QUERY" "$MAPPING" 2>/dev/null | head -20)
if [ -n "$result2" ] && [ "$result2" != "$result1" ]; then
  echo "✅ 路径匹配:"
  echo "$result2" | while read obf real; do
    echo "   $obf → $real"
  done
fi
# 尝试 3: 按混淆名搜
result3=$(grep "^$QUERY " "$MAPPING" 2>/dev/null)
if [ -n "$result3" ]; then
  echo "✅ 混淆名 → 真实名:"
  echo "$result3" | while read obf real; do
    echo "   $obf → $real"
  done
fi
if [ -z "$result1" ] && [ -z "$result2" ] && [ -z "$result3" ]; then
  echo "❌ 没找到 '$QUERY'"
fi
