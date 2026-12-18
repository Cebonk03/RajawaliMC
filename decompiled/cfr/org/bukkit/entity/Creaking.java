/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Creaking
extends Monster {
    public @Nullable Location getHome();

    public void activate(Player var1);

    public void deactivate();

    public boolean isActive();
}

