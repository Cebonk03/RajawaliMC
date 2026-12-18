// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.random;

import net.minecraft.util.Util;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import java.util.Iterator;
import java.util.function.ToIntFunction;
import java.util.List;

public class WeightedRandom
{
    private WeightedRandom() {
    }
    
    public static <T> int getTotalWeight(final List<T> elements, final ToIntFunction<T> weightGetter) {
        long l = 0L;
        for (final T object : elements) {
            l += weightGetter.applyAsInt(object);
        }
        if (l > 2147483647L) {
            throw new IllegalArgumentException("Sum of weights must be <= 2147483647");
        }
        return (int)l;
    }
    
    public static <T> Optional<T> getRandomItem(final RandomSource random, final List<T> elements, final int totalWeight, final ToIntFunction<T> weightGetter) {
        if (totalWeight < 0) {
            throw Util.pauseInIde(new IllegalArgumentException("Negative total weight in getRandomItem"));
        }
        if (totalWeight == 0) {
            return Optional.empty();
        }
        final int randomInt = random.nextInt(totalWeight);
        return getWeightedItem(elements, randomInt, weightGetter);
    }
    
    public static <T> Optional<T> getWeightedItem(final List<T> elements, int index, final ToIntFunction<T> weightGetter) {
        for (final T object : elements) {
            index -= weightGetter.applyAsInt(object);
            if (index < 0) {
                return Optional.of(object);
            }
        }
        return Optional.empty();
    }
    
    public static <T> Optional<T> getRandomItem(final RandomSource random, final List<T> elements, final ToIntFunction<T> weightGetter) {
        return getRandomItem(random, elements, getTotalWeight(elements, weightGetter), weightGetter);
    }
}
