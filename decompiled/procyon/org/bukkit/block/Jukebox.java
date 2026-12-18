// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.JukeboxInventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;
import io.papermc.paper.block.TileStateInventoryHolder;

public interface Jukebox extends TileStateInventoryHolder
{
    @NotNull
    Material getPlaying();
    
    void setPlaying(@Nullable final Material p0);
    
    boolean hasRecord();
    
    @NotNull
    ItemStack getRecord();
    
    void setRecord(@Nullable final ItemStack p0);
    
    boolean isPlaying();
    
    boolean startPlaying();
    
    void stopPlaying();
    
    boolean eject();
    
    @NotNull
    JukeboxInventory getInventory();
    
    @NotNull
    JukeboxInventory getSnapshotInventory();
}
