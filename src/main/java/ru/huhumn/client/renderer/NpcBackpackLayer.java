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

/** Adds deterministic 3D backpacks and messenger bags to a minority of civilian residents. */
public final class NpcBackpackLayer extends RenderLayer<HumanNpcEntity, net.minecraft.client.model.PlayerModel<HumanNpcEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("huhumn", "textures/entity/npc_backpack.png");
    private static final String[] BACKPACK_PARTS = {
            "backpack", "front_pocket", "left_strap", "right_strap",
            "left_side_pocket", "right_side_pocket",
            "messenger_bag", "messenger_flap", "messenger_pocket",
            "crossbody_strap", "strap_slider"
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

        // Classic backpack: a compact shell, raised front pocket, shoulder straps and side pockets.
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

        // Shoulder straps are visible from the front and follow all torso animations.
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

        // Messenger satchel rides low on one side of the back rather than covering the whole torso.
        gear.addOrReplaceChild("messenger_bag",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(0.55F, 4.1F, 2.03F, 3.35F, 4.35F, 1.62F,
                                new CubeDeformation(0.06F)),
                PartPose.ZERO);
        gear.addOrReplaceChild("messenger_flap",
                CubeListBuilder.create().texOffs(20, 0)
                        .addBox(0.48F, 4.0F, 3.69F, 3.50F, 1.72F, 0.28F,
                                CubeDeformation.NONE),
                PartPose.ZERO);
        gear.addOrReplaceChild("messenger_pocket",
                CubeListBuilder.create().texOffs(20, 0)
                        .addBox(1.05F, 5.92F, 3.72F, 2.34F, 1.38F, 0.24F,
                                CubeDeformation.NONE),
                PartPose.ZERO);

        // A diagonal chest strap links the shoulder to the opposite-hip satchel.
        // Its rotation is local to the torso, so walking, flinching and knockdown stay aligned.
        gear.addOrReplaceChild("crossbody_strap",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-2.30F, 0.15F, -2.14F, 0.78F, 9.25F, 0.24F,
                                CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.40F));
        gear.addOrReplaceChild("strap_slider",
                CubeListBuilder.create().texOffs(36, 0)
                        .addBox(-0.54F, 3.65F, -2.28F, 1.18F, 0.92F, 0.24F,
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
        int accessory = appearance.bodyAccessoryVariant();
        if (entity.isPoliceOfficer() || (accessory != 1 && accessory != 2)) {
            return;
        }

        this.gear.copyFrom(getParentModel().body);
        if (accessory == 1) {
            setVisible("backpack", true);
            setVisible("front_pocket", true);
            setVisible("left_strap", true);
            setVisible("right_strap", true);
            setVisible("left_side_pocket", true);
            setVisible("right_side_pocket", true);
        } else {
            setVisible("messenger_bag", true);
            setVisible("messenger_flap", true);
            setVisible("messenger_pocket", true);
            setVisible("crossbody_strap", true);
            setVisible("strap_slider", true);
        }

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
