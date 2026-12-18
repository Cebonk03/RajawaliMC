/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block.data.type;

import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Wall;
import org.jetbrains.annotations.NotNull;

public interface MossyCarpet
extends BlockData {
    public boolean isBottom();

    public void setBottom(boolean var1);

    @NotNull
    public Wall.Height getHeight(@NotNull BlockFace var1);

    public void setHeight(@NotNull BlockFace var1, @NotNull Wall.Height var2);

    @Deprecated
    public static enum Height {
        NONE,
        LOW,
        TALL;

    }
}

