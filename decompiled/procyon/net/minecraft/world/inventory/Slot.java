// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;

public class Slot
{
    public final int slot;
    public final Container container;
    public int index;
    public final int x;
    public final int y;
    
    public Slot(final Container container, final int slot, final int x, final int y) {
        this.container = container;
        this.slot = slot;
        this.x = x;
        this.y = y;
    }
    
    public void onQuickCraft(final ItemStack oldStack, final ItemStack newStack) {
        final int i = newStack.getCount() - oldStack.getCount();
        if (i > 0) {
            this.onQuickCraft(newStack, i);
        }
    }
    
    protected void onQuickCraft(final ItemStack stack, final int amount) {
    }
    
    protected void onSwapCraft(final int numItemsCrafted) {
    }
    
    protected void checkTakeAchievements(final ItemStack stack) {
    }
    
    public void onTake(final Player player, final ItemStack stack) {
        this.setChanged();
    }
    
    public boolean mayPlace(final ItemStack stack) {
        return true;
    }
    
    public ItemStack getItem() {
        return this.container.getItem(this.slot);
    }
    
    public boolean hasItem() {
        return !this.getItem().isEmpty();
    }
    
    public void setByPlayer(final ItemStack stack) {
        this.setByPlayer(stack, this.getItem());
    }
    
    public void setByPlayer(final ItemStack newStack, final ItemStack oldStack) {
        this.set(newStack);
    }
    
    public void set(final ItemStack stack) {
        this.container.setItem(this.slot, stack);
        this.setChanged();
    }
    
    public void setChanged() {
        this.container.setChanged();
    }
    
    public int getMaxStackSize() {
        return this.container.getMaxStackSize();
    }
    
    public int getMaxStackSize(final ItemStack stack) {
        return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
    }
    
    public Identifier getNoItemIcon() {
        return null;
    }
    
    public ItemStack remove(final int amount) {
        return this.container.removeItem(this.slot, amount);
    }
    
    public boolean mayPickup(final Player player) {
        return true;
    }
    
    public boolean isActive() {
        return true;
    }
    
    public Optional<ItemStack> tryRemove(int count, final int decrement, final Player player) {
        if (!this.mayPickup(player)) {
            return Optional.empty();
        }
        if (!this.allowModification(player) && decrement < this.getItem().getCount()) {
            return Optional.empty();
        }
        count = Math.min(count, decrement);
        final ItemStack itemStack = this.remove(count);
        if (itemStack.isEmpty()) {
            return Optional.empty();
        }
        if (this.getItem().isEmpty()) {
            this.setByPlayer(ItemStack.EMPTY, itemStack);
        }
        return Optional.of(itemStack);
    }
    
    public ItemStack safeTake(final int count, final int decrement, final Player player) {
        final Optional<ItemStack> optional = this.tryRemove(count, decrement, player);
        optional.ifPresent(stack -> this.onTake(player, stack));
        return optional.orElse(ItemStack.EMPTY);
    }
    
    public ItemStack safeInsert(final ItemStack stack) {
        return this.safeInsert(stack, stack.getCount());
    }
    
    public ItemStack safeInsert(final ItemStack stack, final int increment) {
        if (stack.isEmpty() || !this.mayPlace(stack)) {
            return stack;
        }
        final ItemStack item = this.getItem();
        final int min = Math.min(Math.min(increment, stack.getCount()), this.getMaxStackSize(stack) - item.getCount());
        if (min <= 0) {
            return stack;
        }
        if (item.isEmpty()) {
            this.setByPlayer(stack.split(min));
        }
        else if (ItemStack.isSameItemSameComponents(item, stack)) {
            stack.shrink(min);
            item.grow(min);
            this.setByPlayer(item);
        }
        return stack;
    }
    
    public boolean allowModification(final Player player) {
        return this.mayPickup(player) && this.mayPlace(this.getItem());
    }
    
    public int getContainerSlot() {
        return this.slot;
    }
    
    public boolean isHighlightable() {
        return true;
    }
    
    public boolean isFake() {
        return false;
    }
}
