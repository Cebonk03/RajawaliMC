// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.numbers;

import net.minecraft.network.chat.MutableComponent;

public interface NumberFormat
{
    MutableComponent format(final int p0);
    
    NumberFormatType<? extends NumberFormat> type();
}
