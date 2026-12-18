// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.brigadier;

import org.bukkit.command.CommandSender;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;

@Deprecated(forRemoval = true)
public interface BukkitBrigadierCommandSource
{
    @Nullable
    Entity getBukkitEntity();
    
    @Nullable
    World getBukkitWorld();
    
    @Nullable
    Location getBukkitLocation();
    
    CommandSender getBukkitSender();
}
