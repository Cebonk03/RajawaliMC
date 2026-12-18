// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.bukkit.enchantments.Enchantment;

public interface EnchantmentStorageMeta extends ItemMeta
{
    boolean hasStoredEnchants();
    
    boolean hasStoredEnchant(@NotNull final Enchantment p0);
    
    int getStoredEnchantLevel(@NotNull final Enchantment p0);
    
    @NotNull
    Map<Enchantment, Integer> getStoredEnchants();
    
    boolean addStoredEnchant(@NotNull final Enchantment p0, final int p1, final boolean p2);
    
    boolean removeStoredEnchant(@NotNull final Enchantment p0) throws IllegalArgumentException;
    
    boolean hasConflictingStoredEnchant(@NotNull final Enchantment p0);
    
    @NotNull
    EnchantmentStorageMeta clone();
}
