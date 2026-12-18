// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.Iterator;
import org.bukkit.Location;
import net.minecraft.world.entity.ContainerUser;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import com.google.common.base.Preconditions;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.kyori.adventure.text.Component;
import io.papermc.paper.inventory.PaperInventoryCustomHolderContainer;
import net.minecraft.world.Container;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;

public class CraftInventoryCustom extends CraftInventory
{
    public CraftInventoryCustom(final InventoryHolder owner, final InventoryType type, final Container delegate) {
        super(new PaperInventoryCustomHolderContainer(owner, delegate, type));
    }
    
    public CraftInventoryCustom(final InventoryHolder owner, final InventoryType type) {
        super(new MinecraftInventory(owner, type));
    }
    
    public CraftInventoryCustom(final InventoryHolder owner, final InventoryType type, final Component title) {
        super(new MinecraftInventory(owner, type, title));
    }
    
    public CraftInventoryCustom(final InventoryHolder owner, final InventoryType type, final String title) {
        super(new MinecraftInventory(owner, type, title));
    }
    
    public CraftInventoryCustom(final InventoryHolder owner, final int size) {
        super(new MinecraftInventory(owner, size));
    }
    
    public CraftInventoryCustom(final InventoryHolder owner, final int size, final Component title) {
        super(new MinecraftInventory(owner, size, title));
    }
    
    public CraftInventoryCustom(final InventoryHolder owner, final int size, final String title) {
        super(new MinecraftInventory(owner, size, title));
    }
    
    public String getTitle() {
        final Container inventory = super.inventory;
        if (inventory instanceof final MinecraftInventory minecraftInventory) {
            return minecraftInventory.getTitle();
        }
        final Container inventory2 = super.inventory;
        if (inventory2 instanceof final PaperInventoryCustomHolderContainer customHolderContainer) {
            return customHolderContainer.getTitle();
        }
        throw new UnsupportedOperationException(String.valueOf(super.inventory.getClass()) + " isn't a recognized Container type here");
    }
    
    public Component title() {
        final Container inventory = super.inventory;
        if (inventory instanceof final MinecraftInventory minecraftInventory) {
            return minecraftInventory.title();
        }
        final Container inventory2 = super.inventory;
        if (inventory2 instanceof final PaperInventoryCustomHolderContainer customHolderContainer) {
            return customHolderContainer.title();
        }
        throw new UnsupportedOperationException(String.valueOf(super.inventory.getClass()) + " isn't a recognized Container type here");
    }
    
    static class MinecraftInventory implements Container
    {
        private final NonNullList<ItemStack> items;
        private int maxStack;
        private final List<HumanEntity> viewers;
        private final String title;
        private final Component adventure$title;
        private InventoryType type;
        private final InventoryHolder owner;
        
        public MinecraftInventory(final InventoryHolder owner, final InventoryType type, final Component title) {
            this(owner, type.getDefaultSize(), title);
            this.type = type;
        }
        
        public MinecraftInventory(final InventoryHolder owner, final InventoryType type) {
            this(owner, type.getDefaultSize(), type.getDefaultTitle());
            this.type = type;
        }
        
        public MinecraftInventory(final InventoryHolder owner, final InventoryType type, final String title) {
            this(owner, type.getDefaultSize(), title);
            this.type = type;
        }
        
        public MinecraftInventory(final InventoryHolder owner, final int size) {
            this(owner, size, "Chest");
        }
        
        public MinecraftInventory(final InventoryHolder owner, final int size, final String title) {
            this.maxStack = 99;
            Preconditions.checkArgument(title != null, (Object)"title cannot be null");
            this.items = new InternalBackedNonNullList(size);
            this.title = title;
            this.adventure$title = LegacyComponentSerializer.legacySection().deserialize(title);
            this.viewers = new ArrayList<HumanEntity>();
            this.owner = owner;
            this.type = InventoryType.CHEST;
        }
        
        public MinecraftInventory(final InventoryHolder owner, final int size, final Component title) {
            this.maxStack = 99;
            Preconditions.checkArgument(title != null, (Object)"Title cannot be null");
            this.items = new InternalBackedNonNullList(size);
            this.title = LegacyComponentSerializer.legacySection().serialize(title);
            this.adventure$title = title;
            this.viewers = new ArrayList<HumanEntity>();
            this.owner = owner;
            this.type = InventoryType.CHEST;
        }
        
        @Override
        public boolean stillValid() {
            return true;
        }
        
        @Override
        public int getContainerSize() {
            return this.items.size();
        }
        
        @Override
        public ItemStack getItem(final int slot) {
            return this.items.get(slot);
        }
        
        @Override
        public ItemStack removeItem(final int slot, final int amount) {
            final ItemStack stack = this.getItem(slot);
            if (stack == ItemStack.EMPTY) {
                return stack;
            }
            ItemStack result;
            if (stack.getCount() <= amount) {
                this.setItem(slot, ItemStack.EMPTY);
                result = stack;
            }
            else {
                result = CraftItemStack.copyNMSStack(stack, amount);
                stack.shrink(amount);
            }
            this.setChanged();
            return result;
        }
        
        @Override
        public ItemStack removeItemNoUpdate(final int slot) {
            final ItemStack stack = this.getItem(slot);
            if (stack == ItemStack.EMPTY) {
                return stack;
            }
            ItemStack result;
            if (stack.getCount() <= 1) {
                this.setItem(slot, null);
                result = stack;
            }
            else {
                result = CraftItemStack.copyNMSStack(stack, 1);
                stack.shrink(1);
            }
            return result;
        }
        
        @Override
        public void setItem(final int slot, final ItemStack stack) {
            this.items.set(slot, stack);
            if (stack != ItemStack.EMPTY && this.getMaxStackSize() > 0 && stack.getCount() > this.getMaxStackSize()) {
                stack.setCount(this.getMaxStackSize());
            }
        }
        
        @Override
        public int getMaxStackSize() {
            return this.maxStack;
        }
        
        @Override
        public void setMaxStackSize(final int size) {
            this.maxStack = size;
        }
        
        @Override
        public void setChanged() {
        }
        
        @Override
        public boolean stillValid(final Player player) {
            return true;
        }
        
        @Override
        public List<ItemStack> getContents() {
            return this.items;
        }
        
        @Override
        public void onOpen(final CraftHumanEntity player) {
            this.viewers.add(player);
        }
        
        @Override
        public void onClose(final CraftHumanEntity player) {
            this.viewers.remove(player);
        }
        
        @Override
        public List<HumanEntity> getViewers() {
            return this.viewers;
        }
        
        public InventoryType getType() {
            return this.type;
        }
        
        @Override
        public InventoryHolder getOwner() {
            return this.owner;
        }
        
        @Override
        public boolean canPlaceItem(final int slot, final ItemStack stack) {
            return true;
        }
        
        @Override
        public void startOpen(final ContainerUser player) {
        }
        
        @Override
        public void stopOpen(final ContainerUser player) {
        }
        
        @Override
        public void clearContent() {
            this.items.clear();
        }
        
        @Override
        public Location getLocation() {
            return null;
        }
        
        public Component title() {
            return this.adventure$title;
        }
        
        public String getTitle() {
            return this.title;
        }
        
        @Override
        public boolean isEmpty() {
            for (final ItemStack itemstack : this.items) {
                if (!itemstack.isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }
}
