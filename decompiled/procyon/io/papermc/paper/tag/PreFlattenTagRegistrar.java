// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import java.util.List;
import org.jetbrains.annotations.Contract;
import java.util.Collection;
import io.papermc.paper.registry.tag.TagKey;
import java.util.Map;
import io.papermc.paper.registry.RegistryKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.plugin.lifecycle.event.registrar.Registrar;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface PreFlattenTagRegistrar<T> extends Registrar
{
    RegistryKey<T> registryKey();
    
    @Contract(value = "-> new", pure = true)
    Map<TagKey<T>, Collection<TagEntry<T>>> getAllTags();
    
    @Contract(pure = true)
    boolean hasTag(final TagKey<T> p0);
    
    @Contract(value = "_ -> new", pure = true)
    List<TagEntry<T>> getTag(final TagKey<T> p0);
    
    @Contract(mutates = "this")
    void addToTag(final TagKey<T> p0, final Collection<TagEntry<T>> p1);
    
    @Contract(mutates = "this")
    void setTag(final TagKey<T> p0, final Collection<TagEntry<T>> p1);
}
