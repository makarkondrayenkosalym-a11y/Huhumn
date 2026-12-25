package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.client.HuhumnClientEvents;
import ru.huhumn.entity.HumanNpcEntity;

public class HumanNpcRenderer extends HumanoidMobRenderer<HumanNpcEntity, HumanoidModel<HumanNpcEntity>> {
    private static final ResourceLocation FALLBACK_SKIN =
            new ResourceLocation("minecraft", "textures/entity/player/wide/steve.png");

    public HumanNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(HuhumnClientEvents.HUMAN_NPC_LAYER)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(HumanNpcEntity entity) {
        return FALLBACK_SKIN;
    }

    @Override
    protected void scale(HumanNpcEntity entity, PoseStack poseStack, float partialTick) {
        float scale = entity.getHeightScale();
        poseStack.scale(scale, scale, scale);
    }
}
