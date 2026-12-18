/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Projectile
extends Entity {
    @Nullable
    public ProjectileSource getShooter();

    public void setShooter(@Nullable ProjectileSource var1);

    @Deprecated(since="1.20.2", forRemoval=true)
    public boolean doesBounce();

    @Deprecated(since="1.20.2", forRemoval=true)
    public void setBounce(boolean var1);

    public boolean hasLeftShooter();

    public void setHasLeftShooter(boolean var1);

    public boolean hasBeenShot();

    public void setHasBeenShot(boolean var1);

    public boolean canHitEntity(@NotNull Entity var1);

    public void hitEntity(@NotNull Entity var1);

    public void hitEntity(@NotNull Entity var1, @NotNull Vector var2);

    @Nullable
    public UUID getOwnerUniqueId();
}

