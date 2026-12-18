/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ShulkerBullet
extends Projectile {
    @Nullable
    public Entity getTarget();

    public void setTarget(@Nullable Entity var1);

    @NotNull
    public Vector getTargetDelta();

    public void setTargetDelta(@NotNull Vector var1);

    @Nullable
    public BlockFace getCurrentMovementDirection();

    public void setCurrentMovementDirection(@Nullable BlockFace var1);

    public int getFlightSteps();

    public void setFlightSteps(int var1);
}

