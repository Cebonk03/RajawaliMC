// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Spellcaster;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntitySpellCastEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Spellcaster.Spell spell;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntitySpellCastEvent(@NotNull final Spellcaster spellcaster, @NotNull final Spellcaster.Spell spell) {
        super(spellcaster);
        this.spell = spell;
    }
    
    @NotNull
    @Override
    public Spellcaster getEntity() {
        return (Spellcaster)this.entity;
    }
    
    @NotNull
    public Spellcaster.Spell getSpell() {
        return this.spell;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntitySpellCastEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntitySpellCastEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
