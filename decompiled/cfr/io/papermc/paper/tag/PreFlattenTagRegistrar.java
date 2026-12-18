/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.tag;

import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.tag.TagEntry;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PreFlattenTagRegistrar<T>
extends Registrar {
    public RegistryKey<T> registryKey();

    @Contract(value="-> new", pure=true)
    public @Unmodifiable Map<TagKey<T>, Collection<TagEntry<T>>> getAllTags();

    @Contract(pure=true)
    public boolean hasTag(TagKey<T> var1);

    @Contract(value="_ -> new", pure=true)
    public @Unmodifiable List<TagEntry<T>> getTag(TagKey<T> var1);

    @Contract(mutates="this")
    public void addToTag(TagKey<T> var1, Collection<TagEntry<T>> var2);

    @Contract(mutates="this")
    public void setTag(TagKey<T> var1, Collection<TagEntry<T>> var2);
}

