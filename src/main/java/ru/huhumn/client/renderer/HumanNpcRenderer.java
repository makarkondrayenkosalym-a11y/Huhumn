package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.client.HuhumnClientEvents;
import ru.huhumn.entity.HumanNpcEntity;

public class HumanNpcRenderer extends HumanoidMobRenderer<HumanNpcEntity, PlayerModel<HumanNpcEntity>> {
    private final HumanNpcModel classicModel;
    private final HumanNpcModel slimModel;

    public HumanNpcRenderer(EntityRendererProvider.Context context) {
        super(context, createModel(context, HuhumnClientEvents.HUMAN_NPC_LAYER, false), 0.45F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new NpcHairLayer(this,
                context.bakeLayer(HuhumnClientEvents.NPC_HAIR_LAYER),
                context.bakeLayer(HuhumnClientEvents.NPC_HEADWEAR_LAYER)));
        this.addLayer(new NpcOutfitDetailLayer(this,
                context.bakeLayer(HuhumnClientEvents.NPC_OUTFIT_DETAIL_LAYER)));
        this.addLayer(new NpcFootwearLayer<>(this,
                context.bakeLayer(HuhumnClientEvents.NPC_FOOTWEAR_LAYER)));
        this.addLayer(new NpcBackpackLayer(this, context.bakeLayer(HuhumnClientEvents.NPC_BACKPACK_LAYER)));
        this.addLayer(new NpcBodyAccessoryLayer(this,
                context.bakeLayer(HuhumnClientEvents.NPC_BODY_ACCESSORY_LAYER)));
        this.classicModel = (HumanNpcModel) this.model;
        this.slimModel = createModel(context, HuhumnClientEvents.HUMAN_NPC_SLIM_LAYER, true);
    }

    private static HumanNpcModel createModel(EntityRendererProvider.Context context,
                                             net.minecraft.client.model.geom.ModelLayerLocation layer,
                                             boolean slimArms) {
        return new HumanNpcModel(context.bakeLayer(layer), slimArms);
    }

    @Override
    public void render(HumanNpcEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // Renderer instances are shared by all civilians, so select the saved model type per render.
        this.model = entity.isSlimArms() ? slimModel : classicModel;
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    protected boolean shouldShowName(HumanNpcEntity entity) {
        return entity.hasTalkBubble() || super.shouldShowName(entity);
    }

    @Override
    protected void renderNameTag(HumanNpcEntity entity, Component displayName,
                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Component line = entity.hasTalkBubble() ? entity.getTalkBubbleText() : displayName;
        super.renderNameTag(entity, line, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HumanNpcEntity entity) {
        return NpcSkinTexture.getTexture(entity);
    }

    @Override
    protected void scale(HumanNpcEntity entity, PoseStack poseStack, float partialTick) {
        float width = entity.getBodyWidthScale();
        float height = entity.getHeightScale();
        // Subtle identity-based width and height variation; entity bounds use the same scales.
        poseStack.scale(width, height, width);
    }
}
