// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import java.util.List;
import net.minecraft.world.ContainerHelper;
import java.util.Iterator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;

public interface ListBackedContainer extends Container
{
    NonNullList<ItemStack> getItems();
    
    default int count() {
        int count = 0;
        for (final ItemStack itemStack : this.getItems()) {
            if (!itemStack.isEmpty()) {
                ++count;
            }
        }
        return count;
    }
    
    default int getContainerSize() {
        return this.getItems().size();
    }
    
    default void clearContent() {
        this.getItems().clear();
    }
    
    default boolean isEmpty() {
        for (final ItemStack itemStack : this.getItems()) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    default ItemStack getItem(final int slot) {
        return this.getItems().get(slot);
    }
    
    default ItemStack removeItem(final int slot, final int amount) {
        final ItemStack itemStack = ContainerHelper.removeItem(this.getItems(), slot, amount);
        if (!itemStack.isEmpty()) {
            this.setChanged();
        }
        return itemStack;
    }
    
    default ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.removeItem(this.getItems(), slot, this.getMaxStackSize());
    }
    
    default boolean canPlaceItem(final int slot, final ItemStack stack) {
        return this.acceptsItemType(stack) && (this.getItem(slot).isEmpty() || this.getItem(slot).getCount() < this.getMaxStackSize(stack));
    }
    
    default boolean acceptsItemType(final ItemStack stack) {
        return true;
    }
    
    default void setItem(final int slot, final ItemStack stack) {
        this.setItemNoUpdate(slot, stack);
        this.setChanged();
    }
    
    default void setItemNoUpdate(final int slot, final ItemStack stack) {
        this.getItems().set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
    }
}
