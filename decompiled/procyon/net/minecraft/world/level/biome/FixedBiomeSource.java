// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import java.util.function.Function;
import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.RandomSource;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class FixedBiomeSource extends BiomeSource implements BiomeManager.NoiseBiomeSource
{
    public static final MapCodec<FixedBiomeSource> CODEC;
    private final Holder<Biome> biome;
    
    public FixedBiomeSource(final Holder<Biome> biome) {
        this.biome = biome;
    }
    
    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(this.biome);
    }
    
    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return FixedBiomeSource.CODEC;
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z, final Climate.Sampler sampler) {
        return this.biome;
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        return this.biome;
    }
    
    @Override
    public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(final int x, final int y, final int z, final int radius, final int increment, final Predicate<Holder<Biome>> biomePredicate, final RandomSource random, final boolean findClosest, final Climate.Sampler sampler) {
        if (biomePredicate.test(this.biome)) {
            return findClosest ? Pair.of(new BlockPos(x, y, z), this.biome) : Pair.of(new BlockPos(x - radius + random.nextInt(radius * 2 + 1), y, z - radius + random.nextInt(radius * 2 + 1)), this.biome);
        }
        return null;
    }
    
    @Override
    public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(final BlockPos pos, final int radius, final int horizontalStep, final int verticalStep, final Predicate<Holder<Biome>> biomePredicate, final Climate.Sampler sampler, final LevelReader level) {
        return biomePredicate.test(this.biome) ? Pair.of(pos.atY(Mth.clamp(pos.getY(), level.getMinY() + 1, level.getMaxY() + 1)), this.biome) : null;
    }
    
    @Override
    public Set<Holder<Biome>> getBiomesWithin(final int x, final int y, final int z, final int radius, final Climate.Sampler sampler) {
        return (Set<Holder<Biome>>)Sets.newHashSet((Iterable<?>)Set.of(this.biome));
    }
    
    static {
        CODEC = Biome.CODEC.fieldOf("biome").xmap((Function<? super Holder<Biome>, ? extends FixedBiomeSource>)FixedBiomeSource::new, fixed -> fixed.biome).stable();
    }
}
