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
    private final ModelPart scarf;
    private final ModelPart necktie;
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
        this.scarf = this.body.getChild("scarf");
        this.necktie = this.body.getChild("necktie");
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

        PartDefinition scarf = body.addOrReplaceChild("scarf",
                CubeListBuilder.create(), PartPose.ZERO);
        scarf.addOrReplaceChild("scarf_wrap",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-2.34F, 0.14F, -2.34F, 4.68F, 0.88F, 0.50F,
                                new CubeDeformation(0.045F)), PartPose.ZERO);
        scarf.addOrReplaceChild("scarf_tail_left",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(-1.28F, 0.78F, -2.38F, 0.92F, 3.15F, 0.30F,
                                new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.07F));
        scarf.addOrReplaceChild("scarf_tail_right",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(0.36F, 0.88F, -2.39F, 0.92F, 2.85F, 0.30F,
                                new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.09F));

        PartDefinition necktie = body.addOrReplaceChild("necktie",
                CubeListBuilder.create(), PartPose.ZERO);
        necktie.addOrReplaceChild("tie_knot",
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(-0.47F, 0.55F, -2.40F, 0.94F, 0.86F, 0.30F,
                                CubeDeformation.NONE), PartPose.ZERO);
        necktie.addOrReplaceChild("tie_body",
                CubeListBuilder.create().texOffs(24, 23)
                        .addBox(-0.45F, 1.28F, -2.39F, 0.90F, 4.55F, 0.30F,
                                CubeDeformation.NONE), PartPose.ZERO);
        necktie.addOrReplaceChild("tie_clip",
                CubeListBuilder.create().texOffs(28, 24)
                        .addBox(-0.12F, 3.25F, -2.54F, 0.24F, 0.55F, 0.10F,
                                CubeDeformation.NONE), PartPose.ZERO);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create(), PartPose.ZERO);
        addWatch(rightArm, 44, 27);
        addBracelet(rightArm, 48, 27);
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create(), PartPose.ZERO);
        addWatch(leftArm, 36, 59);
        addBracelet(leftArm, 40, 59);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void setWristAccessoryVisibility(ModelPart arm, boolean watch, boolean bracelet) {
        arm.getChild("watch_band").visible = watch;
        arm.getChild("watch_face").visible = watch;
        arm.getChild("watch_dial").visible = watch;
        arm.getChild("watch_crown").visible = watch;
        arm.getChild("bracelet_band").visible = bracelet;
        arm.getChild("bracelet_charm").visible = bracelet;
    }

    private static void addBracelet(PartDefinition arm, int u, int v) {
        arm.addOrReplaceChild("bracelet_band",
                CubeListBuilder.create().texOffs(u, v)
                        .addBox(-1.94F, 7.60F, -2.11F, 3.88F, 0.62F, 4.22F,
                                new CubeDeformation(0.05F)), PartPose.ZERO);
        arm.addOrReplaceChild("bracelet_charm",
                CubeListBuilder.create().texOffs(u + 4, v)
                        .addBox(-0.28F, 7.52F, -2.28F, 0.56F, 0.48F, 0.18F,
                                CubeDeformation.NONE), PartPose.ZERO);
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
        boolean showScarf = !entity.isPoliceOfficer() && accessory == 6;
        boolean showTie = !entity.isPoliceOfficer() && accessory == 7;
        boolean showBracelet = !entity.isPoliceOfficer() && accessory == 8;
        boolean rightWrist = (entity.getAppearanceSeed() & 1) == 0;

        // RenderLayer instances are shared by all civilians; reset every switchable part.
        this.body.visible = showLanyard || showNecklace || showScarf || showTie;
        this.lanyard.visible = showLanyard;
        this.necklace.visible = showNecklace;
        this.scarf.visible = showScarf;
        this.necktie.visible = showTie;
        this.rightArm.visible = (showWatch || showBracelet) && rightWrist;
        this.leftArm.visible = (showWatch || showBracelet) && !rightWrist;

        if (this.body.visible) {
            this.body.copyFrom(getParentModel().body);
        }
        if (this.rightArm.visible) {
            this.rightArm.copyFrom(getParentModel().rightArm);
        }
        if (this.leftArm.visible) {
            this.leftArm.copyFrom(getParentModel().leftArm);
        }

        // RenderLayer parts are shared by all residents; reset both wrist variants on every draw.
        setWristAccessoryVisibility(this.rightArm, showWatch && rightWrist, showBracelet && rightWrist);
        setWristAccessoryVisibility(this.leftArm, showWatch && !rightWrist, showBracelet && !rightWrist);
        if (showWatch || showLanyard || showNecklace || showScarf || showTie || showBracelet) {
            this.accessories.render(poseStack,
                    buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getTexture(entity))),
                    packedLight, OverlayTexture.NO_OVERLAY);
        }
    }
}
