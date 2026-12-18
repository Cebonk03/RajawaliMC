/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api.statistic;

import org.checkerframework.checker.nullness.qual.NonNull;

public interface Statistic<W extends Enum<W>> {
    public @NonNull String name();

    public @NonNull W[] getWindows();
}

