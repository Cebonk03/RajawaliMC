/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

public interface FallingBlock
extends Entity {
    @Deprecated(since="1.6.2")
    @NotNull
    public Material getMaterial();

    @NotNull
    public BlockData getBlockData();

    public void setBlockData(@NotNull BlockData var1);

    @NotNull
    public BlockState getBlockState();

    public void setBlockState(@NotNull BlockState var1);

    public boolean getDropItem();

    public void setDropItem(boolean var1);

    public boolean getCancelDrop();

    public void setCancelDrop(boolean var1);

    public boolean canHurtEntities();

    public void setHurtEntities(boolean var1);

    public float getDamagePerBlock();

    public void setDamagePerBlock(float var1);

    public int getMaxDamage();

    public void setMaxDamage(int var1);

    @Deprecated
    default public Location getSourceLoc() {
        return this.getOrigin();
    }

    public boolean doesAutoExpire();

    public void shouldAutoExpire(boolean var1);
}

