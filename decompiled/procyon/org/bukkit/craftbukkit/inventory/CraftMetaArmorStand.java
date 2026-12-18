// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import org.bukkit.Material;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.io.InputStream;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import com.destroystokyo.paper.inventory.meta.ArmorStandMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaArmorStand extends CraftMetaItem implements ArmorStandMeta
{
    static final ItemMetaKeyType<TypedEntityData<EntityType<?>>> ENTITY_TAG;
    static final ItemMetaKey ENTITY_ID;
    static final ItemMetaKey INVISIBLE;
    static final ItemMetaKey NO_BASE_PLATE;
    static final ItemMetaKey SHOW_ARMS;
    static final ItemMetaKey SMALL;
    static final ItemMetaKey MARKER;
    CompoundTag entityTag;
    
    CraftMetaArmorStand(final CraftMetaItem meta) {
        super(meta);
        if (!(meta instanceof CraftMetaArmorStand)) {
            return;
        }
        final CraftMetaArmorStand armorStand = (CraftMetaArmorStand)meta;
        this.entityTag = armorStand.entityTag;
    }
    
    CraftMetaArmorStand(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaArmorStand.ENTITY_TAG).ifPresent(nbt -> this.entityTag = nbt.copyTagWithEntityId());
    }
    
    CraftMetaArmorStand(final Map<String, Object> map) {
        super(map);
        final String entityTag = SerializableMeta.getString(map, CraftMetaArmorStand.ENTITY_TAG.BUKKIT, true);
        if (entityTag != null) {
            final ByteArrayInputStream buf = new ByteArrayInputStream(Base64.getDecoder().decode(entityTag));
            try {
                this.entityTag = NbtIo.readCompressed(buf, NbtAccounter.unlimitedHeap());
            }
            catch (final IOException ex) {
                Logger.getLogger(CraftMetaItem.class.getName()).log(Level.SEVERE, null, ex);
            }
            return;
        }
        SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaArmorStand.INVISIBLE.BUKKIT, true).ifPresent(value -> {
            this.populateTagIfNull();
            this.entityTag.putBoolean(CraftMetaArmorStand.INVISIBLE.NBT, value);
            return;
        });
        SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaArmorStand.NO_BASE_PLATE.BUKKIT, true).ifPresent(value -> {
            this.populateTagIfNull();
            this.entityTag.putBoolean(CraftMetaArmorStand.NO_BASE_PLATE.NBT, value);
            return;
        });
        SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaArmorStand.SHOW_ARMS.BUKKIT, true).ifPresent(value -> {
            this.populateTagIfNull();
            this.entityTag.putBoolean(CraftMetaArmorStand.SHOW_ARMS.NBT, value);
            return;
        });
        SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaArmorStand.SMALL.BUKKIT, true).ifPresent(value -> {
            this.populateTagIfNull();
            this.entityTag.putBoolean(CraftMetaArmorStand.SMALL.NBT, value);
            return;
        });
        SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaArmorStand.MARKER.BUKKIT, true).ifPresent(value -> {
            this.populateTagIfNull();
            this.entityTag.putBoolean(CraftMetaArmorStand.MARKER.NBT, value);
            return;
        });
        SerializableMeta.getObjectOptionally(String.class, map, CraftMetaArmorStand.ENTITY_ID, true).ifPresent(value -> {
            this.populateTagIfNull();
            this.entityTag.putString(CraftMetaArmorStand.ENTITY_ID.NBT, value);
        });
    }
    
    @Override
    void deserializeInternal(final CompoundTag tag, final Object context) {
        super.deserializeInternal(tag, context);
        tag.getCompound(CraftMetaArmorStand.ENTITY_TAG.NBT).ifPresent(entityTag -> {
            if (!entityTag.contains(CraftMetaArmorStand.ENTITY_ID.NBT)) {
                entityTag.putString(CraftMetaArmorStand.ENTITY_ID.NBT, EntityType.getKey(EntityType.ARMOR_STAND).toString());
            }
            this.entityTag = entityTag;
        });
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.entityTag != null) {
            tag.put(CraftMetaArmorStand.ENTITY_TAG, TypedEntityData.decodeEntity(this.entityTag));
        }
    }
    
    @Override
    boolean applicableTo(final Material type) {
        return type == Material.ARMOR_STAND;
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isArmorStandEmpty();
    }
    
    boolean isArmorStandEmpty() {
        return this.entityTag == null || (this.entityTag.size() == 1 && this.entityTag.contains("id"));
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaArmorStand other) {
            return Objects.equals(this.entityTag, other.entityTag);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaArmorStand || this.isArmorStandEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.entityTag != null) {
            hash = 73 * hash + this.entityTag.hashCode();
        }
        return (original != hash) ? (CraftMetaArmorStand.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.entityTag != null) {
            final ByteArrayOutputStream buf = new ByteArrayOutputStream();
            try {
                NbtIo.writeCompressed(this.entityTag, buf);
            }
            catch (final IOException ex) {
                Logger.getLogger(CraftMetaItem.class.getName()).log(Level.SEVERE, null, ex);
            }
            builder.put(CraftMetaArmorStand.ENTITY_TAG.BUKKIT, Base64.getEncoder().encodeToString(buf.toByteArray()));
        }
        return builder;
    }
    
    @Override
    public CraftMetaArmorStand clone() {
        final CraftMetaArmorStand clone = (CraftMetaArmorStand)super.clone();
        if (this.entityTag != null) {
            clone.entityTag = this.entityTag.copy();
        }
        return clone;
    }
    
    private void populateTagIfNull() {
        if (this.entityTag == null) {
            (this.entityTag = new CompoundTag()).putString(CraftMetaArmorStand.ENTITY_ID.NBT, EntityType.getKey(EntityType.ARMOR_STAND).toString());
        }
    }
    
    @Override
    public boolean isInvisible() {
        return this.entityTag != null && this.entityTag.getBooleanOr(CraftMetaArmorStand.INVISIBLE.NBT, false);
    }
    
    @Override
    public boolean hasNoBasePlate() {
        return this.entityTag != null && this.entityTag.getBooleanOr(CraftMetaArmorStand.NO_BASE_PLATE.NBT, false);
    }
    
    @Override
    public boolean shouldShowArms() {
        return this.entityTag != null && this.entityTag.getBooleanOr(CraftMetaArmorStand.SHOW_ARMS.NBT, false);
    }
    
    @Override
    public boolean isSmall() {
        return this.entityTag != null && this.entityTag.getBooleanOr(CraftMetaArmorStand.SMALL.NBT, false);
    }
    
    @Override
    public boolean isMarker() {
        return this.entityTag != null && this.entityTag.getBooleanOr(CraftMetaArmorStand.MARKER.NBT, false);
    }
    
    @Override
    public void setInvisible(final boolean invisible) {
        this.populateTagIfNull();
        this.entityTag.putBoolean(CraftMetaArmorStand.INVISIBLE.NBT, invisible);
    }
    
    @Override
    public void setNoBasePlate(final boolean noBasePlate) {
        this.populateTagIfNull();
        this.entityTag.putBoolean(CraftMetaArmorStand.NO_BASE_PLATE.NBT, noBasePlate);
    }
    
    @Override
    public void setShowArms(final boolean showArms) {
        this.populateTagIfNull();
        this.entityTag.putBoolean(CraftMetaArmorStand.SHOW_ARMS.NBT, showArms);
    }
    
    @Override
    public void setSmall(final boolean small) {
        this.populateTagIfNull();
        this.entityTag.putBoolean(CraftMetaArmorStand.SMALL.NBT, small);
    }
    
    @Override
    public void setMarker(final boolean marker) {
        this.populateTagIfNull();
        this.entityTag.putBoolean(CraftMetaArmorStand.MARKER.NBT, marker);
    }
    
    static {
        ENTITY_TAG = new ItemMetaKeyType<TypedEntityData<EntityType<?>>>(DataComponents.ENTITY_DATA, "entity-tag");
        ENTITY_ID = new ItemMetaKey("id", "entity-id");
        INVISIBLE = new ItemMetaKey("Invisible", "invisible");
        NO_BASE_PLATE = new ItemMetaKey("NoBasePlate", "no-base-plate");
        SHOW_ARMS = new ItemMetaKey("ShowArms", "show-arms");
        SMALL = new ItemMetaKey("Small", "small");
        MARKER = new ItemMetaKey("Marker", "marker");
    }
}
