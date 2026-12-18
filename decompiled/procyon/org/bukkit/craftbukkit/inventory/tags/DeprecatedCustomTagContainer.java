// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.tags;

import org.bukkit.inventory.meta.tags.ItemTagAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import java.util.Objects;
import org.bukkit.inventory.meta.tags.ItemTagType;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.inventory.meta.tags.CustomItemTagContainer;

public final class DeprecatedCustomTagContainer implements CustomItemTagContainer
{
    private final PersistentDataContainer wrapped;
    
    public DeprecatedCustomTagContainer(final PersistentDataContainer wrapped) {
        this.wrapped = wrapped;
    }
    
    @Override
    public <T, Z> void setCustomTag(final NamespacedKey key, final ItemTagType<T, Z> type, final Z value) {
        if (Objects.equals(CustomItemTagContainer.class, type.getPrimitiveType())) {
            this.wrapped.set(key, (PersistentDataType<Object, Z>)new DeprecatedContainerTagType((ItemTagType<CustomItemTagContainer, Object>)type), value);
        }
        else {
            this.wrapped.set(key, new DeprecatedItemTagType<Object, Z>((ItemTagType<Object, Z>)type), value);
        }
    }
    
    @Override
    public <T, Z> boolean hasCustomTag(final NamespacedKey key, final ItemTagType<T, Z> type) {
        if (Objects.equals(CustomItemTagContainer.class, type.getPrimitiveType())) {
            return this.wrapped.has(key, (PersistentDataType<Object, Object>)new DeprecatedContainerTagType((ItemTagType<CustomItemTagContainer, Object>)type));
        }
        return this.wrapped.has(key, new DeprecatedItemTagType<Object, Object>((ItemTagType<Object, Object>)type));
    }
    
    @Override
    public <T, Z> Z getCustomTag(final NamespacedKey key, final ItemTagType<T, Z> type) {
        if (Objects.equals(CustomItemTagContainer.class, type.getPrimitiveType())) {
            return this.wrapped.get(key, (PersistentDataType<Object, Z>)new DeprecatedContainerTagType((ItemTagType<CustomItemTagContainer, Object>)type));
        }
        return this.wrapped.get(key, new DeprecatedItemTagType<Object, Z>((ItemTagType<Object, Z>)type));
    }
    
    @Override
    public void removeCustomTag(final NamespacedKey key) {
        this.wrapped.remove(key);
    }
    
    @Override
    public boolean isEmpty() {
        return this.wrapped.isEmpty();
    }
    
    @Override
    public ItemTagAdapterContext getAdapterContext() {
        return new DeprecatedItemAdapterContext(this.wrapped.getAdapterContext());
    }
    
    public PersistentDataContainer getWrapped() {
        return this.wrapped;
    }
}
