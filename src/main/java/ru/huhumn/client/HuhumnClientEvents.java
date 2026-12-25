package ru.huhumn.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;
import ru.huhumn.client.renderer.HumanNpcRenderer;
import ru.huhumn.client.renderer.NpcHairLayer;

@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HuhumnClientEvents {
    public static final ModelLayerLocation HUMAN_NPC_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "human_npc"), "main");
    public static final ModelLayerLocation NPC_HAIR_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_hair"), "main");

    private HuhumnClientEvents() {}

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HUMAN_NPC_LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
        event.registerLayerDefinition(NPC_HAIR_LAYER, NpcHairLayer::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Huhumn.HUMAN_NPC.get(), HumanNpcRenderer::new);
    }
}
