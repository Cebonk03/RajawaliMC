// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.block;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AnvilInventory;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.InventoryView;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.inventory.InventoryEvent;

@NullMarked
public class AnvilDamagedEvent extends InventoryEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private DamageState damageState;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AnvilDamagedEvent(final InventoryView inventory, final BlockData blockData) {
        super(inventory);
        this.damageState = DamageState.getState(blockData);
    }
    
    @Override
    public AnvilInventory getInventory() {
        return (AnvilInventory)super.getInventory();
    }
    
    public DamageState getDamageState() {
        return this.damageState;
    }
    
    public void setDamageState(final DamageState damageState) {
        this.damageState = damageState;
    }
    
    public boolean isBreaking() {
        return this.damageState == DamageState.BROKEN;
    }
    
    public void setBreaking(final boolean breaking) {
        if (breaking) {
            this.damageState = DamageState.BROKEN;
        }
        else if (this.damageState == DamageState.BROKEN) {
            this.damageState = DamageState.DAMAGED;
        }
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
        return AnvilDamagedEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AnvilDamagedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum DamageState
    {
        FULL(Material.ANVIL), 
        CHIPPED(Material.CHIPPED_ANVIL), 
        DAMAGED(Material.DAMAGED_ANVIL), 
        BROKEN(Material.AIR);
        
        private final Material material;
        
        private DamageState(final Material material) {
            this.material = material;
        }
        
        public Material getMaterial() {
            return this.material;
        }
        
        public static DamageState getState(final BlockData blockData) {
            return (blockData == null) ? DamageState.BROKEN : getState(blockData.getMaterial());
        }
        
        public static DamageState getState(final Material material) {
            if (material == null) {
                return DamageState.BROKEN;
            }
            for (final DamageState state : values()) {
                if (state.getMaterial() == material) {
                    return state;
                }
            }
            throw new IllegalArgumentException("Material is not an anvil state");
        }
    }
}
