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

/** Raised, seed-selected tailoring details that follow the civilian's animated torso. */
public final class NpcOutfitDetailLayer
        extends RenderLayer<HumanNpcEntity, PlayerModel<HumanNpcEntity>> {
    private final ModelPart formal;
    private final ModelPart casual;
    private final ModelPart hoodie;
    private final ModelPart workwear;
    private final ModelPart uniform;
    private final ModelPart outerwear;
    private final ModelPart outerwearRightArm;
    private final ModelPart outerwearLeftArm;

    public NpcOutfitDetailLayer(
            RenderLayerParent<HumanNpcEntity, PlayerModel<HumanNpcEntity>> parent,
            ModelPart root) {
        super(parent);
        this.formal = root.getChild("formal");
        this.casual = root.getChild("casual");
        this.hoodie = root.getChild("hoodie");
        this.workwear = root.getChild("workwear");
        this.uniform = root.getChild("uniform");
        this.outerwear = root.getChild("outerwear");
        this.outerwearRightArm = root.getChild("outerwear_right_arm");
        this.outerwearLeftArm = root.getChild("outerwear_left_arm");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();

        PartDefinition formal = mesh.getRoot().addOrReplaceChild(
                "formal", CubeListBuilder.create(), PartPose.ZERO);
        formal.addOrReplaceChild("lapel_left",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-1.20F, -2.75F, -0.18F, 2.40F, 5.50F, 0.36F,
                                new CubeDeformation(0.015F)),
                PartPose.offsetAndRotation(-2.08F, 3.10F, -2.12F, 0.0F, 0.0F, -0.22F));
        formal.addOrReplaceChild("lapel_right",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-1.20F, -2.75F, -0.18F, 2.40F, 5.50F, 0.36F,
                                new CubeDeformation(0.015F)),
                PartPose.offsetAndRotation(2.08F, 3.10F, -2.12F, 0.0F, 0.0F, 0.22F));
        formal.addOrReplaceChild("collar_left",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-2.05F, -0.12F, -2.30F, 2.12F, 1.18F, 0.30F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        formal.addOrReplaceChild("collar_right",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-0.07F, -0.12F, -2.30F, 2.12F, 1.18F, 0.30F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        formal.addOrReplaceChild("tie_knot",
                CubeListBuilder.create().texOffs(24, 21)
                        .addBox(-0.48F, 0.55F, -2.36F, 0.96F, 0.88F, 0.34F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        formal.addOrReplaceChild("tie_body",
                CubeListBuilder.create().texOffs(24, 23)
                        .addBox(-0.33F, 1.30F, -2.34F, 0.66F, 4.65F, 0.30F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        addButton(formal, "button_top", 1.75F);
        addButton(formal, "button_middle", 3.85F);
        addButton(formal, "button_lower", 5.95F);
        addPocket(formal, "welt_pocket_left", -3.30F, 4.10F);
        addPocket(formal, "welt_pocket_right", 1.30F, 4.10F);

        PartDefinition casual = mesh.getRoot().addOrReplaceChild(
                "casual", CubeListBuilder.create(), PartPose.ZERO);
        casual.addOrReplaceChild("zipper",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(-0.10F, 0.80F, -2.31F, 0.20F, 6.40F, 0.30F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        casual.addOrReplaceChild("zipper_pull",
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(-0.16F, 6.70F, -2.35F, 0.32F, 0.62F, 0.34F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        casual.addOrReplaceChild("stand_collar",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-2.85F, -0.12F, -2.22F, 5.70F, 1.12F, 0.32F,
                                new CubeDeformation(0.015F)),
                PartPose.ZERO);
        addPocket(casual, "patch_pocket_left", -3.30F, 3.25F);
        addPocket(casual, "patch_pocket_right", 1.30F, 3.25F);

        PartDefinition hoodie = mesh.getRoot().addOrReplaceChild(
                "hoodie", CubeListBuilder.create(), PartPose.ZERO);
        hoodie.addOrReplaceChild("hood_shell",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-2.92F, -1.45F, 1.62F, 5.84F, 2.95F, 0.82F,
                                new CubeDeformation(0.16F)),
                PartPose.ZERO);
        hoodie.addOrReplaceChild("hood_rim",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-2.45F, -0.10F, -2.25F, 4.90F, 0.70F, 0.36F,
                                new CubeDeformation(0.04F)),
                PartPose.ZERO);
        hoodie.addOrReplaceChild("kangaroo_pocket",
                CubeListBuilder.create().texOffs(20, 24)
                        .addBox(-2.52F, 6.05F, -2.27F, 5.04F, 2.20F, 0.34F,
                                new CubeDeformation(0.035F)),
                PartPose.ZERO);
        hoodie.addOrReplaceChild("drawstring_left",
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(-0.92F, 0.82F, -2.32F, 0.16F, 2.15F, 0.20F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        hoodie.addOrReplaceChild("drawstring_right",
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(0.76F, 0.82F, -2.32F, 0.16F, 2.15F, 0.20F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition workwear = mesh.getRoot().addOrReplaceChild(
                "workwear", CubeListBuilder.create(), PartPose.ZERO);
        addPocket(workwear, "utility_pocket_left", -3.30F, 3.05F);
        addPocket(workwear, "utility_pocket_right", 1.30F, 3.05F);
        workwear.addOrReplaceChild("left_shoulder_tab",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-3.90F, 0.10F, -2.18F, 2.00F, 0.56F, 0.34F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        workwear.addOrReplaceChild("right_shoulder_tab",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(1.90F, 0.10F, -2.18F, 2.00F, 0.56F, 0.34F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        workwear.addOrReplaceChild("radio_case",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(2.55F, 1.15F, -2.36F, 0.92F, 1.58F, 0.42F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        workwear.addOrReplaceChild("radio_antenna",
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(3.20F, 0.48F, -2.32F, 0.10F, 0.85F, 0.12F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        workwear.addOrReplaceChild("reflective_band_upper",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-3.90F, 5.45F, -2.22F, 7.80F, 0.34F, 0.28F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        workwear.addOrReplaceChild("reflective_band_lower",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-3.90F, 6.12F, -2.22F, 7.80F, 0.34F, 0.28F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition outerwear = mesh.getRoot().addOrReplaceChild(
                "outerwear", CubeListBuilder.create(), PartPose.ZERO);
        outerwear.addOrReplaceChild("coat_front_left",
                CubeListBuilder.create().texOffs(0, 40)
                        .addBox(-3.82F, 1.15F, -2.38F, 3.70F, 11.25F, 0.40F,
                                new CubeDeformation(0.035F)), PartPose.ZERO);
        outerwear.addOrReplaceChild("coat_front_right",
                CubeListBuilder.create().texOffs(16, 40)
                        .addBox(0.12F, 1.15F, -2.38F, 3.70F, 11.25F, 0.40F,
                                new CubeDeformation(0.035F)), PartPose.ZERO);
        outerwear.addOrReplaceChild("coat_lapel_left",
                CubeListBuilder.create().texOffs(32, 40)
                        .addBox(-2.58F, -0.15F, -2.52F, 1.85F, 4.15F, 0.22F,
                                new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.12F));
        outerwear.addOrReplaceChild("coat_lapel_right",
                CubeListBuilder.create().texOffs(40, 40)
                        .addBox(0.73F, -0.15F, -2.52F, 1.85F, 4.15F, 0.22F,
                                new CubeDeformation(0.025F)),
                PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.12F));
        for (int button = 0; button < 4; button++) {
            outerwear.addOrReplaceChild("coat_button_" + button,
                    CubeListBuilder.create().texOffs(28, 20)
                            .addBox(-0.10F, 3.15F + button * 1.68F, -2.60F,
                                    0.20F, 0.20F, 0.12F, CubeDeformation.NONE), PartPose.ZERO);
        }
        outerwear.addOrReplaceChild("coat_waist_belt",
                CubeListBuilder.create().texOffs(0, 56)
                        .addBox(-3.92F, 7.20F, -2.48F, 7.84F, 0.42F, 0.24F,
                                CubeDeformation.NONE), PartPose.ZERO);
        outerwear.addOrReplaceChild("coat_buckle",
                CubeListBuilder.create().texOffs(40, 56)
                        .addBox(-0.36F, 7.12F, -2.66F, 0.72F, 0.58F, 0.12F,
                                CubeDeformation.NONE), PartPose.ZERO);
        addPocket(outerwear, "coat_pocket_left", -3.35F, 5.05F);
        addPocket(outerwear, "coat_pocket_right", 1.35F, 5.05F);
        PartDefinition outerwearRightArm = mesh.getRoot().addOrReplaceChild(
                "outerwear_right_arm", CubeListBuilder.create(), PartPose.ZERO);
        outerwearRightArm.addOrReplaceChild("coat_cuff",
                CubeListBuilder.create().texOffs(44, 56)
                        .addBox(-2.04F, 7.70F, -2.20F, 4.08F, 1.00F, 0.34F,
                                new CubeDeformation(0.04F)), PartPose.ZERO);
        PartDefinition outerwearLeftArm = mesh.getRoot().addOrReplaceChild(
                "outerwear_left_arm", CubeListBuilder.create(), PartPose.ZERO);
        outerwearLeftArm.addOrReplaceChild("coat_cuff",
                CubeListBuilder.create().texOffs(44, 56)
                        .addBox(-2.04F, 7.70F, -2.20F, 4.08F, 1.00F, 0.34F,
                                new CubeDeformation(0.04F)), PartPose.ZERO);

        PartDefinition uniform = mesh.getRoot().addOrReplaceChild(
                "uniform", CubeListBuilder.create(), PartPose.ZERO);
        uniform.addOrReplaceChild("left_epaulette",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-3.82F, 0.05F, -2.16F, 2.08F, 0.62F, 0.34F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        uniform.addOrReplaceChild("right_epaulette",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(1.74F, 0.05F, -2.16F, 2.08F, 0.62F, 0.34F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        uniform.addOrReplaceChild("uniform_collar",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(-2.50F, -0.08F, -2.24F, 5.00F, 0.96F, 0.30F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        uniform.addOrReplaceChild("uniform_placket",
                CubeListBuilder.create().texOffs(24, 20)
                        .addBox(-0.14F, 0.80F, -2.26F, 0.28F, 6.55F, 0.28F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addButton(PartDefinition parent, String name, float y) {
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(28, 20)
                        .addBox(-0.10F, y, -2.38F, 0.20F, 0.20F, 0.12F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
    }

    private static void addPocket(PartDefinition parent, String name, float x, float y) {
        PartDefinition pocket = parent.addOrReplaceChild(name,
                CubeListBuilder.create(), PartPose.ZERO);
        pocket.addOrReplaceChild("pocket_body",
                CubeListBuilder.create().texOffs(20, 24)
                        .addBox(x, y, -2.25F, 2.00F, 2.05F, 0.34F,
                                new CubeDeformation(0.025F)),
                PartPose.ZERO);
        pocket.addOrReplaceChild("pocket_flap",
                CubeListBuilder.create().texOffs(20, 20)
                        .addBox(x - 0.06F, y - 0.22F, -2.30F, 2.12F, 0.48F, 0.38F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       HumanNpcEntity entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int outfit = Math.floorMod(entity.getAppearance().outfitVariant(), 64);
        boolean isPolice = entity.isPoliceOfficer();

        // RenderLayer instances are shared by all NPCs. Explicitly reset visibility each draw
        // so an elaborate outfit never leaks its parts onto the next resident.
        this.formal.visible = !isPolice && (outfit == 48 || outfit == 55);
        this.casual.visible = !isPolice
                && (outfit == 49 || outfit == 50 || outfit == 54 || outfit == 57 || outfit == 61 || outfit == 62);
        this.hoodie.visible = !isPolice
                && (outfit == 2 || outfit == 31 || outfit == 36 || outfit == 56);
        this.workwear.visible = !isPolice
                && (outfit == 23 || outfit == 52 || outfit == 53 || outfit == 58);
        this.uniform.visible = isPolice;
        this.outerwear.visible = !isPolice && (outfit == 60 || outfit == 63);
        this.outerwearRightArm.visible = this.outerwear.visible;
        this.outerwearLeftArm.visible = this.outerwear.visible;

        if (!this.formal.visible && !this.casual.visible && !this.hoodie.visible
                && !this.workwear.visible && !this.uniform.visible && !this.outerwear.visible) {
            return;
        }

        ModelPart body = getParentModel().body;
        this.formal.copyFrom(body);
        this.casual.copyFrom(body);
        this.hoodie.copyFrom(body);
        this.workwear.copyFrom(body);
        this.uniform.copyFrom(body);
        if (this.outerwear.visible) {
            this.outerwear.copyFrom(body);
            this.outerwearRightArm.copyFrom(getParentModel().rightArm);
            this.outerwearLeftArm.copyFrom(getParentModel().leftArm);
        }

        var vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getTexture(entity)));
        if (this.formal.visible) this.formal.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        if (this.casual.visible) this.casual.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        if (this.hoodie.visible) this.hoodie.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        if (this.workwear.visible) this.workwear.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        if (this.uniform.visible) this.uniform.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        if (this.outerwear.visible) {
            this.outerwear.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            this.outerwearRightArm.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            this.outerwearLeftArm.render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);
        }
    }
}
