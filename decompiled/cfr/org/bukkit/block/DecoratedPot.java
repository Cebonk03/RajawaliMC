/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.block.TileStateInventoryHolder;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.inventory.DecoratedPotInventory;
import org.bukkit.loot.Lootable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface DecoratedPot
extends TileStateInventoryHolder,
Lootable {
    public void setSherd(@NotNull Side var1, @Nullable Material var2);

    @NotNull
    public Material getSherd(@NotNull Side var1);

    @NotNull
    public Map<Side, Material> getSherds();

    @Deprecated(since="1.20.1")
    @NotNull
    public List<Material> getShards();

    @Override
    @NotNull
    public DecoratedPotInventory getInventory();

    @Override
    @NotNull
    public DecoratedPotInventory getSnapshotInventory();

    public void startWobble(@NotNull WobbleStyle var1);

    public static enum WobbleStyle {
        POSITIVE,
        NEGATIVE;

    }

    public static enum Side {
        BACK,
        LEFT,
        RIGHT,
        FRONT;

    }
}

