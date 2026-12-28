package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcAppearance;

/**
 * Gives rare residents a small amount of real 3D personal detail.
 * Material and colour are sampled from the identity-matched generated skin,
 * so the extra geometry stays consistent with the dossier portrait.
 */
public final class NpcBodyAccessoryLayer
        extends RenderLayer<HumanNpcEntity, PlayerModel<HumanNpcEntity>> {
    private final ModelPart accessories;
    private final ModelPart body;
    private final ModelPart lanyard;
    private final ModelPart necklace;
    private final ModelPart rightArm;
    private final ModelPart leftArm;

    public NpcBodyAccessoryLayer(
            RenderLayerParent<HumanNpcEntity, PlayerModel<HumanNpcEntity>> parent,
            ModelPart root) {
        super(parent);
        this.accessories = root.getChild("accessories");
        this.body = this.accessories.getChild("body");
        this.lanyard = this.body.getChild("lanyard");
        this.necklace = this.body.getChild("necklace");
        this.rightArm = this.accessories.getChild("right_arm");
        this.leftArm = this.accessories.getChild("left_arm");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild(
                "accessories", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition lanyard = body.addOrReplaceChild("lanyard",
                CubeListBuilder.create(), PartPose.ZERO);
        lanyard.addOrReplaceChild("lanyard_left",
                CubeListBuilder.create().texOffs(21, 20)
                        .addBox(-2.10F, 0.05F, -2.16F, 0.38F, 4.55F, 0.16F,
                                CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.24F));
        lanyard.addOrReplaceChild("lanyard_right",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(1.72F, 0.05F, -2.16F, 0.38F, 4.55F, 0.16F,
                                CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.24F));
        lanyard.addOrReplaceChild("id_badge",
                CubeListBuilder.create().texOffs(22, 25)
                        .addBox(-0.92F, 4.05F, -2.30F, 1.84F, 2.70F, 0.22F,
                                new CubeDeformation(0.025F)),
                PartPose.ZERO);
        lanyard.addOrReplaceChild("badge_clip",
                CubeListBuilder.create().texOffs(21, 20)
                        .addBox(-0.28F, 3.88F, -2.43F, 0.56F, 0.32F, 0.18F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition necklace = body.addOrReplaceChild("necklace",
                CubeListBuilder.create(), PartPose.ZERO);
        necklace.addOrReplaceChild("pendant_chain_left",
                CubeListBuilder.create().texOffs(21, 20)
                        .addBox(-1.28F, 0.38F, -2.14F, 0.17F, 3.22F, 0.14F,
                                CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.28F));
        necklace.addOrReplaceChild("pendant_chain_right",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(1.11F, 0.38F, -2.14F, 0.17F, 3.22F, 0.14F,
                                CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.28F));
        necklace.addOrReplaceChild("pendant_hanger",
                CubeListBuilder.create().texOffs(23, 22)
                        .addBox(-0.20F, 2.98F, -2.29F, 0.40F, 0.45F, 0.16F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        necklace.addOrReplaceChild("pendant_gem",
                CubeListBuilder.create().texOffs(23, 23)
                        .addBox(-0.48F, 3.30F, -2.39F, 0.96F, 1.10F, 0.22F,
                                new CubeDeformation(0.04F)),
                PartPose.ZERO);
        necklace.addOrReplaceChild("pendant_glint",
                CubeListBuilder.create().texOffs(24, 24)
                        .addBox(-0.23F, 3.46F, -2.54F, 0.20F, 0.34F, 0.06F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create(), PartPose.ZERO);
        addWatch(rightArm, 44, 27);
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create(), PartPose.ZERO);
        addWatch(leftArm, 36, 59);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addWatch(PartDefinition arm, int u, int v) {
        arm.addOrReplaceChild("watch_band",
                CubeListBuilder.create().texOffs(u, v)
                        .addBox(-1.78F, 7.42F, -2.08F, 3.56F, 0.82F, 4.16F,
                                new CubeDeformation(0.035F)),
                PartPose.ZERO);
        arm.addOrReplaceChild("watch_face",
                CubeListBuilder.create().texOffs(u + 1, v)
                        .addBox(-0.66F, 7.16F, -2.28F, 1.32F, 1.32F, 0.28F,
                                new CubeDeformation(0.035F)),
                PartPose.ZERO);
        arm.addOrReplaceChild("watch_dial",
                CubeListBuilder.create().texOffs(u + 1, v + 1)
                        .addBox(-0.43F, 7.37F, -2.39F, 0.86F, 0.88F, 0.08F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        arm.addOrReplaceChild("watch_crown",
                CubeListBuilder.create().texOffs(u + 3, v)
                        .addBox(0.68F, 7.54F, -2.16F, 0.18F, 0.34F, 0.25F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       HumanNpcEntity entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        NpcAppearance appearance = entity.getAppearance();
        int accessory = appearance.bodyAccessoryVariant();
        boolean showLanyard = !entity.isPoliceOfficer() && accessory == 3;
        boolean showWatch = !entity.isPoliceOfficer() && accessory == 4;
        boolean showNecklace = !entity.isPoliceOfficer() && accessory == 5;
        boolean rightWrist = (entity.getAppearanceSeed() & 1) == 0;

        // RenderLayer instances are shared by all civilians; reset every switchable part.
        this.body.visible = showLanyard || showNecklace;
        this.lanyard.visible = showLanyard;
        this.necklace.visible = showNecklace;
        this.rightArm.visible = showWatch && rightWrist;
        this.leftArm.visible = showWatch && !rightWrist;

        if (this.body.visible) {
            this.body.copyFrom(getParentModel().body);
        }
        if (this.rightArm.visible) {
            this.rightArm.copyFrom(getParentModel().rightArm);
        }
        if (this.leftArm.visible) {
            this.leftArm.copyFrom(getParentModel().leftArm);
        }

        if (showWatch || showLanyard || showNecklace) {
            this.accessories.render(poseStack,
                    buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getTexture(entity))),
                    packedLight, OverlayTexture.NO_OVERLAY);
        }
    }
}
