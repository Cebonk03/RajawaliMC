// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.tags;

import org.bukkit.inventory.meta.tags.ItemTagAdapterContext;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.meta.tags.ItemTagType;
import org.bukkit.persistence.PersistentDataType;

public final class DeprecatedItemTagType<P, C> implements PersistentDataType<P, C>
{
    private final ItemTagType<P, C> deprecated;
    
    public DeprecatedItemTagType(final ItemTagType<P, C> deprecated) {
        this.deprecated = deprecated;
    }
    
    @NotNull
    @Override
    public Class<P> getPrimitiveType() {
        return this.deprecated.getPrimitiveType();
    }
    
    @NotNull
    @Override
    public Class<C> getComplexType() {
        return this.deprecated.getComplexType();
    }
    
    @NotNull
    @Override
    public P toPrimitive(@NotNull final C complex, @NotNull final PersistentDataAdapterContext context) {
        return this.deprecated.toPrimitive(complex, new DeprecatedItemAdapterContext(context));
    }
    
    @NotNull
    @Override
    public C fromPrimitive(@NotNull final P primitive, @NotNull final PersistentDataAdapterContext context) {
        return this.deprecated.fromPrimitive(primitive, new DeprecatedItemAdapterContext(context));
    }
}
