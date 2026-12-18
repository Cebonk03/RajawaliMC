// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.valueproviders;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import com.mojang.serialization.MapCodec;

public class WeightedListInt extends IntProvider
{
    public static final MapCodec<WeightedListInt> CODEC;
    private final WeightedList<IntProvider> distribution;
    private final int minValue;
    private final int maxValue;
    
    public WeightedListInt(final WeightedList<IntProvider> distribution) {
        this.distribution = distribution;
        int i = Integer.MAX_VALUE;
        int i2 = Integer.MIN_VALUE;
        for (final Weighted<IntProvider> weighted : distribution.unwrap()) {
            final int minValue = weighted.value().getMinValue();
            final int maxValue = weighted.value().getMaxValue();
            i = Math.min(i, minValue);
            i2 = Math.max(i2, maxValue);
        }
        this.minValue = i;
        this.maxValue = i2;
    }
    
    @Override
    public int sample(final RandomSource random) {
        return this.distribution.getRandomOrThrow(random).sample(random);
    }
    
    @Override
    public int getMinValue() {
        return this.minValue;
    }
    
    @Override
    public int getMaxValue() {
        return this.maxValue;
    }
    
    @Override
    public IntProviderType<?> getType() {
        return IntProviderType.WEIGHTED_LIST;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeightedList.nonEmptyCodec(IntProvider.CODEC).fieldOf("distribution").forGetter(weightedListInt -> weightedListInt.distribution)).apply(instance, WeightedListInt::new));
    }
}
