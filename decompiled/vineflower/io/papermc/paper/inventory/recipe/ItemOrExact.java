package io.papermc.paper.inventory.recipe;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;

public sealed interface ItemOrExact permits ItemOrExact.Item, ItemOrExact.Exact {
   int getMaxStackSize();

   boolean matches(ItemStack var1);

   record Exact(ItemStack stack) implements ItemOrExact {
      @Override
      public int getMaxStackSize() {
         return this.stack.getMaxStackSize();
      }

      @Override
      public boolean matches(ItemStack stack) {
         return ItemStack.isSameItemSameComponents(this.stack, stack);
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof ItemOrExact.Exact otherExact ? ItemStack.isSameItemSameComponents(this.stack, otherExact.stack) : false;
      }

      @Override
      public int hashCode() {
         return ItemStack.hashItemAndComponents(this.stack);
      }
   }

   record Item(Holder<net.minecraft.world.item.Item> item) implements ItemOrExact {
      public Item(ItemStack stack) {
         this(stack.getItemHolder());
      }

      @Override
      public int getMaxStackSize() {
         return this.item.value().getDefaultMaxStackSize();
      }

      @Override
      public boolean matches(ItemStack stack) {
         return stack.is(this.item);
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof ItemOrExact.Item otherItem ? this.item.equals(otherItem.item()) : false;
      }

      @Override
      public int hashCode() {
         return this.item.hashCode();
      }
   }
}
