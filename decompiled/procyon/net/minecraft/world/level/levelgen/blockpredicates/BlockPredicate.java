// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.TagKey;
import java.util.Collection;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Vec3i;
import java.util.List;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import java.util.function.BiPredicate;

public interface BlockPredicate extends BiPredicate<WorldGenLevel, BlockPos>
{
    public static final Codec<BlockPredicate> CODEC = BuiltInRegistries.BLOCK_PREDICATE_TYPE.byNameCodec().dispatch((Function<? super BlockPredicate, ? extends BlockPredicateType<?>>)BlockPredicate::type, (Function<? super BlockPredicateType<?>, ? extends MapCodec<? extends BlockPredicate>>)BlockPredicateType::codec);
    public static final BlockPredicate ONLY_IN_AIR_PREDICATE = matchesBlocks(Blocks.AIR);
    public static final BlockPredicate ONLY_IN_AIR_OR_WATER_PREDICATE = matchesBlocks(Blocks.AIR, Blocks.WATER);
    
    BlockPredicateType<?> type();
    
    default BlockPredicate allOf(final List<BlockPredicate> predicates) {
        return new AllOfPredicate(predicates);
    }
    
    default BlockPredicate allOf(final BlockPredicate... predicates) {
        return allOf(List.of(predicates));
    }
    
    default BlockPredicate allOf(final BlockPredicate predicate1, final BlockPredicate predicate2) {
        return allOf(List.of(predicate1, predicate2));
    }
    
    default BlockPredicate anyOf(final List<BlockPredicate> predicates) {
        return new AnyOfPredicate(predicates);
    }
    
    default BlockPredicate anyOf(final BlockPredicate... predicates) {
        return anyOf(List.of(predicates));
    }
    
    default BlockPredicate anyOf(final BlockPredicate predicate1, final BlockPredicate predicate2) {
        return anyOf(List.of(predicate1, predicate2));
    }
    
    default BlockPredicate matchesBlocks(final Vec3i offset, final List<Block> blocks) {
        return new MatchingBlocksPredicate(offset, (HolderSet<Block>)HolderSet.direct((Function<Block, Holder<Object>>)Block::builtInRegistryHolder, blocks));
    }
    
    default BlockPredicate matchesBlocks(final List<Block> blocks) {
        return matchesBlocks(Vec3i.ZERO, blocks);
    }
    
    default BlockPredicate matchesBlocks(final Vec3i offset, final Block... blocks) {
        return matchesBlocks(offset, List.of(blocks));
    }
    
    default BlockPredicate matchesBlocks(final Block... blocks) {
        return matchesBlocks(Vec3i.ZERO, blocks);
    }
    
    default BlockPredicate matchesTag(final Vec3i offset, final TagKey<Block> tag) {
        return new MatchingBlockTagPredicate(offset, tag);
    }
    
    default BlockPredicate matchesTag(final TagKey<Block> tag) {
        return matchesTag(Vec3i.ZERO, tag);
    }
    
    default BlockPredicate matchesFluids(final Vec3i offset, final List<Fluid> fluids) {
        return new MatchingFluidsPredicate(offset, (HolderSet<Fluid>)HolderSet.direct((Function<Fluid, Holder<Object>>)Fluid::builtInRegistryHolder, fluids));
    }
    
    default BlockPredicate matchesFluids(final Vec3i offset, final Fluid... fluids) {
        return matchesFluids(offset, List.of(fluids));
    }
    
    default BlockPredicate matchesFluids(final Fluid... fluids) {
        return matchesFluids(Vec3i.ZERO, fluids);
    }
    
    default BlockPredicate not(final BlockPredicate predicate) {
        return new NotPredicate(predicate);
    }
    
    default BlockPredicate replaceable(final Vec3i offset) {
        return new ReplaceablePredicate(offset);
    }
    
    default BlockPredicate replaceable() {
        return replaceable(Vec3i.ZERO);
    }
    
    default BlockPredicate wouldSurvive(final BlockState state, final Vec3i offset) {
        return new WouldSurvivePredicate(offset, state);
    }
    
    default BlockPredicate hasSturdyFace(final Vec3i offset, final Direction direction) {
        return new HasSturdyFacePredicate(offset, direction);
    }
    
    default BlockPredicate hasSturdyFace(final Direction direction) {
        return hasSturdyFace(Vec3i.ZERO, direction);
    }
    
    default BlockPredicate solid(final Vec3i offset) {
        return new SolidPredicate(offset);
    }
    
    default BlockPredicate solid() {
        return solid(Vec3i.ZERO);
    }
    
    default BlockPredicate noFluid() {
        return noFluid(Vec3i.ZERO);
    }
    
    default BlockPredicate noFluid(final Vec3i offset) {
        return matchesFluids(offset, Fluids.EMPTY);
    }
    
    default BlockPredicate insideWorld(final Vec3i offset) {
        return new InsideWorldBoundsPredicate(offset);
    }
    
    default BlockPredicate alwaysTrue() {
        return TrueBlockPredicate.INSTANCE;
    }
    
    default BlockPredicate unobstructed(final Vec3i offset) {
        return new UnobstructedPredicate(offset);
    }
    
    default BlockPredicate unobstructed() {
        return unobstructed(Vec3i.ZERO);
    }
}
