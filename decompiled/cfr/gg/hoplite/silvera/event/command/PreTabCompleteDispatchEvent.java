/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera.event.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PreTabCompleteDispatchEvent
extends Event
implements Cancellable {
    private static final HandlerList handlers = new HandlerList();
    @NotNull
    private final CommandSender sender;
    @NotNull
    private final String sentCommandLabel;
    @Nullable
    private Command command;
    private boolean cancelled;
    private static transient /* synthetic */ String SrnzJHCHNy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PreTabCompleteDispatchEvent(@NotNull CommandSender sender, @NotNull String sentCommandLabel, @Nullable Command command) {
        this.sender = sender;
        this.sentCommandLabel = sentCommandLabel;
        this.command = command;
        this.cancelled = false;
    }

    @NotNull
    public CommandSender getSender() {
        return this.sender;
    }

    @NotNull
    public String getSentCommandLabel() {
        return this.sentCommandLabel;
    }

    @Nullable
    public Command getCommand() {
        return this.command;
    }

    public void setCommand(@Nullable Command command) {
        this.command = command;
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
    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return handlers;
    }
}

