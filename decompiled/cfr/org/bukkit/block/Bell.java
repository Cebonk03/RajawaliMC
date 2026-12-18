/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

public interface Bell
extends TileState {
    public boolean ring(@Nullable Entity var1, @Nullable BlockFace var2);

    default public boolean ring(@Nullable Entity entity) {
        return this.ring(entity, null);
    }

    default public boolean ring(@Nullable BlockFace direction) {
        return this.ring(null, direction);
    }

    default public boolean ring() {
        return this.ring(null, null);
    }

    public boolean isShaking();

    public int getShakingTicks();

    public boolean isResonating();

    public int getResonatingTicks();
}

