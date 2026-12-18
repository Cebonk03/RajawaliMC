/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api.statistic.types;

import me.lucko.spark.api.statistic.Statistic;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface DoubleStatistic<W extends Enum<W>>
extends Statistic<W> {
    public double poll(@NonNull W var1);

    public double[] poll();
}

