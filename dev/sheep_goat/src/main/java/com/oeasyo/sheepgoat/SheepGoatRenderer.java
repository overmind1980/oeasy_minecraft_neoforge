package com.oeasyo.sheepgoat;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SheepGoatRenderer extends MobRenderer<SheepGoat, SheepGoatModel<SheepGoat>> {

    private static final ResourceLocation SHEEP_GOAT_TEXTURE =
        ResourceLocation.fromNamespaceAndPath(
            SheepGoatMod.MOD_ID,
            "textures/entity/sheep_goat/sheep_goat.png"
        );

    public SheepGoatRenderer(EntityRendererProvider.Context context) {
        super(context,
            new SheepGoatModel<>(context.bakeLayer(SheepGoatClient.MODEL_LAYER)),
            0.7f);
        this.addLayer(new SheepGoatFurLayer(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(SheepGoat entity) {
        return SHEEP_GOAT_TEXTURE;
    }
}
