/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.block.Container;

public interface Crafter
extends Container,
LootableBlockInventory {
    public int getCraftingTicks();

    public void setCraftingTicks(int var1);

    public boolean isSlotDisabled(int var1);

    public void setSlotDisabled(int var1, boolean var2);

    public boolean isTriggered();

    public void setTriggered(boolean var1);
}

