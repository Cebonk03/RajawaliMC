// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import java.util.Map;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimMaterial;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.ArmorMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaArmor extends CraftMetaItem implements ArmorMeta
{
    static final ItemMetaKeyType<ArmorTrim> TRIM;
    static final ItemMetaKey TRIM_MATERIAL;
    static final ItemMetaKey TRIM_PATTERN;
    private org.bukkit.inventory.meta.trim.ArmorTrim trim;
    
    CraftMetaArmor(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaArmor armorMeta) {
            this.trim = armorMeta.trim;
        }
    }
    
    CraftMetaArmor(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaArmor.TRIM).ifPresent(trimCompound -> {
            final TrimMaterial trimMaterial = CraftTrimMaterial.minecraftHolderToBukkit(trimCompound.material());
            final TrimPattern trimPattern = CraftTrimPattern.minecraftHolderToBukkit(trimCompound.pattern());
            this.trim = new org.bukkit.inventory.meta.trim.ArmorTrim(trimMaterial, trimPattern);
        });
    }
    
    CraftMetaArmor(final Map<String, Object> map) {
        super(map);
        final Map<?, ?> trimData = SerializableMeta.getObject(Map.class, map, CraftMetaArmor.TRIM.BUKKIT, true);
        if (trimData != null) {
            final Object materialKeyString = SerializableMeta.getObject(Object.class, trimData, CraftMetaArmor.TRIM_MATERIAL.BUKKIT, true);
            final Object patternKeyString = SerializableMeta.getObject(Object.class, trimData, CraftMetaArmor.TRIM_PATTERN.BUKKIT, true);
            if (materialKeyString != null && patternKeyString != null) {
                final TrimMaterial trimMaterial = CraftTrimMaterial.objectToBukkit(materialKeyString);
                final TrimPattern trimPattern = CraftTrimPattern.objectToBukkit(patternKeyString);
                if (trimMaterial != null && trimPattern != null) {
                    this.trim = new org.bukkit.inventory.meta.trim.ArmorTrim(trimMaterial, trimPattern);
                }
            }
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasTrim()) {
            tag.put(CraftMetaArmor.TRIM, new ArmorTrim(CraftTrimMaterial.bukkitToMinecraftHolder(this.trim.getMaterial()), CraftTrimPattern.bukkitToMinecraftHolder(this.trim.getPattern())));
        }
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaArmor other) {
            return Objects.equals(this.trim, other.trim);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaArmor || this.isArmorEmpty());
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isArmorEmpty();
    }
    
    private boolean isArmorEmpty() {
        return !this.hasTrim();
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasTrim()) {
            hash = 61 * hash + this.trim.hashCode();
        }
        return (original != hash) ? (CraftMetaArmor.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaArmor clone() {
        final CraftMetaArmor meta = (CraftMetaArmor)super.clone();
        meta.trim = this.trim;
        return meta;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasTrim()) {
            final Map<String, Object> trimData = new HashMap<String, Object>();
            trimData.put(CraftMetaArmor.TRIM_MATERIAL.BUKKIT, CraftTrimMaterial.bukkitToObject(this.trim.getMaterial()));
            trimData.put(CraftMetaArmor.TRIM_PATTERN.BUKKIT, CraftTrimPattern.bukkitToObject(this.trim.getPattern()));
            builder.put(CraftMetaArmor.TRIM.BUKKIT, trimData);
        }
        return builder;
    }
    
    @Override
    public boolean hasTrim() {
        return this.trim != null;
    }
    
    @Override
    public void setTrim(final org.bukkit.inventory.meta.trim.ArmorTrim trim) {
        this.trim = trim;
    }
    
    @Override
    public org.bukkit.inventory.meta.trim.ArmorTrim getTrim() {
        return this.trim;
    }
    
    static {
        TRIM = new ItemMetaKeyType<ArmorTrim>(DataComponents.TRIM, "trim");
        TRIM_MATERIAL = new ItemMetaKey("material");
        TRIM_PATTERN = new ItemMetaKey("pattern");
    }
}
