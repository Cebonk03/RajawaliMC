// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.persistence;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.io.DataInput;
import net.minecraft.nbt.NbtIo;
import java.io.InputStream;
import java.io.DataInputStream;
import java.io.ByteArrayInputStream;
import org.bukkit.craftbukkit.util.CraftNBTTagConfigSerializer;
import java.util.Iterator;
import net.minecraft.nbt.CompoundTag;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.persistence.PersistentDataAdapterContext;
import com.google.common.base.Preconditions;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import java.util.HashMap;
import net.minecraft.nbt.Tag;
import java.util.Map;
import org.bukkit.persistence.PersistentDataContainer;
import io.papermc.paper.persistence.PaperPersistentDataContainerView;

public class CraftPersistentDataContainer extends PaperPersistentDataContainerView implements PersistentDataContainer
{
    private final Map<String, Tag> customDataTags;
    
    public CraftPersistentDataContainer(final Map<String, Tag> customTags, final CraftPersistentDataTypeRegistry registry) {
        this(registry);
        this.customDataTags.putAll(customTags);
    }
    
    public CraftPersistentDataContainer(final CraftPersistentDataTypeRegistry registry) {
        super(registry);
        this.customDataTags = new HashMap<String, Tag>();
    }
    
    @Override
    public Tag getTag(final String key) {
        return this.customDataTags.get(key);
    }
    
    @Override
    public <T, Z> void set(@NotNull final NamespacedKey key, @NotNull final PersistentDataType<T, Z> type, @NotNull final Z value) {
        Preconditions.checkArgument(key != null, (Object)"The NamespacedKey key cannot be null");
        Preconditions.checkArgument(type != null, (Object)"The provided type cannot be null");
        Preconditions.checkArgument(value != null, (Object)"The provided value cannot be null");
        this.customDataTags.put(key.toString(), super.registry.wrap(type, type.toPrimitive(value, super.adapterContext)));
    }
    
    @NotNull
    @Override
    public Set<NamespacedKey> getKeys() {
        final Set<NamespacedKey> keys = new HashSet<NamespacedKey>();
        this.customDataTags.keySet().forEach(key -> {
            final String[] keyData = key.split(":", 2);
            if (keyData.length == 2) {
                keys.add(new NamespacedKey(keyData[0], keyData[1]));
            }
            return;
        });
        return keys;
    }
    
    @Override
    public void remove(@NotNull final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"The NamespacedKey key cannot be null");
        this.customDataTags.remove(key.toString());
    }
    
    @Override
    public boolean isEmpty() {
        return this.customDataTags.isEmpty();
    }
    
    @NotNull
    @Override
    public void copyTo(final PersistentDataContainer other, final boolean replace) {
        Preconditions.checkArgument(other != null, (Object)"The target container cannot be null");
        final CraftPersistentDataContainer target = (CraftPersistentDataContainer)other;
        if (replace) {
            target.customDataTags.putAll(this.customDataTags);
        }
        else {
            final Map<String, Tag> customDataTags = this.customDataTags;
            final Map<String, Tag> customDataTags2 = target.customDataTags;
            Objects.requireNonNull(customDataTags2);
            customDataTags.forEach(customDataTags2::putIfAbsent);
        }
    }
    
    @Override
    public PersistentDataAdapterContext getAdapterContext() {
        return super.adapterContext;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof CraftPersistentDataContainer)) {
            return false;
        }
        final Map<String, Tag> myRawMap = this.getRaw();
        final Map<String, Tag> theirRawMap = ((CraftPersistentDataContainer)obj).getRaw();
        return Objects.equals(myRawMap, theirRawMap);
    }
    
    @Override
    public CompoundTag toTagCompound() {
        final CompoundTag tag = new CompoundTag();
        for (final Map.Entry<String, Tag> entry : this.customDataTags.entrySet()) {
            tag.put(entry.getKey(), entry.getValue());
        }
        return tag;
    }
    
    public void put(final String key, final Tag base) {
        this.customDataTags.put(key, base);
    }
    
    public void putAll(final Map<String, Tag> map) {
        this.customDataTags.putAll(map);
    }
    
    public void putAll(final CompoundTag compound) {
        for (final String key : compound.keySet()) {
            this.customDataTags.put(key, compound.get(key));
        }
    }
    
    public Map<String, Tag> getRaw() {
        return this.customDataTags;
    }
    
    public CraftPersistentDataTypeRegistry getDataTagTypeRegistry() {
        return super.registry;
    }
    
    @Override
    public int hashCode() {
        int hashCode = 3;
        hashCode += this.customDataTags.hashCode();
        return hashCode;
    }
    
    public String serialize() {
        return CraftNBTTagConfigSerializer.serialize(this.toTagCompound());
    }
    
    public void clear() {
        this.customDataTags.clear();
    }
    
    @Override
    public void readFromBytes(final byte[] bytes, final boolean clear) throws IOException {
        if (clear) {
            this.clear();
        }
        try (final DataInputStream dataInput = new DataInputStream(new ByteArrayInputStream(bytes))) {
            final CompoundTag compound = NbtIo.read(dataInput);
            this.putAll(compound);
        }
    }
    
    public Map<String, Tag> getTagsCloned() {
        final Map<String, Tag> tags = new HashMap<String, Tag>();
        this.customDataTags.forEach((key, tag) -> tags.put(key, tag.copy()));
        return tags;
    }
    
    public static Codec<CraftPersistentDataContainer> createCodec(final CraftPersistentDataTypeRegistry registry) {
        return CompoundTag.CODEC.xmap(tag -> {
            final CraftPersistentDataContainer container = new CraftPersistentDataContainer(registry);
            container.putAll(tag);
            return container;
        }, (Function<? super CraftPersistentDataContainer, ? extends CompoundTag>)CraftPersistentDataContainer::toTagCompound);
    }
    
    @Override
    public int getSize() {
        return this.customDataTags.size();
    }
}
