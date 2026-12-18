// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.brigadier;

import org.jetbrains.annotations.NotNull;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import com.destroystokyo.paper.brigadier.BukkitBrigadierCommand;
import org.bukkit.command.Command;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;
import org.bukkit.event.Cancellable;
import org.bukkit.event.server.ServerEvent;
import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;

@Deprecated(since = "1.20.6")
@Warning(reason = "This event has been superseded by the Commands API and will be removed in a future release. Listen to LifecycleEvents.COMMANDS instead.", value = true)
public class CommandRegisteredEvent<S extends BukkitBrigadierCommandSource> extends ServerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final String commandLabel;
    private final Command command;
    private final BukkitBrigadierCommand<S> brigadierCommand;
    private final RootCommandNode<S> root;
    private final ArgumentCommandNode<S, String> defaultArgs;
    private LiteralCommandNode<S> literal;
    private boolean rawCommand;
    private boolean cancelled;
    
    public CommandRegisteredEvent(final String commandLabel, final BukkitBrigadierCommand<S> brigadierCommand, final Command command, final RootCommandNode<S> root, final LiteralCommandNode<S> literal, final ArgumentCommandNode<S, String> defaultArgs) {
        this.rawCommand = false;
        this.commandLabel = commandLabel;
        this.brigadierCommand = brigadierCommand;
        this.command = command;
        this.root = root;
        this.literal = literal;
        this.defaultArgs = defaultArgs;
    }
    
    public String getCommandLabel() {
        return this.commandLabel;
    }
    
    public BukkitBrigadierCommand<S> getBrigadierCommand() {
        return this.brigadierCommand;
    }
    
    public Command getCommand() {
        return this.command;
    }
    
    public RootCommandNode<S> getRoot() {
        return this.root;
    }
    
    public ArgumentCommandNode<S, String> getDefaultArgs() {
        return this.defaultArgs;
    }
    
    public LiteralCommandNode<S> getLiteral() {
        return this.literal;
    }
    
    public void setLiteral(final LiteralCommandNode<S> literal) {
        this.literal = literal;
    }
    
    public boolean isRawCommand() {
        return this.rawCommand;
    }
    
    public void setRawCommand(final boolean rawCommand) {
        this.rawCommand = rawCommand;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return CommandRegisteredEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return CommandRegisteredEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
