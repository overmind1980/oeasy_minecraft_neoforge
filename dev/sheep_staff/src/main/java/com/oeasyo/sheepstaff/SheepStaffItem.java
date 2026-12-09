package com.oeasyo.sheepstaff;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;

import net.minecraft.util.RandomSource;

/**
 * 七彩绵羊召唤手杖
 * 右键 → 召唤一只赤橙黄绿青蓝紫随机颜色的绵羊
 */
public class SheepStaffItem extends Item {

    /**
     * 🎨 七彩 + 原版色 共 16 种
     * 赤🔴 橙🟠 黄🟡 绿🟢 青🩵 蓝🔵 紫🟣 + 原版白黑灰棕粉等
     */
    private static final DyeColor[] RAINBOW_COLORS = new DyeColor[]{
        // 🌈 七彩
        DyeColor.RED,       // 🔴 赤
        DyeColor.ORANGE,     // 🟠 橙
        DyeColor.YELLOW,     // 🟡 黄
        DyeColor.LIME,       // 🟢 亮绿
        DyeColor.GREEN,      // 🟢 深绿
        DyeColor.CYAN,       // 🩵 青
        DyeColor.LIGHT_BLUE, // 🩵 浅蓝
        DyeColor.BLUE,       // 🔵 蓝
        DyeColor.PURPLE,     // 🟣 紫
        DyeColor.MAGENTA,    // 💜 品红
        // ⚪ 原版
        DyeColor.WHITE,
        DyeColor.LIGHT_GRAY,
        DyeColor.GRAY,
        DyeColor.BLACK,
        DyeColor.BROWN,
        DyeColor.PINK,
    };

    /** 彩虹七彩（高亮显示）*/
    private static final DyeColor[] PURE_RAINBOW = new DyeColor[]{
        DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW,
        DyeColor.LIME, DyeColor.CYAN, DyeColor.BLUE, DyeColor.PURPLE,
    };

    public SheepStaffItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(
        Level level,
        net.minecraft.world.entity.player.Player player,
        net.minecraft.world.InteractionHand hand
    ) {
        if (level.isClientSide) {
            return net.minecraft.world.InteractionResultHolder.pass(
                player.getItemInHand(hand)
            );
        }

        BlockPos spawnPos = player.blockPosition()
            .relative(player.getDirection())
            .above();

        ServerLevel serverLevel = (ServerLevel) level;

        Sheep sheep = EntityType.SHEEP.spawn(
            serverLevel,
            spawnPos,
            MobSpawnType.COMMAND
        );

        if (sheep != null) {
            // 🎲 从七彩池随机选一个！
            DyeColor color = pickRainbowColor(level.getRandom());
            sheep.setColor(color);

            player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                    getColorSymbol(color) +
                    " 🐑 召唤了一只 " + color.getName() + " 色绵羊！"
                )
            );
        } else {
            player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§c❌ 无法在此处召唤绵羊")
            );
        }

        return net.minecraft.world.InteractionResultHolder.success(
            player.getItemInHand(hand)
        );
    }

    /**
     * 从彩虹池里随机挑一个颜色
     * 70% 概率出七彩，30% 概率出原版色
     */
    private static DyeColor pickRainbowColor(RandomSource random) {
        if (random.nextInt(100) < 70) {
            return PURE_RAINBOW[random.nextInt(PURE_RAINBOW.length)];
        } else {
            return RAINBOW_COLORS[7 + random.nextInt(RAINBOW_COLORS.length - 7)];
        }
    }

    /** §e→§f 颜色代码 */
    private static String getColorSymbol(DyeColor c) {
        return switch (c) {
            case RED -> "§c";
            case ORANGE -> "§6";
            case YELLOW -> "§e";
            case LIME, GREEN -> "§a";
            case CYAN, LIGHT_BLUE -> "§b";
            case BLUE -> "§9";
            case PURPLE, MAGENTA -> "§5";
            case WHITE -> "§f";
            case BLACK -> "§0";
            case GRAY, LIGHT_GRAY -> "§7";
            case BROWN -> "§6";
            case PINK -> "§d";
        };
    }
}
