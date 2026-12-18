// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

public interface CaveVinesPlant extends BlockData
{
    @Deprecated
    default boolean isBerries() {
        return this.hasBerries();
    }
    
    boolean hasBerries();
    
    void setBerries(final boolean p0);
}
