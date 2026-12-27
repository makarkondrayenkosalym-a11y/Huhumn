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

/**
 * Low-profile urban baseball cap. The armor model deliberately has an empty skull:
 * the real player head is rendered underneath, while only the shaped crown and visor
 * are drawn by the armor pass.
 */
public final class CityCapArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "city_cap_armor"), "main");

    public CityCapArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        // Keep all standard humanoid part names: HumanoidArmorLayer copies the player's
        // head transform and toggles visibility by equipment slot.
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);

        // Crown sits only 1.3 pixels down the head, not as a full cube around the skull.
        head.addOrReplaceChild("crown",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.85F, -9.15F, -3.85F, 7.7F, 2.4F, 7.7F,
                                new CubeDeformation(0.16F)),
                PartPose.ZERO);

        // Three thin visor segments make the front brim slightly rounded instead of a box.
        head.addOrReplaceChild("visor_center",
                CubeListBuilder.create().texOffs(0, 18)
                        .addBox(-2.2F, -6.95F, -5.75F, 4.4F, 0.28F, 2.5F,
                                new CubeDeformation(0.06F)),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_left",
                CubeListBuilder.create().texOffs(16, 18)
                        .addBox(-4.3F, -6.82F, -5.45F, 2.3F, 0.25F, 2.05F,
                                new CubeDeformation(0.04F)),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_right",
                CubeListBuilder.create().texOffs(26, 18)
                        .addBox(2.0F, -6.82F, -5.45F, 2.3F, 0.25F, 2.05F,
                                new CubeDeformation(0.04F)),
                PartPose.ZERO);
        head.addOrReplaceChild("visor_underlay",
                CubeListBuilder.create().texOffs(0, 24)
                        .addBox(-4.3F, -6.64F, -5.42F, 8.6F, 0.10F, 2.05F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        // Small fabric-covered top button and a restrained embroidered front badge.
        head.addOrReplaceChild("top_button",
                CubeListBuilder.create().texOffs(40, 18)
                        .addBox(-0.3F, -9.34F, -0.3F, 0.6F, 0.20F, 0.6F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("front_badge",
                CubeListBuilder.create().texOffs(44, 18)
                        .addBox(-0.65F, -8.25F, -3.99F, 1.3F, 0.65F, 0.12F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        // No oversized vanilla outer-head shell: the custom model contains only the cap.
        this.hat.visible = false;
    }
}
