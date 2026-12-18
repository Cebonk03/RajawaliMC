package net.minecraft.world.level.block.entity;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;

public class ChestBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity {
   private static final int EVENT_SET_OPEN_COUNT = 1;
   public static final Component DEFAULT_NAME = Component.translatable("container.chest");
   private NonNullList<ItemStack> items = new InternalBackedNonNullList(27);
   public final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      @Override
      protected void onOpen(Level level, BlockPos pos, BlockState state) {
         if (state.getBlock() instanceof ChestBlock chestBlock) {
            ChestBlockEntity.playSound(level, pos, state, chestBlock.getOpenChestSound());
         }
      }

      @Override
      protected void onClose(Level level, BlockPos pos, BlockState state) {
         if (state.getBlock() instanceof ChestBlock chestBlock) {
            ChestBlockEntity.playSound(level, pos, state, chestBlock.getCloseChestSound());
         }
      }

      @Override
      protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
         ChestBlockEntity.this.signalOpenCount(level, pos, state, count, openCount);
      }

      @Override
      public boolean isOwnContainer(Player player) {
         if (!(player.containerMenu instanceof ChestMenu)) {
            return false;
         }

         Container container = ((ChestMenu)player.containerMenu).getContainer();
         return container == ChestBlockEntity.this || container instanceof CompoundContainer && ((CompoundContainer)container).contains(ChestBlockEntity.this);
      }
   };
   private final ChestLidController chestLidController = new ChestLidController();
   public boolean dirty = false;
   private ValueInput lazyItemsDeferredInput = null;
   private boolean areLazyItemsLoaded = true;
   private ListTag rawLazyItemsNbt = null;
   public List<HumanEntity> transaction = new ArrayList<>();
   private int maxStack = 99;

   @Override
   public boolean stillValid() {
      if (this.dirty) {
         this.dirty = false;
         return false;
      } else {
         return super.stillValid();
      }
   }

   @Override
   public List<ItemStack> getContents() {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

      return this.items;
   }

   @Override
   public void onOpen(CraftHumanEntity player) {
      if (UniverseConfig.optimizedContainerLoading) {
         this.ensureLazyItemsAreLoaded();
      }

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

   protected ChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
      super(type, pos, blockState);
   }

   public ChestBlockEntity(BlockPos pos, BlockState blockState) {
      this(BlockEntityType.CHEST, pos, blockState);
   }

   @Override
   public int getContainerSize() {
      return 27;
   }

   @Override
   protected Component getDefaultName() {
      return DEFAULT_NAME;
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

   public static void lidAnimateTick(Level level, BlockPos pos, BlockState state, ChestBlockEntity blockEntity) {
      blockEntity.chestLidController.tickLid();
   }

   public static void playSound(Level level, BlockPos pos, BlockState state, SoundEvent sound) {
      ChestType chestType = state.getValue(ChestBlock.TYPE);
      if (chestType != ChestType.LEFT) {
         double d = pos.getX() + 0.5;
         double d1 = pos.getY() + 0.5;
         double d2 = pos.getZ() + 0.5;
         if (chestType == ChestType.RIGHT) {
            Direction connectedDirection = ChestBlock.getConnectedDirection(state);
            d += connectedDirection.getStepX() * 0.5;
            d2 += connectedDirection.getStepZ() * 0.5;
         }

         level.playSound(null, d, d1, d2, sound, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
      }
   }

   @Override
   public boolean triggerEvent(int id, int type) {
      if (id == 1) {
         this.chestLidController.shouldBeOpen(type > 0);
         return true;
      } else {
         return super.triggerEvent(id, type);
      }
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
   public float getOpenNess(float partialTick) {
      return this.chestLidController.getOpenness(partialTick);
   }

   public static int getOpenCount(BlockGetter level, BlockPos pos) {
      BlockState blockState = level.getBlockState(pos);
      if (blockState.hasBlockEntity()) {
         BlockEntity blockEntity = level.getBlockEntity(pos);
         if (blockEntity instanceof ChestBlockEntity) {
            return ((ChestBlockEntity)blockEntity).openersCounter.getOpenerCount();
         }
      }

      return 0;
   }

   public static void swapContents(ChestBlockEntity chest, ChestBlockEntity otherChest) {
      NonNullList<ItemStack> items = chest.getItems();
      chest.setItems(otherChest.getItems());
      otherChest.setItems(items);
   }

   @Override
   protected AbstractContainerMenu createMenu(int id, Inventory player) {
      return ChestMenu.threeRows(id, player, this);
   }

   public void recheckOpen() {
      if (!super.remove) {
         this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   protected void signalOpenCount(Level level, BlockPos pos, BlockState state, int eventId, int eventParam) {
      Block block = state.getBlock();
      level.blockEvent(pos, block, 1, eventParam);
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
