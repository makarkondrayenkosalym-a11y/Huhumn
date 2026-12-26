package ru.huhumn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.entity.BenchSeatEntity;

/** The bench seat is an invisible riding anchor; players provide the visible model. */
public final class BenchSeatRenderer extends EntityRenderer<BenchSeatEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/misc/white.png");

    public BenchSeatRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(BenchSeatEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // Intentionally render nothing.
    }

    @Override
    public ResourceLocation getTextureLocation(BenchSeatEntity entity) {
        return TEXTURE;
    }
}