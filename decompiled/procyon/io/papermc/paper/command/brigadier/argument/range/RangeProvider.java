// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument.range;

import com.google.common.collect.Range;

public sealed interface RangeProvider<T extends Comparable<?>> permits DoubleRangeProvider, IntegerRangeProvider
{
    Range<T> range();
}
