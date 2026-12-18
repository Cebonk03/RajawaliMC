/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.range;

import com.google.common.collect.Range;
import io.papermc.paper.command.brigadier.argument.range.DoubleRangeProvider;
import io.papermc.paper.command.brigadier.argument.range.IntegerRangeProvider;

public sealed interface RangeProvider<T extends Comparable<?>>
permits DoubleRangeProvider, IntegerRangeProvider {
    public Range<T> range();
}

