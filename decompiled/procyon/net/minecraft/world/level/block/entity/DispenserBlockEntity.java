// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;

public class DispenserBlockEntity extends RandomizableContainerBlockEntity
{
    public static final int CONTAINER_SIZE = 9;
    private static final Component DEFAULT_NAME;
    private NonNullList<ItemStack> items;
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
    
    protected DispenserBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
        this.items = new InternalBackedNonNullList(9);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    public DispenserBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(BlockEntityType.DISPENSER, pos, blockState);
    }
    
    @Override
    public int getContainerSize() {
        return 9;
    }
    
    public int getRandomSlot(final RandomSource random) {
        this.unpackLootTable(null);
        int i = -1;
        int i2 = 1;
        for (int i3 = 0; i3 < this.items.size(); ++i3) {
            if (!this.items.get(i3).isEmpty() && random.nextInt(i2++) == 0) {
                i = i3;
            }
        }
        return i;
    }
    
    public ItemStack insertItem(final ItemStack stack) {
        final int maxStackSize = this.getMaxStackSize(stack);
        for (int i = 0; i < this.items.size(); ++i) {
            final ItemStack itemStack = this.items.get(i);
            if (itemStack.isEmpty() || ItemStack.isSameItemSameComponents(stack, itemStack)) {
                final int min = Math.min(stack.getCount(), maxStackSize - itemStack.getCount());
                if (min > 0) {
                    if (itemStack.isEmpty()) {
                        this.setItem(i, stack.split(min));
                    }
                    else {
                        stack.shrink(min);
                        itemStack.grow(min);
                    }
                }
                if (stack.isEmpty()) {
                    break;
                }
            }
        }
        return stack;
    }
    
    @Override
    protected Component getDefaultName() {
        return DispenserBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items = new InternalBackedNonNullList(this.getContainerSize());
        if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
    }
    
    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    @Override
    protected void setItems(final NonNullList<ItemStack> items) {
        this.items = items;
    }
    
    @Override
    protected AbstractContainerMenu createMenu(final int id, final Inventory player) {
        return new DispenserMenu(id, player, this);
    }
    
    static {
        DEFAULT_NAME = Component.translatable("container.dispenser");
    }
}
