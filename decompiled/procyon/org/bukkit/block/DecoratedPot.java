// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.DecoratedPotInventory;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.loot.Lootable;
import io.papermc.paper.block.TileStateInventoryHolder;

public interface DecoratedPot extends TileStateInventoryHolder, Lootable
{
    void setSherd(@NotNull final Side p0, @Nullable final Material p1);
    
    @NotNull
    Material getSherd(@NotNull final Side p0);
    
    @NotNull
    Map<Side, Material> getSherds();
    
    @Deprecated(since = "1.20.1")
    @NotNull
    List<Material> getShards();
    
    @NotNull
    DecoratedPotInventory getInventory();
    
    @NotNull
    DecoratedPotInventory getSnapshotInventory();
    
    void startWobble(@NotNull final WobbleStyle p0);
    
    public enum Side
    {
        BACK, 
        LEFT, 
        RIGHT, 
        FRONT;
    }
    
    public enum WobbleStyle
    {
        POSITIVE, 
        NEGATIVE;
    }
}
