/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.brigadier;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public interface BukkitBrigadierCommandSource {
    @Nullable
    public Entity getBukkitEntity();

    @Nullable
    public World getBukkitWorld();

    @Nullable
    public Location getBukkitLocation();

    public CommandSender getBukkitSender();
}

