// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.Waterlogged;
import org.bukkit.block.data.Lightable;

public interface Candle extends Lightable, Waterlogged
{
    int getCandles();
    
    void setCandles(final int p0);
    
    int getMaximumCandles();
    
    int getMinimumCandles();
}
