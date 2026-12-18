// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.tag;

import io.papermc.paper.registry.tag.TagKey;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.TypedKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.key.Keyed;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface TagEntry<T> extends Keyed
{
    @Contract(value = "_ -> new", pure = true)
    default <T> TagEntry<T> valueEntry(final TypedKey<T> entryKey) {
        return valueEntry(entryKey, true);
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default <T> TagEntry<T> valueEntry(final TypedKey<T> entryKey, final boolean isRequired) {
        return new TagEntryImpl<T>(entryKey.key(), false, isRequired);
    }
    
    @Contract(value = "_ -> new", pure = true)
    default <T> TagEntry<T> tagEntry(final TagKey<T> tagKey) {
        return tagEntry(tagKey, true);
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default <T> TagEntry<T> tagEntry(final TagKey<T> tagKey, final boolean isRequired) {
        return new TagEntryImpl<T>(tagKey.key(), true, isRequired);
    }
    
    @Contract(pure = true)
    boolean isTag();
    
    @Contract(pure = true)
    boolean isRequired();
}
