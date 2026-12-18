// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;
import org.bukkit.block.DoubleChest;
import org.jetbrains.annotations.NotNull;

public interface DoubleChestInventory extends Inventory
{
    @NotNull
    Inventory getLeftSide();
    
    @NotNull
    Inventory getRightSide();
    
    @Nullable
    DoubleChest getHolder();
}
