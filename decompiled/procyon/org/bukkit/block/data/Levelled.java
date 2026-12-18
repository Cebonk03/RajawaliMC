// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

public interface Levelled extends BlockData
{
    int getLevel();
    
    void setLevel(final int p0);
    
    int getMaximumLevel();
    
    int getMinimumLevel();
}
