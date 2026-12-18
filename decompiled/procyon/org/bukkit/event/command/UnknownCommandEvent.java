// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.command;

import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class UnknownCommandEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final CommandSourceStack commandSource;
    private final String commandLine;
    private Component message;
    
    @ApiStatus.Internal
    public UnknownCommandEvent(final CommandSourceStack commandSource, final String commandLine, final Component message) {
        super(false);
        this.commandSource = commandSource;
        this.commandLine = commandLine;
        this.message = message;
    }
    
    public CommandSender getSender() {
        return this.commandSource.getSender();
    }
    
    public CommandSourceStack getCommandSource() {
        return this.commandSource;
    }
    
    public String getCommandLine() {
        return this.commandLine;
    }
    
    @Deprecated
    public String getMessage() {
        return (this.message == null) ? null : LegacyComponentSerializer.legacySection().serialize(this.message);
    }
    
    @Deprecated
    public void setMessage(final String message) {
        this.message((message == null) ? null : LegacyComponentSerializer.legacySection().deserialize(message));
    }
    
    @Contract(pure = true)
    public Component message() {
        return this.message;
    }
    
    public void message(final Component message) {
        this.message = message;
    }
    
    @Override
    public HandlerList getHandlers() {
        return UnknownCommandEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return UnknownCommandEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
