package ru.huhumn.client.renderer;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import ru.huhumn.entity.HumanCorpseEntity;

/** Calm, readable prone pose for a resident body. */
public final class HumanCorpseModel extends PlayerModel<HumanCorpseEntity> {
    public HumanCorpseModel(ModelPart root, boolean slimArms) { super(root, slimArms); }
    @Override public void setupAnim(HumanCorpseEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float settle = Mth.sin(ageInTicks * 0.12F) * 0.012F;
        this.body.xRot = Mth.HALF_PI; this.body.yRot = 0.0F; this.body.zRot = 0.0F;
        this.head.xRot = -0.08F + settle; this.head.yRot = 0.0F;
        this.rightArm.xRot = -1.02F; this.leftArm.xRot = -0.92F;
        this.rightArm.yRot = 0.16F; this.leftArm.yRot = -0.16F;
        this.rightArm.zRot = -0.12F; this.leftArm.zRot = 0.12F;
        this.rightLeg.xRot = -0.08F; this.leftLeg.xRot = -0.08F;
        this.hat.copyFrom(this.head); this.jacket.copyFrom(this.body);
        this.rightSleeve.copyFrom(this.rightArm); this.leftSleeve.copyFrom(this.leftArm);
        this.rightPants.copyFrom(this.rightLeg); this.leftPants.copyFrom(this.leftLeg);
    }
}
