// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.Level;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import java.util.Iterator;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import javax.annotation.Nullable;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.CraftingContainer;

public class CrafterBlockEntity extends RandomizableContainerBlockEntity implements CraftingContainer
{
    public static final int CONTAINER_WIDTH = 3;
    public static final int CONTAINER_HEIGHT = 3;
    public static final int CONTAINER_SIZE = 9;
    public static final int SLOT_DISABLED = 1;
    public static final int SLOT_ENABLED = 0;
    public static final int DATA_TRIGGERED = 9;
    public static final int NUM_DATA = 10;
    private static final int DEFAULT_CRAFTING_TICKS_REMAINING = 0;
    private static final int DEFAULT_TRIGGERED = 0;
    private static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> items;
    public int craftingTicksRemaining;
    protected final ContainerData containerData;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public List<ItemStack> getContents() {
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
    
    @Nullable
    @Override
    public Location getLocation() {
        if (super.level == null) {
            return null;
        }
        return CraftLocation.toBukkit(super.worldPosition, super.level);
    }
    
    public CrafterBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.CRAFTER, pos, blockState);
        this.items = new InternalBackedNonNullList(9);
        this.craftingTicksRemaining = 0;
        this.containerData = new ContainerData() {
            private final int[] slotStates = new int[9];
            private int triggered = 0;
            
            @Override
            public int get(final int index) {
                return (index == 9) ? this.triggered : this.slotStates[index];
            }
            
            @Override
            public void set(final int index, final int value) {
                if (index == 9) {
                    this.triggered = value;
                }
                else {
                    this.slotStates[index] = value;
                }
            }
            
            @Override
            public int getCount() {
                return 10;
            }
        };
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    @Override
    protected Component getDefaultName() {
        return CrafterBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
        return new CrafterMenu(containerId, inventory, this, this.containerData);
    }
    
    public void setSlotState(final int slot, final boolean state) {
        if (this.slotCanBeDisabled(slot)) {
            this.containerData.set(slot, state ? 0 : 1);
            this.setChanged();
        }
    }
    
    public boolean isSlotDisabled(final int slot) {
        return slot >= 0 && slot < 9 && this.containerData.get(slot) == 1;
    }
    
    @Override
    public boolean canPlaceItem(final int slot, final ItemStack stack) {
        if (this.containerData.get(slot) == 1) {
            return false;
        }
        final ItemStack itemStack = this.items.get(slot);
        final int count = itemStack.getCount();
        return count < itemStack.getMaxStackSize() && (itemStack.isEmpty() || !this.smallerStackExist(count, itemStack, slot));
    }
    
    private boolean smallerStackExist(final int currentSize, final ItemStack stack, final int slot) {
        for (int i = slot + 1; i < 9; ++i) {
            if (!this.isSlotDisabled(i)) {
                final ItemStack item = this.getItem(i);
                if (item.isEmpty() || (item.getCount() < currentSize && ItemStack.isSameItemSameComponents(item, stack))) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.craftingTicksRemaining = input.getIntOr("crafting_ticks_remaining", 0);
        this.items = new InternalBackedNonNullList(this.getContainerSize());
        if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
        for (int i = 0; i < 9; ++i) {
            this.containerData.set(i, 0);
        }
        input.getIntArray("disabled_slots").ifPresent(ints -> {
            int j = 0;
            for (int length = ints.length; j < length; ++j) {
                final int i2 = ints[j];
                if (this.slotCanBeDisabled(i2)) {
                    this.containerData.set(i2, 1);
                }
            }
            return;
        });
        this.containerData.set(9, input.getIntOr("triggered", 0));
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("crafting_ticks_remaining", this.craftingTicksRemaining);
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
        this.addDisabledSlots(output);
        this.addTriggered(output);
    }
    
    @Override
    public int getContainerSize() {
        return 9;
    }
    
    @Override
    public boolean isEmpty() {
        for (final ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public ItemStack getItem(final int index) {
        return this.items.get(index);
    }
    
    @Override
    public void setItem(final int index, final ItemStack stack) {
        if (this.isSlotDisabled(index)) {
            this.setSlotState(index, true);
        }
        super.setItem(index, stack);
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    
    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    @Override
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }
    
    @Override
    public int getWidth() {
        return 3;
    }
    
    @Override
    public int getHeight() {
        return 3;
    }
    
    @Override
    public void fillStackedContents(final StackedItemContents stackedContents) {
        for (final ItemStack itemStack : this.items) {
            stackedContents.accountSimpleStack(itemStack);
        }
    }
    
    private void addDisabledSlots(final ValueOutput output) {
        final IntList list = new IntArrayList();
        for (int i = 0; i < 9; ++i) {
            if (this.isSlotDisabled(i)) {
                list.add(i);
            }
        }
        output.putIntArray("disabled_slots", list.toIntArray());
    }
    
    private void addTriggered(final ValueOutput output) {
        output.putInt("triggered", this.containerData.get(9));
    }
    
    public void setTriggered(final boolean triggered) {
        this.containerData.set(9, triggered ? 1 : 0);
    }
    
    @VisibleForTesting
    public boolean isTriggered() {
        return this.containerData.get(9) == 1;
    }
    
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final CrafterBlockEntity crafter) {
        final int i = crafter.craftingTicksRemaining - 1;
        if (i >= 0 && (crafter.craftingTicksRemaining = i) == 0) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrafterBlock.CRAFTING, false), 3);
        }
    }
    
    public void setCraftingTicksRemaining(final int craftingTicksRemaining) {
        this.craftingTicksRemaining = craftingTicksRemaining;
    }
    
    public int getRedstoneSignal() {
        int i = 0;
        for (int i2 = 0; i2 < this.getContainerSize(); ++i2) {
            final ItemStack item = this.getItem(i2);
            if (!item.isEmpty() || this.isSlotDisabled(i2)) {
                ++i;
            }
        }
        return i;
    }
    
    private boolean slotCanBeDisabled(final int slot) {
        return slot > -1 && slot < 9 && this.items.get(slot).isEmpty();
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.crafter");
    }
}
