package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcAppearance;

/** Adds a small seed-selected 3D backpack to a minority of civilian residents. */
public final class NpcBackpackLayer extends RenderLayer<HumanNpcEntity, net.minecraft.client.model.PlayerModel<HumanNpcEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("huhumn", "textures/entity/npc_backpack.png");
    private static final String[] BACKPACK_PARTS = {
            "backpack", "front_pocket", "left_strap", "right_strap",
            "left_side_pocket", "right_side_pocket"
    };

    private final ModelPart gear;

    public NpcBackpackLayer(
            RenderLayerParent<HumanNpcEntity, net.minecraft.client.model.PlayerModel<HumanNpcEntity>> parent,
            ModelPart root) {
        super(parent);
        this.gear = root.getChild("gear");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition gear = mesh.getRoot().addOrReplaceChild(
                "gear", CubeListBuilder.create(), PartPose.ZERO);

        // The main shell sits just behind the vanilla torso. The outer pocket overlaps
        // the shell by a fraction of a pixel so there is no visible floating seam.
        gear.addOrReplaceChild("backpack",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.0F, 1.8F, 2.04F, 6.0F, 7.0F, 2.0F,
                                new CubeDeformation(0.06F)),
                PartPose.ZERO);
        gear.addOrReplaceChild("front_pocket",
                CubeListBuilder.create().texOffs(20, 0)
                        .addBox(-2.0F, 4.0F, 4.10F, 4.0F, 3.0F, 0.30F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        // Shoulder straps are visible from the front and follow the torso's walk,
        // recoil, sprint and knockdown transforms rather than floating independently.
        gear.addOrReplaceChild("left_strap",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-2.85F, 0.4F, -2.13F, 0.85F, 8.0F, 0.24F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        gear.addOrReplaceChild("right_strap",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(2.0F, 0.4F, -2.13F, 0.85F, 8.0F, 0.24F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        gear.addOrReplaceChild("left_side_pocket",
                CubeListBuilder.create().texOffs(36, 0)
                        .addBox(-3.55F, 4.0F, 2.45F, 0.62F, 2.6F, 1.25F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        gear.addOrReplaceChild("right_side_pocket",
                CubeListBuilder.create().texOffs(36, 0)
                        .addBox(2.93F, 4.0F, 2.45F, 0.62F, 2.6F, 1.25F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, HumanNpcEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        NpcAppearance appearance = NpcAppearance.fromSeed(entity.getAppearanceSeed());

        // ModelPart children are visible by default. Reset every optional part so no
        // accessory can leak onto an NPC that does not own it or onto police officers.
        for (String part : BACKPACK_PARTS) {
            setVisible(part, false);
        }
        if (entity.isPoliceOfficer() || appearance.bodyAccessoryVariant() != 1) {
            return;
        }

        this.gear.copyFrom(getParentModel().body);
        setVisible("backpack", true);
        setVisible("front_pocket", true);
        setVisible("left_strap", true);
        setVisible("right_strap", true);
        setVisible("left_side_pocket", true);
        setVisible("right_side_pocket", true);

        int palette = Math.floorMod(entity.getAppearanceSeed() ^ (entity.getAppearanceSeed() >>> 16), 8);
        float[][] tints = {
                {0.72F, 0.78F, 0.86F}, // slate blue
                {0.78F, 0.72F, 0.60F}, // canvas tan
                {0.58F, 0.70F, 0.56F}, // muted field green
                {0.78F, 0.58F, 0.54F}, // brick red
                {0.62F, 0.64F, 0.68F}, // charcoal
                {0.72F, 0.66F, 0.72F}, // muted plum
                {0.56F, 0.70F, 0.72F}, // dusty teal
                {0.80F, 0.78F, 0.68F}  // stone
        };
        float[] tint = tints[palette];
        this.gear.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                packedLight, OverlayTexture.NO_OVERLAY, tint[0], tint[1], tint[2], 1.0F);
    }

    private void setVisible(String part, boolean visible) {
        this.gear.getChild(part).visible = visible;
    }
}
