// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.registries;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.RegistryLayer;
import net.minecraft.gametest.framework.BuiltinTestFunctions;
import net.minecraft.world.item.slot.SlotSources;
import net.minecraft.world.attribute.AttributeTypes;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.server.permissions.PermissionCheckTypes;
import net.minecraft.server.permissions.PermissionTypes;
import net.minecraft.server.dialog.body.DialogBodyTypes;
import net.minecraft.server.dialog.input.InputControlTypes;
import net.minecraft.server.dialog.action.ActionTypes;
import net.minecraft.server.dialog.DialogTypes;
import net.minecraft.world.entity.variant.SpawnConditions;
import net.minecraft.server.jsonrpc.IncomingRpcMethods;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.display.SlotDisplays;
import net.minecraft.world.item.crafting.display.RecipeDisplays;
import net.minecraft.world.item.enchantment.providers.EnchantmentProviderTypes;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.advancements.criterion.EntitySubPredicates;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.numbers.NumberFormatTypes;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBindings;
import net.minecraft.world.level.block.BlockTypes;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.chunk.ChunkGenerators;
import net.minecraft.world.level.biome.BiomeSources;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.world.effect.MobEffects;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProviders;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProviders;
import net.minecraft.server.jsonrpc.OutgoingRpcMethods;
import net.minecraft.core.HolderGetter;
import java.util.Objects;
import net.minecraft.util.Util;
import java.util.Iterator;
import io.papermc.paper.registry.PaperRegistryListenerManager;
import net.minecraft.core.RegistrationInfo;
import io.papermc.paper.registry.PaperRegistryAccess;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.core.MappedRegistry;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.gametest.framework.GameTestHelper;
import java.util.function.Consumer;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.attribute.AttributeType;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.input.InputControl;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.world.entity.variant.SpawnCondition;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.server.jsonrpc.OutgoingRpcMethod;
import net.minecraft.server.jsonrpc.IncomingRpcMethod;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.advancements.criterion.EntitySubPredicate;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.numbers.NumberFormatType;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasBinding;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.biome.BiomeSource;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSizeType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;
import net.minecraft.world.level.levelgen.heightproviders.HeightProviderType;
import net.minecraft.util.valueproviders.IntProviderType;
import net.minecraft.util.valueproviders.FloatProviderType;
import net.minecraft.world.level.storage.loot.providers.score.LootScoreProviderType;
import net.minecraft.world.level.storage.loot.providers.nbt.LootNbtProviderType;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.stats.StatType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.world.level.gameevent.PositionSourceType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTestType;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifierType;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.WritableRegistry;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.slf4j.Logger;

public class BuiltInRegistries
{
    private static final Logger LOGGER;
    private static final Map<Identifier, Supplier<?>> LOADERS;
    private static final WritableRegistry<WritableRegistry<?>> WRITABLE_REGISTRY;
    public static final DefaultedRegistry<GameEvent> GAME_EVENT;
    public static final Registry<SoundEvent> SOUND_EVENT;
    public static final DefaultedRegistry<Fluid> FLUID;
    public static final Registry<MobEffect> MOB_EFFECT;
    public static final DefaultedRegistry<Block> BLOCK;
    public static final Registry<DebugSubscription<?>> DEBUG_SUBSCRIPTION;
    public static final DefaultedRegistry<EntityType<?>> ENTITY_TYPE;
    public static final DefaultedRegistry<Item> ITEM;
    public static final Registry<Potion> POTION;
    public static final Registry<ParticleType<?>> PARTICLE_TYPE;
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE;
    public static final Registry<Identifier> CUSTOM_STAT;
    public static final DefaultedRegistry<ChunkStatus> CHUNK_STATUS;
    public static final Registry<RuleTestType<?>> RULE_TEST;
    public static final Registry<RuleBlockEntityModifierType<?>> RULE_BLOCK_ENTITY_MODIFIER;
    public static final Registry<PosRuleTestType<?>> POS_RULE_TEST;
    public static final Registry<MenuType<?>> MENU;
    public static final Registry<RecipeType<?>> RECIPE_TYPE;
    public static final Registry<RecipeSerializer<?>> RECIPE_SERIALIZER;
    public static final Registry<Attribute> ATTRIBUTE;
    public static final Registry<PositionSourceType<?>> POSITION_SOURCE_TYPE;
    public static final Registry<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPE;
    public static final Registry<StatType<?>> STAT_TYPE;
    public static final DefaultedRegistry<VillagerType> VILLAGER_TYPE;
    public static final DefaultedRegistry<VillagerProfession> VILLAGER_PROFESSION;
    public static final Registry<PoiType> POINT_OF_INTEREST_TYPE;
    public static final DefaultedRegistry<MemoryModuleType<?>> MEMORY_MODULE_TYPE;
    public static final DefaultedRegistry<SensorType<?>> SENSOR_TYPE;
    public static final Registry<Activity> ACTIVITY;
    public static final Registry<LootPoolEntryType> LOOT_POOL_ENTRY_TYPE;
    public static final Registry<LootItemFunctionType<?>> LOOT_FUNCTION_TYPE;
    public static final Registry<LootItemConditionType> LOOT_CONDITION_TYPE;
    public static final Registry<LootNumberProviderType> LOOT_NUMBER_PROVIDER_TYPE;
    public static final Registry<LootNbtProviderType> LOOT_NBT_PROVIDER_TYPE;
    public static final Registry<LootScoreProviderType> LOOT_SCORE_PROVIDER_TYPE;
    public static final Registry<FloatProviderType<?>> FLOAT_PROVIDER_TYPE;
    public static final Registry<IntProviderType<?>> INT_PROVIDER_TYPE;
    public static final Registry<HeightProviderType<?>> HEIGHT_PROVIDER_TYPE;
    public static final Registry<BlockPredicateType<?>> BLOCK_PREDICATE_TYPE;
    public static final Registry<WorldCarver<?>> CARVER;
    public static final Registry<Feature<?>> FEATURE;
    public static final Registry<StructurePlacementType<?>> STRUCTURE_PLACEMENT;
    public static final Registry<StructurePieceType> STRUCTURE_PIECE;
    public static final Registry<StructureType<?>> STRUCTURE_TYPE;
    public static final Registry<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPE;
    public static final Registry<BlockStateProviderType<?>> BLOCKSTATE_PROVIDER_TYPE;
    public static final Registry<FoliagePlacerType<?>> FOLIAGE_PLACER_TYPE;
    public static final Registry<TrunkPlacerType<?>> TRUNK_PLACER_TYPE;
    public static final Registry<RootPlacerType<?>> ROOT_PLACER_TYPE;
    public static final Registry<TreeDecoratorType<?>> TREE_DECORATOR_TYPE;
    public static final Registry<FeatureSizeType<?>> FEATURE_SIZE_TYPE;
    public static final Registry<MapCodec<? extends BiomeSource>> BIOME_SOURCE;
    public static final Registry<MapCodec<? extends ChunkGenerator>> CHUNK_GENERATOR;
    public static final Registry<MapCodec<? extends SurfaceRules.ConditionSource>> MATERIAL_CONDITION;
    public static final Registry<MapCodec<? extends SurfaceRules.RuleSource>> MATERIAL_RULE;
    public static final Registry<MapCodec<? extends DensityFunction>> DENSITY_FUNCTION_TYPE;
    public static final Registry<MapCodec<? extends Block>> BLOCK_TYPE;
    public static final Registry<StructureProcessorType<?>> STRUCTURE_PROCESSOR;
    public static final Registry<StructurePoolElementType<?>> STRUCTURE_POOL_ELEMENT;
    public static final Registry<MapCodec<? extends PoolAliasBinding>> POOL_ALIAS_BINDING_TYPE;
    public static final Registry<DecoratedPotPattern> DECORATED_POT_PATTERN;
    public static final Registry<CreativeModeTab> CREATIVE_MODE_TAB;
    public static final Registry<CriterionTrigger<?>> TRIGGER_TYPES;
    public static final Registry<NumberFormatType<?>> NUMBER_FORMAT_TYPE;
    public static final Registry<DataComponentType<?>> DATA_COMPONENT_TYPE;
    public static final Registry<GameRule<?>> GAME_RULE;
    public static final Registry<MapCodec<? extends EntitySubPredicate>> ENTITY_SUB_PREDICATE_TYPE;
    public static final Registry<DataComponentPredicate.Type<?>> DATA_COMPONENT_PREDICATE_TYPE;
    public static final Registry<MapDecorationType> MAP_DECORATION_TYPE;
    public static final Registry<DataComponentType<?>> ENCHANTMENT_EFFECT_COMPONENT_TYPE;
    public static final Registry<MapCodec<? extends LevelBasedValue>> ENCHANTMENT_LEVEL_BASED_VALUE_TYPE;
    public static final Registry<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECT_TYPE;
    public static final Registry<MapCodec<? extends EnchantmentLocationBasedEffect>> ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE;
    public static final Registry<MapCodec<? extends EnchantmentValueEffect>> ENCHANTMENT_VALUE_EFFECT_TYPE;
    public static final Registry<MapCodec<? extends EnchantmentProvider>> ENCHANTMENT_PROVIDER_TYPE;
    public static final Registry<ConsumeEffect.Type<?>> CONSUME_EFFECT_TYPE;
    public static final Registry<RecipeDisplay.Type<?>> RECIPE_DISPLAY;
    public static final Registry<SlotDisplay.Type<?>> SLOT_DISPLAY;
    public static final Registry<RecipeBookCategory> RECIPE_BOOK_CATEGORY;
    public static final Registry<TicketType> TICKET_TYPE;
    public static final Registry<IncomingRpcMethod<?, ?>> INCOMING_RPC_METHOD;
    public static final Registry<OutgoingRpcMethod<?, ?>> OUTGOING_RPC_METHOD;
    public static final Registry<MapCodec<? extends TestEnvironmentDefinition>> TEST_ENVIRONMENT_DEFINITION_TYPE;
    public static final Registry<MapCodec<? extends GameTestInstance>> TEST_INSTANCE_TYPE;
    public static final Registry<MapCodec<? extends SpawnCondition>> SPAWN_CONDITION_TYPE;
    public static final Registry<MapCodec<? extends Dialog>> DIALOG_TYPE;
    public static final Registry<MapCodec<? extends Action>> DIALOG_ACTION_TYPE;
    public static final Registry<MapCodec<? extends InputControl>> INPUT_CONTROL_TYPE;
    public static final Registry<MapCodec<? extends DialogBody>> DIALOG_BODY_TYPE;
    public static final Registry<MapCodec<? extends Permission>> PERMISSION_TYPE;
    public static final Registry<MapCodec<? extends PermissionCheck>> PERMISSION_CHECK_TYPE;
    public static final Registry<EnvironmentAttribute<?>> ENVIRONMENT_ATTRIBUTE;
    public static final Registry<AttributeType<?>> ATTRIBUTE_TYPE;
    public static final Registry<MapCodec<? extends SlotSource>> SLOT_SOURCE_TYPE;
    public static final Registry<Consumer<GameTestHelper>> TEST_FUNCTION;
    public static final Registry<? extends Registry<?>> REGISTRY;
    public static final Conversions STATIC_ACCESS_CONVERSIONS;
    
    private static <T> Registry<T> registerSimple(final ResourceKey<? extends Registry<T>> registryKey, final RegistryBootstrap<T> bootstrap) {
        return internalRegister(registryKey, new MappedRegistry(registryKey, Lifecycle.stable(), false), bootstrap);
    }
    
    private static <T> Registry<T> registerSimpleWithIntrusiveHolders(final ResourceKey<? extends Registry<T>> registryKey, final RegistryBootstrap<T> bootstrap) {
        return internalRegister(registryKey, new MappedRegistry(registryKey, Lifecycle.stable(), true), bootstrap);
    }
    
    private static <T> DefaultedRegistry<T> registerDefaulted(final ResourceKey<? extends Registry<T>> registryKey, final String defaultKey, final RegistryBootstrap<T> bootstrap) {
        return internalRegister(registryKey, new DefaultedMappedRegistry(defaultKey, registryKey, Lifecycle.stable(), false), bootstrap);
    }
    
    private static <T> DefaultedRegistry<T> registerDefaultedWithIntrusiveHolders(final ResourceKey<? extends Registry<T>> registryKey, final String defaultKey, final RegistryBootstrap<T> bootstrap) {
        return internalRegister(registryKey, new DefaultedMappedRegistry(defaultKey, registryKey, Lifecycle.stable(), true), bootstrap);
    }
    
    private static <T, R extends WritableRegistry<T>> R internalRegister(final ResourceKey<? extends Registry<T>> registryKey, final R registry, final RegistryBootstrap<T> bootstrap) {
        Bootstrap.checkBootstrapCalled(() -> "registry " + String.valueOf(registryKey.identifier()));
        PaperRegistryAccess.instance().registerRegistry((Registry<Object>)registry);
        final Identifier identifier = registryKey.identifier();
        BuiltInRegistries.LOADERS.put(identifier, () -> bootstrap.run(registry));
        BuiltInRegistries.WRITABLE_REGISTRY.register((ResourceKey<WritableRegistry<?>>)registryKey, registry, RegistrationInfo.BUILT_IN);
        return registry;
    }
    
    public static void bootStrap() {
        bootStrap(() -> {});
    }
    
    public static void bootStrap(final Runnable runnable) {
        BuiltInRegistries.REGISTRY.freeze();
        createContents();
        runnable.run();
        freeze();
        validate(BuiltInRegistries.REGISTRY);
    }
    
    private static void createContents() {
        try {
            Class.forName(org.bukkit.Registry.class.getName());
        }
        catch (final ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }
        BuiltInRegistries.LOADERS.forEach((identifier, supplier) -> {
            if (supplier.get() == null) {
                BuiltInRegistries.LOGGER.error("Unable to bootstrap registry '{}'", identifier);
            }
            PaperRegistryAccess.instance().lockReferenceHolders((ResourceKey<? extends Registry<Object>>)ResourceKey.createRegistryKey(identifier));
        });
    }
    
    private static void freeze() {
        BuiltInRegistries.REGISTRY.freeze();
        for (final Registry<?> registry : BuiltInRegistries.REGISTRY) {
            bindBootstrappedTagsToEmpty(registry);
            PaperRegistryListenerManager.INSTANCE.runFreezeListeners((ResourceKey<? extends Registry<Object>>)registry.key(), BuiltInRegistries.STATIC_ACCESS_CONVERSIONS);
            registry.freeze();
        }
    }
    
    private static <T extends Registry<?>> void validate(final Registry<T> registry) {
        registry.forEach(registry1 -> {
            if (registry1.keySet().isEmpty()) {
                Util.logAndPauseIfInIde("Registry '" + String.valueOf(registry.getKey(registry1)) + "' was empty after loading");
            }
            if (registry1 instanceof final DefaultedRegistry defaultedRegistry) {
                final Identifier defaultKey = defaultedRegistry.getDefaultKey();
                Objects.requireNonNull(registry1.getValue(defaultKey), "Missing default of DefaultedMappedRegistry: " + String.valueOf(defaultKey));
            }
        });
    }
    
    public static <T> HolderGetter<T> acquireBootstrapRegistrationLookup(final Registry<T> registry) {
        return ((WritableRegistry)registry).createRegistrationLookup();
    }
    
    private static void bindBootstrappedTagsToEmpty(final Registry<?> registry) {
        ((MappedRegistry)registry).bindAllTagsToEmpty();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        LOADERS = Maps.newLinkedHashMap();
        WRITABLE_REGISTRY = new MappedRegistry<WritableRegistry<?>>((ResourceKey<? extends Registry<WritableRegistry<?>>>)ResourceKey.createRegistryKey(Registries.ROOT_REGISTRY_NAME), Lifecycle.stable());
        GAME_EVENT = registerDefaulted(Registries.GAME_EVENT, "step", GameEvent::bootstrap);
        SOUND_EVENT = registerSimple(Registries.SOUND_EVENT, registry -> SoundEvents.ITEM_PICKUP);
        FLUID = registerDefaultedWithIntrusiveHolders(Registries.FLUID, "empty", registry -> Fluids.EMPTY);
        MOB_EFFECT = registerSimple(Registries.MOB_EFFECT, MobEffects::bootstrap);
        BLOCK = registerDefaultedWithIntrusiveHolders(Registries.BLOCK, "air", registry -> Blocks.AIR);
        DEBUG_SUBSCRIPTION = registerSimple(Registries.DEBUG_SUBSCRIPTION, DebugSubscriptions::bootstrap);
        ENTITY_TYPE = registerDefaultedWithIntrusiveHolders(Registries.ENTITY_TYPE, "pig", registry -> EntityType.PIG);
        ITEM = registerDefaultedWithIntrusiveHolders(Registries.ITEM, "air", registry -> Items.AIR);
        POTION = registerSimple(Registries.POTION, Potions::bootstrap);
        PARTICLE_TYPE = registerSimple(Registries.PARTICLE_TYPE, registry -> ParticleTypes.BLOCK);
        BLOCK_ENTITY_TYPE = registerSimpleWithIntrusiveHolders(Registries.BLOCK_ENTITY_TYPE, registry -> BlockEntityType.FURNACE);
        CUSTOM_STAT = registerSimple(Registries.CUSTOM_STAT, registry -> Stats.JUMP);
        CHUNK_STATUS = registerDefaulted(Registries.CHUNK_STATUS, "empty", registry -> ChunkStatus.EMPTY);
        RULE_TEST = registerSimple(Registries.RULE_TEST, registry -> RuleTestType.ALWAYS_TRUE_TEST);
        RULE_BLOCK_ENTITY_MODIFIER = registerSimple(Registries.RULE_BLOCK_ENTITY_MODIFIER, registry -> RuleBlockEntityModifierType.PASSTHROUGH);
        POS_RULE_TEST = registerSimple(Registries.POS_RULE_TEST, registry -> PosRuleTestType.ALWAYS_TRUE_TEST);
        MENU = registerSimple(Registries.MENU, registry -> MenuType.ANVIL);
        RECIPE_TYPE = registerSimple(Registries.RECIPE_TYPE, registry -> RecipeType.CRAFTING);
        RECIPE_SERIALIZER = registerSimple(Registries.RECIPE_SERIALIZER, registry -> RecipeSerializer.SHAPELESS_RECIPE);
        ATTRIBUTE = registerSimple(Registries.ATTRIBUTE, Attributes::bootstrap);
        POSITION_SOURCE_TYPE = registerSimple(Registries.POSITION_SOURCE_TYPE, registry -> PositionSourceType.BLOCK);
        COMMAND_ARGUMENT_TYPE = registerSimple(Registries.COMMAND_ARGUMENT_TYPE, ArgumentTypeInfos::bootstrap);
        STAT_TYPE = registerSimple(Registries.STAT_TYPE, registry -> Stats.ITEM_USED);
        VILLAGER_TYPE = registerDefaulted(Registries.VILLAGER_TYPE, "plains", VillagerType::bootstrap);
        VILLAGER_PROFESSION = registerDefaulted(Registries.VILLAGER_PROFESSION, "none", VillagerProfession::bootstrap);
        POINT_OF_INTEREST_TYPE = registerSimple(Registries.POINT_OF_INTEREST_TYPE, PoiTypes::bootstrap);
        MEMORY_MODULE_TYPE = registerDefaulted(Registries.MEMORY_MODULE_TYPE, "dummy", registry -> MemoryModuleType.DUMMY);
        SENSOR_TYPE = registerDefaulted(Registries.SENSOR_TYPE, "dummy", registry -> SensorType.DUMMY);
        ACTIVITY = registerSimple(Registries.ACTIVITY, registry -> Activity.IDLE);
        LOOT_POOL_ENTRY_TYPE = registerSimple(Registries.LOOT_POOL_ENTRY_TYPE, registry -> LootPoolEntries.EMPTY);
        LOOT_FUNCTION_TYPE = registerSimple(Registries.LOOT_FUNCTION_TYPE, registry -> LootItemFunctions.SET_COUNT);
        LOOT_CONDITION_TYPE = registerSimple(Registries.LOOT_CONDITION_TYPE, registry -> LootItemConditions.INVERTED);
        LOOT_NUMBER_PROVIDER_TYPE = registerSimple(Registries.LOOT_NUMBER_PROVIDER_TYPE, registry -> NumberProviders.CONSTANT);
        LOOT_NBT_PROVIDER_TYPE = registerSimple(Registries.LOOT_NBT_PROVIDER_TYPE, registry -> NbtProviders.CONTEXT);
        LOOT_SCORE_PROVIDER_TYPE = registerSimple(Registries.LOOT_SCORE_PROVIDER_TYPE, registry -> ScoreboardNameProviders.CONTEXT);
        FLOAT_PROVIDER_TYPE = registerSimple(Registries.FLOAT_PROVIDER_TYPE, registry -> FloatProviderType.CONSTANT);
        INT_PROVIDER_TYPE = registerSimple(Registries.INT_PROVIDER_TYPE, registry -> IntProviderType.CONSTANT);
        HEIGHT_PROVIDER_TYPE = registerSimple(Registries.HEIGHT_PROVIDER_TYPE, registry -> HeightProviderType.CONSTANT);
        BLOCK_PREDICATE_TYPE = registerSimple(Registries.BLOCK_PREDICATE_TYPE, registry -> BlockPredicateType.NOT);
        CARVER = registerSimple(Registries.CARVER, registry -> WorldCarver.CAVE);
        FEATURE = registerSimple(Registries.FEATURE, registry -> Feature.ORE);
        STRUCTURE_PLACEMENT = registerSimple(Registries.STRUCTURE_PLACEMENT, registry -> StructurePlacementType.RANDOM_SPREAD);
        STRUCTURE_PIECE = registerSimple(Registries.STRUCTURE_PIECE, registry -> StructurePieceType.MINE_SHAFT_ROOM);
        STRUCTURE_TYPE = registerSimple(Registries.STRUCTURE_TYPE, registry -> StructureType.JIGSAW);
        PLACEMENT_MODIFIER_TYPE = registerSimple(Registries.PLACEMENT_MODIFIER_TYPE, registry -> PlacementModifierType.COUNT);
        BLOCKSTATE_PROVIDER_TYPE = registerSimple(Registries.BLOCK_STATE_PROVIDER_TYPE, registry -> BlockStateProviderType.SIMPLE_STATE_PROVIDER);
        FOLIAGE_PLACER_TYPE = registerSimple(Registries.FOLIAGE_PLACER_TYPE, registry -> FoliagePlacerType.BLOB_FOLIAGE_PLACER);
        TRUNK_PLACER_TYPE = registerSimple(Registries.TRUNK_PLACER_TYPE, registry -> TrunkPlacerType.STRAIGHT_TRUNK_PLACER);
        ROOT_PLACER_TYPE = registerSimple(Registries.ROOT_PLACER_TYPE, registry -> RootPlacerType.MANGROVE_ROOT_PLACER);
        TREE_DECORATOR_TYPE = registerSimple(Registries.TREE_DECORATOR_TYPE, registry -> TreeDecoratorType.LEAVE_VINE);
        FEATURE_SIZE_TYPE = registerSimple(Registries.FEATURE_SIZE_TYPE, registry -> FeatureSizeType.TWO_LAYERS_FEATURE_SIZE);
        BIOME_SOURCE = registerSimple(Registries.BIOME_SOURCE, BiomeSources::bootstrap);
        CHUNK_GENERATOR = registerSimple(Registries.CHUNK_GENERATOR, ChunkGenerators::bootstrap);
        MATERIAL_CONDITION = registerSimple(Registries.MATERIAL_CONDITION, SurfaceRules.ConditionSource::bootstrap);
        MATERIAL_RULE = registerSimple(Registries.MATERIAL_RULE, SurfaceRules.RuleSource::bootstrap);
        DENSITY_FUNCTION_TYPE = registerSimple(Registries.DENSITY_FUNCTION_TYPE, DensityFunctions::bootstrap);
        BLOCK_TYPE = registerSimple(Registries.BLOCK_TYPE, BlockTypes::bootstrap);
        STRUCTURE_PROCESSOR = registerSimple(Registries.STRUCTURE_PROCESSOR, registry -> StructureProcessorType.BLOCK_IGNORE);
        STRUCTURE_POOL_ELEMENT = registerSimple(Registries.STRUCTURE_POOL_ELEMENT, registry -> StructurePoolElementType.EMPTY);
        POOL_ALIAS_BINDING_TYPE = registerSimple(Registries.POOL_ALIAS_BINDING, PoolAliasBindings::bootstrap);
        DECORATED_POT_PATTERN = registerSimple(Registries.DECORATED_POT_PATTERN, DecoratedPotPatterns::bootstrap);
        CREATIVE_MODE_TAB = registerSimple(Registries.CREATIVE_MODE_TAB, CreativeModeTabs::bootstrap);
        TRIGGER_TYPES = registerSimple(Registries.TRIGGER_TYPE, CriteriaTriggers::bootstrap);
        NUMBER_FORMAT_TYPE = registerSimple(Registries.NUMBER_FORMAT_TYPE, NumberFormatTypes::bootstrap);
        DATA_COMPONENT_TYPE = registerSimple(Registries.DATA_COMPONENT_TYPE, DataComponents::bootstrap);
        GAME_RULE = registerSimple(Registries.GAME_RULE, GameRules::bootstrap);
        ENTITY_SUB_PREDICATE_TYPE = registerSimple(Registries.ENTITY_SUB_PREDICATE_TYPE, EntitySubPredicates::bootstrap);
        DATA_COMPONENT_PREDICATE_TYPE = registerSimple(Registries.DATA_COMPONENT_PREDICATE_TYPE, DataComponentPredicates::bootstrap);
        MAP_DECORATION_TYPE = registerSimple(Registries.MAP_DECORATION_TYPE, MapDecorationTypes::bootstrap);
        ENCHANTMENT_EFFECT_COMPONENT_TYPE = registerSimple(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, EnchantmentEffectComponents::bootstrap);
        ENCHANTMENT_LEVEL_BASED_VALUE_TYPE = registerSimple(Registries.ENCHANTMENT_LEVEL_BASED_VALUE_TYPE, LevelBasedValue::bootstrap);
        ENCHANTMENT_ENTITY_EFFECT_TYPE = registerSimple(Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnchantmentEntityEffect::bootstrap);
        ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE = registerSimple(Registries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE, EnchantmentLocationBasedEffect::bootstrap);
        ENCHANTMENT_VALUE_EFFECT_TYPE = registerSimple(Registries.ENCHANTMENT_VALUE_EFFECT_TYPE, EnchantmentValueEffect::bootstrap);
        ENCHANTMENT_PROVIDER_TYPE = registerSimple(Registries.ENCHANTMENT_PROVIDER_TYPE, EnchantmentProviderTypes::bootstrap);
        CONSUME_EFFECT_TYPE = registerSimple(Registries.CONSUME_EFFECT_TYPE, registry -> ConsumeEffect.Type.APPLY_EFFECTS);
        RECIPE_DISPLAY = registerSimple(Registries.RECIPE_DISPLAY, RecipeDisplays::bootstrap);
        SLOT_DISPLAY = registerSimple(Registries.SLOT_DISPLAY, SlotDisplays::bootstrap);
        RECIPE_BOOK_CATEGORY = registerSimple(Registries.RECIPE_BOOK_CATEGORY, RecipeBookCategories::bootstrap);
        TICKET_TYPE = registerSimple(Registries.TICKET_TYPE, registry -> TicketType.UNKNOWN);
        INCOMING_RPC_METHOD = registerSimple(Registries.INCOMING_RPC_METHOD, IncomingRpcMethods::bootstrap);
        OUTGOING_RPC_METHOD = registerSimple(Registries.OUTGOING_RPC_METHOD, registry -> OutgoingRpcMethods.SERVER_STARTED);
        TEST_ENVIRONMENT_DEFINITION_TYPE = registerSimple(Registries.TEST_ENVIRONMENT_DEFINITION_TYPE, TestEnvironmentDefinition::bootstrap);
        TEST_INSTANCE_TYPE = registerSimple(Registries.TEST_INSTANCE_TYPE, GameTestInstance::bootstrap);
        SPAWN_CONDITION_TYPE = registerSimple(Registries.SPAWN_CONDITION_TYPE, SpawnConditions::bootstrap);
        DIALOG_TYPE = registerSimple(Registries.DIALOG_TYPE, DialogTypes::bootstrap);
        DIALOG_ACTION_TYPE = registerSimple(Registries.DIALOG_ACTION_TYPE, ActionTypes::bootstrap);
        INPUT_CONTROL_TYPE = registerSimple(Registries.INPUT_CONTROL_TYPE, InputControlTypes::bootstrap);
        DIALOG_BODY_TYPE = registerSimple(Registries.DIALOG_BODY_TYPE, DialogBodyTypes::bootstrap);
        PERMISSION_TYPE = registerSimple(Registries.PERMISSION_TYPE, PermissionTypes::bootstrap);
        PERMISSION_CHECK_TYPE = registerSimple(Registries.PERMISSION_CHECK_TYPE, PermissionCheckTypes::bootstrap);
        ENVIRONMENT_ATTRIBUTE = registerSimple(Registries.ENVIRONMENT_ATTRIBUTE, EnvironmentAttributes::bootstrap);
        ATTRIBUTE_TYPE = registerSimple(Registries.ATTRIBUTE_TYPE, AttributeTypes::bootstrap);
        SLOT_SOURCE_TYPE = registerSimple(Registries.SLOT_SOURCE_TYPE, SlotSources::bootstrap);
        TEST_FUNCTION = registerSimple(Registries.TEST_FUNCTION, BuiltinTestFunctions::bootstrap);
        REGISTRY = BuiltInRegistries.WRITABLE_REGISTRY;
        STATIC_ACCESS_CONVERSIONS = new Conversions(new RegistryOps.HolderLookupAdapter(RegistryLayer.STATIC_ACCESS));
    }
    
    @FunctionalInterface
    interface RegistryBootstrap<T>
    {
        Object run(final Registry<T> p0);
    }
}
