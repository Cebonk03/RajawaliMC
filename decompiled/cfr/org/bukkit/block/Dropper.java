/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.block.Container;

public interface Dropper
extends Container,
LootableBlockInventory {
    public void drop();
}

