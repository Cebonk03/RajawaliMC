// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.Objects;
import com.google.common.collect.ImmutableMap;
import org.bukkit.Color;
import org.bukkit.inventory.meta.ColorableArmorMeta;
import org.bukkit.Material;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.component.DyedItemColor;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.LeatherArmorMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaLeatherArmor extends CraftMetaItem implements LeatherArmorMeta
{
    static final ItemMetaKeyType<DyedItemColor> COLOR;
    private Integer color;
    
    CraftMetaLeatherArmor(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaLeatherArmor leatherMeta) {
            this.color = leatherMeta.color;
        }
    }
    
    CraftMetaLeatherArmor(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaLeatherArmor.COLOR).ifPresent(dyedItemColor -> this.color = dyedItemColor.rgb());
    }
    
    CraftMetaLeatherArmor(final Map<String, Object> map) {
        super(map);
        readColor(this, map);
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
    boolean applicableTo(final Material type) {
        return type.isItem() && (type.asItemType().getItemMetaClass() == LeatherArmorMeta.class || type.asItemType().getItemMetaClass() == ColorableArmorMeta.class);
    }
    
    @Override
    public CraftMetaLeatherArmor clone() {
        return (CraftMetaLeatherArmor)super.clone();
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
        serialize(this, builder);
        return builder;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaLeatherArmor other) {
            return Objects.equals(this.color, other.color);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaLeatherArmor || this.isLeatherArmorEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasColor()) {
            hash ^= this.color.hashCode();
        }
        return (original != hash) ? (CraftMetaLeatherArmor.class.hashCode() ^ hash) : hash;
    }
    
    static void readColor(final LeatherArmorMeta meta, final Map<String, Object> map) {
        meta.setColor(SerializableMeta.getObject(Color.class, map, ((ItemMetaKey)CraftMetaLeatherArmor.COLOR).BUKKIT, true));
    }
    
    static boolean hasColor(final LeatherArmorMeta meta) {
        return !CraftItemFactory.DEFAULT_LEATHER_COLOR.equals(meta.getColor());
    }
    
    static void serialize(final LeatherArmorMeta meta, final ImmutableMap.Builder<String, Object> builder) {
        if (hasColor(meta)) {
            builder.put(((ItemMetaKey)CraftMetaLeatherArmor.COLOR).BUKKIT, meta.getColor());
        }
    }
    
    @Override
    public boolean isDyed() {
        return this.hasColor();
    }
    
    static {
        COLOR = new ItemMetaKeyType<DyedItemColor>(DataComponents.DYED_COLOR, "color");
    }
}
