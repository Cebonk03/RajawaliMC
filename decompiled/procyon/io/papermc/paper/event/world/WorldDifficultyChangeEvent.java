// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.bukkit.Difficulty;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.world.WorldEvent;

@NullMarked
public class WorldDifficultyChangeEvent extends WorldEvent
{
    private static final HandlerList HANDLER_LIST;
    private final CommandSourceStack commandSource;
    private final Difficulty difficulty;
    
    @ApiStatus.Internal
    public WorldDifficultyChangeEvent(final World world, final CommandSourceStack commandSource, final Difficulty difficulty) {
        super(world);
        this.commandSource = commandSource;
        this.difficulty = difficulty;
    }
    
    public CommandSourceStack getCommandSource() {
        return this.commandSource;
    }
    
    public Difficulty getDifficulty() {
        return this.difficulty;
    }
    
    @Override
    public HandlerList getHandlers() {
        return WorldDifficultyChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WorldDifficultyChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
