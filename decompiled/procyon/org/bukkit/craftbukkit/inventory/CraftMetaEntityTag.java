// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import com.google.common.collect.Sets;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import net.minecraft.nbt.Tag;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import org.bukkit.Material;
import java.util.Set;
import org.bukkit.configuration.serialization.DelegateDeserialization;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaEntityTag extends CraftMetaItem
{
    private static final Set<Material> ENTITY_TAGGABLE_MATERIALS;
    static final ItemMetaKeyType<TypedEntityData<EntityType<?>>> ENTITY_TAG;
    CompoundTag entityTag;
    
    CraftMetaEntityTag(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaEntityTag entity) {
            this.entityTag = entity.entityTag;
        }
    }
    
    CraftMetaEntityTag(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaEntityTag.ENTITY_TAG).ifPresent(nbt -> this.entityTag = nbt.copyTagWithEntityId());
    }
    
    CraftMetaEntityTag(final Map<String, Object> map) {
        super(map);
    }
    
    @Override
    void deserializeInternal(final CompoundTag tag, final Object context) {
        super.deserializeInternal(tag, context);
        this.entityTag = tag.getCompound(((ItemMetaKey)CraftMetaEntityTag.ENTITY_TAG).NBT).orElse(this.entityTag);
    }
    
    @Override
    void serializeInternal(final Map<String, Tag> internalTags) {
        if (this.entityTag != null && !this.entityTag.isEmpty()) {
            internalTags.put(((ItemMetaKey)CraftMetaEntityTag.ENTITY_TAG).NBT, this.entityTag);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.entityTag != null) {
            tag.put(CraftMetaEntityTag.ENTITY_TAG, TypedEntityData.decodeEntity(this.entityTag));
        }
    }
    
    @Override
    boolean applicableTo(final Material type) {
        return CraftMetaEntityTag.ENTITY_TAGGABLE_MATERIALS.contains(type);
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isEntityTagEmpty();
    }
    
    boolean isEntityTagEmpty() {
        return this.entityTag == null;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaEntityTag other) {
            return Objects.equals(this.entityTag, other.entityTag);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaEntityTag || this.isEntityTagEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.entityTag != null) {
            hash = 73 * hash + this.entityTag.hashCode();
        }
        return (original != hash) ? (CraftMetaEntityTag.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        return builder;
    }
    
    @Override
    public CraftMetaEntityTag clone() {
        final CraftMetaEntityTag clone = (CraftMetaEntityTag)super.clone();
        if (this.entityTag != null) {
            clone.entityTag = this.entityTag.copy();
        }
        return clone;
    }
    
    static {
        ENTITY_TAGGABLE_MATERIALS = Sets.newHashSet(Material.COD_BUCKET, Material.PUFFERFISH_BUCKET, Material.SALMON_BUCKET, Material.TADPOLE_BUCKET, Material.ITEM_FRAME, Material.GLOW_ITEM_FRAME, Material.PAINTING);
        ENTITY_TAG = new ItemMetaKeyType<TypedEntityData<EntityType<?>>>(DataComponents.ENTITY_DATA, "EntityTag", "entity-tag");
    }
}
