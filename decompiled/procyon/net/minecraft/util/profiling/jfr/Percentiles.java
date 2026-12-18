// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr;

import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMaps;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.ints.Int2DoubleRBTreeMap;
import java.util.Comparator;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMap;
import java.util.Map;
import com.google.common.math.Quantiles;

public class Percentiles
{
    public static final Quantiles.ScaleAndIndexes DEFAULT_INDEXES;
    
    private Percentiles() {
    }
    
    public static Map<Integer, Double> evaluate(final long[] input) {
        return (input.length == 0) ? Map.of() : sorted(Percentiles.DEFAULT_INDEXES.compute(input));
    }
    
    public static Map<Integer, Double> evaluate(final int[] input) {
        return (input.length == 0) ? Map.of() : sorted(Percentiles.DEFAULT_INDEXES.compute(input));
    }
    
    public static Map<Integer, Double> evaluate(final double[] input) {
        return (input.length == 0) ? Map.of() : sorted(Percentiles.DEFAULT_INDEXES.compute(input));
    }
    
    private static Map<Integer, Double> sorted(final Map<Integer, Double> input) {
        final Int2DoubleSortedMap map = Util.make((Int2DoubleSortedMap)new Int2DoubleRBTreeMap((Comparator)Comparator.reverseOrder()), map1 -> map1.putAll(input));
        return (Map<Integer, Double>)Int2DoubleSortedMaps.unmodifiable(map);
    }
    
    static {
        DEFAULT_INDEXES = Quantiles.scale(100).indexes(new int[] { 50, 75, 90, 99 });
    }
}
