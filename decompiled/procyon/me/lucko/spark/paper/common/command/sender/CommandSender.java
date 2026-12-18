// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command.sender;

import net.kyori.adventure.text.Component;
import java.util.UUID;

public interface CommandSender
{
    String getName();
    
    UUID getUniqueId();
    
    default boolean isPlayer() {
        return this.getUniqueId() != null;
    }
    
    void sendMessage(final Component p0);
    
    boolean hasPermission(final String p0);
    
    default CommandSender.Data toData() {
        return new CommandSender.Data(this.getName(), this.getUniqueId());
    }
}
