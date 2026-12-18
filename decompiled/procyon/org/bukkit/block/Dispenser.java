// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.projectiles.BlockProjectileSource;
import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.Nameable;

public interface Dispenser extends Container, Nameable, LootableBlockInventory
{
    @Nullable
    BlockProjectileSource getBlockProjectileSource();
    
    boolean dispense();
}
