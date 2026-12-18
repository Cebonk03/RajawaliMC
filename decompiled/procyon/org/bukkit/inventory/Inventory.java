// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.Iterator;
import org.bukkit.Location;
import java.util.ListIterator;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.bukkit.Material;
import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Inventory extends Iterable<ItemStack>
{
    int getSize();
    
    int getMaxStackSize();
    
    void setMaxStackSize(final int p0);
    
    @Nullable
    ItemStack getItem(final int p0);
    
    void setItem(final int p0, @Nullable final ItemStack p1);
    
    @NotNull
    HashMap<Integer, ItemStack> addItem(@NotNull final ItemStack... p0) throws IllegalArgumentException;
    
    @NotNull
    HashMap<Integer, ItemStack> removeItem(@NotNull final ItemStack... p0) throws IllegalArgumentException;
    
    @NotNull
    HashMap<Integer, ItemStack> removeItemAnySlot(@NotNull final ItemStack... p0) throws IllegalArgumentException;
    
    @Nullable
    ItemStack[] getContents();
    
    void setContents(@Nullable final ItemStack[] p0) throws IllegalArgumentException;
    
    @Nullable
    ItemStack[] getStorageContents();
    
    void setStorageContents(@Nullable final ItemStack[] p0) throws IllegalArgumentException;
    
    boolean contains(@NotNull final Material p0) throws IllegalArgumentException;
    
    @Contract("null -> false")
    boolean contains(@Nullable final ItemStack p0);
    
    boolean contains(@NotNull final Material p0, final int p1) throws IllegalArgumentException;
    
    @Contract("null, _ -> false")
    boolean contains(@Nullable final ItemStack p0, final int p1);
    
    @Contract("null, _ -> false")
    boolean containsAtLeast(@Nullable final ItemStack p0, final int p1);
    
    @NotNull
    HashMap<Integer, ? extends ItemStack> all(@NotNull final Material p0) throws IllegalArgumentException;
    
    @NotNull
    HashMap<Integer, ? extends ItemStack> all(@Nullable final ItemStack p0);
    
    int first(@NotNull final Material p0) throws IllegalArgumentException;
    
    int first(@NotNull final ItemStack p0);
    
    int firstEmpty();
    
    boolean isEmpty();
    
    void remove(@NotNull final Material p0) throws IllegalArgumentException;
    
    void remove(@NotNull final ItemStack p0);
    
    void clear(final int p0);
    
    void clear();
    
    int close();
    
    @NotNull
    List<HumanEntity> getViewers();
    
    @NotNull
    InventoryType getType();
    
    @Nullable
    InventoryHolder getHolder();
    
    @Nullable
    InventoryHolder getHolder(final boolean p0);
    
    @NotNull
    ListIterator<ItemStack> iterator();
    
    @NotNull
    ListIterator<ItemStack> iterator(final int p0);
    
    @Nullable
    Location getLocation();
}
