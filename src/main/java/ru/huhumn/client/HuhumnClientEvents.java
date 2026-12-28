package ru.huhumn.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;
import ru.huhumn.client.renderer.HumanNpcRenderer;
import ru.huhumn.client.renderer.HumanCorpseRenderer;
import ru.huhumn.client.renderer.NpcHairLayer;
import ru.huhumn.client.renderer.NpcBackpackLayer;
import ru.huhumn.client.renderer.NpcBodyAccessoryLayer;
import ru.huhumn.client.renderer.NpcOutfitDetailLayer;
import ru.huhumn.client.renderer.NpcFootwearLayer;
import ru.huhumn.client.renderer.CityCapArmorModel;
import ru.huhumn.client.renderer.GamblerHatArmorModel;
import ru.huhumn.client.renderer.BenchSeatRenderer;

@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HuhumnClientEvents {
    public static final ModelLayerLocation HUMAN_NPC_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "human_npc"), "main");
    public static final ModelLayerLocation NPC_HAIR_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_hair"), "main");
    public static final ModelLayerLocation NPC_HEADWEAR_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_headwear"), "main");
    public static final ModelLayerLocation NPC_BACKPACK_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_backpack"), "main");
    public static final ModelLayerLocation NPC_BODY_ACCESSORY_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_body_accessories"), "main");
    public static final ModelLayerLocation NPC_OUTFIT_DETAIL_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_outfit_details"), "main");
    public static final ModelLayerLocation NPC_FOOTWEAR_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "npc_footwear"), "main");
    public static final ModelLayerLocation HUMAN_NPC_SLIM_LAYER =
            new ModelLayerLocation(new ResourceLocation(Huhumn.MOD_ID, "human_npc_slim"), "main");
    public static KeyMapping TALK_KEY;
    public static KeyMapping PROVOKE_KEY;
    public static KeyMapping ROB_KEY;
    public static KeyMapping FOLLOW_KEY;
    public static KeyMapping CAREER_KEY;

    private HuhumnClientEvents() {}

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        TALK_KEY = new KeyMapping("key.huhumn.talk", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.huhumn");
        PROVOKE_KEY = new KeyMapping("key.huhumn.provoke", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.huhumn");
        ROB_KEY = new KeyMapping("key.huhumn.rob", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.huhumn");
        FOLLOW_KEY = new KeyMapping("key.huhumn.follow", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.huhumn");
        CAREER_KEY = new KeyMapping("key.huhumn.career", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, "key.categories.huhumn");
        event.register(TALK_KEY);
        event.register(PROVOKE_KEY);
        event.register(ROB_KEY);
        event.register(FOLLOW_KEY);
        event.register(CAREER_KEY);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HUMAN_NPC_LAYER,
                () -> LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64));
        event.registerLayerDefinition(NPC_HAIR_LAYER, NpcHairLayer::createHairLayer);
        event.registerLayerDefinition(NPC_HEADWEAR_LAYER, NpcHairLayer::createHeadwearLayer);
        event.registerLayerDefinition(NPC_BACKPACK_LAYER, NpcBackpackLayer::createLayer);
        event.registerLayerDefinition(NPC_BODY_ACCESSORY_LAYER, NpcBodyAccessoryLayer::createLayer);
        event.registerLayerDefinition(NPC_OUTFIT_DETAIL_LAYER, NpcOutfitDetailLayer::createLayer);
        event.registerLayerDefinition(NPC_FOOTWEAR_LAYER, NpcFootwearLayer::createLayer);
        event.registerLayerDefinition(CityCapArmorModel.LAYER_LOCATION, CityCapArmorModel::createLayer);
        event.registerLayerDefinition(GamblerHatArmorModel.LAYER_LOCATION, GamblerHatArmorModel::createLayer);
        event.registerLayerDefinition(HUMAN_NPC_SLIM_LAYER,
                () -> LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, true), 64, 64));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Huhumn.HUMAN_NPC.get(), HumanNpcRenderer::new);
        event.registerEntityRenderer(Huhumn.HUMAN_CORPSE.get(), HumanCorpseRenderer::new);
        event.registerEntityRenderer(Huhumn.BENCH_SEAT.get(), BenchSeatRenderer::new);
    }
}
