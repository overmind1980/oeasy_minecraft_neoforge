#!/bin/bash
# ============================================================================
# 一键推送到 GitHub + Gitee（同时推 main 分支 + 所有 tag）
# 用法: bash Scripts/push-all.sh
# ============================================================================
set -euo pipefail

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

echo "=============================================="
echo "  📤 推送到 GitHub + Gitee"
echo "=============================================="

# 检查是否有未提交的改动
if ! git diff --quiet 2>/dev/null || ! git diff --cached --quiet 2>/dev/null; then
    echo -e "${YELLOW}⚠️  有未提交的改动，先 commit 一下：${NC}"
    git status --short
    echo ""
    read -p "继续推送？(y/N) " -n 1 -r
    echo ""
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        echo "已取消。"
        exit 1
    fi
fi

# 检查 remote
echo ""
echo "=== Remote ==="
git remote -v

echo ""
echo -e "${YELLOW}[1/2] 推送到 GitHub (origin)...${NC}"
if git push origin main --tags; then
    echo -e "  ${GREEN}✅ GitHub 推送成功${NC}"
else
    echo -e "  ${RED}❌ GitHub 推送失败${NC}"
    FAILED=1
fi

echo ""
echo -e "${YELLOW}[2/2] 推送到 Gitee (gitee)...${NC}"
if git push gitee main --tags; then
    echo -e "  ${GREEN}✅ Gitee 推送成功${NC}"
else
    echo -e "  ${RED}❌ Gitee 推送失败${NC}"
    FAILED=1
fi

echo ""
echo "=============================================="
if [ "${FAILED:-0}" -eq 1 ]; then
    echo -e "  ${RED}❌ 部分推送失败，检查上面的错误${NC}"
    exit 1
else
    echo -e "  ${GREEN}🎉 全部推送完成！${NC}"
    echo ""
    echo "  GitHub: https://github.com/overmind1980/oeasy_minecraft_neoforge"
    echo "  Gitee:  https://gitee.com/overmind1980/oeasy_minecraft_neoforge"
fi
echo "=============================================="
