package net.minecraft.world.level.block.entity;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ContainerSingleItem;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.HumanEntity;

public class JukeboxBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem {
   public List<HumanEntity> transaction = new ArrayList<>();
   private int maxStack = 99;
   public boolean opened;
   public static final String SONG_ITEM_TAG_ID = "RecordItem";
   public static final String TICKS_SINCE_SONG_STARTED_TAG_ID = "ticks_since_song_started";
   private ItemStack item = ItemStack.EMPTY;
   private final JukeboxSongPlayer jukeboxSongPlayer = new JukeboxSongPlayer(this::onSongChanged, this.getBlockPos());

   @Override
   public List<ItemStack> getContents() {
      return Collections.singletonList(this.item);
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
   public void setMaxStackSize(int size) {
      this.maxStack = size;
   }

   @Nullable
   @Override
   public Location getLocation() {
      return super.level == null ? null : CraftLocation.toBukkit(super.worldPosition, super.level);
   }

   public JukeboxBlockEntity(BlockPos pos, BlockState blockState) {
      super(BlockEntityType.JUKEBOX, pos, blockState);
   }

   public JukeboxSongPlayer getSongPlayer() {
      return this.jukeboxSongPlayer;
   }

   public void onSongChanged() {
      super.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
      this.setChanged();
   }

   private void notifyItemChangedInJukebox(boolean hasRecord) {
      if (super.level != null && super.level.getBlockState(this.getBlockPos()) == this.getBlockState()) {
         super.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(JukeboxBlock.HAS_RECORD, hasRecord), 2);
         super.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
      }
   }

   public void popOutTheItem() {
      if (super.level != null && !super.level.isClientSide()) {
         BlockPos blockPos = this.getBlockPos();
         ItemStack theItem = this.getTheItem();
         if (!theItem.isEmpty()) {
            this.removeTheItem();
            Vec3 vec3 = Vec3.atLowerCornerWithOffset(blockPos, 0.5, 1.01, 0.5).offsetRandomXZ(super.level.random, 0.7F);
            ItemStack itemStack = theItem.copy();
            ItemEntity itemEntity = new ItemEntity(super.level, vec3.x(), vec3.y(), vec3.z(), itemStack);
            itemEntity.setDefaultPickUpDelay();
            super.level.addFreshEntity(itemEntity);
            this.onSongChanged();
         }
      }
   }

   public static void tick(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity jukebox) {
      jukebox.jukeboxSongPlayer.tick(level, state);
   }

   public int getComparatorOutput() {
      return JukeboxSong.fromStack(super.level.registryAccess(), this.item).map(Holder::value).map(JukeboxSong::comparatorOutput).orElse(0);
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      ItemStack itemStack = input.read("RecordItem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
      if (!this.item.isEmpty() && !ItemStack.isSameItemSameComponents(itemStack, this.item)) {
         this.jukeboxSongPlayer.stop(super.level, this.getBlockState());
      }

      this.item = itemStack;
      input.getLong("ticks_since_song_started")
         .ifPresent(
            _long -> JukeboxSong.fromStack(input.lookup(), this.item)
               .ifPresent(holder -> this.jukeboxSongPlayer.setSongWithoutPlaying((Holder<JukeboxSong>)holder, _long))
         );
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (!this.getTheItem().isEmpty()) {
         output.store("RecordItem", ItemStack.CODEC, this.getTheItem());
      }

      if (this.jukeboxSongPlayer.getSong() != null) {
         output.putLong("ticks_since_song_started", this.jukeboxSongPlayer.getTicksSinceSongStarted());
      }
   }

   @Override
   public ItemStack getTheItem() {
      return this.item;
   }

   @Override
   public ItemStack splitTheItem(int amount) {
      ItemStack itemStack = this.item;
      this.setTheItem(ItemStack.EMPTY);
      return itemStack;
   }

   @Override
   public void setTheItem(ItemStack item) {
      this.item = item;
      boolean flag = !this.item.isEmpty();
      Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(super.level.registryAccess(), this.item);
      this.notifyItemChangedInJukebox(flag);
      if (flag && optional.isPresent()) {
         this.jukeboxSongPlayer.play(super.level, optional.get());
      } else {
         this.jukeboxSongPlayer.stop(super.level, this.getBlockState());
      }
   }

   @Override
   public void setRemoved() {
      super.setRemoved();
      super.level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
      super.level.levelEvent(1011, this.getBlockPos(), 0);
   }

   @Override
   public int getMaxStackSize() {
      return this.maxStack;
   }

   @Override
   public BlockEntity getContainerBlockEntity() {
      return this;
   }

   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      return stack.has(DataComponents.JUKEBOX_PLAYABLE) && this.getItem(slot).isEmpty();
   }

   @Override
   public boolean canTakeItem(Container target, int slot, ItemStack stack) {
      return target.hasAnyMatching(ItemStack::isEmpty);
   }

   @Override
   public void preRemoveSideEffects(BlockPos pos, BlockState state) {
      this.popOutTheItem();
   }

   @VisibleForTesting
   public void setSongItemWithoutPlaying(ItemStack stack, long ticksSinceSongStarted) {
      this.item = stack;
      this.jukeboxSongPlayer.song = null;
      JukeboxSong.fromStack(super.level != null ? super.level.registryAccess() : CraftRegistry.getMinecraftRegistry(), stack)
         .ifPresent(holder -> this.jukeboxSongPlayer.setSongWithoutPlaying((Holder<JukeboxSong>)holder, ticksSinceSongStarted));
      if (super.level != null) {
         super.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
      }

      this.setChanged();
   }

   @VisibleForTesting
   public void tryForcePlaySong() {
      JukeboxSong.fromStack(super.level.registryAccess(), this.getTheItem())
         .ifPresent(holder -> this.jukeboxSongPlayer.play(super.level, (Holder<JukeboxSong>)holder));
   }
}
