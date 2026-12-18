/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import java.util.Collection;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Conduit
extends TileState {
    public boolean isActive();

    public boolean isHunting();

    @NotNull
    public Collection<Block> getFrameBlocks();

    public int getFrameBlockCount();

    public int getRange();

    public boolean setTarget(@Nullable LivingEntity var1);

    @Nullable
    public LivingEntity getTarget();

    public boolean hasTarget();

    @NotNull
    public BoundingBox getHuntingArea();
}

