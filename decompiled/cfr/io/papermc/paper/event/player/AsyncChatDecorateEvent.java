/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.player;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
public class AsyncChatDecorateEvent
extends ServerEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final @Nullable Player player;
    private final Component originalMessage;
    private Component result;
    private boolean cancelled;
    private static transient /* synthetic */ String nFJrIsMqAT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public AsyncChatDecorateEvent(@Nullable Player player, Component originalMessage) {
        super(true);
        this.player = player;
        this.originalMessage = originalMessage;
        this.result = originalMessage;
    }

    public @Nullable Player player() {
        return this.player;
    }

    public Component originalMessage() {
        return this.originalMessage;
    }

    public Component result() {
        return this.result;
    }

    public void result(Component result) {
        this.result = result;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

