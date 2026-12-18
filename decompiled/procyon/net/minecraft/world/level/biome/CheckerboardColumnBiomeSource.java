// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.MapCodec;

public class CheckerboardColumnBiomeSource extends BiomeSource
{
    public static final MapCodec<CheckerboardColumnBiomeSource> CODEC;
    private final HolderSet<Biome> allowedBiomes;
    private final int bitShift;
    private final int size;
    
    public CheckerboardColumnBiomeSource(final HolderSet<Biome> allowedBiomes, final int size) {
        this.allowedBiomes = allowedBiomes;
        this.bitShift = size + 2;
        this.size = size;
    }
    
    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.allowedBiomes.stream();
    }
    
    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CheckerboardColumnBiomeSource.CODEC;
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z, final Climate.Sampler sampler) {
        return this.allowedBiomes.get(Math.floorMod((x >> this.bitShift) + (z >> this.bitShift), this.allowedBiomes.size()));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Biome.LIST_CODEC.fieldOf("biomes").forGetter(checker -> checker.allowedBiomes), Codec.intRange(0, 62).fieldOf("scale").orElse(2).forGetter(checker -> checker.size)).apply(instance, CheckerboardColumnBiomeSource::new));
    }
}
