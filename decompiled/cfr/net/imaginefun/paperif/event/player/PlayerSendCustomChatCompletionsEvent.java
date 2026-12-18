/*
 * Decompiled with CFR 0.152.
 */
package net.imaginefun.paperif.event.player;

import java.util.Collection;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

public class PlayerSendCustomChatCompletionsEvent
extends PlayerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Collection<String> completions;
    private static transient /* synthetic */ String pgOZkMCjja = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlayerSendCustomChatCompletionsEvent(Player player, Collection<String> completions) {
        super(player);
        this.completions = completions;
    }

    public Collection<String> getCompletions() {
        return this.completions;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

