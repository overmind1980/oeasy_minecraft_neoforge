package com.oeasyo.sheepgoat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;

/**
 * 🐐 羊毛层 — 覆盖在皮肤上面，带染色
 * 直接照搬原版 SheepFurLayer，泛型换成 SheepGoat
 */
public class SheepGoatFurLayer extends RenderLayer<SheepGoat, SheepGoatModel<SheepGoat>> {

    private static final ResourceLocation FUR_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(
            SheepGoatMod.MOD_ID,
            "textures/entity/sheep_goat/sheep_goat_fur.png"
        );

    private final SheepFurModel<SheepGoat> furModel;

    public SheepGoatFurLayer(RenderLayerParent<SheepGoat, SheepGoatModel<SheepGoat>> parent,
                              EntityModelSet modelSet) {
        super(parent);
        this.furModel = new SheepFurModel<>(modelSet.bakeLayer(SheepGoatClient.FUR_LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       SheepGoat goat, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        // 剪了毛 → 不渲染
        if (goat.isSheared()) return;

        // 隐形但发光（末影效果）
        if (goat.isInvisible()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.shouldEntityAppearGlowing(goat)) {
                ((SheepGoatModel) this.getParentModel()).copyPropertiesTo(this.furModel);
                this.furModel.prepareMobModel(goat, limbSwing, limbSwingAmount, partialTick);
                this.furModel.setupAnim(goat, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                VertexConsumer vc = buffer.getBuffer(RenderType.outline(FUR_TEXTURE));
                this.furModel.renderToBuffer(poseStack, vc, packedLight,
                    LivingEntityRenderer.getOverlayCoords(goat, 0.0f), -16777216);
            }
            return;
        }

        // 🎨 jeb_ 彩蛋：命名为 jeb_ 的变成彩虹色（跟原版羊一样！）
        int color;
        if (goat.hasCustomName() && "jeb_".equals(goat.getName().getString())) {
            int i = 25;
            int ticks = goat.tickCount / 25 + goat.getId();
            int count = DyeColor.values().length;
            int nextColor = ticks % count;
            int afterColor = (ticks + 1) % count;
            float f = ((float) (goat.tickCount % 25) + partialTick) / 25.0f;
            color = FastColor.ARGB32.lerp(f,
                Sheep.getColor(DyeColor.byId(nextColor)),
                Sheep.getColor(DyeColor.byId(afterColor)));
        } else {
            // 正常染色
            color = Sheep.getColor(goat.getColor());
        }

        // 渲染
        RenderLayer.coloredCutoutModelCopyLayerRender(
            this.getParentModel(), this.furModel, FUR_TEXTURE,
            poseStack, buffer, packedLight,
            goat, limbSwing, limbSwingAmount,
            ageInTicks, netHeadYaw, headPitch,
            partialTick, color
        );
    }
}
