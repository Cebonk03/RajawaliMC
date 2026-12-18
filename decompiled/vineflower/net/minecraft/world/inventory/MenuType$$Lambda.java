package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.Inventory;

// $VF: synthetic class
final class MenuType$$Lambda implements MenuType.MenuSupplier {
   private MenuType$$Lambda() {
   }

   @Override
   public AbstractContainerMenu create(int var1, Inventory var2) {
      return new StonecutterMenu(var1, var2);
   }
}
