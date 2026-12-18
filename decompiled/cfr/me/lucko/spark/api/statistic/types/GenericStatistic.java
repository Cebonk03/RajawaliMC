/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api.statistic.types;

import me.lucko.spark.api.statistic.Statistic;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface GenericStatistic<T, W extends Enum<W>>
extends Statistic<W> {
    public T poll(@NonNull W var1);

    public T[] poll();
}

