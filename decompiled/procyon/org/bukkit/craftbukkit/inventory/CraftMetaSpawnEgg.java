// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.entity.CraftEntitySnapshot;
import org.bukkit.entity.EntitySnapshot;
import java.util.function.Function;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import net.minecraft.nbt.Tag;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.SpawnEggMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaSpawnEgg extends CraftMetaItem implements SpawnEggMeta
{
    static final ItemMetaKeyType<TypedEntityData<EntityType<?>>> ENTITY_TAG;
    static final ItemMetaKey ENTITY_ID;
    private CompoundTag entityTag;
    
    CraftMetaSpawnEgg(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaSpawnEgg spawnEggMeta) {
            this.entityTag = spawnEggMeta.entityTag;
        }
    }
    
    CraftMetaSpawnEgg(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaSpawnEgg.ENTITY_TAG).ifPresent(nbt -> this.entityTag = nbt.copyTagWithEntityId());
    }
    
    CraftMetaSpawnEgg(final Map<String, Object> map) {
        super(map);
    }
    
    @Override
    void deserializeInternal(final CompoundTag tag, final Object context) {
        super.deserializeInternal(tag, context);
        this.entityTag = tag.getCompound(CraftMetaSpawnEgg.ENTITY_TAG.NBT).orElse(this.entityTag);
    }
    
    @Override
    void serializeInternal(final Map<String, Tag> internalTags) {
        if (this.entityTag != null && !this.entityTag.isEmpty()) {
            internalTags.put(CraftMetaSpawnEgg.ENTITY_TAG.NBT, this.entityTag);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.entityTag != null) {
            tag.put(CraftMetaSpawnEgg.ENTITY_TAG, TypedEntityData.decodeEntity(this.entityTag));
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isSpawnEggEmpty();
    }
    
    boolean isSpawnEggEmpty() {
        return this.entityTag == null;
    }
    
    @Override
    public org.bukkit.entity.EntityType getSpawnedType() {
        throw new UnsupportedOperationException("Must check item type to get spawned type");
    }
    
    @Override
    public void setSpawnedType(final org.bukkit.entity.EntityType type) {
        throw new UnsupportedOperationException("Must change item type to set spawned type");
    }
    
    @Override
    public org.bukkit.entity.EntityType getCustomSpawnedType() {
        return Optional.ofNullable(this.entityTag).flatMap(tag -> tag.read(CraftMetaSpawnEgg.ENTITY_ID.NBT, BuiltInRegistries.ENTITY_TYPE.byNameCodec())).map((Function<? super Object, ? extends org.bukkit.entity.EntityType>)CraftEntityType::minecraftToBukkit).orElse(null);
    }
    
    @Override
    public void setCustomSpawnedType(final org.bukkit.entity.EntityType type) {
        if (type == null) {
            if (this.entityTag != null) {
                this.entityTag.remove(CraftMetaSpawnEgg.ENTITY_ID.NBT);
            }
        }
        else {
            if (this.entityTag == null) {
                this.entityTag = new CompoundTag();
            }
            this.entityTag.putString(CraftMetaSpawnEgg.ENTITY_ID.NBT, type.key().toString());
        }
    }
    
    @Override
    public EntitySnapshot getSpawnedEntity() {
        if (this.entityTag == null) {
            return null;
        }
        return CraftEntitySnapshot.create(this.entityTag);
    }
    
    @Override
    public void setSpawnedEntity(final EntitySnapshot snapshot) {
        Preconditions.checkArgument(snapshot.getEntityType().isSpawnable(), (Object)"Entity is not spawnable");
        this.entityTag = ((CraftEntitySnapshot)snapshot).getData();
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaSpawnEgg other) {
            return Objects.equals(this.entityTag, other.entityTag);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaSpawnEgg || this.isSpawnEggEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.entityTag != null) {
            hash = 73 * hash + this.entityTag.hashCode();
        }
        return (original != hash) ? (CraftMetaSpawnEgg.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        return builder;
    }
    
    @Override
    public CraftMetaSpawnEgg clone() {
        final CraftMetaSpawnEgg clone = (CraftMetaSpawnEgg)super.clone();
        if (this.entityTag != null) {
            clone.entityTag = this.entityTag.copy();
        }
        return clone;
    }
    
    static {
        ENTITY_TAG = new ItemMetaKeyType<TypedEntityData<EntityType<?>>>(DataComponents.ENTITY_DATA, "entity-tag");
        ENTITY_ID = new ItemMetaKey("id");
    }
}
