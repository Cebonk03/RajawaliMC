// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;
import net.minecraft.SharedConstants;
import java.util.Iterator;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import java.util.stream.Collectors;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.RandomSource;
import java.util.function.Predicate;
import com.google.common.collect.Sets;
import net.minecraft.core.QuartPos;
import java.util.stream.Stream;
import com.mojang.serialization.MapCodec;
import com.google.common.base.Suppliers;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Holder;
import java.util.Set;
import java.util.function.Supplier;
import com.mojang.serialization.Codec;

public abstract class BiomeSource implements BiomeResolver
{
    public static final Codec<BiomeSource> CODEC;
    private final Supplier<Set<Holder<Biome>>> possibleBiomes;
    
    protected BiomeSource() {
        this.possibleBiomes = (Supplier<Set<Holder<Biome>>>)Suppliers.memoize(() -> this.collectPossibleBiomes().distinct().collect((Collector<? super Holder<Biome>, ?, ImmutableSet<? super Holder<Biome>>>)ImmutableSet.toImmutableSet()));
    }
    
    protected abstract MapCodec<? extends BiomeSource> codec();
    
    protected abstract Stream<Holder<Biome>> collectPossibleBiomes();
    
    public Set<Holder<Biome>> possibleBiomes() {
        return this.possibleBiomes.get();
    }
    
    public Set<Holder<Biome>> getBiomesWithin(final int x, final int y, final int z, final int radius, final Climate.Sampler sampler) {
        final int quartPosCoord = QuartPos.fromBlock(x - radius);
        final int quartPosCoord2 = QuartPos.fromBlock(y - radius);
        final int quartPosCoord3 = QuartPos.fromBlock(z - radius);
        final int quartPosCoord4 = QuartPos.fromBlock(x + radius);
        final int quartPosCoord5 = QuartPos.fromBlock(y + radius);
        final int quartPosCoord6 = QuartPos.fromBlock(z + radius);
        final int i = quartPosCoord4 - quartPosCoord + 1;
        final int i2 = quartPosCoord5 - quartPosCoord2 + 1;
        final int i3 = quartPosCoord6 - quartPosCoord3 + 1;
        final Set<Holder<Biome>> set = (Set<Holder<Biome>>)Sets.newHashSet();
        for (int i4 = 0; i4 < i3; ++i4) {
            for (int i5 = 0; i5 < i; ++i5) {
                for (int i6 = 0; i6 < i2; ++i6) {
                    final int i7 = quartPosCoord + i5;
                    final int i8 = quartPosCoord2 + i6;
                    final int i9 = quartPosCoord3 + i4;
                    set.add(this.getNoiseBiome(i7, i8, i9, sampler));
                }
            }
        }
        return set;
    }
    
    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(final int x, final int y, final int z, final int radius, final Predicate<Holder<Biome>> biomePredicate, final RandomSource random, final Climate.Sampler sampler) {
        return this.findBiomeHorizontal(x, y, z, radius, 1, biomePredicate, random, false, sampler);
    }
    
    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(final BlockPos pos, final int radius, final int horizontalStep, final int verticalStep, final Predicate<Holder<Biome>> biomePredicate, final Climate.Sampler sampler, final LevelReader level) {
        final Set<Holder<Biome>> set = this.possibleBiomes().stream().filter((Predicate<? super Object>)biomePredicate).collect((Collector<? super Object, ?, Set<Holder<Biome>>>)Collectors.toUnmodifiableSet());
        if (set.isEmpty()) {
            return null;
        }
        final int i = Math.floorDiv(radius, horizontalStep);
        final int[] ints = Mth.outFromOrigin(pos.getY(), level.getMinY() + 1, level.getMaxY() + 1, verticalStep).toArray();
        for (final BlockPos.MutableBlockPos mutableBlockPos : BlockPos.spiralAround(BlockPos.ZERO, i, Direction.EAST, Direction.SOUTH)) {
            final int i2 = pos.getX() + mutableBlockPos.getX() * horizontalStep;
            final int i3 = pos.getZ() + mutableBlockPos.getZ() * horizontalStep;
            final int quartPosCoord = QuartPos.fromBlock(i2);
            final int quartPosCoord2 = QuartPos.fromBlock(i3);
            for (final int i4 : ints) {
                final int quartPosCoord3 = QuartPos.fromBlock(i4);
                final Holder<Biome> noiseBiome = this.getNoiseBiome(quartPosCoord, quartPosCoord3, quartPosCoord2, sampler);
                if (set.contains(noiseBiome)) {
                    return Pair.of(new BlockPos(i2, i4, i3), noiseBiome);
                }
            }
        }
        return null;
    }
    
    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(final int x, final int y, final int z, final int radius, final int increment, final Predicate<Holder<Biome>> biomePredicate, final RandomSource random, final boolean findClosest, final Climate.Sampler sampler) {
        final int quartPosX = QuartPos.fromBlock(x);
        final int quartPosZ = QuartPos.fromBlock(z);
        final int quartPosCoord = QuartPos.fromBlock(radius);
        final int quartPosY = QuartPos.fromBlock(y);
        Pair<BlockPos, Holder<Biome>> pair = null;
        int i = 0;
        int i3;
        for (int i2 = i3 = (findClosest ? 0 : quartPosCoord); i3 <= quartPosCoord; i3 += increment) {
            for (int i4 = (!SharedConstants.DEBUG_ONLY_GENERATE_HALF_THE_WORLD && !SharedConstants.debugGenerateSquareTerrainWithoutNoise) ? (-i3) : 0; i4 <= i3; i4 += increment) {
                final boolean flag = Math.abs(i4) == i3;
                for (int i5 = -i3; i5 <= i3; i5 += increment) {
                    if (findClosest) {
                        final boolean flag2 = Math.abs(i5) == i3;
                        if (!flag2 && !flag) {
                            continue;
                        }
                    }
                    final int i6 = quartPosX + i5;
                    final int i7 = quartPosZ + i4;
                    final Holder<Biome> noiseBiome = this.getNoiseBiome(i6, quartPosY, i7, sampler);
                    if (biomePredicate.test(noiseBiome)) {
                        if (pair == null || random.nextInt(i + 1) == 0) {
                            final BlockPos blockPos = new BlockPos(QuartPos.toBlock(i6), y, QuartPos.toBlock(i7));
                            if (findClosest) {
                                return Pair.of(blockPos, noiseBiome);
                            }
                            pair = Pair.of(blockPos, noiseBiome);
                        }
                        ++i;
                    }
                }
            }
        }
        return pair;
    }
    
    @Override
    public abstract Holder<Biome> getNoiseBiome(final int p0, final int p1, final int p2, final Climate.Sampler p3);
    
    public void addDebugInfo(final List<String> info, final BlockPos pos, final Climate.Sampler sampler) {
    }
    
    static {
        CODEC = BuiltInRegistries.BIOME_SOURCE.byNameCodec().dispatchStable((Function<? super BiomeSource, ? extends MapCodec<? extends BiomeSource>>)BiomeSource::codec, (Function<? super MapCodec<? extends BiomeSource>, ? extends MapCodec<? extends BiomeSource>>)Function.identity());
    }
}
