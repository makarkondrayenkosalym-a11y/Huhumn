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

/** Raised seed-stable shoes that copy both animated parent-leg transforms. */
public final class NpcFootwearLayer
        extends RenderLayer<HumanNpcEntity, PlayerModel<HumanNpcEntity>> {
    private static final String[] OPTIONAL_PARTS = {
            "toe_cap","lace_one","lace_two","lace_three","high_top_collar",
            "loafer_strap","side_stripe_left","side_stripe_right","heel_loop"
    };

    private final ModelPart rightFootwear;
    private final ModelPart leftFootwear;

    public NpcFootwearLayer(
            RenderLayerParent<HumanNpcEntity, PlayerModel<HumanNpcEntity>> parent, ModelPart root) {
        super(parent);
        this.rightFootwear = root.getChild("right_footwear");
        this.leftFootwear = root.getChild("left_footwear");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition right=mesh.getRoot().addOrReplaceChild("right_footwear",
                CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition left=mesh.getRoot().addOrReplaceChild("left_footwear",
                CubeListBuilder.create(),PartPose.ZERO);
        addShoe(right);
        addShoe(left);
        return LayerDefinition.create(mesh,64,64);
    }

    private static void addShoe(PartDefinition shoe) {
        shoe.addOrReplaceChild("upper",
                CubeListBuilder.create().texOffs(0,0)
                        .addBox(-2.05F,8.90F,-2.12F,4.10F,2.68F,4.24F,new CubeDeformation(0.055F)),
                PartPose.ZERO);
        shoe.addOrReplaceChild("outsole",
                CubeListBuilder.create().texOffs(20,0)
                        .addBox(-2.13F,11.42F,-2.27F,4.26F,0.68F,4.54F,new CubeDeformation(0.035F)),
                PartPose.ZERO);
        shoe.addOrReplaceChild("toe_cap",
                CubeListBuilder.create().texOffs(42,0)
                        .addBox(-1.60F,10.18F,-2.34F,3.20F,0.68F,0.24F,new CubeDeformation(0.025F)),
                PartPose.ZERO);
        addLace(shoe,"lace_one",9.50F);
        addLace(shoe,"lace_two",9.96F);
        addLace(shoe,"lace_three",10.42F);
        shoe.addOrReplaceChild("high_top_collar",
                CubeListBuilder.create().texOffs(0,12)
                        .addBox(-2.07F,8.58F,-2.14F,4.14F,0.60F,4.28F,new CubeDeformation(0.025F)),
                PartPose.ZERO);
        shoe.addOrReplaceChild("loafer_strap",
                CubeListBuilder.create().texOffs(44,12)
                        .addBox(-1.08F,9.70F,-2.34F,2.16F,0.28F,0.16F,new CubeDeformation(0.015F)),
                PartPose.ZERO);
        shoe.addOrReplaceChild("side_stripe_left",
                CubeListBuilder.create().texOffs(22,12)
                        .addBox(-2.19F,9.92F,-0.92F,0.15F,0.42F,1.70F,CubeDeformation.NONE),
                PartPose.ZERO);
        shoe.addOrReplaceChild("side_stripe_right",
                CubeListBuilder.create().texOffs(22,12)
                        .addBox(2.04F,9.92F,-0.92F,0.15F,0.42F,1.70F,CubeDeformation.NONE),
                PartPose.ZERO);
        shoe.addOrReplaceChild("heel_loop",
                CubeListBuilder.create().texOffs(44,24)
                        .addBox(-0.34F,8.62F,2.08F,0.68F,0.46F,0.18F,CubeDeformation.NONE),
                PartPose.ZERO);
    }

    private static void addLace(PartDefinition shoe,String name,float y) {
        shoe.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(52,0)
                        .addBox(-1.08F,y,-2.39F,2.16F,0.13F,0.15F,new CubeDeformation(0.015F)),
                PartPose.ZERO);
    }

    /** 0 sneaker, 1 leather shoe, 2 work boot, 3 high-top, 4 running shoe. */
    public static int getFootwearStyle(HumanNpcEntity entity) {
        if(entity.isPoliceOfficer()) return 1;
        int outfit=Math.floorMod(entity.getAppearance().outfitVariant(),64);
        if(outfit==23||outfit==52||outfit==53||outfit==58) return 2;
        if(outfit==48||outfit==55||outfit==60||outfit==63) return 1;
        return Math.floorMod(entity.getAppearanceSeed()>>>13,5);
    }

    @Override
    public void render(PoseStack poseStack,MultiBufferSource buffer,int packedLight,
                       HumanNpcEntity entity,float limbSwing,float limbSwingAmount,
                       float partialTick,float ageInTicks,float netHeadYaw,float headPitch) {
        int style=getFootwearStyle(entity);
        setStyle(rightFootwear,style);
        setStyle(leftFootwear,style);
        rightFootwear.copyFrom(getParentModel().rightLeg);
        leftFootwear.copyFrom(getParentModel().leftLeg);
        var consumer=buffer.getBuffer(RenderType.entityCutoutNoCull(NpcSkinTexture.getFootwearTexture(entity)));
        rightFootwear.render(poseStack,consumer,packedLight,OverlayTexture.NO_OVERLAY);
        leftFootwear.render(poseStack,consumer,packedLight,OverlayTexture.NO_OVERLAY);
    }

    private static void setStyle(ModelPart shoe,int style) {
        shoe.visible=true;
        shoe.getChild("upper").visible=true;
        shoe.getChild("outsole").visible=true;
        for(String part:OPTIONAL_PARTS) shoe.getChild(part).visible=false;
        switch(style) {
            case 1 -> shoe.getChild("loafer_strap").visible=true;
            case 2 -> {
                shoe.getChild("toe_cap").visible=true;
                shoe.getChild("lace_one").visible=true;
                shoe.getChild("lace_two").visible=true;
                shoe.getChild("lace_three").visible=true;
                shoe.getChild("heel_loop").visible=true;
            }
            case 3 -> {
                shoe.getChild("lace_one").visible=true;
                shoe.getChild("lace_two").visible=true;
                shoe.getChild("lace_three").visible=true;
                shoe.getChild("high_top_collar").visible=true;
            }
            case 4 -> {
                shoe.getChild("lace_one").visible=true;
                shoe.getChild("lace_two").visible=true;
                shoe.getChild("lace_three").visible=true;
                shoe.getChild("side_stripe_left").visible=true;
                shoe.getChild("side_stripe_right").visible=true;
            }
            default -> {
                shoe.getChild("toe_cap").visible=true;
                shoe.getChild("lace_one").visible=true;
                shoe.getChild("lace_two").visible=true;
                shoe.getChild("lace_three").visible=true;
            }
        }
    }
}
