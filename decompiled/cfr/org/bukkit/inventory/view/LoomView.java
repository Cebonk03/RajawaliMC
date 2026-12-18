/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.view;

import java.util.List;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.LoomInventory;
import org.jetbrains.annotations.NotNull;

public interface LoomView
extends InventoryView {
    @Override
    @NotNull
    public LoomInventory getTopInventory();

    @NotNull
    public List<PatternType> getSelectablePatterns();

    public int getSelectedPatternIndex();
}

