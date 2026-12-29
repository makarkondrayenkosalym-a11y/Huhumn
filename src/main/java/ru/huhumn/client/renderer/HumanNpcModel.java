package ru.huhumn.client.renderer;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import ru.huhumn.entity.HumanNpcEntity;

/**
 * Humanoid civilian model with a short, readable recoil pose when damage is received.
 * The pose is layered on top of vanilla walking and attack animations.
 */
public class HumanNpcModel extends PlayerModel<HumanNpcEntity> {
    public HumanNpcModel(ModelPart root, boolean slimArms) {
        super(root, slimArms);
    }

    @Override
    public void setupAnim(HumanNpcEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        if (entity.isCorpse() || entity.isKnockedDown()) {
            // Keep the familiar vanilla swimming/prone silhouette, but stop the swimming arm cycle.
            // A tiny breathing motion avoids a completely frozen mannequin while the entity recovers.
            float settle = Mth.sin(ageInTicks * 0.16F) * 0.025F;
            this.body.xRot = Mth.HALF_PI;
            this.body.zRot = 0.0F;
            this.head.xRot = -0.10F + settle;
            this.head.yRot = Mth.sin(ageInTicks * 0.09F) * 0.025F;
            this.rightArm.xRot = -1.02F;
            this.leftArm.xRot = -0.92F;
            this.rightArm.yRot = 0.18F;
            this.leftArm.yRot = -0.18F;
            this.rightArm.zRot = -0.12F;
            this.leftArm.zRot = 0.12F;
            this.rightLeg.xRot = -0.08F;
            this.leftLeg.xRot = -0.08F;
            syncOuterLayers();
            return;
        }

        if (entity.isSurrendering()) {
            float breath = Mth.sin(ageInTicks * 0.16F) * 0.025F;
            this.body.xRot += 0.10F + breath;
            this.head.xRot -= 0.08F;
            this.rightArm.xRot = -2.72F;
            this.leftArm.xRot = -2.72F;
            this.rightArm.yRot = -0.10F;
            this.leftArm.yRot = 0.10F;
            this.rightArm.zRot = -0.16F;
            this.leftArm.zRot = 0.16F;
            this.rightLeg.xRot += 0.16F;
            this.leftLeg.xRot += 0.16F;
            syncOuterLayers();
            return;
        }

        if (entity.isBenchResting()) {
            // Seated pose: knees forward, shoulders relaxed and a small idle head movement.
            float breathing = Mth.sin(ageInTicks * 0.12F) * 0.018F;
            this.body.xRot = 0.025F + breathing;
            this.body.zRot = 0.0F;
            this.head.xRot += Mth.sin(ageInTicks * 0.08F) * 0.018F;
            this.rightArm.xRot = -0.22F;
            this.leftArm.xRot = -0.22F;
            this.rightArm.yRot = -0.06F;
            this.leftArm.yRot = 0.06F;
            this.rightArm.zRot = -0.035F;
            this.leftArm.zRot = 0.035F;
            this.rightLeg.xRot = -1.42F;
            this.leftLeg.xRot = -1.42F;
            this.rightLeg.yRot = 0.08F;
            this.leftLeg.yRot = -0.08F;
            syncOuterLayers();
            return;
        }

        applyNaturalGait(entity, limbSwing, limbSwingAmount, ageInTicks);
        applyUpperBodyLook(entity, netHeadYaw, limbSwingAmount);
        applyNaturalIdleMotion(entity, limbSwingAmount, ageInTicks);

        float injury = entity.getInjuryBlend();
        if (injury > 0.01F) {
            float side = Mth.sin(entity.getHitDirection() * ((float) Math.PI / 180.0F));
            boolean favorRight = Math.abs(side) < 0.15F
                    ? (entity.getAppearanceSeed() & 1) == 0 : side > 0.0F;
            float unevenStep = (0.075F + Mth.sin(ageInTicks * 0.48F) * 0.045F) * injury;

            // Keep the limp restrained: one side takes a shorter stride while the torso and
            // opposite arm make a small compensating movement. Normal animation remains visible.
            this.body.xRot += 0.025F * injury;
            this.body.zRot += (favorRight ? 1.0F : -1.0F) * 0.025F * injury;
            if (favorRight) {
                this.rightLeg.xRot += unevenStep;
                this.leftLeg.xRot -= unevenStep * 0.22F;
                this.leftArm.xRot -= 0.035F * injury;
            } else {
                this.leftLeg.xRot += unevenStep;
                this.rightLeg.xRot -= unevenStep * 0.22F;
                this.rightArm.xRot -= 0.035F * injury;
            }
        }

        if (entity.isSmoking()) {
            // A restrained hand-to-face pose; the hand layer places the cigarette at the fingers.
            this.rightArm.xRot = -1.28F;
            this.rightArm.yRot = -0.10F;
            this.rightArm.zRot = -0.06F;
            this.head.xRot -= 0.045F;
        }

        if (entity.isSociallyTalking()) {
            // The six saved personality archetypes use distinct, restrained conversational body language.
            float gesture = Mth.sin(ageInTicks * 0.34F);
            float nod = Mth.sin(ageInTicks * 0.22F);
            switch (entity.getPersonality()) {
                case FRIENDLY -> {
                    this.head.xRot += nod * 0.035F;
                    this.rightArm.xRot -= 0.18F + gesture * 0.12F;
                    this.leftArm.xRot -= 0.14F - gesture * 0.08F;
                    this.rightArm.zRot -= 0.07F;
                    this.leftArm.zRot += 0.055F;
                }
                case NERVOUS -> {
                    this.head.xRot += 0.035F + nod * 0.018F;
                    this.head.yRot += Mth.sin(ageInTicks * 0.13F) * 0.035F;
                    this.rightArm.xRot -= 0.035F + gesture * 0.025F;
                    this.leftArm.xRot -= 0.025F - gesture * 0.02F;
                    this.rightArm.zRot += 0.035F;
                    this.leftArm.zRot -= 0.035F;
                }
                case BOLD -> {
                    this.body.xRot -= 0.025F;
                    this.head.xRot += nod * 0.02F;
                    this.rightArm.xRot -= 0.23F + gesture * 0.10F;
                    this.leftArm.xRot -= 0.12F;
                    this.rightArm.zRot -= 0.12F;
                    this.leftArm.zRot += 0.045F;
                }
                case LAZY -> {
                    float slowGesture = Mth.sin(ageInTicks * 0.16F);
                    this.head.xRot += slowGesture * 0.025F;
                    this.rightArm.xRot -= 0.07F + slowGesture * 0.035F;
                    this.leftArm.xRot -= 0.055F;
                    this.rightArm.zRot -= 0.025F;
                    this.leftArm.zRot += 0.025F;
                }
                case CURIOUS -> {
                    this.head.xRot -= 0.045F + nod * 0.035F;
                    this.head.zRot = Mth.sin(ageInTicks * 0.18F) * 0.035F;
                    this.rightArm.xRot -= 0.14F + gesture * 0.08F;
                    this.leftArm.xRot -= 0.12F - gesture * 0.07F;
                    this.rightArm.zRot -= 0.055F;
                    this.leftArm.zRot += 0.055F;
                }
                case CALM -> {
                    this.head.xRot += nod * 0.022F;
                    this.rightArm.xRot -= 0.09F + gesture * 0.035F;
                    this.leftArm.xRot -= 0.09F - gesture * 0.025F;
                    this.rightArm.zRot -= 0.035F;
                    this.leftArm.zRot += 0.035F;
                }
            }
        }

        if (entity.isSprinting()) {
            // A slight forward lean and opposing arm pump make fleeing read as a sprint,
            // not an ordinary walk with a faster navigation multiplier.
            float runCycle = Mth.sin(limbSwing * 0.6662F) * 0.22F;
            this.body.xRot += 0.13F;
            this.head.xRot -= 0.06F;
            this.rightArm.xRot -= runCycle;
            this.leftArm.xRot += runCycle;
            this.rightArm.zRot += 0.07F;
            this.leftArm.zRot -= 0.07F;
        }

        if (entity.hurtTime > 0) {
            // hurtTime counts down from ten ticks. A smooth half-wave creates a quick flinch
            // without replacing the current walk cycle or the NPC's normal attack swing.
            float progress = 1.0F - Math.max(0.0F, Math.min(1.0F, entity.hurtTime / 10.0F));
            float recoil = (float) Math.sin(progress * Math.PI);
            float impact = entity.getHitStrength();
            float direction = entity.getHitDirection() * ((float) Math.PI / 180.0F);
            float side = Mth.sin(direction);
            float frontBack = Mth.cos(direction);

            // A hit from the side twists the torso away from the blow instead of using
            // the same generic recoil pose for every direction.
            this.body.xRot -= (0.08F + 0.08F * impact) * recoil * Math.max(0.0F, frontBack);
            this.body.zRot += side * 0.16F * impact * recoil;
            this.head.xRot += 0.06F * recoil;
            this.head.yRot -= side * 0.10F * recoil;
            this.rightArm.xRot -= (0.20F + 0.16F * impact) * recoil;
            this.leftArm.xRot -= (0.20F + 0.16F * impact) * recoil;
            this.rightArm.zRot += (0.06F + side * 0.10F) * recoil;
            this.leftArm.zRot -= (0.06F - side * 0.10F) * recoil;
        }
        syncOuterLayers();
    }

    /**
     * Shares a small part of the current gaze direction with the shoulders and torso.
     * Vanilla LookControl already smooths netHeadYaw; this uses that interpolated value
     * so head tracking never snaps and the head itself remains aimed at the target.
     */
    private void applyUpperBodyLook(HumanNpcEntity entity, float netHeadYaw, float limbSwingAmount) {
        float clampedLookYaw = Mth.clamp(netHeadYaw, -70.0F, 70.0F);
        float yawRadians = clampedLookYaw * ((float) Math.PI / 180.0F);
        float walkingBlend = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float conversationBlend = entity.isSociallyTalking() ? 1.0F : 0.0F;
        float torsoShare = 0.16F + walkingBlend * 0.07F + conversationBlend * 0.05F;
        float torsoTurn = yawRadians * torsoShare;
        float turnLean = Mth.clamp(yawRadians * 0.018F, -0.022F, 0.022F);

        // Independent model parts need their own small share of the same turn.
        // Keep the head's vanilla look angle untouched so it continues to meet the target's gaze.
        this.body.yRot += torsoTurn;
        this.body.zRot -= turnLean;
        this.rightArm.yRot += torsoTurn * 0.28F;
        this.leftArm.yRot += torsoTurn * 0.28F;
    }


    /**
     * Adds a slow, identity-phased weight shift while a resident is standing calmly.
     * The blend fades with movement, and active social, injury and action poses keep priority.
     */
    private void applyNaturalIdleMotion(HumanNpcEntity entity, float limbSwingAmount, float ageInTicks) {
        float stillness = 1.0F - Mth.clamp(limbSwingAmount * 1.8F, 0.0F, 1.0F);
        if (stillness < 0.15F || entity.isSociallyTalking() || entity.isSmoking()
                || entity.isSprinting() || entity.getInjuryBlend() > 0.01F || entity.hurtTime > 0) {
            return;
        }

        // Stable per-resident phase offsets stop a crowd from swaying in unison.
        float identityPhase = (entity.getAppearanceSeed() & 1023) * (6.2831855F / 1024.0F);
        float weightPhase = ageInTicks * 0.041F + identityPhase;
        float settlePhase = ageInTicks * 0.067F + identityPhase * 0.73F;
        float weightShift = Mth.sin(weightPhase) * 0.012F * stillness;
        float shoulderSettle = Mth.sin(settlePhase) * 0.008F * stillness;
        float headTilt = Mth.sin(ageInTicks * 0.029F + identityPhase * 1.17F)
                * 0.010F * stillness;

        // Small rotations only: the NPC remains upright and its vanilla gaze direction stays readable.
        this.body.yRot += weightShift;
        this.body.zRot += shoulderSettle;
        this.body.xRot += Mth.cos(settlePhase * 0.82F) * 0.005F * stillness;
        this.rightArm.zRot += shoulderSettle * 0.55F;
        this.leftArm.zRot -= shoulderSettle * 0.55F;
        this.rightLeg.xRot += weightShift * 0.42F;
        this.leftLeg.xRot -= weightShift * 0.42F;
        this.head.zRot += headTilt;
    }

    /**
     * Adds a grounded human stride over the vanilla humanoid cycle.
     * Vanilla still drives the main arm/leg swing; this layer adds a small pelvis bounce,
     * alternating foot clearance, shoulder counter-rotation and a head that resists torso sway.
     */
    private void applyNaturalGait(HumanNpcEntity entity, float limbSwing,
                                  float limbSwingAmount, float ageInTicks) {
        float walkBlend = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float gaitPhase = limbSwing * 0.6662F;
        float sideWeight = Mth.sin(gaitPhase) * walkBlend;
        float footImpact = (Mth.cos(gaitPhase * 2.0F) + 1.0F) * 0.5F;
        float idleBlend = 1.0F - walkBlend;
        float identityPhase = (entity.getAppearanceSeed() & 1023) * (6.2831855F / 1024.0F);
        float breathing = Mth.sin(ageInTicks * 0.10F + identityPhase) * 0.012F * idleBlend;
        float sprintBlend = entity.isSprinting() ? 1.0F : 0.0F;
        float strideScale = walkBlend * (1.0F + sprintBlend * 0.16F);

        // One foot clears the ground while the other supports the body.
        float leftFootLift = Math.max(0.0F, Mth.cos(gaitPhase));
        float rightFootLift = Math.max(0.0F, -Mth.cos(gaitPhase));
        float pelvisBounce = Math.abs(Mth.sin(gaitPhase)) * 0.032F * strideScale;

        this.body.y -= pelvisBounce;
        this.body.xRot += breathing + strideScale * (0.018F + footImpact * 0.014F)
                + sprintBlend * walkBlend * 0.075F;
        this.body.yRot += sideWeight * 0.028F;
        this.body.zRot += sideWeight * 0.018F;

        // Small hip translations make the swing leg lift instead of sliding through the floor.
        this.leftLeg.y -= leftFootLift * 0.28F * strideScale;
        this.rightLeg.y -= rightFootLift * 0.28F * strideScale;
        this.leftLeg.xRot += leftFootLift * 0.045F * strideScale;
        this.rightLeg.xRot += rightFootLift * 0.045F * strideScale;

        // The head and shoulders counter the pelvis, keeping the gaze readable while walking.
        this.head.xRot += Mth.sin(ageInTicks * 0.16F + identityPhase) * 0.008F * idleBlend
                + (footImpact - 0.5F) * 0.010F * walkBlend;
        this.head.yRot -= sideWeight * 0.014F;
        this.head.zRot -= sideWeight * 0.006F;
        this.rightArm.xRot -= sideWeight * 0.045F;
        this.leftArm.xRot += sideWeight * 0.045F;
        this.rightArm.zRot -= sideWeight * 0.020F;
        this.leftArm.zRot += sideWeight * 0.020F;
    }

    /** Keep vanilla outer skin layers aligned with the final animated body parts. */
    private void syncOuterLayers() {
        this.hat.copyFrom(this.head);
        this.jacket.copyFrom(this.body);
        this.rightSleeve.copyFrom(this.rightArm);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightPants.copyFrom(this.rightLeg);
        this.leftPants.copyFrom(this.leftLeg);
    }
}
