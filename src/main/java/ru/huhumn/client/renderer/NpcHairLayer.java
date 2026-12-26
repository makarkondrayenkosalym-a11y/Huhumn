package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import ru.huhumn.entity.HumanNpcEntity;

/** Adds lightweight, seed-selected 3D hair shapes on top of the generated skin. */
public final class NpcHairLayer extends RenderLayer<HumanNpcEntity, HumanoidModel<HumanNpcEntity>> {
    private final ModelPart hair;

    public NpcHairLayer(RenderLayerParent<HumanNpcEntity, HumanoidModel<HumanNpcEntity>> parent, ModelPart root) {
        super(parent);
        this.hair = root.getChild("hair");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition hair = mesh.getRoot().addOrReplaceChild("hair", CubeListBuilder.create(), PartPose.ZERO);

        hair.addOrReplaceChild("cap",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-4.5F, -8.45F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.18F)),
                PartPose.ZERO);
        hair.addOrReplaceChild("fringe_left",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-4.15F, -7.0F, -4.72F, 4.2F, 1.8F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("fringe_right",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-0.05F, -7.0F, -4.72F, 4.2F, 1.8F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("fringe_center",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-2.0F, -6.8F, -4.76F, 4.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("fringe_full",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-4.1F, -6.8F, -4.76F, 8.2F, 1.8F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("side_left",
                CubeListBuilder.create().texOffs(0, 8)
                        .addBox(-4.55F, -6.8F, -3.8F, 1.25F, 6.5F, 7.6F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("side_right",
                CubeListBuilder.create().texOffs(16, 8)
                        .addBox(3.3F, -6.8F, -3.8F, 1.25F, 6.5F, 7.6F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("back_long",
                CubeListBuilder.create().texOffs(24, 8)
                        .addBox(-4.0F, -6.0F, 3.25F, 8.0F, 6.0F, 1.25F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("mohawk",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-1.0F, -10.0F, -3.5F, 2.0F, 2.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, HumanNpcEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        this.hair.copyFrom(getParentModel().head);
        setVisible("cap", true);
        setVisible("fringe_left", false);
        setVisible("fringe_right", false);
        setVisible("fringe_center", false);
        setVisible("fringe_full", false);
        setVisible("side_left", false);
        setVisible("side_right", false);
        setVisible("back_long", false);
        setVisible("mohawk", false);

        switch (Math.floorMod(ru.huhumn.entity.NpcAppearance.fromSeed(entity.getAppearanceSeed()).hairStyle(), 12)) {
            case 1 -> setVisible("fringe_left", true);
            case 2 -> setVisible("fringe_right", true);
            case 3 -> { setVisible("fringe_full", true); setSides(true); setVisible("back_long", true); }
            case 5 -> setVisible("fringe_center", true);
            case 6 -> setVisible("fringe_full", true);
            case 7 -> { setVisible("fringe_left", true); setVisible("fringe_right", true); }
            case 8 -> { setSides(true); setVisible("back_long", true); }
            case 9 -> { setVisible("fringe_full", true); setSides(true); setVisible("back_long", true); }
            case 10 -> { setVisible("fringe_center", true); setVisible("mohawk", true); }
            case 11 -> { setVisible("fringe_full", true); setSides(true); }
            default -> { }
        }

        this.hair.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getTexture(entity))),
                packedLight, OverlayTexture.NO_OVERLAY);
    }

    private void setSides(boolean visible) {
        setVisible("side_left", visible);
        setVisible("side_right", visible);
    }

    private void setVisible(String part, boolean visible) {
        this.hair.getChild(part).visible = visible;
    }
}
