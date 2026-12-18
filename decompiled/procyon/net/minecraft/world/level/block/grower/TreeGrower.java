// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.grower;

import java.util.function.Function;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.world.level.block.SaplingBlock;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.TreeType;
import net.minecraft.data.worldgen.features.TreeFeatures;
import java.util.Iterator;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.resources.ResourceKey;
import java.util.Optional;
import com.mojang.serialization.Codec;
import java.util.Map;

public final class TreeGrower
{
    private static final Map<String, TreeGrower> GROWERS;
    public static final Codec<TreeGrower> CODEC;
    public static final TreeGrower OAK;
    public static final TreeGrower SPRUCE;
    public static final TreeGrower MANGROVE;
    public static final TreeGrower AZALEA;
    public static final TreeGrower BIRCH;
    public static final TreeGrower JUNGLE;
    public static final TreeGrower ACACIA;
    public static final TreeGrower CHERRY;
    public static final TreeGrower DARK_OAK;
    public static final TreeGrower PALE_OAK;
    private final String name;
    private final float secondaryChance;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> megaTree;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryMegaTree;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> tree;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryTree;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> flowers;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryFlowers;
    
    public TreeGrower(final String name, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> megaTree, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> tree, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> flowers) {
        this(name, 0.0f, megaTree, Optional.empty(), tree, Optional.empty(), flowers, Optional.empty());
    }
    
    public TreeGrower(final String name, final float secondaryChance, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> megaTree, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryMegaTree, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> tree, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryTree, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> flowers, final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryFlowers) {
        this.name = name;
        this.secondaryChance = secondaryChance;
        this.megaTree = megaTree;
        this.secondaryMegaTree = secondaryMegaTree;
        this.tree = tree;
        this.secondaryTree = secondaryTree;
        this.flowers = flowers;
        this.secondaryFlowers = secondaryFlowers;
        TreeGrower.GROWERS.put(name, this);
    }
    
    private ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(final RandomSource random, final boolean flowers) {
        if (random.nextFloat() < this.secondaryChance) {
            if (flowers && this.secondaryFlowers.isPresent()) {
                return this.secondaryFlowers.get();
            }
            if (this.secondaryTree.isPresent()) {
                return this.secondaryTree.get();
            }
        }
        return (flowers && this.flowers.isPresent()) ? this.flowers.get() : this.tree.orElse(null);
    }
    
    private ResourceKey<ConfiguredFeature<?, ?>> getConfiguredMegaFeature(final RandomSource random) {
        return (this.secondaryMegaTree.isPresent() && random.nextFloat() < this.secondaryChance) ? this.secondaryMegaTree.get() : this.megaTree.orElse(null);
    }
    
    public boolean growTree(final ServerLevel level, final ChunkGenerator chunkGenerator, final BlockPos pos, final BlockState state, final RandomSource random) {
        final ResourceKey<ConfiguredFeature<?, ?>> configuredMegaFeature = this.getConfiguredMegaFeature(random);
        if (configuredMegaFeature != null) {
            final Holder<ConfiguredFeature<?, ?>> holder = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).get(configuredMegaFeature).orElse(null);
            if (holder != null) {
                this.setTreeType(holder);
                for (int i = 0; i >= -1; --i) {
                    int i2 = 0;
                    while (i2 >= -1) {
                        if (isTwoByTwoSapling(state, level, pos, i, i2)) {
                            final ConfiguredFeature<?, ?> configuredFeature = holder.value();
                            final BlockState blockState = Blocks.AIR.defaultBlockState();
                            level.setBlock(pos.offset(i, 0, i2), blockState, 260);
                            level.setBlock(pos.offset(i + 1, 0, i2), blockState, 260);
                            level.setBlock(pos.offset(i, 0, i2 + 1), blockState, 260);
                            level.setBlock(pos.offset(i + 1, 0, i2 + 1), blockState, 260);
                            if (configuredFeature.place(level, chunkGenerator, random, pos.offset(i, 0, i2))) {
                                return true;
                            }
                            level.setBlock(pos.offset(i, 0, i2), state, 260);
                            level.setBlock(pos.offset(i + 1, 0, i2), state, 260);
                            level.setBlock(pos.offset(i, 0, i2 + 1), state, 260);
                            level.setBlock(pos.offset(i + 1, 0, i2 + 1), state, 260);
                            return false;
                        }
                        else {
                            --i2;
                        }
                    }
                }
            }
        }
        final ResourceKey<ConfiguredFeature<?, ?>> configuredFeature2 = this.getConfiguredFeature(random, this.hasFlowers(level, pos));
        if (configuredFeature2 == null) {
            return false;
        }
        final Holder<ConfiguredFeature<?, ?>> holder2 = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).get(configuredFeature2).orElse(null);
        if (holder2 == null) {
            return false;
        }
        this.setTreeType(holder2);
        final ConfiguredFeature<?, ?> configuredFeature3 = holder2.value();
        final BlockState blockState2 = level.getFluidState(pos).createLegacyBlock();
        level.setBlock(pos, blockState2, 260);
        if (configuredFeature3.place(level, chunkGenerator, random, pos)) {
            if (level.getBlockState(pos) == blockState2) {
                level.sendBlockUpdated(pos, state, blockState2, 2);
            }
            return true;
        }
        level.setBlock(pos, state, 260);
        return false;
    }
    
    private static boolean isTwoByTwoSapling(final BlockState state, final BlockGetter level, final BlockPos pos, final int xOffset, final int yOffset) {
        final Block block = state.getBlock();
        return level.getBlockState(pos.offset(xOffset, 0, yOffset)).is(block) && level.getBlockState(pos.offset(xOffset + 1, 0, yOffset)).is(block) && level.getBlockState(pos.offset(xOffset, 0, yOffset + 1)).is(block) && level.getBlockState(pos.offset(xOffset + 1, 0, yOffset + 1)).is(block);
    }
    
    private boolean hasFlowers(final LevelAccessor level, final BlockPos pos) {
        for (final BlockPos blockPos : BlockPos.betweenClosed(pos.below().north(2).west(2), pos.above().south(2).east(2))) {
            if (level.getBlockState(blockPos).is(BlockTags.FLOWERS)) {
                return true;
            }
        }
        return false;
    }
    
    private void setTreeType(final Holder<ConfiguredFeature<?, ?>> feature) {
        TreeType treeType;
        if (feature.is(TreeFeatures.OAK) || feature.is(TreeFeatures.OAK_BEES_005)) {
            treeType = TreeType.TREE;
        }
        else if (feature.is(TreeFeatures.HUGE_RED_MUSHROOM)) {
            treeType = TreeType.RED_MUSHROOM;
        }
        else if (feature.is(TreeFeatures.HUGE_BROWN_MUSHROOM)) {
            treeType = TreeType.BROWN_MUSHROOM;
        }
        else if (feature.is(TreeFeatures.JUNGLE_TREE)) {
            treeType = TreeType.COCOA_TREE;
        }
        else if (feature.is(TreeFeatures.JUNGLE_TREE_NO_VINE)) {
            treeType = TreeType.SMALL_JUNGLE;
        }
        else if (feature.is(TreeFeatures.PINE)) {
            treeType = TreeType.TALL_REDWOOD;
        }
        else if (feature.is(TreeFeatures.SPRUCE)) {
            treeType = TreeType.REDWOOD;
        }
        else if (feature.is(TreeFeatures.ACACIA)) {
            treeType = TreeType.ACACIA;
        }
        else if (feature.is(TreeFeatures.BIRCH) || feature.is(TreeFeatures.BIRCH_BEES_005)) {
            treeType = TreeType.BIRCH;
        }
        else if (feature.is(TreeFeatures.SUPER_BIRCH_BEES_0002)) {
            treeType = TreeType.TALL_BIRCH;
        }
        else if (feature.is(TreeFeatures.SWAMP_OAK)) {
            treeType = TreeType.SWAMP;
        }
        else if (feature.is(TreeFeatures.FANCY_OAK) || feature.is(TreeFeatures.FANCY_OAK_BEES_005)) {
            treeType = TreeType.BIG_TREE;
        }
        else if (feature.is(TreeFeatures.JUNGLE_BUSH)) {
            treeType = TreeType.JUNGLE_BUSH;
        }
        else if (feature.is(TreeFeatures.DARK_OAK)) {
            treeType = TreeType.DARK_OAK;
        }
        else if (feature.is(TreeFeatures.MEGA_SPRUCE)) {
            treeType = TreeType.MEGA_REDWOOD;
        }
        else if (feature.is(TreeFeatures.MEGA_PINE)) {
            treeType = TreeType.MEGA_PINE;
        }
        else if (feature.is(TreeFeatures.MEGA_JUNGLE_TREE)) {
            treeType = TreeType.JUNGLE;
        }
        else if (feature.is(TreeFeatures.AZALEA_TREE)) {
            treeType = TreeType.AZALEA;
        }
        else if (feature.is(TreeFeatures.MANGROVE)) {
            treeType = TreeType.MANGROVE;
        }
        else if (feature.is(TreeFeatures.TALL_MANGROVE)) {
            treeType = TreeType.TALL_MANGROVE;
        }
        else if (feature.is(TreeFeatures.CHERRY) || feature.is(TreeFeatures.CHERRY_BEES_005)) {
            treeType = TreeType.CHERRY;
        }
        else if (feature.is(TreeFeatures.PALE_OAK) || feature.is(TreeFeatures.PALE_OAK_BONEMEAL)) {
            treeType = TreeType.PALE_OAK;
        }
        else {
            if (!feature.is(TreeFeatures.PALE_OAK_CREAKING)) {
                throw new IllegalArgumentException("Unknown tree generator " + String.valueOf(feature));
            }
            treeType = TreeType.PALE_OAK_CREAKING;
        }
        if (UniverseConfig.enableParallelWorldTicking) {
            SaplingBlock.treeTypeLocal.set(treeType);
        }
        else {
            SaplingBlock.treeType = treeType;
        }
    }
    
    static {
        GROWERS = new Object2ObjectArrayMap<String, TreeGrower>();
        final Function<Object, String> toString = treeGrower -> treeGrower.name;
        final Map<String, TreeGrower> growers = TreeGrower.GROWERS;
        Objects.requireNonNull(growers);
        CODEC = Codec.stringResolver((Function<TreeGrower, String>)toString, (Function<String, TreeGrower>)growers::get);
        OAK = new TreeGrower("oak", 0.1f, Optional.empty(), Optional.empty(), Optional.of(TreeFeatures.OAK), Optional.of(TreeFeatures.FANCY_OAK), Optional.of(TreeFeatures.OAK_BEES_005), Optional.of(TreeFeatures.FANCY_OAK_BEES_005));
        SPRUCE = new TreeGrower("spruce", 0.5f, Optional.of(TreeFeatures.MEGA_SPRUCE), Optional.of(TreeFeatures.MEGA_PINE), Optional.of(TreeFeatures.SPRUCE), Optional.empty(), Optional.empty(), Optional.empty());
        MANGROVE = new TreeGrower("mangrove", 0.85f, Optional.empty(), Optional.empty(), Optional.of(TreeFeatures.MANGROVE), Optional.of(TreeFeatures.TALL_MANGROVE), Optional.empty(), Optional.empty());
        AZALEA = new TreeGrower("azalea", Optional.empty(), Optional.of(TreeFeatures.AZALEA_TREE), Optional.empty());
        BIRCH = new TreeGrower("birch", Optional.empty(), Optional.of(TreeFeatures.BIRCH), Optional.of(TreeFeatures.BIRCH_BEES_005));
        JUNGLE = new TreeGrower("jungle", Optional.of(TreeFeatures.MEGA_JUNGLE_TREE), Optional.of(TreeFeatures.JUNGLE_TREE_NO_VINE), Optional.empty());
        ACACIA = new TreeGrower("acacia", Optional.empty(), Optional.of(TreeFeatures.ACACIA), Optional.empty());
        CHERRY = new TreeGrower("cherry", Optional.empty(), Optional.of(TreeFeatures.CHERRY), Optional.of(TreeFeatures.CHERRY_BEES_005));
        DARK_OAK = new TreeGrower("dark_oak", Optional.of(TreeFeatures.DARK_OAK), Optional.empty(), Optional.empty());
        PALE_OAK = new TreeGrower("pale_oak", Optional.of(TreeFeatures.PALE_OAK_BONEMEAL), Optional.empty(), Optional.empty());
    }
}
