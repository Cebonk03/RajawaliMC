// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import com.mojang.serialization.MapCodec;

public class WeightedListHeight extends HeightProvider
{
    public static final MapCodec<WeightedListHeight> CODEC;
    private final WeightedList<HeightProvider> distribution;
    
    public WeightedListHeight(final WeightedList<HeightProvider> distribution) {
        this.distribution = distribution;
    }
    
    @Override
    public int sample(final RandomSource random, final WorldGenerationContext context) {
        return this.distribution.getRandomOrThrow(random).sample(random, context);
    }
    
    @Override
    public HeightProviderType<?> getType() {
        return HeightProviderType.WEIGHTED_LIST;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeightedList.nonEmptyCodec(HeightProvider.CODEC).fieldOf("distribution").forGetter(provider -> provider.distribution)).apply(instance, WeightedListHeight::new));
    }
}
