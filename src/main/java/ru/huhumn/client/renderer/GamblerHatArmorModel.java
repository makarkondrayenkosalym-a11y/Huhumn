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

        head.addOrReplaceChild("gambler_crown",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.7F, -8.65F, -3.7F, 7.4F, 2.15F, 7.4F,
                                new CubeDeformation(0.10F)), PartPose.ZERO);
        head.addOrReplaceChild("gambler_band",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.9F, -7.08F, -3.9F, 7.8F, 0.52F, 7.8F,
                                CubeDeformation.NONE), PartPose.ZERO);
        head.addOrReplaceChild("brim_front",
                CubeListBuilder.create().texOffs(0, 20)
                        .addBox(-4.9F, -6.92F, -5.72F, 9.8F, 0.30F, 2.4F,
                                new CubeDeformation(0.06F)), PartPose.ZERO);
        head.addOrReplaceChild("brim_back",
                CubeListBuilder.create().texOffs(0, 20)
                        .addBox(-4.9F, -6.92F, 3.32F, 9.8F, 0.30F, 2.4F,
                                new CubeDeformation(0.06F)), PartPose.ZERO);
        head.addOrReplaceChild("brim_left",
                CubeListBuilder.create().texOffs(40, 18)
                        .addBox(-5.72F, -6.92F, -3.32F, 2.4F, 0.30F, 6.64F,
                                new CubeDeformation(0.05F)), PartPose.ZERO);
        head.addOrReplaceChild("brim_right",
                CubeListBuilder.create().texOffs(40, 18)
                        .addBox(3.32F, -6.92F, -3.32F, 2.4F, 0.30F, 6.64F,
                                new CubeDeformation(0.05F)), PartPose.ZERO);
        head.addOrReplaceChild("feather_stem",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-0.28F, -9.45F, 0.45F, 0.28F, 1.35F, 0.30F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.22F));
        head.addOrReplaceChild("feather_tip",
                CubeListBuilder.create().texOffs(52, 20)
                        .addBox(-0.12F, -10.18F, 0.43F, 0.72F, 0.82F, 0.32F,
                                new CubeDeformation(0.06F)),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.25F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.hat.visible = false;
    }
}
