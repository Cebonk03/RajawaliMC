package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

class ChestBlock$2$1 implements MenuProvider {
   ChestBlock$2$1(final <unrepresentable> this$0, final ChestBlockEntity nullx, final ChestBlockEntity nullxx, final Container nullxxx) {
      this.val$first = nullx;
      this.val$second = nullxx;
      this.val$container = nullxxx;
   }

   @Override
   public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
      if (this.val$first.canOpen(player) && this.val$second.canOpen(player)) {
         this.val$first.unpackLootTable(playerInventory.player);
         this.val$second.unpackLootTable(playerInventory.player);
         return ChestMenu.sixRows(containerId, playerInventory, this.val$container);
      } else {
         Direction connectedDirection = ChestBlock.getConnectedDirection(this.val$first.getBlockState());
         Vec3 center = this.val$first.getBlockPos().getCenter();
         Vec3 vec3 = center.add(connectedDirection.getStepX() / 2.0, 0.0, connectedDirection.getStepZ() / 2.0);
         BaseContainerBlockEntity.sendChestLockedNotifications(vec3, player, this.getDisplayName());
         return null;
      }
   }

   @Override
   public Component getDisplayName() {
      if (this.val$first.hasCustomName()) {
         return this.val$first.getDisplayName();
      } else {
         return this.val$second.hasCustomName() ? this.val$second.getDisplayName() : Component.translatable("container.chestDouble");
      }
   }
}
