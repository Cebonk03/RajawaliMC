// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public interface ContainerSingleItem extends Container
{
    ItemStack getTheItem();
    
    default ItemStack splitTheItem(final int amount) {
        return this.getTheItem().split(amount);
    }
    
    void setTheItem(final ItemStack p0);
    
    default ItemStack removeTheItem() {
        return this.splitTheItem(this.getMaxStackSize());
    }
    
    default int getContainerSize() {
        return 1;
    }
    
    default boolean isEmpty() {
        return this.getTheItem().isEmpty();
    }
    
    default void clearContent() {
        this.removeTheItem();
    }
    
    default ItemStack removeItemNoUpdate(final int slot) {
        return this.removeItem(slot, this.getMaxStackSize());
    }
    
    default ItemStack getItem(final int slot) {
        return (slot == 0) ? this.getTheItem() : ItemStack.EMPTY;
    }
    
    default ItemStack removeItem(final int slot, final int amount) {
        return (slot != 0) ? ItemStack.EMPTY : this.splitTheItem(amount);
    }
    
    default void setItem(final int slot, final ItemStack stack) {
        if (slot == 0) {
            this.setTheItem(stack);
        }
    }
    
    public interface BlockContainerSingleItem extends ContainerSingleItem
    {
        default boolean stillValid() {
            return !this.getContainerBlockEntity().isRemoved();
        }
        
        BlockEntity getContainerBlockEntity();
        
        default boolean stillValid(final Player player) {
            return Container.stillValidBlockEntity(this.getContainerBlockEntity(), player);
        }
    }
}
