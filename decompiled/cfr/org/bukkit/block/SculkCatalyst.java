/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.math.Position;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.jetbrains.annotations.NotNull;

public interface SculkCatalyst
extends TileState {
    public void bloom(@NotNull Block var1, int var2);

    public void bloom(@NotNull Position var1, int var2);
}

