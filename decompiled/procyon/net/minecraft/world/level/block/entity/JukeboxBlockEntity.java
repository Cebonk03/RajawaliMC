// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.annotations.VisibleForTesting;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.world.Container;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import java.util.Optional;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.JukeboxBlock;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import javax.annotation.Nullable;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import java.util.Collections;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.item.ItemStack;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.ticks.ContainerSingleItem;

public class JukeboxBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem
{
    public List<HumanEntity> transaction;
    private int maxStack;
    public boolean opened;
    public static final String SONG_ITEM_TAG_ID = "RecordItem";
    public static final String TICKS_SINCE_SONG_STARTED_TAG_ID = "ticks_since_song_started";
    private ItemStack item;
    private final JukeboxSongPlayer jukeboxSongPlayer;
    
    @Override
    public List<ItemStack> getContents() {
        return Collections.singletonList(this.item);
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    @Nullable
    @Override
    public Location getLocation() {
        if (super.level == null) {
            return null;
        }
        return CraftLocation.toBukkit(super.worldPosition, super.level);
    }
    
    public JukeboxBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.JUKEBOX, pos, blockState);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.item = ItemStack.EMPTY;
        this.jukeboxSongPlayer = new JukeboxSongPlayer(this::onSongChanged, this.getBlockPos());
    }
    
    public JukeboxSongPlayer getSongPlayer() {
        return this.jukeboxSongPlayer;
    }
    
    public void onSongChanged() {
        super.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
        this.setChanged();
    }
    
    private void notifyItemChangedInJukebox(final boolean hasRecord) {
        if (super.level != null && super.level.getBlockState(this.getBlockPos()) == this.getBlockState()) {
            super.level.setBlock(this.getBlockPos(), ((StateHolder<O, BlockState>)this.getBlockState()).setValue((Property<Comparable>)JukeboxBlock.HAS_RECORD, hasRecord), 2);
            super.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(this.getBlockState()));
        }
    }
    
    public void popOutTheItem() {
        if (super.level != null && !super.level.isClientSide()) {
            final BlockPos blockPos = this.getBlockPos();
            final ItemStack theItem = this.getTheItem();
            if (!theItem.isEmpty()) {
                this.removeTheItem();
                final Vec3 vec3 = Vec3.atLowerCornerWithOffset(blockPos, 0.5, 1.01, 0.5).offsetRandomXZ(super.level.random, 0.7f);
                final ItemStack itemStack = theItem.copy();
                final ItemEntity itemEntity = new ItemEntity(super.level, vec3.x(), vec3.y(), vec3.z(), itemStack);
                itemEntity.setDefaultPickUpDelay();
                super.level.addFreshEntity(itemEntity);
                this.onSongChanged();
            }
        }
    }
    
    public static void tick(final Level level, final BlockPos pos, final BlockState state, final JukeboxBlockEntity jukebox) {
        jukebox.jukeboxSongPlayer.tick(level, state);
    }
    
    public int getComparatorOutput() {
        return JukeboxSong.fromStack(super.level.registryAccess(), this.item).map((Function<? super Holder<JukeboxSong>, ?>)Holder::value).map((Function<? super Object, ? extends Integer>)JukeboxSong::comparatorOutput).orElse(0);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        final ItemStack itemStack = input.read("RecordItem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (!this.item.isEmpty() && !ItemStack.isSameItemSameComponents(itemStack, this.item)) {
            this.jukeboxSongPlayer.stop(super.level, this.getBlockState());
        }
        this.item = itemStack;
        input.getLong("ticks_since_song_started").ifPresent(_long -> JukeboxSong.fromStack(input.lookup(), this.item).ifPresent(holder -> this.jukeboxSongPlayer.setSongWithoutPlaying(holder, _long)));
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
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
    public ItemStack splitTheItem(final int amount) {
        final ItemStack itemStack = this.item;
        this.setTheItem(ItemStack.EMPTY);
        return itemStack;
    }
    
    @Override
    public void setTheItem(final ItemStack item) {
        this.item = item;
        final boolean flag = !this.item.isEmpty();
        final Optional<Holder<JukeboxSong>> optional = JukeboxSong.fromStack(super.level.registryAccess(), this.item);
        this.notifyItemChangedInJukebox(flag);
        if (flag && optional.isPresent()) {
            this.jukeboxSongPlayer.play(super.level, optional.get());
        }
        else {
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
    public boolean canPlaceItem(final int slot, final ItemStack stack) {
        return stack.has(DataComponents.JUKEBOX_PLAYABLE) && this.getItem(slot).isEmpty();
    }
    
    @Override
    public boolean canTakeItem(final Container target, final int slot, final ItemStack stack) {
        return target.hasAnyMatching(ItemStack::isEmpty);
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        this.popOutTheItem();
    }
    
    @VisibleForTesting
    public void setSongItemWithoutPlaying(final ItemStack stack, final long ticksSinceSongStarted) {
        this.item = stack;
        this.jukeboxSongPlayer.song = null;
        JukeboxSong.fromStack((super.level != null) ? super.level.registryAccess() : CraftRegistry.getMinecraftRegistry(), stack).ifPresent(holder -> this.jukeboxSongPlayer.setSongWithoutPlaying(holder, ticksSinceSongStarted));
        if (super.level != null) {
            super.level.updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
        }
        this.setChanged();
    }
    
    @VisibleForTesting
    public void tryForcePlaySong() {
        JukeboxSong.fromStack(super.level.registryAccess(), this.getTheItem()).ifPresent(holder -> this.jukeboxSongPlayer.play(super.level, holder));
    }
}
