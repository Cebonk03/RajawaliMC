/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.material.MaterialData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Enderman
extends Monster {
    public boolean teleportRandomly();

    @Deprecated(forRemoval=true, since="1.13")
    @NotNull
    public MaterialData getCarriedMaterial();

    @Deprecated(forRemoval=true, since="1.13")
    public void setCarriedMaterial(@NotNull MaterialData var1);

    @Nullable
    public BlockData getCarriedBlock();

    public void setCarriedBlock(@Nullable BlockData var1);

    public boolean teleport();

    public boolean teleportTowards(@NotNull Entity var1);

    public boolean isScreaming();

    public void setScreaming(boolean var1);

    public boolean hasBeenStaredAt();

    public void setHasBeenStaredAt(boolean var1);
}

