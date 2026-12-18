/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.persistence;

import com.google.common.base.Preconditions;
import io.papermc.paper.persistence.PersistentDataContainerView;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataAdapterContext;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public abstract class PaperPersistentDataContainerView
implements PersistentDataContainerView {
    protected final CraftPersistentDataTypeRegistry registry;
    protected final CraftPersistentDataAdapterContext adapterContext;

    public PaperPersistentDataContainerView(CraftPersistentDataTypeRegistry registry) {
        this.registry = registry;
        this.adapterContext = new CraftPersistentDataAdapterContext(this.registry);
    }

    public abstract @Nullable Tag getTag(String var1);

    public abstract CompoundTag toTagCompound();

    @Override
    public <P, C> boolean has(NamespacedKey key, PersistentDataType<P, C> type) {
        Preconditions.checkArgument(key != null, "The NamespacedKey key cannot be null");
        Preconditions.checkArgument(type != null, "The provided type cannot be null");
        Tag value = this.getTag(key.toString());
        if (value == null) {
            return false;
        }
        return this.registry.isInstanceOf(type, value);
    }

    @Override
    public boolean has(NamespacedKey key) {
        Preconditions.checkArgument(key != null, "The provided key for the custom value was null");
        return this.getTag(key.toString()) != null;
    }

    @Override
    public <P, C> @Nullable C get(NamespacedKey key, PersistentDataType<P, C> type) {
        Preconditions.checkArgument(key != null, "The NamespacedKey key cannot be null");
        Preconditions.checkArgument(type != null, "The provided type cannot be null");
        Tag value = this.getTag(key.toString());
        if (value == null) {
            return null;
        }
        return type.fromPrimitive(this.registry.extract(type, value), this.adapterContext);
    }

    @Override
    public <P, C> C getOrDefault(NamespacedKey key, PersistentDataType<P, C> type, C defaultValue) {
        C c = this.get(key, type);
        return c != null ? c : defaultValue;
    }

    @Override
    public Set<NamespacedKey> getKeys() {
        Set<String> names = this.toTagCompound().keySet();
        HashSet keys = new HashSet(names.size());
        names.forEach(key -> {
            String[] keyPart = key.split(":", 2);
            if (keyPart.length == 2) {
                keys.add(new NamespacedKey(keyPart[0], keyPart[1]));
            }
        });
        return Collections.unmodifiableSet(keys);
    }

    @Override
    public boolean isEmpty() {
        return this.toTagCompound().isEmpty();
    }

    @Override
    public void copyTo(PersistentDataContainer other, boolean replace) {
        Preconditions.checkArgument(other != null, "The target container cannot be null");
        CraftPersistentDataContainer target = (CraftPersistentDataContainer)other;
        CompoundTag tag = this.toTagCompound();
        for (String key : tag.keySet()) {
            if (!replace && target.getRaw().containsKey(key)) continue;
            target.getRaw().put(key, tag.get(key).copy());
        }
    }

    @Override
    public PersistentDataAdapterContext getAdapterContext() {
        return this.adapterContext;
    }

    @Override
    public byte[] serializeToBytes() throws IOException {
        CompoundTag root = this.toTagCompound();
        ByteArrayOutputStream byteArrayOutput = new ByteArrayOutputStream();
        try (DataOutputStream dataOutput = new DataOutputStream(byteArrayOutput);){
            NbtIo.write(root, dataOutput);
            byte[] byArray = byteArrayOutput.toByteArray();
            return byArray;
        }
    }
}

