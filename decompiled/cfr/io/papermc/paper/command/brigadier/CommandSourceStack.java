/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface CommandSourceStack {
    public Location getLocation();

    public CommandSender getSender();

    public @Nullable Entity getExecutor();

    public CommandSourceStack withLocation(Location var1);

    public CommandSourceStack withExecutor(Entity var1);
}

