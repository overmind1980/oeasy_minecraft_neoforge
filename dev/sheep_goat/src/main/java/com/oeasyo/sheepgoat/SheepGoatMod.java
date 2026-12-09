package com.oeasyo.sheepgoat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Sheep;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 🐐 SheepGoat 模组主类
 * NeoForge 21.1 经典注册方式（DeferredRegister + EntityType.Builder）
 */
@Mod(SheepGoatMod.MOD_ID)
public class SheepGoatMod {

    public static final String MOD_ID = "sheep_goat";

    // ────────────────────────────────────────────────────────────────────────
    // 📦 注册器（DeferredRegister）
    // NeoForge 21.1 没有 createEntities()，只有 createItems() / createBlocks()
    // 实体用通用版 DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID)
    // Items 用专门的 createItems() — 返回 DeferredRegister.Items，有 registerItem/registerSimpleItem 等便捷方法
    // ────────────────────────────────────────────────────────────────────────

    // 实体注册（通用版）
    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, MOD_ID);

    // 物品注册（NeoForge 专门工厂版）
    public static final DeferredRegister.Items ITEMS =
        DeferredRegister.createItems(MOD_ID);

    // ────────────────────────────────────────────────────────────────────────
    // 🐑 EntityType 注册
    // 经典写法：DeferredRegister.register(name, Supplier<EntityType>)
    // EntityType.Builder.of(factory, MobCategory) — 创建 Builder
    //   .sized(w, h)                           — 碰撞体尺寸
    //   .clientTrackingRange(r)                — 客户端同步距离
    //   .build(String)                         // String 只用于 DataFixer，不影响 ResourceLocation！
    //                                             EntityType 的 ResourceLocation = DeferredRegister 的 namespace + path
    //                                             即 sheep_goat:sheep_goat
    // 返回 DeferredHolder（是 Supplier 的子接口，可以直接 .get()）
    // ────────────────────────────────────────────────────────────────────────
    public static final DeferredHolder<EntityType<?>, EntityType<SheepGoat>> SHEEP_GOAT =
        ENTITIES.register("sheep_goat", () ->
            EntityType.Builder.of(SheepGoat::new, MobCategory.CREATURE)
                .sized(0.9f, 1.3f)
                .clientTrackingRange(10)
                .build("sheep_goat")  // String 只用于 DataFixer，随便写
        );

    // ────────────────────────────────────────────────────────────────────────
    // 🥚 SpawnEgg 注册
    // NeoForge 版 DeferredSpawnEggItem 自动处理 dispenser 行为 + 颜色注册
    // 直接传 DeferredHolder（本身是 Supplier），不需要 .get()
    // ────────────────────────────────────────────────────────────────────────
    public static final DeferredItem<DeferredSpawnEggItem> SHEEP_GOAT_SPAWN_EGG =
        ITEMS.register("sheep_goat_spawn_egg", () ->
            new DeferredSpawnEggItem(
                SHEEP_GOAT,
                0xF9FFFE,  // 背景色
                0x8B4513,  // 高光色
                new net.minecraft.world.item.Item.Properties()
            )
        );

    public SheepGoatMod(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);

        // 关键：注册实体属性！没属性实体就无法 summon！
        modEventBus.addListener(SheepGoatMod::onAttributeCreation);

        // RegisterEvent 触发后检查 EntityType 是否注册成功
        modEventBus.addListener(SheepGoatMod::onRegisterEntities);
    }

    /** 🧬 注册实体属性（maxHealth、movementSpeed 等） */
    private static void onAttributeCreation(EntityAttributeCreationEvent event) {
        // 继承绵羊的属性（maxHealth=8, movementSpeed=0.23）
        event.put(SHEEP_GOAT.get(), Sheep.createAttributes().build());
    }

    /** RegisterEvent 后检查 registry 里有没有我们的实体 */
    @SuppressWarnings("unchecked")
    private static void onRegisterEntities(RegisterEvent event) {
        if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.ENTITY_TYPE)) {
            EntityType<?> type = SHEEP_GOAT.get();
            Object registry = event.getRegistry(net.minecraft.core.registries.Registries.ENTITY_TYPE);
            System.out.println("🐐 SheepGoatMod: EntityType 注册检查");
            System.out.println("   SHEEP_GOAT.get() = " + type);
            System.out.println("   SHEEP_GOAT.isBound() = " + SHEEP_GOAT.isBound());
            System.out.println("   SHEEP_GOAT.getId() = " + SHEEP_GOAT.getId());
            System.out.println("   SHEEP_GOAT.getKey() = " + SHEEP_GOAT.getKey());
        }
    }
}
