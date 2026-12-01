package com.oeasyo.hello;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hello World 模组 — 进入世界时打招呼
 *
 * NeoForge 21.1+ 双事件总线契约（关键！）：
 * ┌──────────────────────┬──────────────────────────────────┐
 * │ 构造器 IEventBus      │ 只接受 IModBusEvent 子类           │
 * │  (模组总线)           │ 注册方块/物品/DeferredRegister 等  │
 * ├──────────────────────┼──────────────────────────────────┤
 * │ NeoForge.EVENT_BUS    │ 接受所有游戏事件                  │
 * │  (游戏总线)           │ ClientTickEvent/玩家事件 等        │
 * └──────────────────────┴──────────────────────────────────┘
 */
@Mod("hello")
public class HelloMod {

    public static final String MOD_ID = "hello";
    public static final Logger LOGGER = LogManager.getLogger();

    private boolean greeted = false;

    public HelloMod(IEventBus modBus) {
        // modBus 只用来注册 DeferredRegister 等 IModBusEvent
        LOGGER.info("HelloMod 构造完成！游戏事件注册到 NeoForge.EVENT_BUS");

        // 游戏事件必须注册到 NeoForge.EVENT_BUS（不是构造器的 modBus！）
        NeoForge.EVENT_BUS.register(this);
    }

    /**
     * 客户端 Tick — 每帧触发。配合 flag 检测首次进入有玩家的世界
     */
    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (greeted) return;

        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player != null) {
            greeted = true;
            String playerName = minecraft.player.getName().getString();
            String message = "§e" + playerName + " 来到了这个世界";
            LOGGER.info("🎉 {} 来到了这个世界！", playerName);

            minecraft.player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(message)
            );
        }
    }
}
