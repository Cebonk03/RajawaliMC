// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.brigadier;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import com.mojang.brigadier.tree.RootCommandNode;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;
import io.papermc.paper.command.brigadier.CommandSourceStack;

@NullMarked
@ApiStatus.Experimental
public class AsyncPlayerSendCommandsEvent<S extends CommandSourceStack> extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final RootCommandNode<S> node;
    private final boolean hasFiredAsync;
    
    @ApiStatus.Internal
    public AsyncPlayerSendCommandsEvent(final Player player, final RootCommandNode<S> node, final boolean hasFiredAsync) {
        super(player, !Bukkit.isPrimaryThread());
        this.node = node;
        this.hasFiredAsync = hasFiredAsync;
    }
    
    public RootCommandNode<S> getCommandNode() {
        return this.node;
    }
    
    public boolean hasFiredAsync() {
        return this.hasFiredAsync;
    }
    
    @Override
    public HandlerList getHandlers() {
        return AsyncPlayerSendCommandsEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncPlayerSendCommandsEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
