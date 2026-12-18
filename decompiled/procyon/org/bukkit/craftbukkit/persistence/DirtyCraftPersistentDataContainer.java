// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.persistence;

import net.minecraft.nbt.CompoundTag;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import net.minecraft.nbt.Tag;
import java.util.Map;

public final class DirtyCraftPersistentDataContainer extends CraftPersistentDataContainer
{
    private boolean dirty;
    
    public DirtyCraftPersistentDataContainer(final Map<String, Tag> customTags, final CraftPersistentDataTypeRegistry registry) {
        super(customTags, registry);
    }
    
    public DirtyCraftPersistentDataContainer(final CraftPersistentDataTypeRegistry registry) {
        super(registry);
    }
    
    public boolean dirty() {
        return this.dirty;
    }
    
    public void dirty(final boolean dirty) {
        this.dirty = dirty;
    }
    
    @Override
    public <T, Z> void set(@NotNull final NamespacedKey key, @NotNull final PersistentDataType<T, Z> type, @NotNull final Z value) {
        super.set(key, type, value);
        this.dirty(true);
    }
    
    @Override
    public void remove(@NotNull final NamespacedKey key) {
        super.remove(key);
        this.dirty(true);
    }
    
    @Override
    public void put(final String key, final Tag base) {
        super.put(key, base);
        this.dirty(true);
    }
    
    @Override
    public void putAll(final CompoundTag compound) {
        super.putAll(compound);
        this.dirty(true);
    }
    
    @Override
    public void putAll(final Map<String, Tag> map) {
        super.putAll(map);
        this.dirty(true);
    }
}
