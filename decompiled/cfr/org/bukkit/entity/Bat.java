/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.entity.Ambient;
import org.jetbrains.annotations.Nullable;

public interface Bat
extends Ambient {
    public boolean isAwake();

    public void setAwake(boolean var1);

    @Nullable
    public Location getTargetLocation();

    public void setTargetLocation(@Nullable Location var1);
}

