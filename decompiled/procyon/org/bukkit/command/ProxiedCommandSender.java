// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.identity.Identity;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.audience.ForwardingAudience;

public interface ProxiedCommandSender extends CommandSender, ForwardingAudience.Single
{
    @NotNull
    CommandSender getCaller();
    
    @NotNull
    CommandSender getCallee();
    
    default void sendMessage(final Identity source, final Component message, final MessageType type) {
        super.sendMessage(source, message, type);
    }
    
    @NotNull
    default Audience audience() {
        return this.getCaller();
    }
}
