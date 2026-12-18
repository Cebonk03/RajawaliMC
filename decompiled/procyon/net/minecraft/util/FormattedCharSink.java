// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.network.chat.Style;

@FunctionalInterface
public interface FormattedCharSink
{
    boolean accept(final int p0, final Style p1, final int p2);
}
