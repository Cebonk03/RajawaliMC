/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.entity.Animals;
import org.jetbrains.annotations.NotNull;

public interface Turtle
extends Animals {
    public boolean hasEgg();

    public boolean isLayingEgg();

    @NotNull
    public Location getHome();

    public void setHome(@NotNull Location var1);

    public boolean isGoingHome();

    @Deprecated(since="1.21.4")
    default public boolean isDigging() {
        return this.isLayingEgg();
    }

    public void setHasEgg(boolean var1);
}

