/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling.jfr;

import com.google.common.math.Quantiles;
import it.unimi.dsi.fastutil.ints.Int2DoubleRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMaps;
import java.util.Comparator;
import java.util.Map;
import net.minecraft.util.Util;

public class Percentiles {
    public static final Quantiles.ScaleAndIndexes DEFAULT_INDEXES = Quantiles.scale(100).indexes(50, 75, 90, 99);
    private static transient /* synthetic */ String eSZZtmEGtp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Percentiles() {
    }

    public static Map<Integer, Double> evaluate(long[] input) {
        return input.length == 0 ? Map.of() : Percentiles.sorted(DEFAULT_INDEXES.compute(input));
    }

    public static Map<Integer, Double> evaluate(int[] input) {
        return input.length == 0 ? Map.of() : Percentiles.sorted(DEFAULT_INDEXES.compute(input));
    }

    public static Map<Integer, Double> evaluate(double[] input) {
        return input.length == 0 ? Map.of() : Percentiles.sorted(DEFAULT_INDEXES.compute(input));
    }

    private static Map<Integer, Double> sorted(Map<Integer, Double> input) {
        Int2DoubleSortedMap map = Util.make(new Int2DoubleRBTreeMap(Comparator.reverseOrder()), map1 -> map1.putAll((Map<? extends Integer, ? extends Double>)input));
        return Int2DoubleSortedMaps.unmodifiable(map);
    }
}

