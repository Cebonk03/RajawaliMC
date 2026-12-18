/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Explosive;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface TNTPrimed
extends Explosive {
    public void setFuseTicks(int var1);

    public int getFuseTicks();

    @Nullable
    public Entity getSource();

    public void setSource(@Nullable Entity var1);

    @Deprecated
    default public Location getSourceLoc() {
        return this.getOrigin();
    }

    public void setBlockData(@NotNull BlockData var1);

    @NotNull
    public BlockData getBlockData();
}

