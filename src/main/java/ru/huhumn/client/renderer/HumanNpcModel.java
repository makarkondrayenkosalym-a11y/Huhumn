package ru.huhumn.client.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import ru.huhumn.entity.HumanNpcEntity;

/**
 * Humanoid civilian model with a short, readable recoil pose when damage is received.
 * The pose is layered on top of vanilla walking and attack animations.
 */
public class HumanNpcModel extends HumanoidModel<HumanNpcEntity> {
    public HumanNpcModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(HumanNpcEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        if (entity.isSprinting()) {
            // A slight forward lean and opposing arm pump make fleeing read as a sprint,
            // not an ordinary walk with a faster navigation multiplier.
            float runCycle = Mth.sin(ageInTicks * 0.95F) * 0.18F;
            this.body.xRot += 0.13F;
            this.head.xRot -= 0.06F;
            this.rightArm.xRot += runCycle;
            this.leftArm.xRot -= runCycle;
            this.rightArm.zRot += 0.07F;
            this.leftArm.zRot -= 0.07F;
        }

        if (entity.hurtTime <= 0) {
            return;
        }

        // hurtTime counts down from ten ticks. A smooth half-wave creates a quick flinch
        // without replacing the current walk cycle or the NPC's normal attack swing.
        float progress = 1.0F - Math.max(0.0F, Math.min(1.0F, entity.hurtTime / 10.0F));
        float recoil = (float) Math.sin(progress * Math.PI);
        this.body.xRot -= 0.10F * recoil;
        this.head.xRot += 0.06F * recoil;
        this.rightArm.xRot -= 0.28F * recoil;
        this.leftArm.xRot -= 0.28F * recoil;
        this.rightArm.zRot += 0.08F * recoil;
        this.leftArm.zRot -= 0.08F * recoil;
    }
}
