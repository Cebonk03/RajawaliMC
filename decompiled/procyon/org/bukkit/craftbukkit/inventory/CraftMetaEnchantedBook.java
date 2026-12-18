// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import java.util.LinkedHashMap;
import org.bukkit.enchantments.Enchantment;
import java.util.Map;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaEnchantedBook extends CraftMetaItem implements EnchantmentStorageMeta
{
    static final ItemMetaKeyType<ItemEnchantments> STORED_ENCHANTMENTS;
    private Map<Enchantment, Integer> enchantments;
    
    CraftMetaEnchantedBook(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaEnchantedBook enchantedBookMeta) {
            if (enchantedBookMeta.hasEnchants()) {
                this.enchantments = new LinkedHashMap<Enchantment, Integer>(enchantedBookMeta.enchantments);
            }
        }
    }
    
    CraftMetaEnchantedBook(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaEnchantedBook.STORED_ENCHANTMENTS).ifPresent(itemEnchantments -> this.enchantments = CraftMetaItem.buildEnchantments(itemEnchantments));
    }
    
    CraftMetaEnchantedBook(final Map<String, Object> map) {
        super(map);
        this.enchantments = CraftMetaItem.buildEnchantments(map, CraftMetaEnchantedBook.STORED_ENCHANTMENTS);
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        this.applyEnchantments(this.enchantments, tag, CraftMetaEnchantedBook.STORED_ENCHANTMENTS);
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isEnchantedEmpty();
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaEnchantedBook other) {
            return this.hasStoredEnchants() ? (other.hasStoredEnchants() && this.enchantments.equals(other.enchantments)) : (!other.hasStoredEnchants());
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaEnchantedBook || this.isEnchantedEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasStoredEnchants()) {
            hash = 61 * hash + this.enchantments.hashCode();
        }
        return (original != hash) ? (CraftMetaEnchantedBook.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaEnchantedBook clone() {
        final CraftMetaEnchantedBook meta = (CraftMetaEnchantedBook)super.clone();
        if (this.enchantments != null) {
            meta.enchantments = new LinkedHashMap<Enchantment, Integer>(this.enchantments);
        }
        return meta;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        CraftMetaItem.serializeEnchantments(this.enchantments, builder, CraftMetaEnchantedBook.STORED_ENCHANTMENTS);
        return builder;
    }
    
    boolean isEnchantedEmpty() {
        return !this.hasStoredEnchants();
    }
    
    @Override
    public boolean hasStoredEnchant(final Enchantment enchant) {
        return this.hasStoredEnchants() && this.enchantments.containsKey(enchant);
    }
    
    @Override
    public int getStoredEnchantLevel(final Enchantment enchant) {
        final Integer level = this.hasStoredEnchants() ? this.enchantments.get(enchant) : null;
        if (level == null) {
            return 0;
        }
        return level;
    }
    
    @Override
    public Map<Enchantment, Integer> getStoredEnchants() {
        return (Map<Enchantment, Integer>)(this.hasStoredEnchants() ? ImmutableMap.copyOf((Map<?, ?>)this.enchantments) : ImmutableMap.of());
    }
    
    @Override
    public boolean addStoredEnchant(final Enchantment enchant, final int level, final boolean ignoreRestrictions) {
        if (this.enchantments == null) {
            this.enchantments = new LinkedHashMap<Enchantment, Integer>(4);
        }
        if (ignoreRestrictions || (level >= enchant.getStartLevel() && level <= enchant.getMaxLevel())) {
            final Integer old = this.enchantments.put(enchant, level);
            return old == null || old != level;
        }
        return false;
    }
    
    @Override
    public boolean removeStoredEnchant(final Enchantment enchant) {
        return this.hasStoredEnchants() && this.enchantments.remove(enchant) != null;
    }
    
    @Override
    public boolean hasStoredEnchants() {
        return this.enchantments != null && !this.enchantments.isEmpty();
    }
    
    @Override
    public boolean hasConflictingStoredEnchant(final Enchantment enchant) {
        return CraftMetaItem.checkConflictingEnchants(this.enchantments, enchant);
    }
    
    static {
        STORED_ENCHANTMENTS = new ItemMetaKeyType<ItemEnchantments>(DataComponents.STORED_ENCHANTMENTS, "stored-enchants");
    }
}
