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
            "beanie_pompom", "headphones_left", "headphones_right",
            "beret_crown", "beret_band", "beret_button",
            "fedora_crown", "fedora_band", "fedora_brim_front", "fedora_brim_back",
            "fedora_brim_left", "fedora_brim_right",
            "newsboy_crown", "newsboy_peak", "newsboy_button",
            "ushanka_crown", "ushanka_left_flap", "ushanka_right_flap",
            "ushanka_left_ear", "ushanka_right_ear",
            "cowboy_crown", "cowboy_band", "cowboy_brim_front", "cowboy_brim_back",
            "cowboy_brim_left", "cowboy_brim_right",
            "trucker_crown", "trucker_bill", "trucker_mesh_back",
            "cycling_shell", "cycling_brow", "cycling_vent_left", "cycling_vent_center", "cycling_vent_right",
            "dock_beanie_crown", "dock_beanie_cuff",
            "sports_visor_band", "sports_visor_bill",
            "chef_toque_crown", "chef_toque_band", "chef_toque_pleat_left", "chef_toque_pleat_right",
            "police_cap_crown", "police_cap_band", "police_cap_peak", "police_cap_badge",
            "gambler_crown", "gambler_band", "gambler_brim", "gambler_feather_stem", "gambler_feather_tip",
            "glasses_left_top", "glasses_left_bottom", "glasses_left_outer", "glasses_left_inner",
            "glasses_right_top", "glasses_right_bottom", "glasses_right_outer", "glasses_right_inner",
            "glasses_bridge", "glasses_temple_left", "glasses_temple_right", "earring_left", "earring_right",
            "trilby_crown", "trilby_band", "trilby_peak",
            "bowler_crown", "bowler_band", "bowler_brim_front", "bowler_brim_back",
            "bowler_brim_left", "bowler_brim_right"
    };

    private static final String[] PONYTAIL_PARTS = {
            "ponytail_knot", "ponytail_upper", "ponytail_middle", "ponytail_lower", "ponytail_tie"
    };
    private static final String[] BUN_PARTS = {"bun_core", "bun_wrap", "bun_pin_left", "bun_pin_right"};
    private static final String[] CURL_PARTS = {
            "afro_base", "afro_curl_front_left", "afro_curl_front_inner", "afro_curl_front_inner_right",
            "afro_curl_front_right", "afro_curl_side_left", "afro_curl_side_left_back",
            "afro_curl_side_right", "afro_curl_side_right_back"
    };
    private static final String[] BRAID_PARTS = {
            "braid_left_upper", "braid_left_middle", "braid_left_lower", "braid_right_upper",
            "braid_right_middle", "braid_right_lower", "braid_tie_left", "braid_tie_right"
    };
    private static final String[] BOB_PARTS = {"bob_back", "bob_left", "bob_right"};
    private static final String[] CROP_PARTS = {
            "spike_front_left", "spike_front_center", "spike_front_right",
            "spike_back_left", "spike_back_center", "spike_back_right"
    };

    private static final String[] EXTENDED_HAIR_PARTS = {
            "ponytail_knot", "ponytail_upper", "ponytail_middle", "ponytail_lower", "ponytail_tie", "bun_core", "bun_wrap", "bun_pin_left", "bun_pin_right", "afro_base", "afro_curl_front_left", "afro_curl_front_inner", "afro_curl_front_inner_right", "afro_curl_front_right", "afro_curl_side_left", "afro_curl_side_left_back", "afro_curl_side_right", "afro_curl_side_right_back", "braid_left_upper", "braid_left_middle", "braid_left_lower", "braid_right_upper", "braid_right_middle", "braid_right_lower", "braid_tie_left", "braid_tie_right", "bob_back", "bob_left", "bob_right", "spike_front_left", "spike_front_center", "spike_front_right", "spike_back_left", "spike_back_center", "spike_back_right"
    };

    private final ModelPart hair;
    private final ModelPart headwear;

    public NpcHairLayer(RenderLayerParent<HumanNpcEntity, PlayerModel<HumanNpcEntity>> parent,
                        ModelPart hairRoot, ModelPart headwearRoot) {
        super(parent);
        this.hair = hairRoot.getChild("hair");
        this.headwear = headwearRoot.getChild("headwear");
    }

    public static LayerDefinition createHairLayer() {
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


        // High ponytail with a gathered tie and tapered hanging sections.
        hair.addOrReplaceChild("ponytail_knot",CubeListBuilder.create().texOffs(8,0).addBox(-1.05F,-4.65F,3.35F,2.1F,1.55F,1.35F,new CubeDeformation(0.10F)),PartPose.ZERO);
        hair.addOrReplaceChild("ponytail_upper",CubeListBuilder.create().texOffs(8,0).addBox(-0.88F,-3.55F,4.05F,1.76F,2.05F,1.18F,new CubeDeformation(0.08F)),PartPose.ZERO);
        hair.addOrReplaceChild("ponytail_middle",CubeListBuilder.create().texOffs(8,0).addBox(-0.72F,-1.72F,4.22F,1.44F,2.10F,1.02F,new CubeDeformation(0.08F)),PartPose.ZERO);
        hair.addOrReplaceChild("ponytail_lower",CubeListBuilder.create().texOffs(8,0).addBox(-0.55F,0.18F,4.32F,1.10F,1.75F,0.88F,new CubeDeformation(0.08F)),PartPose.ZERO);
        hair.addOrReplaceChild("ponytail_tie",CubeListBuilder.create().texOffs(8,0).addBox(-1.12F,-3.90F,4.08F,2.24F,0.38F,0.22F,CubeDeformation.NONE),PartPose.ZERO);

        // Low bun with a wrapped edge and pins.
        hair.addOrReplaceChild("bun_core",CubeListBuilder.create().texOffs(8,0).addBox(-1.72F,-6.05F,3.28F,3.44F,2.72F,2.22F,new CubeDeformation(0.30F)),PartPose.ZERO);
        hair.addOrReplaceChild("bun_wrap",CubeListBuilder.create().texOffs(8,0).addBox(-1.82F,-5.46F,4.74F,3.64F,0.48F,0.30F,new CubeDeformation(0.08F)),PartPose.ZERO);
        hair.addOrReplaceChild("bun_pin_left",CubeListBuilder.create().texOffs(8,0).addBox(-1.48F,-6.12F,5.18F,0.34F,0.86F,0.18F,CubeDeformation.NONE),PartPose.ZERO);
        hair.addOrReplaceChild("bun_pin_right",CubeListBuilder.create().texOffs(8,0).addBox(1.14F,-6.12F,5.18F,0.34F,0.86F,0.18F,CubeDeformation.NONE),PartPose.ZERO);

        // Rounded curls with separated front and side clusters.
        hair.addOrReplaceChild("afro_base",CubeListBuilder.create().texOffs(8,0).addBox(-4.18F,-8.62F,-4.10F,8.36F,3.42F,8.20F,new CubeDeformation(0.44F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_front_left",CubeListBuilder.create().texOffs(8,0).addBox(-3.42F,-7.22F,-4.72F,1.55F,1.30F,1.05F,new CubeDeformation(0.26F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_front_inner",CubeListBuilder.create().texOffs(8,0).addBox(-1.66F,-7.62F,-4.86F,1.48F,1.40F,0.98F,new CubeDeformation(0.24F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_front_inner_right",CubeListBuilder.create().texOffs(8,0).addBox(0.18F,-7.62F,-4.86F,1.48F,1.40F,0.98F,new CubeDeformation(0.24F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_front_right",CubeListBuilder.create().texOffs(8,0).addBox(1.92F,-7.22F,-4.72F,1.55F,1.30F,1.05F,new CubeDeformation(0.26F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_side_left",CubeListBuilder.create().texOffs(8,0).addBox(-4.72F,-6.62F,-2.35F,1.08F,1.42F,1.75F,new CubeDeformation(0.22F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_side_left_back",CubeListBuilder.create().texOffs(8,0).addBox(-4.72F,-6.62F,0.55F,1.08F,1.42F,1.75F,new CubeDeformation(0.22F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_side_right",CubeListBuilder.create().texOffs(8,0).addBox(3.64F,-6.62F,-2.35F,1.08F,1.42F,1.75F,new CubeDeformation(0.22F)),PartPose.ZERO);
        hair.addOrReplaceChild("afro_curl_side_right_back",CubeListBuilder.create().texOffs(8,0).addBox(3.64F,-6.62F,0.55F,1.08F,1.42F,1.75F,new CubeDeformation(0.22F)),PartPose.ZERO);

        // Twin braids made of alternating overlapping sections.
        hair.addOrReplaceChild("braid_left_upper",CubeListBuilder.create().texOffs(8,0).addBox(-4.58F,-5.12F,-0.62F,1.22F,1.72F,1.18F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("braid_left_middle",CubeListBuilder.create().texOffs(8,0).addBox(-4.26F,-3.52F,-0.28F,1.22F,1.72F,1.18F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("braid_left_lower",CubeListBuilder.create().texOffs(8,0).addBox(-4.58F,-1.92F,-0.62F,1.22F,1.72F,1.18F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("braid_right_upper",CubeListBuilder.create().texOffs(8,0).addBox(3.36F,-5.12F,-0.62F,1.22F,1.72F,1.18F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("braid_right_middle",CubeListBuilder.create().texOffs(8,0).addBox(3.68F,-3.52F,-0.28F,1.22F,1.72F,1.18F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("braid_right_lower",CubeListBuilder.create().texOffs(8,0).addBox(3.36F,-1.92F,-0.62F,1.22F,1.72F,1.18F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("braid_tie_left",CubeListBuilder.create().texOffs(8,0).addBox(-4.46F,-0.38F,-0.46F,0.98F,0.44F,1.02F,CubeDeformation.NONE),PartPose.ZERO);
        hair.addOrReplaceChild("braid_tie_right",CubeListBuilder.create().texOffs(8,0).addBox(3.48F,-0.38F,-0.46F,0.98F,0.44F,1.02F,CubeDeformation.NONE),PartPose.ZERO);

        // Long bob: rear curtain and cheek-side locks.
        hair.addOrReplaceChild("bob_back",CubeListBuilder.create().texOffs(8,0).addBox(-4.12F,-4.78F,3.72F,8.24F,4.55F,1.20F,new CubeDeformation(0.12F)),PartPose.ZERO);
        hair.addOrReplaceChild("bob_left",CubeListBuilder.create().texOffs(8,0).addBox(-4.78F,-4.72F,-1.38F,1.14F,4.62F,4.35F,new CubeDeformation(0.10F)),PartPose.ZERO);
        hair.addOrReplaceChild("bob_right",CubeListBuilder.create().texOffs(8,0).addBox(3.64F,-4.72F,-1.38F,1.14F,4.62F,4.35F,new CubeDeformation(0.10F)),PartPose.ZERO);

        // Textured short crop: six individually angled tufts.
        hair.addOrReplaceChild("spike_front_left",CubeListBuilder.create().texOffs(8,0).addBox(-3.18F,-8.82F,-3.60F,1.42F,1.65F,1.58F,new CubeDeformation(0.12F)),PartPose.offsetAndRotation(0,0,0,-0.08F,0,-0.18F));
        hair.addOrReplaceChild("spike_front_center",CubeListBuilder.create().texOffs(8,0).addBox(-0.70F,-9.08F,-3.72F,1.40F,1.92F,1.75F,new CubeDeformation(0.10F)),PartPose.ZERO);
        hair.addOrReplaceChild("spike_front_right",CubeListBuilder.create().texOffs(8,0).addBox(1.76F,-8.82F,-3.60F,1.42F,1.65F,1.58F,new CubeDeformation(0.12F)),PartPose.offsetAndRotation(0,0,0,0.08F,0,0.18F));
        hair.addOrReplaceChild("spike_back_left",CubeListBuilder.create().texOffs(8,0).addBox(-3.16F,-8.54F,1.48F,1.42F,1.42F,1.60F,new CubeDeformation(0.12F)),PartPose.offsetAndRotation(0,0,0,0.10F,0,-0.16F));
        hair.addOrReplaceChild("spike_back_center",CubeListBuilder.create().texOffs(8,0).addBox(-0.70F,-8.78F,1.55F,1.40F,1.65F,1.55F,new CubeDeformation(0.10F)),PartPose.ZERO);
        hair.addOrReplaceChild("spike_back_right",CubeListBuilder.create().texOffs(8,0).addBox(1.74F,-8.54F,1.48F,1.42F,1.42F,1.60F,new CubeDeformation(0.12F)),PartPose.offsetAndRotation(0,0,0,-0.10F,0,0.16F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createHeadwearLayer() {
        MeshDefinition mesh = new MeshDefinition();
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

        // Beret: low, softly sloped crown, stitched band and side button.
        headwear.addOrReplaceChild("beret_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.45F, -8.28F, -4.45F, 8.9F, 1.95F, 8.9F, new CubeDeformation(0.22F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("beret_band",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.32F, -7.12F, -4.32F, 8.64F, 0.44F, 8.64F, new CubeDeformation(0.07F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("beret_button",
                CubeListBuilder.create().texOffs(44, 1)
                        .addBox(-0.4F, -8.52F, -0.4F, 0.8F, 0.38F, 0.8F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Fedora: pinched crown with a full wraparound brim and ribbon.
        headwear.addOrReplaceChild("fedora_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-3.2F, -9.58F, -3.2F, 6.4F, 2.75F, 6.4F, new CubeDeformation(0.08F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("fedora_band",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-3.27F, -7.25F, -3.27F, 6.54F, 0.42F, 6.54F, new CubeDeformation(0.04F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("fedora_brim_front",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.0F, -7.0F, -5.15F, 10.0F, 0.42F, 1.45F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("fedora_brim_back",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.0F, -7.0F, 3.70F, 10.0F, 0.42F, 1.45F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("fedora_brim_left",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.15F, -7.0F, -3.70F, 1.45F, 0.42F, 7.40F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("fedora_brim_right",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(3.70F, -7.0F, -3.70F, 1.45F, 0.42F, 7.40F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Newsboy cap: rounded eight-panel crown and a short front peak.
        headwear.addOrReplaceChild("newsboy_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.38F, -8.52F, -4.38F, 8.76F, 2.10F, 8.76F, new CubeDeformation(0.18F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("newsboy_peak",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.1F, -7.0F, -5.05F, 8.2F, 0.38F, 1.65F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("newsboy_button",
                CubeListBuilder.create().texOffs(44, 1)
                        .addBox(-0.42F, -8.73F, -0.42F, 0.84F, 0.32F, 0.84F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Ushanka: padded crown plus two long, visible ear flaps and end tabs.
        headwear.addOrReplaceChild("ushanka_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.28F, -8.36F, -4.28F, 8.56F, 2.16F, 8.56F, new CubeDeformation(0.12F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("ushanka_left_flap",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.55F, -6.72F, -3.65F, 1.35F, 2.70F, 7.3F, new CubeDeformation(0.05F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("ushanka_right_flap",
                CubeListBuilder.create().texOffs(48, 8)
                        .addBox(3.20F, -6.72F, -3.65F, 1.35F, 2.70F, 7.3F, new CubeDeformation(0.05F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("ushanka_left_ear",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.35F, -4.3F, -4.65F, 1.0F, 0.9F, 0.5F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("ushanka_right_ear",
                CubeListBuilder.create().texOffs(48, 8)
                        .addBox(3.35F, -4.3F, -4.65F, 1.0F, 0.9F, 0.5F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Cowboy hat: high crown, contrasting band and wide four-sided brim.
        headwear.addOrReplaceChild("cowboy_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-3.22F, -9.38F, -3.2F, 6.44F, 2.48F, 6.4F, new CubeDeformation(0.08F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cowboy_band",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-3.28F, -7.42F, -3.28F, 6.56F, 0.38F, 6.56F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cowboy_brim_front",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.25F, -7.05F, -5.18F, 10.5F, 0.38F, 1.65F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cowboy_brim_back",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.25F, -7.05F, 3.53F, 10.5F, 0.38F, 1.65F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cowboy_brim_left",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-5.18F, -7.55F, -3.55F, 1.65F, 0.8F, 7.1F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cowboy_brim_right",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(3.53F, -7.55F, -3.55F, 1.65F, 0.8F, 7.1F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Trucker cap: solid front crown, mesh rear and long curved bill.
        headwear.addOrReplaceChild("trucker_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.35F, -8.32F, -4.35F, 8.7F, 2.12F, 8.7F, new CubeDeformation(0.12F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("trucker_bill",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.55F, -7.05F, -5.15F, 9.1F, 0.42F, 2.35F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("trucker_mesh_back",
                CubeListBuilder.create().texOffs(56, 8)
                        .addBox(-4.0F, -7.7F, 3.75F, 8.0F, 1.0F, 0.6F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Cycling helmet: aerodynamic shell, brow lip and three ventilation channels.
        headwear.addOrReplaceChild("cycling_shell",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.25F, -8.68F, -4.62F, 8.5F, 2.48F, 9.24F, new CubeDeformation(0.30F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cycling_brow",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.0F, -7.05F, -4.96F, 8.0F, 0.36F, 0.85F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cycling_vent_left",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-2.6F, -8.78F, -1.35F, 0.75F, 0.18F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cycling_vent_center",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-0.38F, -8.78F, -1.55F, 0.76F, 0.18F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("cycling_vent_right",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(1.85F, -8.78F, -1.35F, 0.75F, 0.18F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Short dockworker beanie with a clearly modelled folded cuff.
        headwear.addOrReplaceChild("dock_beanie_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.25F, -8.18F, -4.25F, 8.5F, 2.0F, 8.5F, new CubeDeformation(0.08F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("dock_beanie_cuff",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.48F, -7.10F, -4.48F, 8.96F, 0.82F, 8.96F, new CubeDeformation(0.06F)),
                PartPose.ZERO);

        // Sports visor: separate sweatband and extended shade.
        headwear.addOrReplaceChild("sports_visor_band",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-4.35F, -7.28F, -4.35F, 8.7F, 0.82F, 8.7F, new CubeDeformation(0.05F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("sports_visor_bill",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.75F, -6.74F, -5.30F, 9.5F, 0.35F, 2.7F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Chef toque: pleated tall crown, firm sweatband and two raised pleats.
        headwear.addOrReplaceChild("chef_toque_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-3.75F, -10.58F, -3.75F, 7.5F, 3.65F, 7.5F, new CubeDeformation(0.24F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("chef_toque_band",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-3.95F, -7.15F, -3.95F, 7.9F, 0.56F, 7.9F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("chef_toque_pleat_left",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-2.45F, -10.15F, -3.88F, 0.42F, 2.65F, 0.25F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("chef_toque_pleat_right",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(2.03F, -10.15F, -3.88F, 0.42F, 2.65F, 0.25F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Police/OVD peaked cap: structured crown, service band, short visor and cockade.
        headwear.addOrReplaceChild("police_cap_crown",
                CubeListBuilder.create().texOffs(40, 0)
                        .addBox(-4.22F, -8.34F, -4.22F, 8.44F, 1.9F, 8.44F, new CubeDeformation(0.10F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("police_cap_band",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-4.38F, -7.15F, -4.38F, 8.76F, 0.62F, 8.76F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("police_cap_peak",
                CubeListBuilder.create().texOffs(32, 8)
                        .addBox(-4.55F, -6.72F, -5.12F, 9.1F, 0.38F, 1.82F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("police_cap_badge",
                CubeListBuilder.create().texOffs(40, 8)
                        .addBox(-0.58F, -7.84F, -4.61F, 1.16F, 0.9F, 0.28F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Gambler's wide-brim hat: tapered crown, ribbon, four-part brim and feather.
        headwear.addOrReplaceChild("gambler_crown",
                CubeListBuilder.create().texOffs(80, 0)
                        .addBox(-3.7F, -8.62F, -3.7F, 7.4F, 2.25F, 7.4F,
                                new CubeDeformation(0.08F)), PartPose.ZERO);
        headwear.addOrReplaceChild("gambler_band",
                CubeListBuilder.create().texOffs(80, 48)
                        .addBox(-3.82F, -7.15F, -3.82F, 7.64F, 0.56F, 7.64F,
                                CubeDeformation.NONE), PartPose.ZERO);
        headwear.addOrReplaceChild("gambler_brim",
                CubeListBuilder.create().texOffs(80, 72)
                        .addBox(-5.12F, -6.92F, -5.12F, 10.24F, 0.30F, 10.24F,
                                new CubeDeformation(0.04F)), PartPose.ZERO);
        headwear.addOrReplaceChild("gambler_feather_stem",
                CubeListBuilder.create().texOffs(112, 48)
                        .addBox(-0.25F, -9.45F, 0.50F, 0.24F, 1.45F, 0.28F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0, 0, 0, 0.0F, 0.0F, -0.22F));
        headwear.addOrReplaceChild("gambler_feather_tip",
                CubeListBuilder.create().texOffs(112, 56)
                        .addBox(-0.10F, -10.14F, 0.45F, 0.72F, 0.90F, 0.30F,
                                new CubeDeformation(0.04F)),
                PartPose.offsetAndRotation(0, 0, 0, 0.0F, 0.0F, -0.25F));

        // Thin real geometry for eyeglass rims; lens tint remains on the face overlay.
        headwear.addOrReplaceChild("glasses_left_top", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-3.55F,-5.05F,-4.30F,3.05F,0.20F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_left_bottom", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-3.55F,-3.55F,-4.30F,3.05F,0.20F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_left_outer", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-3.55F,-4.88F,-4.30F,0.20F,1.50F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_left_inner", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-0.70F,-4.88F,-4.30F,0.20F,1.50F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_right_top", CubeListBuilder.create().texOffs(112, 0)
                .addBox(0.50F,-5.05F,-4.30F,3.05F,0.20F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_right_bottom", CubeListBuilder.create().texOffs(112, 0)
                .addBox(0.50F,-3.55F,-4.30F,3.05F,0.20F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_right_outer", CubeListBuilder.create().texOffs(112, 0)
                .addBox(3.35F,-4.88F,-4.30F,0.20F,1.50F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_right_inner", CubeListBuilder.create().texOffs(112, 0)
                .addBox(0.50F,-4.88F,-4.30F,0.20F,1.50F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_bridge", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-0.35F,-4.82F,-4.30F,0.70F,0.18F,0.16F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_temple_left", CubeListBuilder.create().texOffs(112, 0)
                .addBox(-4.15F,-4.84F,-3.95F,0.18F,0.20F,4.65F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("glasses_temple_right", CubeListBuilder.create().texOffs(112, 0)
                .addBox(3.97F,-4.84F,-3.95F,0.18F,0.20F,4.65F,CubeDeformation.NONE),PartPose.ZERO);

        headwear.addOrReplaceChild("earring_left", CubeListBuilder.create().texOffs(112, 16)
                .addBox(-4.22F,-2.35F,-0.48F,0.30F,0.48F,0.32F,CubeDeformation.NONE),PartPose.ZERO);
        headwear.addOrReplaceChild("earring_right", CubeListBuilder.create().texOffs(112, 16)
                .addBox(3.92F,-2.35F,-0.48F,0.30F,0.48F,0.32F,CubeDeformation.NONE),PartPose.ZERO);

        // Trilby: compact pinched crown with a short, sharply defined front brim.
        headwear.addOrReplaceChild("trilby_crown",
                CubeListBuilder.create().texOffs(80, 64)
                        .addBox(-3.5F, -8.45F, -3.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.12F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("trilby_band",
                CubeListBuilder.create().texOffs(96, 64)
                        .addBox(-3.62F, -7.0F, -3.62F, 7.24F, 0.45F, 7.24F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("trilby_peak",
                CubeListBuilder.create().texOffs(80, 88)
                        .addBox(-4.0F, -6.88F, -5.12F, 8.0F, 0.26F, 1.62F, new CubeDeformation(0.03F)),
                PartPose.ZERO);

        // Bowler: softly rounded crown with a compact four-panel brim.
        headwear.addOrReplaceChild("bowler_crown",
                CubeListBuilder.create().texOffs(80, 96)
                        .addBox(-4.0F, -8.55F, -4.0F, 8.0F, 2.05F, 8.0F, new CubeDeformation(0.72F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bowler_band",
                CubeListBuilder.create().texOffs(96, 96)
                        .addBox(-3.88F, -7.08F, -3.88F, 7.76F, 0.44F, 7.76F, CubeDeformation.NONE),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bowler_brim_front",
                CubeListBuilder.create().texOffs(80, 104)
                        .addBox(-4.65F, -6.92F, -5.52F, 9.3F, 0.24F, 1.9F, new CubeDeformation(0.03F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bowler_brim_back",
                CubeListBuilder.create().texOffs(80, 104)
                        .addBox(-4.65F, -6.92F, 3.62F, 9.3F, 0.24F, 1.9F, new CubeDeformation(0.03F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bowler_brim_left",
                CubeListBuilder.create().texOffs(104, 104)
                        .addBox(-5.52F, -6.92F, -3.62F, 1.9F, 0.24F, 7.24F, new CubeDeformation(0.03F)),
                PartPose.ZERO);
        headwear.addOrReplaceChild("bowler_brim_right",
                CubeListBuilder.create().texOffs(104, 104)
                        .addBox(3.62F, -6.92F, -3.62F, 1.9F, 0.24F, 7.24F, new CubeDeformation(0.03F)),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, HumanNpcEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ru.huhumn.entity.NpcAppearance appearance = entity.getAppearance();
        int hairStyle = Math.floorMod(appearance.hairStyle(), ru.huhumn.entity.NpcAppearance.HAIR_STYLES);
        // Police use their own OVD peaked cap; civilians use only their seed-selected look.
        int headwearStyle = entity.isPoliceOfficer() ? 24 : appearance.headwearVariant();
        int outfitStyle = Math.floorMod(appearance.outfitVariant(), ru.huhumn.entity.NpcAppearance.OUTFIT_VARIANTS);
        boolean hood = !entity.isPoliceOfficer()
                && (outfitStyle == 2 || outfitStyle == 31 || outfitStyle == 36 || outfitStyle == 56);
        boolean wearingHat = !hood && ((headwearStyle >= 1 && headwearStyle <= 8)
                || (headwearStyle >= 14 && headwearStyle <= 27));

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
        for (String part : EXTENDED_HAIR_PARTS) setHairPart(part, false);

        switch (hairStyle) {
            case 1 -> setVisible("fringe_left", !wearingHat && !hood);
            case 2 -> setVisible("fringe_right", !wearingHat && !hood);
            case 3 -> { setVisible("fringe_full", !wearingHat && !hood); setSides(!hood); setVisible("back_long", !hood); }
            case 5 -> setVisible("fringe_center", !wearingHat && !hood);
            case 6 -> setVisible("fringe_full", !wearingHat && !hood);
            case 7 -> { setVisible("fringe_left", !wearingHat && !hood); setVisible("fringe_right", !wearingHat && !hood); }
            case 8 -> { setSides(!hood); setVisible("back_long", !hood); }
            case 9 -> { setVisible("fringe_full", !wearingHat && !hood); setSides(!hood); setVisible("back_long", !hood); }
            case 10 -> { setVisible("fringe_center", !wearingHat && !hood); setVisible("mohawk", !wearingHat && !hood); }
            case 11 -> { setVisible("fringe_full", !wearingHat && !hood); setSides(!hood); }
            case 12 -> {
                setVisible("fringe_left", !wearingHat && !hood);
                setSides(!hood && !wearingHat);
                for (String part : PONYTAIL_PARTS) {
                    setHairPart(part, !hood && headwearStyle != 23);
                }
            }
            case 13 -> {
                setVisible("fringe_center", !wearingHat && !hood);
                setSides(!hood && !wearingHat);
                for (String part : BUN_PARTS) {
                    setHairPart(part, !wearingHat && !hood);
                }
            }
            case 14 -> {
                boolean curlsVisible = !wearingHat && !hood;
                for (String part : CURL_PARTS) setHairPart(part,curlsVisible);
            }
            case 15 -> {
                setVisible("fringe_center", !wearingHat && !hood);
                setSides(!hood && !wearingHat);
                for (String part : BRAID_PARTS) setHairPart(part,!hood);
            }
            case 16 -> {
                setVisible("fringe_left", !wearingHat && !hood);
                boolean bobVisible = !hood && !wearingHat;
                setSides(bobVisible);
                for (String part : BOB_PARTS) setHairPart(part,bobVisible);
            }
            case 17 -> {
                setVisible("fringe_full", !wearingHat && !hood);
                boolean cropVisible = !wearingHat && !hood;
                for (String part : CROP_PARTS) setHairPart(part,cropVisible);
            }
            default -> { }
        }

        this.hair.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getHairTexture(entity))),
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

        boolean beret = wearingHat && headwearStyle == 14;
        for (String part : new String[]{"beret_crown","beret_band","beret_button"}) setHeadwearPart(part, beret);
        boolean fedora = wearingHat && headwearStyle == 15;
        for (String part : new String[]{"fedora_crown","fedora_band","fedora_brim_front","fedora_brim_back","fedora_brim_left","fedora_brim_right"}) setHeadwearPart(part, fedora);
        boolean newsboy = wearingHat && headwearStyle == 16;
        for (String part : new String[]{"newsboy_crown","newsboy_peak","newsboy_button"}) setHeadwearPart(part, newsboy);
        boolean ushanka = wearingHat && headwearStyle == 17;
        for (String part : new String[]{"ushanka_crown","ushanka_left_flap","ushanka_right_flap","ushanka_left_ear","ushanka_right_ear"}) setHeadwearPart(part, ushanka);
        boolean cowboy = wearingHat && headwearStyle == 18;
        for (String part : new String[]{"cowboy_crown","cowboy_band","cowboy_brim_front","cowboy_brim_back","cowboy_brim_left","cowboy_brim_right"}) setHeadwearPart(part, cowboy);
        boolean trucker = wearingHat && headwearStyle == 19;
        for (String part : new String[]{"trucker_crown","trucker_bill","trucker_mesh_back"}) setHeadwearPart(part, trucker);
        boolean cycling = wearingHat && headwearStyle == 20;
        for (String part : new String[]{"cycling_shell","cycling_brow","cycling_vent_left","cycling_vent_center","cycling_vent_right"}) setHeadwearPart(part, cycling);
        boolean dockBeanie = wearingHat && headwearStyle == 21;
        for (String part : new String[]{"dock_beanie_crown","dock_beanie_cuff"}) setHeadwearPart(part, dockBeanie);
        boolean sportsVisor = wearingHat && headwearStyle == 22;
        for (String part : new String[]{"sports_visor_band","sports_visor_bill"}) setHeadwearPart(part, sportsVisor);
        boolean chefToque = wearingHat && headwearStyle == 23;
        for (String part : new String[]{"chef_toque_crown","chef_toque_band","chef_toque_pleat_left","chef_toque_pleat_right"}) setHeadwearPart(part, chefToque);
        boolean gamblerHat = wearingHat && headwearStyle == 25;
        for (String part : new String[]{"gambler_crown","gambler_band","gambler_brim",
                "gambler_feather_stem","gambler_feather_tip"}) setHeadwearPart(part, gamblerHat);

        boolean glasses = !hood && (headwearStyle == 9 || headwearStyle == 10
                || appearance.faceVariant() == 5);
        for (String part : new String[]{"glasses_left_top","glasses_left_bottom","glasses_left_outer","glasses_left_inner",
                "glasses_right_top","glasses_right_bottom","glasses_right_outer","glasses_right_inner",
                "glasses_bridge","glasses_temple_left","glasses_temple_right"}) setHeadwearPart(part, glasses);

        boolean earrings = !entity.isPoliceOfficer()
                && Math.floorMod(entity.getAppearanceSeed() >>> 24, 100) < 8;
        setHeadwearPart("earring_left", earrings);
        setHeadwearPart("earring_right", earrings && Math.floorMod(entity.getAppearanceSeed() >>> 20, 3) != 0);
        boolean trilby = wearingHat && headwearStyle == 26;
        for (String part : new String[]{"trilby_crown","trilby_band","trilby_peak"}) setHeadwearPart(part, trilby);
        boolean bowler = wearingHat && headwearStyle == 27;
        for (String part : new String[]{"bowler_crown","bowler_band","bowler_brim_front","bowler_brim_back",
                "bowler_brim_left","bowler_brim_right"}) setHeadwearPart(part, bowler);

        boolean policeCap = entity.isPoliceOfficer();
        for (String part : new String[]{"police_cap_crown","police_cap_band","police_cap_peak","police_cap_badge"}) setHeadwearPart(part, policeCap);
        this.headwear.render(poseStack,
                buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getHeadwearTexture(entity))),
                packedLight, OverlayTexture.NO_OVERLAY);
    }

    private void setSides(boolean visible) {
        setVisible("side_left", visible);
        setVisible("side_right", visible);
    }

    private void setVisible(String part, boolean visible) {
        this.hair.getChild(part).visible = visible;
    }

    private void setHairPart(String part, boolean visible) {
        this.hair.getChild(part).visible = visible;
    }

    private void setHeadwearPart(String part, boolean visible) {
        this.headwear.getChild(part).visible = visible;
    }
}
