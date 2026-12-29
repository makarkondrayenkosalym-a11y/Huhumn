package ru.huhumn;

import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.huhumn.network.NpcActionPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.huhumn.population.UrbanPopulationManager;
import ru.huhumn.police.PoliceManager;
import ru.huhumn.police.CrimeCaseSavedData;
import ru.huhumn.compat.TaCZCompat;
import ru.huhumn.compat.VisceralCompat;
import ru.huhumn.combat.GunfireReactionManager;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.HumanCorpseEntity;
import ru.huhumn.career.CareerManager;
import ru.huhumn.network.ContractBoardRequestPacket;
import ru.huhumn.network.ContractBoardDataPacket;
import ru.huhumn.network.ContractAcceptPacket;
import ru.huhumn.network.GearPurchasePacket;
import ru.huhumn.item.TacticalArmorMaterial;
import ru.huhumn.item.CityCapArmorMaterial;
import ru.huhumn.item.CityCapArmorItem;
import ru.huhumn.item.GamblerHatArmorItem;
import ru.huhumn.item.GamblerHatArmorMaterial;
import ru.huhumn.item.StreetwearArmorMaterial;
import ru.huhumn.item.StreetGearArmorMaterial;
import ru.huhumn.item.WitnessEnvelopeItem;
import ru.huhumn.item.BurnerPhoneItem;
import ru.huhumn.item.CigaretteItem;
import ru.huhumn.item.FirstAidKitItem;
import ru.huhumn.item.AdrenalineInjectorItem;
import ru.huhumn.item.CoffeeItem;
import ru.huhumn.item.CityNewspaperItem;
import ru.huhumn.block.CityPropBlock;
import ru.huhumn.block.CityPopulationHubBlock;
import ru.huhumn.block.PaperCupBlock;
import ru.huhumn.entity.BenchSeatEntity;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mod(Huhumn.MOD_ID)
public class Huhumn {
    public static final String MOD_ID = "huhumn";
    private static final String PROTOCOL_VERSION = "11";
    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<EntityType<HumanNpcEntity>> HUMAN_NPC =
            ENTITIES.register("human_npc", () -> EntityType.Builder
                    .of(HumanNpcEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .build("human_npc"));

    public static final RegistryObject<EntityType<HumanCorpseEntity>> HUMAN_CORPSE =
            ENTITIES.register("human_corpse", () -> EntityType.Builder
                    .of(HumanCorpseEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.45F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("human_corpse"));

    public static final RegistryObject<EntityType<BenchSeatEntity>> BENCH_SEAT =
            ENTITIES.register("bench_seat", () -> EntityType.Builder
                    .of(BenchSeatEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("bench_seat"));

    public static final RegistryObject<SpawnEggItem> HUMAN_NPC_SPAWN_EGG =
            ITEMS.register("human_npc_spawn_egg", () -> new ForgeSpawnEggItem(
                    HUMAN_NPC, 0xB58A68, 0x4B3428,
                    new net.minecraft.world.item.Item.Properties()));

    public static final RegistryObject<net.minecraft.world.item.Item> TACTICAL_HELMET =
            ITEMS.register("tactical_helmet", () -> new ArmorItem(TacticalArmorMaterial.INSTANCE,
                    ArmorItem.Type.HELMET, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> BALLISTIC_VEST =
            ITEMS.register("ballistic_vest", () -> new ArmorItem(TacticalArmorMaterial.INSTANCE,
                    ArmorItem.Type.CHESTPLATE, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> FIELD_TROUSERS =
            ITEMS.register("field_trousers", () -> new ArmorItem(TacticalArmorMaterial.INSTANCE,
                    ArmorItem.Type.LEGGINGS, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> COMBAT_BOOTS =
            ITEMS.register("combat_boots", () -> new ArmorItem(TacticalArmorMaterial.INSTANCE,
                    ArmorItem.Type.BOOTS, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_CAP =
            ITEMS.register("city_cap", () -> new CityCapArmorItem(CityCapArmorMaterial.INSTANCE,
                    new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> GAMBLER_HAT =
            ITEMS.register("gambler_hat", () -> new GamblerHatArmorItem(GamblerHatArmorMaterial.INSTANCE,
                    new net.minecraft.world.item.Item.Properties().stacksTo(1)));

    /** Player clothing used together to obscure direct facial identification at a crime scene. */
    public static final RegistryObject<net.minecraft.world.item.Item> URBAN_MASK =
            ITEMS.register("urban_mask", () -> new ArmorItem(StreetwearArmorMaterial.INSTANCE,
                    ArmorItem.Type.HELMET, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> URBAN_HOODIE =
            ITEMS.register("urban_hoodie", () -> new ArmorItem(StreetwearArmorMaterial.INSTANCE,
                    ArmorItem.Type.CHESTPLATE, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> UNDERCOVER_JACKET =
            ITEMS.register("undercover_jacket", () -> new ArmorItem(StreetGearArmorMaterial.UNDERCOVER_COAT,
                    ArmorItem.Type.CHESTPLATE, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> URBAN_CARGO_TROUSERS =
            ITEMS.register("cargo_trousers", () -> new ArmorItem(StreetGearArmorMaterial.URBAN_CARGO,
                    ArmorItem.Type.LEGGINGS, new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> WITNESS_ENVELOPE =
            ITEMS.register("witness_envelope", () -> new WitnessEnvelopeItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(8)));
    public static final RegistryObject<net.minecraft.world.item.Item> BURNER_PHONE =
            ITEMS.register("burner_phone", () -> new BurnerPhoneItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(1)));
    public static final RegistryObject<net.minecraft.world.item.Item> CIGARETTE =
            ITEMS.register("cigarette", () -> new CigaretteItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(32)));
    public static final RegistryObject<net.minecraft.world.item.Item> FIRST_AID_KIT =
            ITEMS.register("first_aid_kit", () -> new FirstAidKitItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(8)));
    public static final RegistryObject<net.minecraft.world.item.Item> ADRENALINE_INJECTOR =
            ITEMS.register("adrenaline_injector", () -> new AdrenalineInjectorItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(8)));
    public static final RegistryObject<net.minecraft.world.item.Item> COFFEE =
            ITEMS.register("coffee", () -> new CoffeeItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(16)));
    public static final RegistryObject<PaperCupBlock> CITY_PAPER_CUP =
            BLOCKS.register("paper_cup", PaperCupBlock::new);
    public static final RegistryObject<net.minecraft.world.item.Item> PAPER_CUP =
            ITEMS.register("paper_cup", () -> new BlockItem(CITY_PAPER_CUP.get(),
                    new net.minecraft.world.item.Item.Properties().stacksTo(16)));
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_NEWSPAPER =
            ITEMS.register("newspaper", () -> new CityNewspaperItem(
                    new net.minecraft.world.item.Item.Properties().stacksTo(16)));

    public static final RegistryObject<CityPropBlock> CITY_BENCH = BLOCKS.register("city_bench", () -> CityPropBlock.create(CityPropBlock.Kind.BENCH));
    public static final RegistryObject<CityPropBlock> CITY_TRASH_BIN = BLOCKS.register("city_trash_bin", () -> CityPropBlock.create(CityPropBlock.Kind.TRASH_BIN));
    public static final RegistryObject<CityPropBlock> CITY_STREET_LAMP = BLOCKS.register("city_street_lamp", () -> CityPropBlock.create(CityPropBlock.Kind.STREET_LAMP));
    public static final RegistryObject<CityPropBlock> CITY_BUS_STOP_SIGN = BLOCKS.register("city_bus_stop_sign", () -> CityPropBlock.create(CityPropBlock.Kind.BUS_STOP_SIGN));
    public static final RegistryObject<CityPropBlock> CITY_TRAFFIC_CONE = BLOCKS.register("city_traffic_cone", () -> CityPropBlock.create(CityPropBlock.Kind.TRAFFIC_CONE));
    public static final RegistryObject<CityPropBlock> CITY_MAILBOX = BLOCKS.register("city_mailbox", () -> CityPropBlock.create(CityPropBlock.Kind.MAILBOX));
    public static final RegistryObject<CityPropBlock> CITY_FIRE_HYDRANT = BLOCKS.register("city_fire_hydrant", () -> CityPropBlock.create(CityPropBlock.Kind.FIRE_HYDRANT));
    public static final RegistryObject<CityPropBlock> CITY_PARKING_METER = BLOCKS.register("city_parking_meter", () -> CityPropBlock.create(CityPropBlock.Kind.PARKING_METER));
    public static final RegistryObject<CityPopulationHubBlock> CITY_POPULATION_HUB =
            BLOCKS.register("city_population_hub", CityPopulationHubBlock::new);

    public static final RegistryObject<net.minecraft.world.item.Item> CITY_BENCH_ITEM = blockItem("city_bench", CITY_BENCH);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_TRASH_BIN_ITEM = blockItem("city_trash_bin", CITY_TRASH_BIN);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_STREET_LAMP_ITEM = blockItem("city_street_lamp", CITY_STREET_LAMP);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_BUS_STOP_SIGN_ITEM = blockItem("city_bus_stop_sign", CITY_BUS_STOP_SIGN);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_TRAFFIC_CONE_ITEM = blockItem("city_traffic_cone", CITY_TRAFFIC_CONE);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_MAILBOX_ITEM = blockItem("city_mailbox", CITY_MAILBOX);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_FIRE_HYDRANT_ITEM = blockItem("city_fire_hydrant", CITY_FIRE_HYDRANT);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_PARKING_METER_ITEM = blockItem("city_parking_meter", CITY_PARKING_METER);
    public static final RegistryObject<net.minecraft.world.item.Item> CITY_POPULATION_HUB_ITEM =
            blockItem("city_population_hub", CITY_POPULATION_HUB);

    public static final RegistryObject<CreativeModeTab> ITEMS_TAB = CREATIVE_TABS.register("items",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.huhumn.items"))
                    .icon(() -> new ItemStack(CITY_CAP.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(HUMAN_NPC_SPAWN_EGG.get());
                        output.accept(CITY_CAP.get());
                        output.accept(GAMBLER_HAT.get());
                        output.accept(URBAN_MASK.get());
                        output.accept(URBAN_HOODIE.get());
                        output.accept(UNDERCOVER_JACKET.get());
                        output.accept(URBAN_CARGO_TROUSERS.get());
                        output.accept(WITNESS_ENVELOPE.get());
                        output.accept(BURNER_PHONE.get());
                        output.accept(TACTICAL_HELMET.get());
                        output.accept(BALLISTIC_VEST.get());
                        output.accept(FIELD_TROUSERS.get());
                        output.accept(COMBAT_BOOTS.get());
                        output.accept(COFFEE.get());
                        output.accept(PAPER_CUP.get());
                        output.accept(CITY_NEWSPAPER.get());
                        output.accept(CIGARETTE.get());
                        output.accept(FIRST_AID_KIT.get());
                        output.accept(ADRENALINE_INJECTOR.get());
                        output.accept(CITY_BENCH_ITEM.get());
                        output.accept(CITY_TRASH_BIN_ITEM.get());
                        output.accept(CITY_STREET_LAMP_ITEM.get());
                        output.accept(CITY_BUS_STOP_SIGN_ITEM.get());
                        output.accept(CITY_TRAFFIC_CONE_ITEM.get());
                        output.accept(CITY_MAILBOX_ITEM.get());
                        output.accept(CITY_FIRE_HYDRANT_ITEM.get());
                        output.accept(CITY_PARKING_METER_ITEM.get());
                        output.accept(CITY_POPULATION_HUB_ITEM.get());
                    }).build());
    private static RegistryObject<net.minecraft.world.item.Item> blockItem(String id, RegistryObject<? extends Block> block) {
        return ITEMS.register(id, () -> new BlockItem(block.get(), new net.minecraft.world.item.Item.Properties()));
    }

    public Huhumn() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, UrbanPopulationManager.SPEC);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        NETWORK.messageBuilder(NpcActionPacket.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(NpcActionPacket::encode)
                .decoder(NpcActionPacket::decode)
                .consumerMainThread(NpcActionPacket::handle)
                .add();
        NETWORK.messageBuilder(ContractBoardRequestPacket.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ContractBoardRequestPacket::encode)
                .decoder(ContractBoardRequestPacket::decode)
                .consumerMainThread(ContractBoardRequestPacket::handle)
                .add();
        NETWORK.messageBuilder(ContractBoardDataPacket.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ContractBoardDataPacket::encode)
                .decoder(ContractBoardDataPacket::decode)
                .consumerMainThread(ContractBoardDataPacket::handle)
                .add();
        NETWORK.messageBuilder(ContractAcceptPacket.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ContractAcceptPacket::encode)
                .decoder(ContractAcceptPacket::decode)
                .consumerMainThread(ContractAcceptPacket::handle)
                .add();
        NETWORK.messageBuilder(ru.huhumn.network.ContractCancelPacket.class, 4, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ru.huhumn.network.ContractCancelPacket::encode)
                .decoder(ru.huhumn.network.ContractCancelPacket::decode)
                .consumerMainThread(ru.huhumn.network.ContractCancelPacket::handle)
                .add();
        NETWORK.messageBuilder(GearPurchasePacket.class, 5, NetworkDirection.PLAY_TO_SERVER)
                .encoder(GearPurchasePacket::encode)
                .decoder(GearPurchasePacket::decode)
                .consumerMainThread(GearPurchasePacket::handle)
                .add();
        ENTITIES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        CREATIVE_TABS.register(modBus);
        modBus.addListener(this::createAttributes);
        MinecraftForge.EVENT_BUS.register(this);
        TaCZCompat.register();
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("huhumn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("natural")
                        .then(Commands.literal("on").executes(context -> {
                            UrbanPopulationManager.setCommandOverride(true);
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Городские узлы населения Huhumn включены."), true);
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            UrbanPopulationManager.setCommandOverride(false);
                            context.getSource().sendSuccess(
                                    () -> Component.literal("Городские узлы населения Huhumn выключены."), true);
                            return 1;
                        }))
                        .then(Commands.literal("status").executes(context -> {
                            boolean enabled = UrbanPopulationManager.isEnabled();
                            Component state = Component.translatable(enabled
                                    ? "command.huhumn.enabled" : "command.huhumn.disabled");
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.huhumn.natural_status",
                                            state,
                                            UrbanPopulationManager.getSpawnRadius(),
                                            UrbanPopulationManager.getMaxLocalPopulation(),
                                            UrbanPopulationManager.getSpawnIntervalTicks(),
                                            UrbanPopulationManager.getGlobalScanCooldownTicks(),
                                            UrbanPopulationManager.getGlobalSpawnCooldownTicks(),
                                             UrbanPopulationManager.getSpawnDensityMultiplier()), false);
                            return 1;
                        })))
                .then(Commands.literal("cases")
                        .executes(context -> {
                            ServerLevel level = context.getSource().getLevel();
                            List<CrimeCaseSavedData.CaseRecord> cases =
                                    CrimeCaseSavedData.get(level).getRecent(level, 10);
                            if (cases.isEmpty()) {
                                context.getSource().sendSuccess(
                                        () -> Component.translatable("command.huhumn.cases.empty"), false);
                                return 0;
                            }
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.huhumn.cases.title",
                                            cases.size(), CrimeCaseSavedData.get(level).countOpen(level)), false);
                            for (CrimeCaseSavedData.CaseRecord record : cases) {
                                Component crime = Component.translatable("crime.huhumn." + record.getCrimeType());
                                Component status = Component.translatable(record.getStatusKey());
                                String suspect = record.hasKnownSuspect() ? record.getSuspectName()
                                        : Component.translatable("command.huhumn.cases.unknown_suspect").getString();
                                context.getSource().sendSuccess(
                                        () -> Component.translatable("command.huhumn.cases.entry",
                                                record.getId(), crime, status, record.getEvidenceScore(),
                                                suspect, record.getX(), record.getY(), record.getZ()), false);
                            }
                            return cases.size();
                        })
                        .then(Commands.literal("inspect")
                                .then(Commands.argument("id", IntegerArgumentType.integer(1))
                                        .executes(context -> {
                                            ServerLevel level = context.getSource().getLevel();
                                            int id = IntegerArgumentType.getInteger(context, "id");
                                            CrimeCaseSavedData.CaseRecord record =
                                                    CrimeCaseSavedData.get(level).getCase(id);
                                            if (record == null || !record.getDimension().equals(
                                                    level.dimension().location().toString())) {
                                                context.getSource().sendFailure(
                                                        Component.translatable("command.huhumn.cases.not_found", id));
                                                return 0;
                                            }
                                            Component crime = Component.translatable("crime.huhumn." + record.getCrimeType());
                                            Component status = Component.translatable(record.getStatusKey());
                                            String suspect = record.hasKnownSuspect() ? record.getSuspectName()
                                                    : Component.translatable("command.huhumn.cases.unknown_suspect").getString();
                                            String victim = record.getVictimName().isBlank()
                                                    ? Component.translatable("command.huhumn.cases.unknown_victim").getString()
                                                    : record.getVictimName();
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable("command.huhumn.cases.detail",
                                                            record.getId(), crime, status, victim, suspect,
                                                            record.getEvidenceScore(), record.getOfficersDispatched(),
                                                            record.getX(), record.getY(), record.getZ(),
                                                            record.hasBodyEvidence(), record.isSceneExamined()), false);
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable("command.huhumn.cases.witness_summary",
                                                            record.getWitnessCount(), record.getIdentifiedWitnessCount(),
                                                            record.getAverageWitnessReliability()), false);
                                            for (CrimeCaseSavedData.WitnessStatement witness : record.getWitnessStatements()) {
                                                Component recognition = Component.translatable(witness.identifiedSuspect()
                                                        ? "command.huhumn.cases.witness_identified"
                                                        : "command.huhumn.cases.witness_unidentified");
                                                context.getSource().sendSuccess(
                                                        () -> Component.translatable("command.huhumn.cases.witness_entry",
                                                                witness.getName(), recognition, witness.getReliability()), false);
                                            }
                                            return 1;
                                        }))))
                .then(Commands.literal("police")
                        .then(Commands.literal("on").executes(context -> {
                            PoliceManager.setEnabled(true);
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.huhumn.police_enabled"), true);
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            PoliceManager.setEnabled(false);
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.huhumn.police_disabled"), true);
                            return 1;
                        }))
                        .then(Commands.literal("status").executes(context -> {
                            boolean enabled = PoliceManager.isEnabled();
                            int nearby = PoliceManager.countNear(context.getSource().getLevel(),
                                    context.getSource().getPosition(), 48.0D);
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.huhumn.police_status",
                                            enabled ? Component.translatable("command.huhumn.enabled")
                                                    : Component.translatable("command.huhumn.disabled"),
                                            nearby), false);
                            return 1;
                        }))
                        .then(Commands.literal("dispatch")
                                .executes(context -> {
                                    int spawned = PoliceManager.dispatch(context.getSource().getLevel(),
                                            context.getSource().getPosition(), null, 2, 6);
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("command.huhumn.police_spawned", spawned), true);
                                    return spawned;
                                })
                                .then(Commands.argument("count", IntegerArgumentType.integer(1, 6))
                                        .executes(context -> {
                                            int count = IntegerArgumentType.getInteger(context, "count");
                                            int spawned = PoliceManager.dispatch(context.getSource().getLevel(),
                                                    context.getSource().getPosition(), null, count, 6);
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable("command.huhumn.police_spawned", spawned), true);
                                            return spawned;
                                        })))
                        .then(Commands.literal("clear").executes(context -> {
                            int removed = PoliceManager.clearNear(context.getSource().getLevel(),
                                    context.getSource().getPosition(), 128.0D);
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.huhumn.police_cleared", removed), true);
                            return removed;
                        }))));
    }

    /**
     * Old Huhumn static bodies may be present in saves created before the Visceral bridge.
     * With Visceral installed, they are hidden so they cannot float beside its real ragdoll.
     */
    @SubscribeEvent
    public void onLegacyCorpseJoin(EntityJoinLevelEvent event) {
        if (VisceralCompat.shouldDelegateNpcBodies()
                && event.getEntity() instanceof HumanCorpseEntity) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        CareerManager.copyOnClone(event.getOriginal(), event.getEntity(), event.isWasDeath());
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        UrbanPopulationManager.clearCommandOverride();
        UrbanPopulationManager.clearGlobalSpawnCooldowns();
        PoliceManager.clearOverride();
        ContractBoardRequestPacket.clearForServerStop();
        GunfireReactionManager.clearForServerStop();
    }

    /**
     * The mask and hood hide the face but do not erase suspicion already earned.
     * A witness also needs a useful view, enough light, and a reasonably close shooter.
     */
    private boolean isWearingStreetDisguise(Player player) {
        return player != null
                && player.getItemBySlot(EquipmentSlot.HEAD).is(URBAN_MASK.get())
                && (player.getItemBySlot(EquipmentSlot.CHEST).is(URBAN_HOODIE.get())
                    || player.getItemBySlot(EquipmentSlot.CHEST).is(UNDERCOVER_JACKET.get()));
    }

    private float calculateIdentificationChance(HumanNpcEntity witness, Player attacker,
                                                HumanNpcEntity victim) {
        if (witness == null || attacker == null || victim == null || attacker.isInvisible()) return 0.0F;
        double witnessDistance = Math.sqrt(witness.distanceToSqr(attacker));
        double attackerToVictim = Math.sqrt(attacker.distanceToSqr(victim));
        if (witnessDistance > 24.0D || attackerToVictim > 24.0D) return 0.0F;
        float distanceFactor;
        if (witnessDistance <= 5.0D) distanceFactor = 0.96F;
        else if (witnessDistance <= 9.0D) distanceFactor = 0.78F;
        else if (witnessDistance <= 13.0D) distanceFactor = 0.52F;
        else if (witnessDistance <= 17.0D) distanceFactor = 0.25F;
        else distanceFactor = 0.08F;
        int brightness = witness.level().getMaxLocalRawBrightness(witness.blockPosition());
        float lightFactor = brightness >= 11 ? 1.0F
                : brightness >= 7 ? 0.74F : brightness >= 4 ? 0.48F : 0.24F;
        float chance = distanceFactor * lightFactor;
        if (attackerToVictim > 12.0D) chance *= 0.22F;
        if (attackerToVictim > 19.0D) chance *= 0.12F;
        boolean mask = attacker.getItemBySlot(EquipmentSlot.HEAD).is(URBAN_MASK.get());
        boolean hood = attacker.getItemBySlot(EquipmentSlot.CHEST).is(URBAN_HOODIE.get());
        boolean coat = attacker.getItemBySlot(EquipmentSlot.CHEST).is(UNDERCOVER_JACKET.get());
        boolean distinctiveHeadwear = attacker.getItemBySlot(EquipmentSlot.HEAD).is(GAMBLER_HAT.get())
                || attacker.getItemBySlot(EquipmentSlot.HEAD).is(CITY_CAP.get());
        if (isWearingStreetDisguise(attacker)) chance *= hood ? 0.035F : 0.05F;
        else if (mask) chance *= 0.16F;
        else if (hood || coat) chance *= 0.76F;
        if (attacker.isCrouching()) chance *= 0.62F;
        // A distinctive hat is memorable, but it never makes identification certain.
        if (distinctiveHeadwear) chance = Math.min(0.10F, chance);
        return Math.max(0.0F, Math.min(0.98F, chance));
    }

    @SubscribeEvent
    public void onHumanNpcDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof HumanNpcEntity deceased)
                || deceased.isCorpse()
                || deceased.level().isClientSide
                || !(deceased.level() instanceof ServerLevel level)) {
            return;
        }

        final Player attacker;
        if (event.getSource().getEntity() instanceof Player player) {
            attacker = player;
        } else if (event.getSource().getEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof Player player) {
            attacker = player;
        } else {
            attacker = null;
        }

        // Visceral already creates the physics body for this death. Do not layer a second
        // stationary Huhumn entity over it; keep the old fallback only without that mod.
        HumanCorpseEntity body = null;
        if (!VisceralCompat.shouldDelegateNpcBodies()) {
            body = Huhumn.HUMAN_CORPSE.get().create(level);
            if (body != null) {
                body.copyIdentityFrom(deceased);
                body.moveTo(deceased.getX(), deceased.getY(), deceased.getZ(), deceased.getYRot(), 0.0F);
                body.setDeltaMovement(0.0D, 0.0D, 0.0D);
                if (!level.addFreshEntity(body)) body = null;
            }
        }

        // The entire local crowd hears/sees the fatal incident and runs. Direct sight of
        // both victim and attacker is still required before anyone can identify the killer.
        List<HumanNpcEntity> witnesses = level.getEntitiesOfClass(
                HumanNpcEntity.class,
                deceased.getBoundingBox().inflate(22.0D),
                witness -> witness != deceased && witness.isAlive()
                        && witness.distanceToSqr(deceased) <= 484.0D
        );
        witnesses.sort(Comparator.comparingDouble((HumanNpcEntity witness) -> witness.distanceToSqr(deceased)));
        if (witnesses.size() > 64) witnesses = witnesses.subList(0, 64);

        // Keep the death scene readable: no more than two NPCs shout during a single incident.
        int remainingSpeechSlots = 2;
        // A murder story can reach at most three existing acquaintances; hearsay never chains.
        int remainingMurderRumorSlots = 3;
        boolean attackerIdentifiedByWitness = false;
        boolean sceneObservedByCivilian = false;
        List<HumanNpcEntity> sceneWitnesses = new ArrayList<>();
        List<HumanNpcEntity> identifyingWitnesses = new ArrayList<>();

        for (HumanNpcEntity witness : witnesses) {
            boolean maySpeak = remainingSpeechSlots > 0;
            boolean seesVictim = witness.hasLineOfSight(deceased);
            if (seesVictim && !witness.isPoliceOfficer()) {
                sceneObservedByCivilian = true;
                sceneWitnesses.add(witness);
            }
            // Seeing both victim and offender is required to identify the killer.
            Player identifiedAttacker = null;
            if (attacker != null && seesVictim && witness.hasLineOfSight(attacker)) {
                float chance = calculateIdentificationChance(witness, attacker, deceased);
                if (level.getRandom().nextFloat() < chance) identifiedAttacker = attacker;
            }
            if (body != null && seesVictim && !witness.isSanitationWorker()) {
                body.markDiscoveredBy(witness.getUUID());
            }
            if (identifiedAttacker != null) {
                attackerIdentifiedByWitness = true;
                identifyingWitnesses.add(witness);
            }
            witness.witnessNpcDeath(deceased, identifiedAttacker, maySpeak);
            if (maySpeak) remainingSpeechSlots--;

            // Only an NPC who actually identified the offender may tell one acquaintance.
            if (identifiedAttacker != null && remainingMurderRumorSlots > 0
                    && witness.spreadMurderRumor(deceased, identifiedAttacker)) {
                remainingMurderRumorSlots--;
            }
        }
        if (attacker != null && attackerIdentifiedByWitness) {
            PoliceManager.reportCrime(level, attacker, deceased.position(), "murder",
                    sceneWitnesses, identifyingWitnesses);
        } else if (attacker != null && sceneObservedByCivilian) {
            // The death was witnessed, but no civilian had a clear view of the offender.
            // Send officers to the scene without leaking the killer's identity to the police.
            PoliceManager.reportUnidentifiedCrime(level, deceased.position(), "murder", sceneWitnesses);
        }
        CareerManager.onTargetDeath(level, deceased, attacker);
    }

    private void createAttributes(EntityAttributeCreationEvent event) {
        event.put(HUMAN_NPC.get(), HumanNpcEntity.createAttributes().build());
        event.put(HUMAN_CORPSE.get(), HumanNpcEntity.createAttributes().build());
    }

}
