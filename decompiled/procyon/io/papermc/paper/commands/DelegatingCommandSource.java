// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.commands;

import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.CommandSource;

public class DelegatingCommandSource implements CommandSource
{
    private final CommandSource delegate;
    
    public DelegatingCommandSource(final CommandSource delegate) {
        this.delegate = delegate;
    }
    
    @Override
    public void sendSystemMessage(final Component message) {
        this.delegate.sendSystemMessage(message);
    }
    
    @Override
    public boolean acceptsSuccess() {
        return this.delegate.acceptsSuccess();
    }
    
    @Override
    public boolean acceptsFailure() {
        return this.delegate.acceptsFailure();
    }
    
    @Override
    public boolean shouldInformAdmins() {
        return this.delegate.shouldInformAdmins();
    }
    
    @Override
    public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
        return this.delegate.getBukkitSender(wrapper);
    }
}
