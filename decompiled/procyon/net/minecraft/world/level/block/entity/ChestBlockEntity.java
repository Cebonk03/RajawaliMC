// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.TagValueInput;
import java.util.ArrayList;
import net.minecraft.world.Container;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.Level;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;

public class ChestBlockEntity extends RandomizableContainerBlockEntity implements LidBlockEntity
{
    private static final int EVENT_SET_OPEN_COUNT = 1;
    public static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> items;
    public final ContainerOpenersCounter openersCounter;
    private final ChestLidController chestLidController;
    public boolean dirty;
    private ValueInput lazyItemsDeferredInput;
    private boolean areLazyItemsLoaded;
    private ListTag rawLazyItemsNbt;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public boolean stillValid() {
        if (this.dirty) {
            return this.dirty = false;
        }
        return super.stillValid();
    }
    
    @Override
    public List<ItemStack> getContents() {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        return this.items;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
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
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    protected ChestBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
        this.items = new InternalBackedNonNullList(27);
        this.openersCounter = new ContainerOpenersCounter() {
            @Override
            protected void onOpen(final Level level, final BlockPos pos, final BlockState state) {
                final Block block = state.getBlock();
                if (block instanceof final ChestBlock chestBlock) {
                    ChestBlockEntity.playSound(level, pos, state, chestBlock.getOpenChestSound());
                }
            }
            
            @Override
            protected void onClose(final Level level, final BlockPos pos, final BlockState state) {
                final Block block = state.getBlock();
                if (block instanceof final ChestBlock chestBlock) {
                    ChestBlockEntity.playSound(level, pos, state, chestBlock.getCloseChestSound());
                }
            }
            
            @Override
            protected void openerCountChanged(final Level level, final BlockPos pos, final BlockState state, final int count, final int openCount) {
                ChestBlockEntity.this.signalOpenCount(level, pos, state, count, openCount);
            }
            
            @Override
            public boolean isOwnContainer(final Player player) {
                if (!(player.containerMenu instanceof ChestMenu)) {
                    return false;
                }
                final Container container = ((ChestMenu)player.containerMenu).getContainer();
                return container == ChestBlockEntity.this || (container instanceof CompoundContainer && ((CompoundContainer)container).contains(ChestBlockEntity.this));
            }
        };
        this.chestLidController = new ChestLidController();
        this.dirty = false;
        this.lazyItemsDeferredInput = null;
        this.areLazyItemsLoaded = true;
        this.rawLazyItemsNbt = null;
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    public ChestBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(BlockEntityType.CHEST, pos, blockState);
    }
    
    @Override
    public int getContainerSize() {
        return 27;
    }
    
    @Override
    protected Component getDefaultName() {
        return ChestBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items = new InternalBackedNonNullList(this.getContainerSize());
        if (UniverseConfig.optimizedContainerLoading) {
            this.lazyItemsDeferredInput = input;
            this.areLazyItemsLoaded = false;
            if (input instanceof final TagValueInput tagInput) {
                final CompoundTag tag = tagInput.input;
                if (tag != null) {
                    tag.getList("Items").ifPresent(list -> this.rawLazyItemsNbt = list);
                }
            }
        }
        else if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        if (UniverseConfig.optimizedContainerLoading) {
            if (!this.areLazyItemsLoaded && this.rawLazyItemsNbt != null) {
                super.saveAdditional(output);
                if (!this.trySaveLootTable(output) && output instanceof TagValueOutput) {
                    final TagValueOutput tagOutput = (TagValueOutput)output;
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
    
    public static void lidAnimateTick(final Level level, final BlockPos pos, final BlockState state, final ChestBlockEntity blockEntity) {
        blockEntity.chestLidController.tickLid();
    }
    
    public static void playSound(final Level level, final BlockPos pos, final BlockState state, final SoundEvent sound) {
        final ChestType chestType = state.getValue(ChestBlock.TYPE);
        if (chestType != ChestType.LEFT) {
            double d = pos.getX() + 0.5;
            final double d2 = pos.getY() + 0.5;
            double d3 = pos.getZ() + 0.5;
            if (chestType == ChestType.RIGHT) {
                final Direction connectedDirection = ChestBlock.getConnectedDirection(state);
                d += connectedDirection.getStepX() * 0.5;
                d3 += connectedDirection.getStepZ() * 0.5;
            }
            level.playSound(null, d, d2, d3, sound, SoundSource.BLOCKS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);
        }
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (id == 1) {
            this.chestLidController.shouldBeOpen(type > 0);
            return true;
        }
        return super.triggerEvent(id, type);
    }
    
    @Override
    public void startOpen(final ContainerUser user) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        if (!super.remove && !user.getLivingEntity().isSpectator()) {
            this.openersCounter.incrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState(), user.getContainerInteractionRange());
        }
    }
    
    @Override
    public void stopOpen(final ContainerUser user) {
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
    protected void setItems(final NonNullList<ItemStack> items) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        this.items = items;
    }
    
    @Override
    public float getOpenNess(final float partialTick) {
        return this.chestLidController.getOpenness(partialTick);
    }
    
    public static int getOpenCount(final BlockGetter level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.hasBlockEntity()) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final ChestBlockEntity chestBlockEntity) {
                return chestBlockEntity.openersCounter.getOpenerCount();
            }
        }
        return 0;
    }
    
    public static void swapContents(final ChestBlockEntity chest, final ChestBlockEntity otherChest) {
        final NonNullList<ItemStack> items = chest.getItems();
        chest.setItems(otherChest.getItems());
        otherChest.setItems(items);
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return ChestMenu.threeRows(id, player, this);
    }
    
    public void recheckOpen() {
        if (!super.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }
    
    protected void signalOpenCount(final Level level, final BlockPos pos, final BlockState state, final int eventId, final int eventParam) {
        final Block block = state.getBlock();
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
    
    static {
        DEFAULT_NAME = Component.translatable("container.chest");
    }
}
