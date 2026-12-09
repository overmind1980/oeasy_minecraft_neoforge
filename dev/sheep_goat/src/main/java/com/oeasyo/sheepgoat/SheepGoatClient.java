package com.oeasyo.sheepgoat;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 🎨 客户端注册：渲染器 + 模型层
 *
 * ⚠️ 关键发现：EntityRenderersEvent.RegisterRenderers 里调 SHEEP_GOAT.get() 崩溃
 * 因为 DeferredHolder 在 RegisterRenderers 触发时**还没绑定**。
 * 但 event.registerEntityRenderer 需要 EntityType 实例...
 *
 * 解决思路：让 Client 订阅 RegisterEvent（模组总线），先注册模型层（不依赖 Holder），
 * 然后 EntityType 实例可以通过 BuiltInRegistries 按 ResourceLocation 查到！
 */
@EventBusSubscriber(modid = SheepGoatMod.MOD_ID, value = Dist.CLIENT)
public class SheepGoatClient {

    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
        ResourceLocation.fromNamespaceAndPath(SheepGoatMod.MOD_ID, "sheep_goat"), "main");

    public static final ModelLayerLocation FUR_LAYER = new ModelLayerLocation(
        ResourceLocation.fromNamespaceAndPath(SheepGoatMod.MOD_ID, "sheep_goat"), "fur");

    /**
     * 注册实体渲染器
     * ResourceLocation 是 sheep_goat:sheep_goat — 和 DeferredRegister 的 key 一致
     * RegisterRenderers 触发时，RegisterEvent 应该已经绑定了 Holder...
     * 但没绑！让我们用 BuiltInRegistries 直接查，比 .get() 更可靠
     */
    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        net.minecraft.resources.ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
            SheepGoatMod.MOD_ID, "sheep_goat");
        net.minecraft.world.entity.EntityType<?> type =
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(id);
        if (type != null) {
            event.registerEntityRenderer(
                (net.minecraft.world.entity.EntityType<SheepGoat>) type,
                SheepGoatRenderer::new);
        } else {
            System.err.println("⚠️ SheepGoatClient: EntityType " + id + " 还没注册！");
        }
    }

    /** 注册模型层定义（不依赖 DeferredHolder，没问题） */
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MODEL_LAYER, SheepGoatModel::createBodyLayer);
        event.registerLayerDefinition(FUR_LAYER, net.minecraft.client.model.SheepFurModel::createFurLayer);
    }
}
