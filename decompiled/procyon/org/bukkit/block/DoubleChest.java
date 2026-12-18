// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.World;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.DoubleChestInventory;
import org.bukkit.inventory.InventoryHolder;

public class DoubleChest implements InventoryHolder
{
    private DoubleChestInventory inventory;
    
    public DoubleChest(@NotNull final DoubleChestInventory chest) {
        this.inventory = chest;
    }
    
    @NotNull
    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
    
    @Nullable
    public InventoryHolder getLeftSide() {
        return this.inventory.getLeftSide().getHolder();
    }
    
    @Nullable
    public InventoryHolder getRightSide() {
        return this.inventory.getRightSide().getHolder();
    }
    
    @Nullable
    public InventoryHolder getLeftSide(final boolean useSnapshot) {
        return this.inventory.getLeftSide().getHolder(useSnapshot);
    }
    
    @Nullable
    public InventoryHolder getRightSide(final boolean useSnapshot) {
        return this.inventory.getRightSide().getHolder(useSnapshot);
    }
    
    @NotNull
    public Location getLocation() {
        return this.getInventory().getLocation();
    }
    
    @Nullable
    public World getWorld() {
        return this.getLocation().getWorld();
    }
    
    public double getX() {
        return this.getLocation().getX();
    }
    
    public double getY() {
        return this.getLocation().getY();
    }
    
    public double getZ() {
        return this.getLocation().getZ();
    }
}
