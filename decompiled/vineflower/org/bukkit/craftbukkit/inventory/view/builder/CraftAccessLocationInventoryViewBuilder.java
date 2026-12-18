package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;

public class CraftAccessLocationInventoryViewBuilder<V extends InventoryView> extends CraftAbstractLocationInventoryViewBuilder<V> {
   private final Block block;

   public CraftAccessLocationInventoryViewBuilder(MenuType<?> handle, Block block) {
      super(handle);
      this.block = block;
   }

   @Override
   protected AbstractContainerMenu buildContainer(ServerPlayer player) {
      BlockState effectiveBlockState;
      BlockPos effectiveBlockPos;
      Level effectiveLevel;
      if (super.position != null) {
         effectiveBlockPos = super.position;
         effectiveLevel = super.world;
         effectiveBlockState = super.world.getBlockState(super.position);
      } else {
         effectiveBlockPos = player.blockPosition();
         effectiveLevel = player.level();
         effectiveBlockState = this.block.defaultBlockState();
      }

      MenuProvider provider = this.block.getMenuProvider(effectiveBlockState, effectiveLevel, effectiveBlockPos);
      super.defaultTitle = provider.getDisplayName();
      return provider.createMenu(player.nextContainerCounter(), player.getInventory(), player);
   }

   @Override
   public LocationInventoryViewBuilder<V> copy() {
      CraftAccessLocationInventoryViewBuilder<V> copy = new CraftAccessLocationInventoryViewBuilder<>(super.handle, this.block);
      copy.world = super.world;
      copy.position = super.position;
      copy.checkReachable = super.checkReachable;
      copy.title = super.title;
      return copy;
   }
}
