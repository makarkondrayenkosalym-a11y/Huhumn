package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.client.HuhumnClientEvents;
import ru.huhumn.client.renderer.NpcHairLayer;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcAppearance;

public class HumanNpcRenderer extends HumanoidMobRenderer<HumanNpcEntity, HumanoidModel<HumanNpcEntity>> {
    public HumanNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(HuhumnClientEvents.HUMAN_NPC_LAYER)), 0.45F);
        this.addLayer(new NpcHairLayer(this, context.bakeLayer(HuhumnClientEvents.NPC_HAIR_LAYER)));
    }

    @Override
    public ResourceLocation getTextureLocation(HumanNpcEntity entity) {
        return NpcSkinTexture.getTexture(entity);
    }

    @Override
    protected void scale(HumanNpcEntity entity, PoseStack poseStack, float partialTick) {
        float height = entity.getHeightScale();
        float width = NpcAppearance.fromSeed(entity.getAppearanceSeed()).bodyType().widthScale();
        poseStack.scale(width, height, width);
    }
}
