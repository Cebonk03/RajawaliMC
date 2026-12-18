/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.Nameable;
import org.bukkit.block.Container;
import org.bukkit.projectiles.BlockProjectileSource;
import org.jetbrains.annotations.Nullable;

public interface Dispenser
extends Container,
Nameable,
LootableBlockInventory {
    @Nullable
    public BlockProjectileSource getBlockProjectileSource();

    public boolean dispense();
}

