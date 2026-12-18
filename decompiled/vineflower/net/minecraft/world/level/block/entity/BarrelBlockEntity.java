package net.minecraft.world.level.block.entity;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import purpur.PurpurConfig;

public class BarrelBlockEntity extends RandomizableContainerBlockEntity {
   public List<HumanEntity> transaction = new ArrayList<>();
   private int maxStack = 99;
   private ValueInput lazyItemsDeferredInput = null;
   private boolean areLazyItemsLoaded = true;
   private ListTag rawLazyItemsNbt = null;
   private static final Component DEFAULT_NAME = Component.translatable("container.barrel");
   private NonNullList<ItemStack> items = new InternalBackedNonNullList(PurpurConfig.computedBarrelRows);
   public final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      @Override
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         BarrelBlockEntity.this.playSound(state, SoundEvents.BARREL_OPEN);
         BarrelBlockEntity.this.updateBlockState(state, true);
      }

      @Override
      protected void onClose(Level level, BlockPos pos, BlockState state) {
         BarrelBlockEntity.this.playSound(state, SoundEvents.BARREL_CLOSE);
         BarrelBlockEntity.this.updateBlockState(state, false);
      }

      @Override
      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
      }

      @Override
      public boolean isOwnContainer(Player player) {
         if (player.containerMenu instanceof ChestMenu) {
            Container container = ((ChestMenu)player.containerMenu).getContainer();
            return container == BarrelBlockEntity.this;
         } else {
            return false;
         }
      }
   };

   @Override
   public List<ItemStack> getContents() {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      return this.items;
   }

   @Override
   public void onOpen(CraftHumanEntity player) {
      this.transaction.add(player);
   }

   @Override
   public void onClose(CraftHumanEntity player) {
      this.transaction.remove(player);
   }

   @Override
   public List<HumanEntity> getViewers() {
      return this.transaction;
   }

   @Override
   public int getMaxStackSize() {
      return this.maxStack;
   }

   @Override
   public void setMaxStackSize(int size) {
      this.maxStack = size;
   }

   public BarrelBlockEntity(BlockPos pos, BlockState blockState) {
      super(BlockEntityType.BARREL, pos, blockState);
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      if (UniverseConfig.optimizedContainerLoading) {
         if (!this.areLazyItemsLoaded && this.rawLazyItemsNbt != null) {
            super.saveAdditional(output);
            if (!this.trySaveLootTable(output) && output instanceof TagValueOutput tagOutput) {
               tagOutput.output.put("Items", this.rawLazyItemsNbt);
            }

            return;
         }

         this.ensureLazyItemsAreLoaded();
      }

      super.saveAdditional(output);
      if (!this.trySaveLootTable(output)) {
         ContainerHelper.saveAllItems(output, this.items);
      }
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.items = new InternalBackedNonNullList(this.getContainerSize());
      if (UniverseConfig.optimizedContainerLoading) {
         this.lazyItemsDeferredInput = input;
         this.areLazyItemsLoaded = false;
         if (input instanceof TagValueInput tagInput) {
            CompoundTag tag = tagInput.input;
            if (tag != null) {
               tag.getList("Items").ifPresent(list -> this.rawLazyItemsNbt = list);
            }
         }
      } else if (!this.tryLoadLootTable(input)) {
         ContainerHelper.loadAllItems(input, this.items);
      }
   }

   @Override
   public int getContainerSize() {
      return PurpurConfig.computedBarrelRows;
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      return this.items;
   }

   @Override
   protected void setItems(NonNullList<ItemStack> items) {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      this.items = items;
   }

   @Override
   protected Component getDefaultName() {
      return DEFAULT_NAME;
   }

   @Override
   protected AbstractContainerMenu createMenu(int id, Inventory player) {
      return switch (PurpurConfig.barrelRows) {
         case 1 -> ChestMenu.oneRow(id, player, this);
         case 2 -> ChestMenu.twoRows(id, player, this);
         default -> ChestMenu.threeRows(id, player, this);
         case 4 -> ChestMenu.fourRows(id, player, this);
         case 5 -> ChestMenu.fiveRows(id, player, this);
         case 6 -> ChestMenu.sixRows(id, player, this);
      };
   }

   @Override
   public void startOpen(ContainerUser user) {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      if (!super.remove && !user.getLivingEntity().isSpectator()) {
         this.openersCounter
            .incrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState(), user.getContainerInteractionRange());
      }
   }

   @Override
   public void stopOpen(ContainerUser user) {
      if (!super.remove && !user.getLivingEntity().isSpectator()) {
         this.openersCounter.decrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   @Override
   public List<ContainerUser> getEntitiesWithContainerOpen() {
      return this.openersCounter.getEntitiesWithContainerOpen(this.getLevel(), this.getBlockPos());
   }

   public void recheckOpen() {
      if (!super.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void updateBlockState(BlockState state, boolean _open) {
      super.level.setBlock(this.getBlockPos(), state.setValue(BarrelBlock.OPEN, _open), 3);
   }

   public void playSound(BlockState state, SoundEvent sound) {
      Vec3i unitVec3i = state.getValue(BarrelBlock.FACING).getUnitVec3i();
      double d = super.worldPosition.getX() + 0.5 + unitVec3i.getX() / 2.0;
      double d1 = super.worldPosition.getY() + 0.5 + unitVec3i.getY() / 2.0;
      double d2 = super.worldPosition.getZ() + 0.5 + unitVec3i.getZ() / 2.0;
      super.level.playSound(null, d, d1, d2, sound, SoundSource.BLOCKS, 0.5F, super.level.random.nextFloat() * 0.1F + 0.9F);
   }

   private void ensureLazyItemsAreLoaded() {
      if (!this.areLazyItemsLoaded && this.lazyItemsDeferredInput != null) {
         if (!this.tryLoadLootTable(this.lazyItemsDeferredInput)) {
            ContainerHelper.loadAllItems(this.lazyItemsDeferredInput, this.items);
         }

         this.areLazyItemsLoaded = true;
         this.lazyItemsDeferredInput = null;
      }
   }
}
