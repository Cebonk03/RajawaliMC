// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import java.util.List;
import org.bukkit.event.HandlerList;

public class BellResonateEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final List<LivingEntity> resonatedEntities;
    
    @ApiStatus.Internal
    public BellResonateEvent(@NotNull final Block bell, @NotNull final List<LivingEntity> resonatedEntities) {
        super(bell);
        this.resonatedEntities = resonatedEntities;
    }
    
    @NotNull
    public List<LivingEntity> getResonatedEntities() {
        return this.resonatedEntities;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BellResonateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BellResonateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
