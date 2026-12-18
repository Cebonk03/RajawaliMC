// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityAttemptSmashAttackEvent extends EntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final LivingEntity target;
    private final ItemStack weapon;
    private final boolean originalResult;
    private Result result;
    
    @ApiStatus.Internal
    public EntityAttemptSmashAttackEvent(final LivingEntity attacker, final LivingEntity target, final ItemStack weapon, final boolean originalResult) {
        super(attacker);
        this.result = Result.DEFAULT;
        this.target = target;
        this.weapon = weapon;
        this.originalResult = originalResult;
    }
    
    public LivingEntity getTarget() {
        return this.target;
    }
    
    public ItemStack getWeapon() {
        return this.weapon.clone();
    }
    
    public boolean getOriginalResult() {
        return this.originalResult;
    }
    
    public Result getResult() {
        return this.result;
    }
    
    public void setResult(final Result result) {
        this.result = result;
    }
    
    @Override
    public HandlerList getHandlers() {
        return EntityAttemptSmashAttackEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityAttemptSmashAttackEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
