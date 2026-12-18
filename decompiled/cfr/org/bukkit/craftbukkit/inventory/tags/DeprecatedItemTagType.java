/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.tags;

import org.bukkit.craftbukkit.inventory.tags.DeprecatedItemAdapterContext;
import org.bukkit.inventory.meta.tags.ItemTagType;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

public final class DeprecatedItemTagType<P, C>
implements PersistentDataType<P, C> {
    private final ItemTagType<P, C> deprecated;
    private static transient /* synthetic */ String LHwRUkXbdJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DeprecatedItemTagType(ItemTagType<P, C> deprecated) {
        this.deprecated = deprecated;
    }

    @Override
    @NotNull
    public Class<P> getPrimitiveType() {
        return this.deprecated.getPrimitiveType();
    }

    @Override
    @NotNull
    public Class<C> getComplexType() {
        return this.deprecated.getComplexType();
    }

    @Override
    @NotNull
    public P toPrimitive(@NotNull C complex, @NotNull PersistentDataAdapterContext context) {
        return this.deprecated.toPrimitive(complex, new DeprecatedItemAdapterContext(context));
    }

    @Override
    @NotNull
    public C fromPrimitive(@NotNull P primitive, @NotNull PersistentDataAdapterContext context) {
        return this.deprecated.fromPrimitive(primitive, new DeprecatedItemAdapterContext(context));
    }
}

