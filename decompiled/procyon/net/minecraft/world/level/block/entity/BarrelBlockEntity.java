// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import purpur.PurpurConfig;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.ValueInput;
import org.bukkit.entity.HumanEntity;
import java.util.List;

public class BarrelBlockEntity extends RandomizableContainerBlockEntity
{
    public List<HumanEntity> transaction;
    private int maxStack;
    private ValueInput lazyItemsDeferredInput;
    private boolean areLazyItemsLoaded;
    private ListTag rawLazyItemsNbt;
    private static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> items;
    public final ContainerOpenersCounter openersCounter;
    
    @Override
    public List<ItemStack> getContents() {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        return this.items;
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
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    public BarrelBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BARREL, pos, blockState);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.lazyItemsDeferredInput = null;
        this.areLazyItemsLoaded = true;
        this.rawLazyItemsNbt = null;
        this.items = new InternalBackedNonNullList(PurpurConfig.computedBarrelRows);
        this.openersCounter = new ContainerOpenersCounter() {
            @Override
            protected void onOpen(final Level level, final BlockPos pos, final BlockState state) {
                BarrelBlockEntity.this.playSound(state, SoundEvents.BARREL_OPEN);
                BarrelBlockEntity.this.updateBlockState(state, true);
            }
            
            @Override
            protected void onClose(final Level level, final BlockPos pos, final BlockState state) {
                BarrelBlockEntity.this.playSound(state, SoundEvents.BARREL_CLOSE);
                BarrelBlockEntity.this.updateBlockState(state, false);
            }
            
            @Override
            protected void openerCountChanged(final Level level, final BlockPos pos, final BlockState state, final int count, final int openCount) {
            }
            
            @Override
            public boolean isOwnContainer(final Player player) {
                if (player.containerMenu instanceof final ChestMenu chestMenu) {
                    final Container container = chestMenu.getContainer();
                    return container == BarrelBlockEntity.this;
                }
                return false;
            }
        };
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
    protected void setItems(final NonNullList<ItemStack> items) {
        if (UniverseConfig.optimizedContainerLoading) {
            this.ensureLazyItemsAreLoaded();
        }
        this.items = items;
    }
    
    @Override
    protected Component getDefaultName() {
        return BarrelBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return switch (PurpurConfig.barrelRows) {
            case 6 -> ChestMenu.sixRows(id, player, this);
            case 5 -> ChestMenu.fiveRows(id, player, this);
            case 4 -> ChestMenu.fourRows(id, player, this);
            case 2 -> ChestMenu.twoRows(id, player, this);
            case 1 -> ChestMenu.oneRow(id, player, this);
            default -> ChestMenu.threeRows(id, player, this);
        };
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
    
    public void recheckOpen() {
        if (!super.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }
    
    public void updateBlockState(final BlockState state, final boolean _open) {
        super.level.setBlock(this.getBlockPos(), ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BarrelBlock.OPEN, _open), 3);
    }
    
    public void playSound(final BlockState state, final SoundEvent sound) {
        final Vec3i unitVec3i = state.getValue(BarrelBlock.FACING).getUnitVec3i();
        final double d = super.worldPosition.getX() + 0.5 + unitVec3i.getX() / 2.0;
        final double d2 = super.worldPosition.getY() + 0.5 + unitVec3i.getY() / 2.0;
        final double d3 = super.worldPosition.getZ() + 0.5 + unitVec3i.getZ() / 2.0;
        super.level.playSound(null, d, d2, d3, sound, SoundSource.BLOCKS, 0.5f, super.level.random.nextFloat() * 0.1f + 0.9f);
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
        DEFAULT_NAME = Component.translatable("container.barrel");
    }
}
