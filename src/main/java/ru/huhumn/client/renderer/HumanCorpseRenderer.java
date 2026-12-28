package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.client.HuhumnClientEvents;
import ru.huhumn.entity.HumanCorpseEntity;

/** Renders a persistent resident body with the matching seed-generated player skin. */
public final class HumanCorpseRenderer extends HumanoidMobRenderer<HumanCorpseEntity, PlayerModel<HumanCorpseEntity>> {
    private final HumanCorpseModel classicModel;
    private final HumanCorpseModel slimModel;
    public HumanCorpseRenderer(EntityRendererProvider.Context context) {
        super(context, createModel(context, HuhumnClientEvents.HUMAN_NPC_LAYER, false), 0.45F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
        this.addLayer(new NpcHairLayer(this,
                context.bakeLayer(HuhumnClientEvents.NPC_HAIR_LAYER),
                context.bakeLayer(HuhumnClientEvents.NPC_HEADWEAR_LAYER)));
        this.addLayer(new NpcBackpackLayer(this, context.bakeLayer(HuhumnClientEvents.NPC_BACKPACK_LAYER)));
        this.classicModel = (HumanCorpseModel) this.model;
        this.slimModel = createModel(context, HuhumnClientEvents.HUMAN_NPC_SLIM_LAYER, true);
    }
    private static HumanCorpseModel createModel(EntityRendererProvider.Context context,
                                                 net.minecraft.client.model.geom.ModelLayerLocation layer,
                                                 boolean slimArms) {
        return new HumanCorpseModel(context.bakeLayer(layer), slimArms);
    }
    @Override public void render(HumanCorpseEntity entity, float entityYaw, float partialTick,
                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model = entity.isSlimArms() ? slimModel : classicModel;
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
    @Override public ResourceLocation getTextureLocation(HumanCorpseEntity entity) {
        return NpcSkinTexture.getTexture(entity);
    }
    @Override protected void scale(HumanCorpseEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(entity.getBodyWidthScale(), entity.getHeightScale(), entity.getBodyWidthScale());
    }
}
