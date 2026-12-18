// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.inventory.recipe;

import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;

public sealed interface ItemOrExact permits Item, Exact
{
    int getMaxStackSize();
    
    boolean matches(final ItemStack p0);
    
    record Item(Holder<net.minecraft.world.item.Item> item) implements ItemOrExact {
        public Item(final ItemStack stack) {
            this(stack.getItemHolder());
        }
        
        @Override
        public int getMaxStackSize() {
            return this.item.value().getDefaultMaxStackSize();
        }
        
        @Override
        public boolean matches(final ItemStack stack) {
            return stack.is(this.item);
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj instanceof final Item otherItem) {
                return this.item.equals(otherItem.item());
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return this.item.hashCode();
        }
    }
    
    record Exact(ItemStack stack) implements ItemOrExact {
        @Override
        public int getMaxStackSize() {
            return this.stack.getMaxStackSize();
        }
        
        @Override
        public boolean matches(final ItemStack stack) {
            return ItemStack.isSameItemSameComponents(this.stack, stack);
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj instanceof final Exact otherExact) {
                return ItemStack.isSameItemSameComponents(this.stack, otherExact.stack);
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(this.stack);
        }
    }
}
