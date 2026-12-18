// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import org.bukkit.entity.Entity;
import org.bukkit.command.CommandSender;
import org.bukkit.Location;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface CommandSourceStack
{
    Location getLocation();
    
    CommandSender getSender();
    
    Entity getExecutor();
    
    CommandSourceStack withLocation(final Location p0);
    
    CommandSourceStack withExecutor(final Entity p0);
}
