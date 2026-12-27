package ru.huhumn.client.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import ru.huhumn.Huhumn;

/** Player armour model for the wide-brim felt gambler hat. */
public final class GamblerHatArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "gambler_hat_armor"), "main");

    public GamblerHatArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);

        // A single, continuous brim replaces the four disconnected pieces.
        head.addOrReplaceChild("gambler_brim",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.3F, -6.92F, -5.3F, 10.6F, 0.32F, 10.6F,
                                new CubeDeformation(0.04F)), PartPose.ZERO);
        head.addOrReplaceChild("gambler_crown",
                CubeListBuilder.create().texOffs(44, 0)
                        .addBox(-3.65F, -8.62F, -3.65F, 7.3F, 2.32F, 7.3F,
                                new CubeDeformation(0.08F)), PartPose.ZERO);
        head.addOrReplaceChild("gambler_band",
                CubeListBuilder.create().texOffs(74, 0)
                        .addBox(-3.79F, -7.16F, -3.79F, 7.58F, 0.58F, 7.58F,
                                CubeDeformation.NONE), PartPose.ZERO);
        // A separate raised brass clasp gives the satin band a visible 3D focal detail.
        head.addOrReplaceChild("gambler_clasp",
                CubeListBuilder.create().texOffs(116, 16)
                        .addBox(-0.55F, -7.10F, -4.04F, 1.10F, 0.64F, 0.18F,
                                CubeDeformation.NONE), PartPose.ZERO);
        head.addOrReplaceChild("feather_stem",
                CubeListBuilder.create().texOffs(108, 0)
                        .addBox(2.15F, -9.05F, -0.75F, 0.24F, 1.55F, 0.22F,
                                CubeDeformation.NONE),
                PartPose.offsetAndRotation(0, 0, 0, 0.0F, 0.0F, -0.30F));
        head.addOrReplaceChild("feather_tip",
                CubeListBuilder.create().texOffs(112, 0)
                        .addBox(1.95F, -10.16F, -0.80F, 0.82F, 1.22F, 0.28F,
                                new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0, 0, 0, 0.0F, 0.0F, -0.30F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.hat.visible = false;
    }
}
