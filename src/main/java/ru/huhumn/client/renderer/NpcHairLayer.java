package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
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
public final class NpcHairLayer extends RenderLayer<HumanNpcEntity, PlayerModel<HumanNpcEntity>> {
    private static final String[] HEADWEAR_PARTS = {
            "baseball_bill", "snapback_bill", "flatcap_peak",
            "bucket_front", "bucket_back", "bucket_left", "bucket_right",
            "hardhat_front", "hardhat_back", "hardhat_left", "hardhat_right",
            "sunhat_front", "sunhat_back", "sunhat_left", "sunhat_right",
            "beanie_pompom", "headphones_left", "headphones_right"
    };

    private final ModelPart hair;
    private final ModelPart headwear;

    public NpcHairLayer(RenderLayerParent<HumanNpcEntity, PlayerModel<HumanNpcEntity>> parent, ModelPart root) {
        super(parent);
        this.hair = root.getChild("hair");
        this.headwear = root.getChild("headwear");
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
        // Side locks sample the hair-coloured top UV rather than the face's side UV.
        // This keeps the head skin-toned from profile angles.
        hair.addOrReplaceChild("side_left",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-4.48F, -6.0F, -3.0F, 0.72F, 4.2F, 1.1F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("side_right",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(3.76F, -6.0F, -3.0F, 0.72F, 4.2F, 1.1F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("back_long",
                CubeListBuilder.create().texOffs(24, 8)
                        .addBox(-0.7F, -4.4F, 3.82F, 1.4F, 4.1F, 0.75F, CubeDeformation.NONE),
                PartPose.ZERO);
        hair.addOrReplaceChild("mohawk",
                CubeListBuilder.create().texOffs(8, 0)
                        .addBox(-0.75F, -9.4F, -2.2F, 1.5F, 1.45F, 4.4F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition headwear = mesh.getRoot().addOrReplaceChild(
                "headwear", CubeListBuilder.create(), PartPose.ZERO);
        // Add-ons sit on the outer skin head layer. The crown and colour/pattern are
        // painted into the dedicated head-overlay UV by NpcSkinTexture.
        headwear.addOrReplaceChild("baseball_bill",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.45F, -7.05F, -5.05F, 8.9F, 0.62F, 2.35F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("snapback_bill",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.55F, -7.18F, -5.15F, 9.1F, 0.48F, 2.55F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("flatcap_peak",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.2F, -7.1F, -4.95F, 8.4F, 0.48F, 1.8F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bucket_front",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.7F, -6.75F, -5.0F, 9.4F, 0.58F, 1.15F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bucket_back",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.7F, -6.75F, 3.85F, 9.4F, 0.58F, 1.15F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bucket_left",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.0F, -6.75F, -3.85F, 1.15F, 0.58F, 7.7F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bucket_right",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(3.85F, -6.75F, -3.85F, 1.15F, 0.58F, 7.7F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("hardhat_front",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.7F, -7.0F, -5.05F, 9.4F, 0.52F, 1.45F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("hardhat_back",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.7F, -7.0F, 3.6F, 9.4F, 0.52F, 1.45F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("hardhat_left",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.05F, -7.0F, -3.6F, 1.45F, 0.52F, 7.2F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("hardhat_right",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(3.6F, -7.0F, -3.6F, 1.45F, 0.52F, 7.2F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("sunhat_front",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.8F, -6.8F, -5.1F, 9.6F, 0.48F, 1.4F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("sunhat_back",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.8F, -6.8F, 3.7F, 9.6F, 0.48F, 1.4F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("sunhat_left",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.1F, -6.8F, -3.7F, 1.4F, 0.48F, 7.4F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("sunhat_right",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(3.7F, -6.8F, -3.7F, 1.4F, 0.48F, 7.4F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("beanie_pompom",
                CubeListBuilder.create().texOffs(48, 0)
                        .addBox(-1.0F, -10.0F, -1.0F, 2.0F, 1.6F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("headphones_left",
                CubeListBuilder.create().texOffs(56, 8)
                        .addBox(-4.90F, -6.2F, -0.8F, 1.0F, 2.4F, 1.6F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("headphones_right",
                CubeListBuilder.create().texOffs(56, 8)
                        .addBox(3.90F, -6.2F, -0.8F, 1.0F, 2.4F, 1.6F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, HumanNpcEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ru.huhumn.entity.NpcAppearance appearance =
                ru.huhumn.entity.NpcAppearance.fromSeed(entity.getAppearanceSeed());
        int hairStyle = Math.floorMod(appearance.hairStyle(), 12);
        int headwearStyle = entity.isPoliceOfficer() ? 0 : appearance.headwearVariant();
        int outfitStyle = Math.floorMod(appearance.outfitVariant(), ru.huhumn.entity.NpcAppearance.OUTFIT_VARIANTS);
        boolean hood = !entity.isPoliceOfficer()
                && (outfitStyle == 2 || outfitStyle == 31 || outfitStyle == 36);
        boolean wearingHat = entity.isPoliceOfficer()
                || (headwearStyle >= 1 && headwearStyle <= 8 && !hood);

        this.hair.copyFrom(getParentModel().head);
        this.headwear.copyFrom(getParentModel().head);
        setVisible("cap", false);
        setVisible("fringe_left", false);
        setVisible("fringe_right", false);
        setVisible("fringe_center", false);
        setVisible("fringe_full", false);
        setVisible("side_left", false);
        setVisible("side_right", false);
        setVisible("back_long", false);
        setVisible("mohawk", false);

        switch (hairStyle) {
            case 1 -> setVisible("fringe_left", !wearingHat && !hood);
            case 2 -> setVisible("fringe_right", !wearingHat && !hood);
            case 3 -> { setVisible("fringe_full", !wearingHat && !hood); setSides(true); setVisible("back_long", true); }
            case 5 -> setVisible("fringe_center", !wearingHat && !hood);
            case 6 -> setVisible("fringe_full", !wearingHat && !hood);
            case 7 -> { setVisible("fringe_left", !wearingHat && !hood); setVisible("fringe_right", !wearingHat && !hood); }
            case 8 -> { setSides(true); setVisible("back_long", true); }
            case 9 -> { setVisible("fringe_full", !wearingHat && !hood); setSides(true); setVisible("back_long", true); }
            case 10 -> { setVisible("fringe_center", !wearingHat && !hood); setVisible("mohawk", !wearingHat && !hood); }
            case 11 -> { setVisible("fringe_full", !wearingHat && !hood); setSides(true); }
            default -> { }
        }

        this.hair.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getTexture(entity))),
                packedLight, OverlayTexture.NO_OVERLAY);

        // ModelPart children default to visible=true. Reset all optional accessories
        // before selecting one style, otherwise every brim/pad would be drawn together.
        for (String part : HEADWEAR_PARTS) {
            setHeadwearPart(part, false);
        }

        // These are actual 3D accessories on top of the player head, separate from hair
        // pixels and the normal outer skin layer. Most citizens do not wear headwear.
        setHeadwearPart("baseball_bill", wearingHat && headwearStyle == 1);
        setHeadwearPart("snapback_bill", wearingHat && headwearStyle == 2);
        setHeadwearPart("flatcap_peak", wearingHat && headwearStyle == 5);
        boolean bucket = wearingHat && headwearStyle == 4;
        for (String part : new String[]{"bucket_front","bucket_back","bucket_left","bucket_right"}) {
            setHeadwearPart(part, bucket);
        }
        boolean hardhat = wearingHat && headwearStyle == 7;
        for (String part : new String[]{"hardhat_front","hardhat_back","hardhat_left","hardhat_right"}) {
            setHeadwearPart(part, hardhat);
        }
        boolean sunhat = wearingHat && headwearStyle == 8;
        for (String part : new String[]{"sunhat_front","sunhat_back","sunhat_left","sunhat_right"}) {
            setHeadwearPart(part, sunhat);
        }
        setHeadwearPart("beanie_pompom", wearingHat && headwearStyle == 6);
        setHeadwearPart("headphones_left", headwearStyle == 13 && !hood);
        setHeadwearPart("headphones_right", headwearStyle == 13 && !hood);
        this.headwear.render(poseStack,
                buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getTexture(entity))),
                packedLight, OverlayTexture.NO_OVERLAY);
    }

    private void setSides(boolean visible) {
        setVisible("side_left", visible);
        setVisible("side_right", visible);
    }

    private void setVisible(String part, boolean visible) {
        this.hair.getChild(part).visible = visible;
    }

    private void setHeadwearPart(String part, boolean visible) {
        this.headwear.getChild(part).visible = visible;
    }
}
