// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockState;
import org.bukkit.block.Block;
import org.bukkit.boss.DragonBattle;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockFormEvent;

@NullMarked
public class DragonEggFormEvent extends BlockFormEvent
{
    private static final HandlerList HANDLER_LIST;
    private final DragonBattle dragonBattle;
    
    @ApiStatus.Internal
    public DragonEggFormEvent(final Block block, final BlockState newState, final DragonBattle dragonBattle) {
        super(block, newState);
        this.dragonBattle = dragonBattle;
    }
    
    public DragonBattle getDragonBattle() {
        return this.dragonBattle;
    }
    
    @Override
    public HandlerList getHandlers() {
        return DragonEggFormEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return DragonEggFormEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
