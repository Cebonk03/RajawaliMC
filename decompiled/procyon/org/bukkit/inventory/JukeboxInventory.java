// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.block.Jukebox;
import org.jetbrains.annotations.Nullable;

public interface JukeboxInventory extends Inventory
{
    void setRecord(@Nullable final ItemStack p0);
    
    @Nullable
    ItemStack getRecord();
    
    @Nullable
    Jukebox getHolder();
}
