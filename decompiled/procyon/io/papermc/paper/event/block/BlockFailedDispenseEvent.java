// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BlockFailedDispenseEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private boolean shouldPlayEffect;
    
    @ApiStatus.Internal
    public BlockFailedDispenseEvent(final Block block) {
        super(block);
        this.shouldPlayEffect = true;
    }
    
    public boolean shouldPlayEffect() {
        return this.shouldPlayEffect;
    }
    
    public void shouldPlayEffect(final boolean playEffect) {
        this.shouldPlayEffect = playEffect;
    }
    
    @Override
    public boolean callEvent() {
        super.callEvent();
        return this.shouldPlayEffect();
    }
    
    @Override
    public HandlerList getHandlers() {
        return BlockFailedDispenseEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BlockFailedDispenseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
