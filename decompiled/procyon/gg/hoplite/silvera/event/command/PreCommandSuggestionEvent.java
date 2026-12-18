// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.event.command;

import org.jetbrains.annotations.NotNull;
import org.bukkit.command.Command;
import java.util.Map;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Event;

public class PreCommandSuggestionEvent extends Event
{
    private static final HandlerList handlers;
    private final Map<String, Command> knownCommands;
    
    public PreCommandSuggestionEvent(final Map<String, Command> knownCommands) {
        this.knownCommands = knownCommands;
    }
    
    @NotNull
    public Map<String, Command> getKnownCommands() {
        return this.knownCommands;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PreCommandSuggestionEvent.handlers;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PreCommandSuggestionEvent.handlers;
    }
    
    static {
        handlers = new HandlerList();
    }
}
