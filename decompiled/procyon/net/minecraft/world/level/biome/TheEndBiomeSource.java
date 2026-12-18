// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.resources.RegistryOps;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.QuartPos;
import java.util.stream.Stream;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class TheEndBiomeSource extends BiomeSource
{
    public static final MapCodec<TheEndBiomeSource> CODEC;
    private final Holder<Biome> end;
    private final Holder<Biome> highlands;
    private final Holder<Biome> midlands;
    private final Holder<Biome> islands;
    private final Holder<Biome> barrens;
    
    public static TheEndBiomeSource create(final HolderGetter<Biome> biomeGetter) {
        return new TheEndBiomeSource(biomeGetter.getOrThrow(Biomes.THE_END), biomeGetter.getOrThrow(Biomes.END_HIGHLANDS), biomeGetter.getOrThrow(Biomes.END_MIDLANDS), biomeGetter.getOrThrow(Biomes.SMALL_END_ISLANDS), biomeGetter.getOrThrow(Biomes.END_BARRENS));
    }
    
    private TheEndBiomeSource(final Holder<Biome> end, final Holder<Biome> highlands, final Holder<Biome> midlands, final Holder<Biome> islands, final Holder<Biome> barrens) {
        this.end = end;
        this.highlands = highlands;
        this.midlands = midlands;
        this.islands = islands;
        this.barrens = barrens;
    }
    
    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return (Stream<Holder<Biome>>)Stream.of((Holder[])new Holder[] { this.end, this.highlands, this.midlands, this.islands, this.barrens });
    }
    
    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return TheEndBiomeSource.CODEC;
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z, final Climate.Sampler sampler) {
        final int blockPosX = QuartPos.toBlock(x);
        final int blockPosY = QuartPos.toBlock(y);
        final int blockPosZ = QuartPos.toBlock(z);
        final int sectionPosX = SectionPos.blockToSectionCoord(blockPosX);
        final int sectionPosZ = SectionPos.blockToSectionCoord(blockPosZ);
        if (sectionPosX * (long)sectionPosX + sectionPosZ * (long)sectionPosZ <= 4096L) {
            return this.end;
        }
        final int i = (SectionPos.blockToSectionCoord(blockPosX) * 2 + 1) * 8;
        final int i2 = (SectionPos.blockToSectionCoord(blockPosZ) * 2 + 1) * 8;
        final double d = sampler.erosion().compute(new DensityFunction.SinglePointContext(i, blockPosY, i2));
        if (d > 0.25) {
            return this.highlands;
        }
        if (d >= -0.0625) {
            return this.midlands;
        }
        return (d < -0.21875) ? this.islands : this.barrens;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryOps.retrieveElement(Biomes.THE_END), RegistryOps.retrieveElement(Biomes.END_HIGHLANDS), RegistryOps.retrieveElement(Biomes.END_MIDLANDS), RegistryOps.retrieveElement(Biomes.SMALL_END_ISLANDS), RegistryOps.retrieveElement(Biomes.END_BARRENS)).apply(instance, instance.stable(TheEndBiomeSource::new)));
    }
}
