// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.bukkit.GameRule;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.world.WorldEvent;

@NullMarked
public class WorldGameRuleChangeEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final CommandSender commandSender;
    protected final GameRule<?> gameRule;
    private String value;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WorldGameRuleChangeEvent(final World world, final CommandSender commandSender, final GameRule<?> gameRule, final String value) {
        super(world);
        this.commandSender = commandSender;
        this.gameRule = gameRule;
        this.value = value;
    }
    
    public CommandSender getCommandSender() {
        return this.commandSender;
    }
    
    public GameRule<?> getGameRule() {
        return this.gameRule;
    }
    
    public String getValue() {
        return this.value;
    }
    
    public void setValue(final String value) {
        this.value = value;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return WorldGameRuleChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WorldGameRuleChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
