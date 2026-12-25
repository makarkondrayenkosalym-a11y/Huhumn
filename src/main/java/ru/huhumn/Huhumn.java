package ru.huhumn;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.huhumn.network.NpcActionPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.huhumn.entity.HumanNpcEntity;

@Mod(Huhumn.MOD_ID)
public class Huhumn {
    public static final String MOD_ID = "huhumn";
    private static final String PROTOCOL_VERSION = "2";
    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<EntityType<HumanNpcEntity>> HUMAN_NPC =
            ENTITIES.register("human_npc", () -> EntityType.Builder
                    .of(HumanNpcEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("human_npc"));

    public static final RegistryObject<SpawnEggItem> HUMAN_NPC_SPAWN_EGG =
            ITEMS.register("human_npc_spawn_egg", () -> new ForgeSpawnEggItem(
                    HUMAN_NPC, 0xB58A68, 0x4B3428,
                    new net.minecraft.world.item.Item.Properties()));

    public Huhumn() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        NETWORK.messageBuilder(NpcActionPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(NpcActionPacket::encode)
                .decoder(NpcActionPacket::decode)
                .consumerMainThread(NpcActionPacket::handle)
                .add();
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::createAttributes);
        modBus.addListener(this::addCreativeTabItems);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void createAttributes(EntityAttributeCreationEvent event) {
        event.put(HUMAN_NPC.get(), HumanNpcEntity.createAttributes().build());
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(HUMAN_NPC_SPAWN_EGG);
        }
    }
}
