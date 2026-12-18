/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.block.Container;
import org.jetbrains.annotations.Range;

public interface Hopper
extends Container,
LootableBlockInventory {
    public void setTransferCooldown(@Range(from=0L, to=0x7FFFFFFFL) int var1);

    public int getTransferCooldown();
}

