package com.oeasyo.sheepgoat;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * 🐐 SheepGoatModel
 * 继承 Sheep 的身体（头 + 身子 + 4条腿），然后加：
 *  - horn1  犄角 1（头顶左侧）
 *  - horn2  犄角 2（头顶右侧）
 *  - goatee 山羊胡（下巴）
 */
public class SheepGoatModel<T extends SheepGoat> extends SheepModel<T> {

    public SheepGoatModel(ModelPart modelPart) {
        super(modelPart);
    }

    /**
     * LayerDefinition — 定义整个 3D 模型的所有方块
     * 尺寸 128×64（加大贴图空间，犄角更长需要更多贴图位）
     */
    public static LayerDefinition createBodyLayer() {
        // 先创建绵羊的 4 条腿 + 头 + 身子
        MeshDefinition mesh = QuadrupedModel.createBodyMesh(12, CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();

        // 覆盖 Sheep 的头（位置一样 0,6,-8；尺寸一样 6×6×8）
        PartDefinition head = root.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-3.0f, -4.0f, -6.0f, 6.0f, 6.0f, 8.0f),
            PartPose.offset(0.0f, 6.0f, -8.0f));

        // 身子（躺着旋转 90°，跟绵羊一样）
        root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(28, 8)
                .addBox(-4.0f, -10.0f, -7.0f, 8.0f, 16.0f, 6.0f),
            PartPose.offsetAndRotation(0.0f, 5.0f, 2.0f, 1.5707964f, 0.0f, 0.0f));

        // ─────────── 🐐 大犄角（两段式：根 + 尖，弯曲向上向前）───────────

        // 犄角 1 根 — 头顶左侧，向外向上伸（rotation Z=-30° 向外撇）
        head.addOrReplaceChild("horn1_root",
            CubeListBuilder.create()
                .texOffs(0, 22)
                .addBox(-4.0f, -8.5f, -4.0f, 1.5f, 5.0f, 1.5f),   // 细长的角根
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f,
                -0.1f, 0.0f, -0.5f));  // 向外撇一点（-30°）

        // 犄角 1 尖 — 更长更粗，向前向上弯（rotation X=-45° 向前弯）
        head.addOrReplaceChild("horn1_tip",
            CubeListBuilder.create()
                .texOffs(4, 22)
                .addBox(-4.0f, -14.0f, -5.5f, 1.5f, 7.0f, 1.5f),   // 更长的角尖！
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f,
                -0.8f, 0.0f, -0.7f));  // 向外撇 + 向前猛弯

        // 犄角 2 根 — 头顶右侧（对称，rotation Z=+30°）
        head.addOrReplaceChild("horn2_root",
            CubeListBuilder.create()
                .texOffs(8, 22)
                .addBox(2.5f, -8.5f, -4.0f, 1.5f, 5.0f, 1.5f),
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f,
                -0.1f, 0.0f, 0.5f));

        // 犄角 2 尖 — 向前弯
        head.addOrReplaceChild("horn2_tip",
            CubeListBuilder.create()
                .texOffs(12, 22)
                .addBox(2.5f, -14.0f, -5.5f, 1.5f, 7.0f, 1.5f),
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f,
                -0.8f, 0.0f, 0.7f));

        // ─────────── 🧔 山羊胡（分叉大胡子）───────────

        // 胡主干 — 更粗更长
        head.addOrReplaceChild("goatee_main",
            CubeListBuilder.create()
                .texOffs(0, 34)
                .addBox(-1.5f, 2.0f, -6.0f, 3.0f, 5.0f, 1.5f),   // 更粗更长
            PartPose.ZERO);

        // 左分叉 — 向外伸
        head.addOrReplaceChild("goatee_left",
            CubeListBuilder.create()
                .texOffs(6, 34)
                .addBox(-3.5f, 4.0f, -5.5f, 2.0f, 3.0f, 1.5f),
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f,
                0.2f, 0.0f, -0.4f));  // 向外向下弯

        // 右分叉 — 向外伸（对称）
        head.addOrReplaceChild("goatee_right",
            CubeListBuilder.create()
                .texOffs(12, 34)
                .addBox(1.5f, 4.0f, -5.5f, 2.0f, 3.0f, 1.5f),
            PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f,
                0.2f, 0.0f, 0.4f));

        // 中间小撮（山羊胡的经典中间尖）
        head.addOrReplaceChild("goatee_tip",
            CubeListBuilder.create()
                .texOffs(0, 40)
                .addBox(-0.5f, 6.5f, -6.3f, 1.0f, 2.5f, 1.0f),
            PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }
}
