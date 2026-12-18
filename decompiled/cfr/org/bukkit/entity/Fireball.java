/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Explosive;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public interface Fireball
extends Projectile,
Explosive {
    public void setDirection(@NotNull Vector var1);

    @Deprecated(since="1.20.6")
    @NotNull
    public Vector getDirection();

    public void setAcceleration(@NotNull Vector var1);

    @NotNull
    public Vector getAcceleration();

    @Deprecated
    public void setPower(@NotNull Vector var1);

    @Deprecated
    @NotNull
    public Vector getPower();
}

