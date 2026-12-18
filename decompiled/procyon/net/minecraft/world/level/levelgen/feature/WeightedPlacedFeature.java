// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public class WeightedPlacedFeature
{
    public static final Codec<WeightedPlacedFeature> CODEC;
    public final Holder<PlacedFeature> feature;
    public final float chance;
    
    public WeightedPlacedFeature(final Holder<PlacedFeature> feature, final float chance) {
        this.feature = feature;
        this.chance = chance;
    }
    
    public boolean place(final WorldGenLevel level, final ChunkGenerator chunkGenerator, final RandomSource random, final BlockPos pos) {
        return this.feature.value().place(level, chunkGenerator, random, pos);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(PlacedFeature.CODEC.fieldOf("feature").forGetter(weightedPlacedFeature -> weightedPlacedFeature.feature), Codec.floatRange(0.0f, 1.0f).fieldOf("chance").forGetter(weightedPlacedFeature -> weightedPlacedFeature.chance)).apply(instance, WeightedPlacedFeature::new));
    }
}
