// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;

public interface OminousBottleMeta extends ItemMeta
{
    boolean hasAmplifier();
    
    int getAmplifier();
    
    void setAmplifier(final int p0);
    
    @NotNull
    OminousBottleMeta clone();
}
