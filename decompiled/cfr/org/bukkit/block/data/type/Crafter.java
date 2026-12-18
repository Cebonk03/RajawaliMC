/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

public interface Crafter
extends BlockData {
    public boolean isCrafting();

    public void setCrafting(boolean var1);

    public boolean isTriggered();

    public void setTriggered(boolean var1);

    @NotNull
    public org.bukkit.block.Orientation getOrientation();

    public void setOrientation(@NotNull org.bukkit.block.Orientation var1);

    @Deprecated
    public static enum Orientation {
        DOWN_EAST,
        DOWN_NORTH,
        DOWN_SOUTH,
        DOWN_WEST,
        UP_EAST,
        UP_NORTH,
        UP_SOUTH,
        UP_WEST,
        WEST_UP,
        EAST_UP,
        NORTH_UP,
        SOUTH_UP;

    }
}

