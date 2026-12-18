// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.persistence;

import java.io.IOException;
import java.io.DataOutput;
import net.minecraft.nbt.NbtIo;
import java.io.OutputStream;
import java.io.DataOutputStream;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.persistence.PersistentDataContainer;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.persistence.PersistentDataAdapterContext;
import com.google.common.base.Preconditions;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataAdapterContext;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class PaperPersistentDataContainerView implements PersistentDataContainerView
{
    protected final CraftPersistentDataTypeRegistry registry;
    protected final CraftPersistentDataAdapterContext adapterContext;
    
    public PaperPersistentDataContainerView(final CraftPersistentDataTypeRegistry registry) {
        this.registry = registry;
        this.adapterContext = new CraftPersistentDataAdapterContext(this.registry);
    }
    
    public abstract Tag getTag(final String p0);
    
    public abstract CompoundTag toTagCompound();
    
    @Override
    public <P, C> boolean has(final NamespacedKey key, final PersistentDataType<P, C> type) {
        Preconditions.checkArgument(key != null, (Object)"The NamespacedKey key cannot be null");
        Preconditions.checkArgument(type != null, (Object)"The provided type cannot be null");
        final Tag value = this.getTag(key.toString());
        return value != null && this.registry.isInstanceOf(type, value);
    }
    
    @Override
    public boolean has(final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"The provided key for the custom value was null");
        return this.getTag(key.toString()) != null;
    }
    
    @Override
    public <P, C> C get(final NamespacedKey key, final PersistentDataType<P, C> type) {
        Preconditions.checkArgument(key != null, (Object)"The NamespacedKey key cannot be null");
        Preconditions.checkArgument(type != null, (Object)"The provided type cannot be null");
        final Tag value = this.getTag(key.toString());
        if (value == null) {
            return null;
        }
        return type.fromPrimitive(this.registry.extract(type, value), this.adapterContext);
    }
    
    @Override
    public <P, C> C getOrDefault(final NamespacedKey key, final PersistentDataType<P, C> type, final C defaultValue) {
        final C c = this.get(key, type);
        return (c != null) ? c : defaultValue;
    }
    
    @Override
    public Set<NamespacedKey> getKeys() {
        final Set<String> names = this.toTagCompound().keySet();
        final Set<NamespacedKey> keys = new HashSet<NamespacedKey>(names.size());
        names.forEach(key -> {
            final String[] keyPart = key.split(":", 2);
            if (keyPart.length == 2) {
                keys.add(new NamespacedKey(keyPart[0], keyPart[1]));
            }
            return;
        });
        return Collections.unmodifiableSet((Set<? extends NamespacedKey>)keys);
    }
    
    @Override
    public boolean isEmpty() {
        return this.toTagCompound().isEmpty();
    }
    
    @Override
    public void copyTo(final PersistentDataContainer other, final boolean replace) {
        Preconditions.checkArgument(other != null, (Object)"The target container cannot be null");
        final CraftPersistentDataContainer target = (CraftPersistentDataContainer)other;
        final CompoundTag tag = this.toTagCompound();
        for (final String key : tag.keySet()) {
            if (replace || !target.getRaw().containsKey(key)) {
                target.getRaw().put(key, tag.get(key).copy());
            }
        }
    }
    
    @Override
    public PersistentDataAdapterContext getAdapterContext() {
        return this.adapterContext;
    }
    
    @Override
    public byte[] serializeToBytes() throws IOException {
        final CompoundTag root = this.toTagCompound();
        final ByteArrayOutputStream byteArrayOutput = new ByteArrayOutputStream();
        try (final DataOutputStream dataOutput = new DataOutputStream(byteArrayOutput)) {
            NbtIo.write(root, dataOutput);
            return byteArrayOutput.toByteArray();
        }
    }
}
