// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.ArmorMeta;
import java.util.Objects;
import com.google.common.collect.ImmutableMap;
import org.bukkit.Color;
import net.minecraft.world.item.component.DyedItemColor;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.ColorableArmorMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaColorableArmor extends CraftMetaArmor implements ColorableArmorMeta
{
    private Integer color;
    
    CraftMetaColorableArmor(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaColorableArmor armorMeta) {
            this.color = armorMeta.color;
        }
    }
    
    CraftMetaColorableArmor(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaLeatherArmor.COLOR).ifPresent(dyedItemColor -> this.color = dyedItemColor.rgb());
    }
    
    CraftMetaColorableArmor(final Map<String, Object> map) {
        super(map);
        CraftMetaLeatherArmor.readColor(this, map);
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasColor()) {
            tag.put(CraftMetaLeatherArmor.COLOR, new DyedItemColor(this.color));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isLeatherArmorEmpty();
    }
    
    boolean isLeatherArmorEmpty() {
        return !this.hasColor();
    }
    
    @Override
    public CraftMetaColorableArmor clone() {
        final CraftMetaColorableArmor clone = (CraftMetaColorableArmor)super.clone();
        clone.color = this.color;
        return clone;
    }
    
    @Override
    public Color getColor() {
        return (this.color == null) ? CraftItemFactory.DEFAULT_LEATHER_COLOR : Color.fromRGB(this.color & 0xFFFFFF);
    }
    
    @Override
    public void setColor(final Color color) {
        this.color = ((color == null) ? null : Integer.valueOf(color.asRGB()));
    }
    
    boolean hasColor() {
        return this.color != null;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        CraftMetaLeatherArmor.serialize(this, builder);
        return builder;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaColorableArmor other) {
            return Objects.equals(this.color, other.color);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaColorableArmor || this.isLeatherArmorEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasColor()) {
            hash ^= this.color.hashCode();
        }
        return (original != hash) ? (CraftMetaColorableArmor.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public boolean isDyed() {
        return this.hasColor();
    }
}
