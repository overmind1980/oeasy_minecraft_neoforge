package com.oeasyo.sheepstaff;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.Item;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("sheep_staff")
public class SheepStaffMod {
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID = "sheep_staff";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredItem<Item> SHEEP_STAFF =
        ITEMS.register("sheep_staff", SheepStaffItem::new);

    public SheepStaffMod(IEventBus modBus) {
        ITEMS.register(modBus);
        LOGGER.info("🐑 Sheep Staff 模组加载完成！");
        LOGGER.info("   /give @s sheep_staff:sheep_staff  ← 获取手杖");
    }
}
