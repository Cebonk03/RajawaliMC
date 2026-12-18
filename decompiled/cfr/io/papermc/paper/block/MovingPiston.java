/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block;

import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface MovingPiston
extends TileState {
    public BlockData getMovingBlock();

    public BlockFace getDirection();

    public boolean isExtending();

    public boolean isPistonHead();
}

