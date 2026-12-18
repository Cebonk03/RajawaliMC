package org.bukkit.craftbukkit.inventory.view.builder;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import org.jspecify.annotations.Nullable;

public class CraftBlockEntityInventoryViewBuilder<V extends InventoryView> extends CraftAbstractLocationInventoryViewBuilder<V> {
   private final Block block;
   private final boolean useFakeBlockEntity;
   private final CraftBlockEntityInventoryViewBuilder.@Nullable CraftBlockInventoryBuilder builder;

   public CraftBlockEntityInventoryViewBuilder(
      MenuType<?> handle, Block block, CraftBlockEntityInventoryViewBuilder.@Nullable CraftBlockInventoryBuilder builder
   ) {
      this(handle, block, builder, true);
   }

   public CraftBlockEntityInventoryViewBuilder(
      MenuType<?> handle, Block block, CraftBlockEntityInventoryViewBuilder.@Nullable CraftBlockInventoryBuilder builder, boolean useFakeBlockEntity
   ) {
      super(handle);
      this.useFakeBlockEntity = useFakeBlockEntity;
      this.block = block;
      this.builder = builder;
   }

   @Override
   protected AbstractContainerMenu buildContainer(ServerPlayer player) {
      if (super.world == null) {
         super.world = player.level();
      }

      if (super.position == null) {
         super.position = player.blockPosition();
         return this.buildFakeBlockEntity(player);
      }

      BlockEntity entity = super.world.getBlockEntity(super.position);
      if (entity instanceof MenuConstructor container) {
         AbstractContainerMenu atBlock = container.createMenu(player.nextContainerCounter(), player.getInventory(), player);
         if (atBlock.getType() != super.handle) {
            return this.buildFakeBlockEntity(player);
         } else if (entity instanceof MenuProvider provider) {
            super.defaultTitle = provider.getDisplayName();
            return atBlock;
         } else {
            throw new IllegalStateException("Provided blockEntity during MenuType creation can not find a default title! This is a bug!");
         }
      } else {
         return this.buildFakeBlockEntity(player);
      }
   }

   private AbstractContainerMenu buildFakeBlockEntity(ServerPlayer player) {
      MenuProvider inventory = this.builder.build(super.position, this.block.defaultBlockState());
      if (inventory instanceof BlockEntity blockEntity) {
         blockEntity.setLevel(super.world);
         super.defaultTitle = inventory.getDisplayName();
      }

      return !this.useFakeBlockEntity
         ? super.handle.create(player.nextContainerCounter(), player.getInventory())
         : inventory.createMenu(player.nextContainerCounter(), player.getInventory(), player);
   }

   @Override
   public LocationInventoryViewBuilder<V> copy() {
      CraftBlockEntityInventoryViewBuilder<V> copy = new CraftBlockEntityInventoryViewBuilder<>(super.handle, this.block, this.builder, this.useFakeBlockEntity);
      copy.world = super.world;
      copy.position = super.position;
      copy.checkReachable = super.checkReachable;
      copy.title = super.title;
      return copy;
   }

   public interface CraftBlockInventoryBuilder {
      MenuProvider build(BlockPos var1, BlockState var2);
   }
}
