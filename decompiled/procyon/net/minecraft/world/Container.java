// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import java.util.NoSuchElementException;
import org.bukkit.Location;
import javax.annotation.Nullable;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.Predicate;
import java.util.Set;
import java.util.Iterator;
import net.minecraft.world.item.Item;
import java.util.List;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.SlotProvider;

public interface Container extends Clearable, SlotProvider, Iterable<ItemStack>
{
    public static final float DEFAULT_DISTANCE_BUFFER = 4.0f;
    public static final int MAX_STACK = 99;
    
    boolean stillValid();
    
    int getContainerSize();
    
    boolean isEmpty();
    
    ItemStack getItem(final int p0);
    
    ItemStack removeItem(final int p0, final int p1);
    
    ItemStack removeItemNoUpdate(final int p0);
    
    void setItem(final int p0, final ItemStack p1);
    
    int getMaxStackSize();
    
    default int getMaxStackSize(final ItemStack stack) {
        return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
    }
    
    void setChanged();
    
    boolean stillValid(final Player p0);
    
    default void startOpen(final ContainerUser user) {
    }
    
    default void stopOpen(final ContainerUser user) {
    }
    
    default List<ContainerUser> getEntitiesWithContainerOpen() {
        return List.of();
    }
    
    default boolean canPlaceItem(final int slot, final ItemStack stack) {
        return true;
    }
    
    default boolean canTakeItem(final Container target, final int slot, final ItemStack stack) {
        return true;
    }
    
    default int countItem(final Item item) {
        int i = 0;
        for (final ItemStack itemStack : this) {
            if (itemStack.getItem().equals(item)) {
                i += itemStack.getCount();
            }
        }
        return i;
    }
    
    default boolean hasAnyOf(final Item[] items) {
        for (int itr = 0, len = this.getContainerSize(); itr < len; ++itr) {
            final ItemStack itemStack = this.getItem(itr);
            for (final Item item : items) {
                if (itemStack.is(item)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    default boolean hasAnyOf(final Set<Item> set) {
        return this.hasAnyMatching(item -> !item.isEmpty() && set.contains(item.getItem()));
    }
    
    default boolean hasAnyMatching(final Predicate<ItemStack> predicate) {
        for (final ItemStack itemStack : this) {
            if (predicate.test(itemStack)) {
                return true;
            }
        }
        return false;
    }
    
    default boolean stillValidBlockEntity(final BlockEntity blockEntity, final Player player) {
        return stillValidBlockEntity(blockEntity, player, 4.0f);
    }
    
    default boolean stillValidBlockEntity(final BlockEntity blockEntity, final Player player, final float distance) {
        final Level level = blockEntity.getLevel();
        final BlockPos blockPos = blockEntity.getBlockPos();
        return level != null && level.getBlockEntity(blockPos) == blockEntity && player.isWithinBlockInteractionRange(blockPos, distance);
    }
    
    default SlotAccess getSlot(final int slotIndex) {
        return (slotIndex >= 0 && slotIndex < this.getContainerSize()) ? new SlotAccess() {
            @Override
            public ItemStack get() {
                return Container.this.getItem(slotIndex);
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                Container.this.setItem(slotIndex, carried);
                return true;
            }
        } : null;
    }
    
    default Iterator<ItemStack> iterator() {
        return new ContainerIterator(this);
    }
    
    List<ItemStack> getContents();
    
    void onOpen(final CraftHumanEntity p0);
    
    void onClose(final CraftHumanEntity p0);
    
    List<HumanEntity> getViewers();
    
    @Nullable
    InventoryHolder getOwner();
    
    void setMaxStackSize(final int p0);
    
    @Nullable
    Location getLocation();
    
    default int getSlotMaxStackSize(final int slot) {
        return this.getMaxStackSize();
    }
    
    public static class ContainerIterator implements Iterator<ItemStack>
    {
        private final Container container;
        private int index;
        private final int size;
        
        public ContainerIterator(final Container container) {
            this.container = container;
            this.size = container.getContainerSize();
        }
        
        @Override
        public boolean hasNext() {
            return this.index < this.size;
        }
        
        @Override
        public ItemStack next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            return this.container.getItem(this.index++);
        }
    }
}
