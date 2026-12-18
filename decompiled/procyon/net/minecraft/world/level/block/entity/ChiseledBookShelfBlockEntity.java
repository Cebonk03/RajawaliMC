// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import java.util.Objects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import org.slf4j.Logger;

public class ChiseledBookShelfBlockEntity extends BlockEntity implements ListBackedContainer
{
    public static final int MAX_BOOKS_IN_STORAGE = 6;
    private static final Logger LOGGER;
    private static final int DEFAULT_LAST_INTERACTED_SLOT = -1;
    private final NonNullList<ItemStack> items;
    public int lastInteractedSlot;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public boolean stillValid() {
        return !this.isRemoved();
    }
    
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
    
    public ChiseledBookShelfBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.CHISELED_BOOKSHELF, pos, blockState);
        this.items = new InternalBackedNonNullList(6);
        this.lastInteractedSlot = -1;
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 1;
    }
    
    private void updateState(final int slot) {
        if (slot >= 0 && slot < 6) {
            this.lastInteractedSlot = slot;
            BlockState blockState = this.getBlockState();
            for (int i = 0; i < ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.size(); ++i) {
                final boolean flag = !this.getItem(i).isEmpty();
                final BooleanProperty booleanProperty = ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(i);
                blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)booleanProperty, flag);
            }
            Objects.requireNonNull(super.level).setBlock(super.worldPosition, blockState, 3);
            super.level.gameEvent(GameEvent.BLOCK_CHANGE, super.worldPosition, GameEvent.Context.of(blockState));
        }
        else {
            ChiseledBookShelfBlockEntity.LOGGER.error("Expected slot 0-5, got {}", (Object)slot);
        }
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.lastInteractedSlot = input.getIntOr("last_interacted_slot", -1);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items, true);
        output.putInt("last_interacted_slot", this.lastInteractedSlot);
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public boolean acceptsItemType(final ItemStack stack) {
        return stack.is(ItemTags.BOOKSHELF_BOOKS);
    }
    
    @Override
    public ItemStack removeItem(final int slot, final int amount) {
        final ItemStack itemStack = Objects.requireNonNullElse(this.getItems().get(slot), ItemStack.EMPTY);
        this.getItems().set(slot, ItemStack.EMPTY);
        if (!itemStack.isEmpty() && super.level != null) {
            this.updateState(slot);
        }
        return itemStack;
    }
    
    @Override
    public void setItem(final int slot, final ItemStack stack) {
        if (this.acceptsItemType(stack)) {
            this.getItems().set(slot, stack);
            if (super.level != null) {
                this.updateState(slot);
            }
        }
        else if (stack.isEmpty()) {
            this.removeItem(slot, this.getMaxStackSize());
        }
    }
    
    @Override
    public boolean canTakeItem(final Container target, final int slot, final ItemStack stack) {
        return target.hasAnyMatching(itemStack -> itemStack.isEmpty() || (ItemStack.isSameItemSameComponents(stack, itemStack) && itemStack.getCount() + stack.getCount() <= target.getMaxStackSize(itemStack)));
    }
    
    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    
    public int getLastInteractedSlot() {
        return this.lastInteractedSlot;
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        componentGetter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.items);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.items));
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("Items");
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
