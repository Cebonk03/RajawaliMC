package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;

public class CraftDoubleChestInventoryViewBuilder<V extends InventoryView> extends CraftAbstractLocationInventoryViewBuilder<V> {
   public CraftDoubleChestInventoryViewBuilder(MenuType<?> handle) {
      super(handle);
      super.defaultTitle = Component.translatable("container.chestDouble");
   }

   @Override
   protected AbstractContainerMenu buildContainer(ServerPlayer player) {
      if (super.world == null) {
         return super.handle.create(player.nextContainerCounter(), player.getInventory());
      }

      ChestBlock chest = (ChestBlock)Blocks.CHEST;
      DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> result = chest.combine(
         super.world.getBlockState(super.position), super.world, super.position, false
      );
      if (result instanceof DoubleBlockCombiner.NeighborCombineResult.Single) {
         return super.handle.create(player.nextContainerCounter(), player.getInventory());
      }

      MenuProvider combined = result.apply(ChestBlock.MENU_PROVIDER_COMBINER).orElse(null);
      return combined == null
         ? super.handle.create(player.nextContainerCounter(), player.getInventory())
         : combined.createMenu(player.nextContainerCounter(), player.getInventory(), player);
   }

   @Override
   public LocationInventoryViewBuilder<V> copy() {
      CraftDoubleChestInventoryViewBuilder<V> copy = new CraftDoubleChestInventoryViewBuilder<>(super.handle);
      copy.world = super.world;
      copy.position = super.position;
      copy.checkReachable = super.checkReachable;
      copy.title = super.title;
      return copy;
   }
}
