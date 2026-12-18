// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class NonInteractiveResultSlot extends Slot
{
    public NonInteractiveResultSlot(final Container container, final int slot, final int x, final int y) {
        super(container, slot, x, y);
    }
    
    @Override
    public void onQuickCraft(final ItemStack oldStack, final ItemStack newStack) {
    }
    
    @Override
    public boolean mayPickup(final Player player) {
        return false;
    }
    
    @Override
    public Optional<ItemStack> tryRemove(final int count, final int decrement, final Player player) {
        return Optional.empty();
    }
    
    @Override
    public ItemStack safeTake(final int count, final int decrement, final Player player) {
        return ItemStack.EMPTY;
    }
    
    @Override
    public ItemStack safeInsert(final ItemStack stack) {
        return stack;
    }
    
    @Override
    public ItemStack safeInsert(final ItemStack stack, final int increment) {
        return this.safeInsert(stack);
    }
    
    @Override
    public boolean allowModification(final Player player) {
        return false;
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return false;
    }
    
    @Override
    public ItemStack remove(final int amount) {
        return ItemStack.EMPTY;
    }
    
    @Override
    public void onTake(final Player player, final ItemStack stack) {
    }
    
    @Override
    public boolean isHighlightable() {
        return false;
    }
    
    @Override
    public boolean isFake() {
        return true;
    }
}
