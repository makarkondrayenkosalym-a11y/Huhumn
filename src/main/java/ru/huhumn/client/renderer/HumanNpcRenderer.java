package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.client.HuhumnClientEvents;
import ru.huhumn.entity.HumanNpcEntity;

public class HumanNpcRenderer extends HumanoidMobRenderer<HumanNpcEntity, PlayerModel<HumanNpcEntity>> {
    public HumanNpcRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanNpcModel(context.bakeLayer(HuhumnClientEvents.HUMAN_NPC_LAYER)), 0.45F);
    }

    @Override
    public ResourceLocation getTextureLocation(HumanNpcEntity entity) {
        return NpcSkinTexture.getTexture(entity);
    }

    @Override
    protected void scale(HumanNpcEntity entity, PoseStack poseStack, float partialTick) {
        float height = entity.getHeightScale();
        // Keep the exact vanilla player silhouette; only a very small height variation remains.
        poseStack.scale(1.0F, height, 1.0F);
    }
}
