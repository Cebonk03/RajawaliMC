// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Crafter;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;

public class CraftCrafter extends CraftLootable<CrafterBlockEntity> implements Crafter
{
    public CraftCrafter(final World world, final CrafterBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftCrafter(final CraftCrafter state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getSnapshot());
    }
    
    @Override
    public Inventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getBlockEntity());
    }
    
    @Override
    public CraftCrafter copy() {
        return new CraftCrafter(this, null);
    }
    
    @Override
    public CraftCrafter copy(final Location location) {
        return new CraftCrafter(this, location);
    }
    
    @Override
    public int getCraftingTicks() {
        return this.getSnapshot().craftingTicksRemaining;
    }
    
    @Override
    public void setCraftingTicks(final int ticks) {
        this.getSnapshot().setCraftingTicksRemaining(ticks);
    }
    
    @Override
    public boolean isSlotDisabled(final int slot) {
        Preconditions.checkArgument(slot >= 0 && slot < 9, "Invalid slot index %s for Crafter", slot);
        return this.getSnapshot().isSlotDisabled(slot);
    }
    
    @Override
    public void setSlotDisabled(final int slot, final boolean disabled) {
        Preconditions.checkArgument(slot >= 0 && slot < 9, "Invalid slot index %s for Crafter", slot);
        this.getSnapshot().setSlotState(slot, !disabled);
    }
    
    @Override
    public boolean isTriggered() {
        return this.getSnapshot().isTriggered();
    }
    
    @Override
    public void setTriggered(final boolean triggered) {
        this.getSnapshot().setTriggered(triggered);
    }
}
