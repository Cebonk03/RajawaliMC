// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import java.util.stream.IntStream;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.level.LevelAccessor;
import java.util.Iterator;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.ValueInput;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.WorldlyContainer;

public class ShulkerBoxBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer
{
    public static final int COLUMNS = 9;
    public static final int ROWS = 3;
    public static final int CONTAINER_SIZE = 27;
    public static final int EVENT_SET_OPEN_COUNT = 1;
    public static final int OPENING_TICK_LENGTH = 10;
    public static final float MAX_LID_HEIGHT = 0.5f;
    public static final float MAX_LID_ROTATION = 270.0f;
    private static final int[] SLOTS;
    private static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> itemStacks;
    public int openCount;
    private AnimationStatus animationStatus;
    private float progress;
    private float progressOld;
    private final DyeColor color;
    public List<HumanEntity> transaction;
    private int maxStack;
    public boolean opened;
    private ValueInput lazyItemsDeferredInput;
    private boolean areLazyItemsLoaded;
    private ListTag rawLazyItemsNbt;
    
    @Override
    public List<ItemStack> getContents() {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        return this.itemStacks;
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
    
    public ShulkerBoxBlockEntity(final DyeColor color, final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SHULKER_BOX, pos, blockState);
        this.itemStacks = new InternalBackedNonNullList(27);
        this.animationStatus = AnimationStatus.CLOSED;
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.lazyItemsDeferredInput = null;
        this.areLazyItemsLoaded = true;
        this.rawLazyItemsNbt = null;
        this.color = color;
    }
    
    public ShulkerBoxBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SHULKER_BOX, pos, blockState);
        this.itemStacks = new InternalBackedNonNullList(27);
        this.animationStatus = AnimationStatus.CLOSED;
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.lazyItemsDeferredInput = null;
        this.areLazyItemsLoaded = true;
        this.rawLazyItemsNbt = null;
        final Block block = blockState.getBlock();
        DyeColor color;
        if (block instanceof final ShulkerBoxBlock shulkerBoxBlock) {
            color = shulkerBoxBlock.getColor();
        }
        else {
            color = null;
        }
        this.color = color;
    }
    
    public static void tick(final Level level, final BlockPos pos, final BlockState state, final ShulkerBoxBlockEntity blockEntity) {
        blockEntity.updateAnimation(level, pos, state);
    }
    
    private void updateAnimation(final Level level, final BlockPos pos, final BlockState state) {
        this.progressOld = this.progress;
        switch (this.animationStatus.ordinal()) {
            case 0: {
                this.progress = 0.0f;
                break;
            }
            case 1: {
                this.progress += 0.1f;
                if (this.progressOld == 0.0f) {
                    doNeighborUpdates(level, pos, state);
                }
                if (this.progress >= 1.0f) {
                    this.animationStatus = AnimationStatus.OPENED;
                    this.progress = 1.0f;
                    doNeighborUpdates(level, pos, state);
                }
                this.moveCollidedEntities(level, pos, state);
                break;
            }
            case 2: {
                this.progress = 1.0f;
                break;
            }
            case 3: {
                this.progress -= 0.1f;
                if (this.progressOld == 1.0f) {
                    doNeighborUpdates(level, pos, state);
                }
                if (this.progress <= 0.0f) {
                    this.animationStatus = AnimationStatus.CLOSED;
                    this.progress = 0.0f;
                    doNeighborUpdates(level, pos, state);
                    break;
                }
                break;
            }
        }
    }
    
    public AnimationStatus getAnimationStatus() {
        return this.animationStatus;
    }
    
    public AABB getBoundingBox(final BlockState state) {
        final Vec3 vec3 = new Vec3(0.5, 0.0, 0.5);
        return Shulker.getProgressAabb(1.0f, state.getValue(ShulkerBoxBlock.FACING), 0.5f * this.getProgress(1.0f), vec3);
    }
    
    private void moveCollidedEntities(final Level level, final BlockPos pos, final BlockState state) {
        if (state.getBlock() instanceof ShulkerBoxBlock) {
            final Direction direction = state.getValue(ShulkerBoxBlock.FACING);
            final AABB progressDeltaAabb = Shulker.getProgressDeltaAabb(1.0f, direction, this.progressOld, this.progress, pos.getBottomCenter());
            final List<Entity> entities = level.getEntities(null, progressDeltaAabb);
            if (!entities.isEmpty()) {
                for (final Entity entity : entities) {
                    if (entity.getPistonPushReaction() != PushReaction.IGNORE) {
                        entity.move(MoverType.SHULKER_BOX, new Vec3((progressDeltaAabb.getXsize() + 0.01) * direction.getStepX(), (progressDeltaAabb.getYsize() + 0.01) * direction.getStepY(), (progressDeltaAabb.getZsize() + 0.01) * direction.getStepZ()));
                    }
                }
            }
        }
    }
    
    @Override
    public int getContainerSize() {
        return this.itemStacks.size();
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (id == 1) {
            if ((this.openCount = type) == 0) {
                this.animationStatus = AnimationStatus.CLOSING;
            }
            if (type == 1) {
                this.animationStatus = AnimationStatus.OPENING;
            }
            return true;
        }
        return super.triggerEvent(id, type);
    }
    
    private static void doNeighborUpdates(final Level level, final BlockPos pos, final BlockState state) {
        state.updateNeighbourShapes(level, pos, 3);
        level.updateNeighborsAt(pos, state.getBlock());
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
    }
    
    @Override
    public void startOpen(final ContainerUser user) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        if (!super.remove && !user.getLivingEntity().isSpectator()) {
            if (this.openCount < 0) {
                this.openCount = 0;
            }
            ++this.openCount;
            if (this.opened) {
                return;
            }
            super.level.blockEvent(super.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount == 1) {
                super.level.gameEvent(user.getLivingEntity(), GameEvent.CONTAINER_OPEN, super.worldPosition);
                super.level.playSound(null, super.worldPosition, SoundEvents.SHULKER_BOX_OPEN, SoundSource.BLOCKS, 0.5f, super.level.random.nextFloat() * 0.1f + 0.9f);
            }
        }
    }
    
    @Override
    public void stopOpen(final ContainerUser user) {
        if (!super.remove && !user.getLivingEntity().isSpectator()) {
            --this.openCount;
            if (this.opened) {
                return;
            }
            super.level.blockEvent(super.worldPosition, this.getBlockState().getBlock(), 1, this.openCount);
            if (this.openCount <= 0) {
                super.level.gameEvent(user.getLivingEntity(), GameEvent.CONTAINER_CLOSE, super.worldPosition);
                super.level.playSound(null, super.worldPosition, SoundEvents.SHULKER_BOX_CLOSE, SoundSource.BLOCKS, 0.5f, super.level.random.nextFloat() * 0.1f + 0.9f);
            }
        }
    }
    
    @Override
    protected Component getDefaultName() {
        return ShulkerBoxBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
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
        else {
            this.loadFromTag(input);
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
            ContainerHelper.saveAllItems(output, this.itemStacks, false);
        }
    }
    
    public void loadFromTag(final ValueInput input) {
        this.itemStacks = new InternalBackedNonNullList(this.getContainerSize());
        if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.itemStacks);
        }
    }
    
    @Override
    protected NonNullList<ItemStack> getItems() {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        return this.itemStacks;
    }
    
    @Override
    protected void setItems(final NonNullList<ItemStack> items) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        this.itemStacks = items;
    }
    
    @Override
    public int[] getSlotsForFace(final Direction side) {
        return ShulkerBoxBlockEntity.SLOTS;
    }
    
    @Override
    public boolean canPlaceItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
        return !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock);
    }
    
    @Override
    public boolean canTakeItemThroughFace(final int index, final ItemStack stack, final Direction direction) {
        return true;
    }
    
    public float getProgress(final float partialTick) {
        return Mth.lerp(partialTick, this.progressOld, this.progress);
    }
    
    public DyeColor getColor() {
        return this.color;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return new ShulkerBoxMenu(id, player, this);
    }
    
    public boolean isClosed() {
        return this.animationStatus == AnimationStatus.CLOSED;
    }
    
    private void ensureLazyItemsAreLoaded() {
        if (!this.areLazyItemsLoaded && this.lazyItemsDeferredInput != null) {
            this.loadFromTag(this.lazyItemsDeferredInput);
            this.areLazyItemsLoaded = true;
            this.lazyItemsDeferredInput = null;
        }
    }
    
    static {
        SLOTS = IntStream.range(0, 27).toArray();
        DEFAULT_NAME = Component.translatable("container.shulkerBox");
    }
    
    public enum AnimationStatus
    {
        CLOSED, 
        OPENING, 
        OPENED, 
        CLOSING;
    }
}
