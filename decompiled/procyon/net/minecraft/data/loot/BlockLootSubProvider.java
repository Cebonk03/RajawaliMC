// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.loot;

import java.util.function.Function;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.DoorBlock;
import java.util.Iterator;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.HashSet;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
import net.minecraft.world.level.block.SegmentableBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.core.BlockPos;
import net.minecraft.advancements.criterion.BlockPredicate;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.block.MossyCarpetBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import java.util.HashMap;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import net.minecraft.advancements.criterion.EnchantmentPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import java.util.Set;
import net.minecraft.core.HolderLookup;

public abstract class BlockLootSubProvider implements LootTableSubProvider
{
    protected final HolderLookup.Provider registries;
    protected final Set<Item> explosionResistant;
    protected final FeatureFlagSet enabledFeatures;
    protected final Map<ResourceKey<LootTable>, LootTable.Builder> map;
    protected static final float[] NORMAL_LEAVES_SAPLING_CHANCES;
    private static final float[] NORMAL_LEAVES_STICK_CHANCES;
    
    protected LootItemCondition.Builder hasSilkTouch() {
        return MatchTool.toolMatches(ItemPredicate.Builder.item().withComponents(DataComponentMatchers.Builder.components().partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(this.registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), MinMaxBounds.Ints.atLeast(1))))).build()));
    }
    
    protected LootItemCondition.Builder doesNotHaveSilkTouch() {
        return this.hasSilkTouch().invert();
    }
    
    protected LootItemCondition.Builder hasShears() {
        return MatchTool.toolMatches(ItemPredicate.Builder.item().of((HolderGetter<Item>)this.registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ITEM), Items.SHEARS));
    }
    
    private LootItemCondition.Builder hasShearsOrSilkTouch() {
        return this.hasShears().or(this.hasSilkTouch());
    }
    
    private LootItemCondition.Builder doesNotHaveShearsOrSilkTouch() {
        return this.hasShearsOrSilkTouch().invert();
    }
    
    protected BlockLootSubProvider(final Set<Item> explosionResistant, final FeatureFlagSet enabledFeatures, final HolderLookup.Provider registries) {
        this(explosionResistant, enabledFeatures, new HashMap<ResourceKey<LootTable>, LootTable.Builder>(), registries);
    }
    
    protected BlockLootSubProvider(final Set<Item> explosionResistant, final FeatureFlagSet enabledFeatures, final Map<ResourceKey<LootTable>, LootTable.Builder> map, final HolderLookup.Provider registries) {
        this.explosionResistant = explosionResistant;
        this.enabledFeatures = enabledFeatures;
        this.map = map;
        this.registries = registries;
    }
    
    protected <T extends FunctionUserBuilder<T>> T applyExplosionDecay(final ItemLike item, final FunctionUserBuilder<T> functionBuilder) {
        return this.explosionResistant.contains(item.asItem()) ? functionBuilder.unwrap() : functionBuilder.apply(ApplyExplosionDecay.explosionDecay());
    }
    
    protected <T extends ConditionUserBuilder<T>> T applyExplosionCondition(final ItemLike item, final ConditionUserBuilder<T> conditionBuilder) {
        return this.explosionResistant.contains(item.asItem()) ? conditionBuilder.unwrap() : conditionBuilder.when(ExplosionCondition.survivesExplosion());
    }
    
    public LootTable.Builder createSingleItemTable(final ItemLike item) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(item, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(item))));
    }
    
    private static LootTable.Builder createSelfDropDispatchTable(final Block block, final LootItemCondition.Builder conditionBuilder, final LootPoolEntryContainer.Builder<?> alternativeBuilder) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(block).when(conditionBuilder).otherwise(alternativeBuilder)));
    }
    
    protected LootTable.Builder createSilkTouchDispatchTable(final Block block, final LootPoolEntryContainer.Builder<?> builder) {
        return createSelfDropDispatchTable(block, this.hasSilkTouch(), builder);
    }
    
    protected LootTable.Builder createShearsDispatchTable(final Block block, final LootPoolEntryContainer.Builder<?> builder) {
        return createSelfDropDispatchTable(block, this.hasShears(), builder);
    }
    
    protected LootTable.Builder createSilkTouchOrShearsDispatchTable(final Block block, final LootPoolEntryContainer.Builder<?> builder) {
        return createSelfDropDispatchTable(block, this.hasShearsOrSilkTouch(), builder);
    }
    
    protected LootTable.Builder createSingleItemTableWithSilkTouch(final Block block, final ItemLike item) {
        return this.createSilkTouchDispatchTable(block, this.applyExplosionCondition(block, LootItem.lootTableItem(item)));
    }
    
    protected LootTable.Builder createSingleItemTable(final ItemLike item, final NumberProvider count) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(this.applyExplosionDecay(item, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(count)))));
    }
    
    protected LootTable.Builder createSingleItemTableWithSilkTouch(final Block block, final ItemLike item, final NumberProvider count) {
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(count))));
    }
    
    private LootTable.Builder createSilkTouchOnlyTable(final ItemLike item) {
        return LootTable.lootTable().withPool(LootPool.lootPool().when(this.hasSilkTouch()).setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(item)));
    }
    
    private LootTable.Builder createPotFlowerItemTable(final ItemLike item) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(Blocks.FLOWER_POT, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(Blocks.FLOWER_POT)))).withPool(this.applyExplosionCondition(item, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(item))));
    }
    
    protected LootTable.Builder createSlabItemTable(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(this.applyExplosionDecay(block, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(block).apply((LootItemFunction.Builder)SetItemCountFunction.setCount(ConstantValue.exactly(2.0f)).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))))));
    }
    
    protected <T extends Comparable<T> & StringRepresentable> LootTable.Builder createSinglePropConditionTable(final Block block, final Property<T> property, final T value) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(block).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(property, value))))));
    }
    
    protected LootTable.Builder createNameableBlockEntityTable(final Block block) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add((LootPoolEntryContainer.Builder<?>)LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME)))));
    }
    
    protected LootTable.Builder createShulkerBoxDrop(final Block block) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add((LootPoolEntryContainer.Builder<?>)LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME).include(DataComponents.CONTAINER).include(DataComponents.LOCK).include(DataComponents.CONTAINER_LOOT)))));
    }
    
    protected LootTable.Builder createCopperOreDrops(final Block block) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, ((LootPoolSingletonContainer.Builder<FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>>)LootItem.lootTableItem(Items.RAW_COPPER).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0f, 5.0f)))).apply((LootItemFunction.Builder)ApplyBonusCount.addOreBonusCount(registryLookup.getOrThrow(Enchantments.FORTUNE)))));
    }
    
    protected LootTable.Builder createLapisOreDrops(final Block block) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, ((LootPoolSingletonContainer.Builder<FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>>)LootItem.lootTableItem(Items.LAPIS_LAZULI).apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0f, 9.0f)))).apply((LootItemFunction.Builder)ApplyBonusCount.addOreBonusCount(registryLookup.getOrThrow(Enchantments.FORTUNE)))));
    }
    
    protected LootTable.Builder createRedstoneOreDrops(final Block block) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, ((LootPoolSingletonContainer.Builder<FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>>)LootItem.lootTableItem(Items.REDSTONE).apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0f, 5.0f)))).apply((LootItemFunction.Builder)ApplyBonusCount.addUniformBonusCount(registryLookup.getOrThrow(Enchantments.FORTUNE)))));
    }
    
    protected LootTable.Builder createBannerDrop(final Block block) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add((LootPoolEntryContainer.Builder<?>)LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME).include(DataComponents.ITEM_NAME).include(DataComponents.TOOLTIP_DISPLAY).include(DataComponents.BANNER_PATTERNS).include(DataComponents.RARITY)))));
    }
    
    protected LootTable.Builder createBeeNestDrop(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().when(this.hasSilkTouch()).setRolls(ConstantValue.exactly(1.0f)).add(((LootPoolSingletonContainer.Builder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.BEES))).apply((LootItemFunction.Builder)CopyBlockState.copyState(block).copy(BeehiveBlock.HONEY_LEVEL))));
    }
    
    protected LootTable.Builder createBeeHiveDrop(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(block).when(this.hasSilkTouch()).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.BEES)).apply(CopyBlockState.copyState(block).copy(BeehiveBlock.HONEY_LEVEL)).otherwise(LootItem.lootTableItem(block))));
    }
    
    protected LootTable.Builder createCaveVinesDrop(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.GLOW_BERRIES)).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CaveVines.BERRIES, true))));
    }
    
    protected LootTable.Builder createCopperGolemStatueBlock(final Block block) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(block, (ConditionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(((LootPoolSingletonContainer.Builder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME))).apply((LootItemFunction.Builder)CopyBlockState.copyState(block).copy(CopperGolemStatueBlock.POSE)))));
    }
    
    protected LootTable.Builder createOreDrop(final Block block, final Item item) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(item).apply(ApplyBonusCount.addOreBonusCount(registryLookup.getOrThrow(Enchantments.FORTUNE)))));
    }
    
    protected LootTable.Builder createMushroomBlockDrop(final Block block, final ItemLike item) {
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, ((LootPoolSingletonContainer.Builder<FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>>)LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(-6.0f, 2.0f)))).apply((LootItemFunction.Builder)LimitCount.limitCount(IntRange.lowerBound(0)))));
    }
    
    protected LootTable.Builder createGrassDrops(final Block block) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createShearsDispatchTable(block, this.applyExplosionDecay(block, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(Items.WHEAT_SEEDS).when(LootItemRandomChanceCondition.randomChance(0.125f)).apply(ApplyBonusCount.addUniformBonusCount(registryLookup.getOrThrow(Enchantments.FORTUNE), 2))));
    }
    
    public LootTable.Builder createStemDrops(final Block block, final Item item) {
        return LootTable.lootTable().withPool(this.applyExplosionDecay(block, (FunctionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(item).apply((Iterable<Integer>)StemBlock.AGE.getPossibleValues(), age -> SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(3, (age + 1) / 15.0f)).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(StemBlock.AGE, (int)age)))))));
    }
    
    public LootTable.Builder createAttachedStemDrops(final Block block, final Item item) {
        return LootTable.lootTable().withPool(this.applyExplosionDecay(block, (FunctionUserBuilder<LootPool.Builder>)LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add((LootPoolEntryContainer.Builder<?>)LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(BinomialDistributionGenerator.binomial(3, 0.53333336f))))));
    }
    
    protected LootTable.Builder createShearsOnlyDrop(final ItemLike item) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).when(this.hasShears()).add(LootItem.lootTableItem(item)));
    }
    
    protected LootTable.Builder createShearsOrSilkTouchOnlyDrop(final ItemLike item) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).when(this.hasShearsOrSilkTouch()).add(LootItem.lootTableItem(item)));
    }
    
    protected LootTable.Builder createMultifaceBlockDrops(final Block block, final LootItemCondition.Builder builder) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add(this.applyExplosionDecay(block, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(block).when(builder).apply(Direction.VALUES, direction -> SetItemCountFunction.setCount(ConstantValue.exactly(1.0f), true).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(MultifaceBlock.getFaceProperty(direction), true)))).apply(SetItemCountFunction.setCount(ConstantValue.exactly(-1.0f), true)))));
    }
    
    protected LootTable.Builder createMultifaceBlockDrops(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add(this.applyExplosionDecay(block, (FunctionUserBuilder<LootPoolEntryContainer.Builder<?>>)LootItem.lootTableItem(block).apply(Direction.VALUES, direction -> SetItemCountFunction.setCount(ConstantValue.exactly(1.0f), true).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(MultifaceBlock.getFaceProperty(direction), true)))).apply(SetItemCountFunction.setCount(ConstantValue.exactly(-1.0f), true)))));
    }
    
    protected LootTable.Builder createMossyCarpetBlockDrops(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add(this.applyExplosionDecay(block, LootItem.lootTableItem(block).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(MossyCarpetBlock.BASE, true))))));
    }
    
    protected LootTable.Builder createLeavesDrops(final Block leavesBlock, final Block saplingBlock, final float... chances) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createSilkTouchOrShearsDispatchTable(leavesBlock, this.applyExplosionCondition(leavesBlock, LootItem.lootTableItem(saplingBlock)).when(BonusLevelTableCondition.bonusLevelFlatChance(registryLookup.getOrThrow(Enchantments.FORTUNE), chances))).withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).when(this.doesNotHaveShearsOrSilkTouch()).add(this.applyExplosionDecay(leavesBlock, (FunctionUserBuilder<LootPoolSingletonContainer.Builder<LootPoolEntryContainer.Builder<?>>>)LootItem.lootTableItem(Items.STICK).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 2.0f)))).when(BonusLevelTableCondition.bonusLevelFlatChance(registryLookup.getOrThrow(Enchantments.FORTUNE), BlockLootSubProvider.NORMAL_LEAVES_STICK_CHANCES))));
    }
    
    protected LootTable.Builder createOakLeavesDrops(final Block oakLeavesBlock, final Block saplingBlock, final float... chances) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createLeavesDrops(oakLeavesBlock, saplingBlock, chances).withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).when(this.doesNotHaveShearsOrSilkTouch()).add(this.applyExplosionCondition(oakLeavesBlock, LootItem.lootTableItem(Items.APPLE)).when(BonusLevelTableCondition.bonusLevelFlatChance(registryLookup.getOrThrow(Enchantments.FORTUNE), 0.005f, 0.0055555557f, 0.00625f, 0.008333334f, 0.025f))));
    }
    
    protected LootTable.Builder createMangroveLeavesDrops(final Block block) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.createSilkTouchOrShearsDispatchTable(block, this.applyExplosionDecay(Blocks.MANGROVE_LEAVES, (FunctionUserBuilder<LootPoolSingletonContainer.Builder<LootPoolEntryContainer.Builder<?>>>)LootItem.lootTableItem(Items.STICK).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0f, 2.0f)))).when(BonusLevelTableCondition.bonusLevelFlatChance(registryLookup.getOrThrow(Enchantments.FORTUNE), BlockLootSubProvider.NORMAL_LEAVES_STICK_CHANCES)));
    }
    
    protected LootTable.Builder createCropDrops(final Block cropBlock, final Item grownCropItem, final Item seedsItem, final LootItemCondition.Builder dropGrownCropCondition) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return this.applyExplosionDecay(cropBlock, (FunctionUserBuilder<LootTable.Builder>)LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(grownCropItem).when(dropGrownCropCondition).otherwise(LootItem.lootTableItem(seedsItem)))).withPool(LootPool.lootPool().when(dropGrownCropCondition).add((LootPoolEntryContainer.Builder<?>)LootItem.lootTableItem(seedsItem).apply(ApplyBonusCount.addBonusBinomialDistributionCount(registryLookup.getOrThrow(Enchantments.FORTUNE), 0.5714286f, 3)))));
    }
    
    protected LootTable.Builder createDoublePlantShearsDrop(final Block sheared) {
        return LootTable.lootTable().withPool(LootPool.lootPool().when(this.hasShears()).add((LootPoolEntryContainer.Builder<?>)LootItem.lootTableItem(sheared).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0f)))));
    }
    
    protected LootTable.Builder createDoublePlantWithSeedDrops(final Block block, final Block sheared) {
        final HolderLookup.RegistryLookup<Block> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Block>>)Registries.BLOCK);
        final LootPoolEntryContainer.Builder<?> builder = ((LootPoolEntryContainer.Builder<LootPoolSingletonContainer.Builder>)LootItem.lootTableItem(sheared).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0f)))).when(this.hasShears()).otherwise(this.applyExplosionCondition(block, LootItem.lootTableItem(Items.WHEAT_SEEDS)).when(LootItemRandomChanceCondition.randomChance(0.125f)));
        return LootTable.lootTable().withPool(LootPool.lootPool().add(builder).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER))).when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(registryLookup, block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER))), new BlockPos(0, 1, 0)))).withPool(LootPool.lootPool().add(builder).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER))).when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(registryLookup, block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER))), new BlockPos(0, -1, 0))));
    }
    
    protected LootTable.Builder createCandleDrops(final Block candleBlock) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(this.applyExplosionDecay(candleBlock, LootItem.lootTableItem(candleBlock).apply((Iterable<Integer>)List.of(2, 3, 4), candles -> SetItemCountFunction.setCount(ConstantValue.exactly(candles)).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(candleBlock).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CandleBlock.CANDLES, (int)candles)))))));
    }
    
    public LootTable.Builder createSegmentedBlockDrops(final Block block) {
        LootTable.Builder builder;
        if (block instanceof final SegmentableBlock segmentableBlock) {
            builder = LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(this.applyExplosionDecay(block, LootItem.lootTableItem(block).apply((Iterable<Integer>)IntStream.rangeClosed(1, 4).boxed().toList(), amount -> SetItemCountFunction.setCount(ConstantValue.exactly(amount)).when((LootItemCondition.Builder)LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(segmentableBlock.getSegmentAmountProperty(), (int)amount)))))));
        }
        else {
            builder = noDrop();
        }
        return builder;
    }
    
    protected static LootTable.Builder createCandleCakeDrops(final Block candleCakeBlock) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f)).add(LootItem.lootTableItem(candleCakeBlock)));
    }
    
    public static LootTable.Builder noDrop() {
        return LootTable.lootTable();
    }
    
    protected abstract void generate();
    
    @Override
    public void generate(final BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        this.generate();
        final Set<ResourceKey<LootTable>> set = new HashSet<ResourceKey<LootTable>>();
        for (final Block block : BuiltInRegistries.BLOCK) {
            if (block.isEnabled(this.enabledFeatures)) {
                block.getLootTable().ifPresent(lootTable -> {
                    if (set.add(lootTable)) {
                        final LootTable.Builder builder = this.map.remove(lootTable);
                        if (builder == null) {
                            new IllegalStateException(String.format(Locale.ROOT, "Missing loottable '%s' for '%s'", lootTable.identifier(), BuiltInRegistries.BLOCK.getKey(block)));
                            throw;
                        }
                        else {
                            output.accept(lootTable, builder);
                        }
                    }
                    return;
                });
            }
        }
        if (!this.map.isEmpty()) {
            throw new IllegalStateException("Created block loot tables for non-blocks: " + String.valueOf(this.map.keySet()));
        }
    }
    
    protected void addNetherVinesDropTable(final Block vines, final Block plant) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = this.registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        final LootTable.Builder builder = this.createSilkTouchOrShearsDispatchTable(vines, LootItem.lootTableItem(vines).when(BonusLevelTableCondition.bonusLevelFlatChance(registryLookup.getOrThrow(Enchantments.FORTUNE), 0.33f, 0.55f, 0.77f, 1.0f)));
        this.add(vines, builder);
        this.add(plant, builder);
    }
    
    protected LootTable.Builder createDoorTable(final Block doorBlock) {
        return this.createSinglePropConditionTable(doorBlock, DoorBlock.HALF, DoubleBlockHalf.LOWER);
    }
    
    protected void dropPottedContents(final Block flowerPot) {
        this.add(flowerPot, block -> this.createPotFlowerItemTable(((FlowerPotBlock)block).getPotted()));
    }
    
    protected void otherWhenSilkTouch(final Block block, final Block other) {
        this.add(block, this.createSilkTouchOnlyTable(other));
    }
    
    protected void dropOther(final Block block, final ItemLike item) {
        this.add(block, this.createSingleItemTable(item));
    }
    
    protected void dropWhenSilkTouch(final Block block) {
        this.otherWhenSilkTouch(block, block);
    }
    
    protected void dropSelf(final Block block) {
        this.dropOther(block, block);
    }
    
    protected void add(final Block block, final Function<Block, LootTable.Builder> factory) {
        this.add(block, factory.apply(block));
    }
    
    protected void add(final Block block, final LootTable.Builder builder) {
        this.map.put(block.getLootTable().orElseThrow(() -> new IllegalStateException("Block " + String.valueOf(block) + " does not have loot table")), builder);
    }
    
    static {
        NORMAL_LEAVES_SAPLING_CHANCES = new float[] { 0.05f, 0.0625f, 0.083333336f, 0.1f };
        NORMAL_LEAVES_STICK_CHANCES = new float[] { 0.02f, 0.022222223f, 0.025f, 0.033333335f, 0.1f };
    }
}
