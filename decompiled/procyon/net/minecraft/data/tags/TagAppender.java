// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.tags;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Collection;
import java.util.Arrays;

public interface TagAppender<E, T>
{
    TagAppender<E, T> add(final E p0);
    
    default TagAppender<E, T> add(final E... elements) {
        return this.addAll(Arrays.stream(elements));
    }
    
    default TagAppender<E, T> addAll(final Collection<E> elements) {
        elements.forEach(this::add);
        return this;
    }
    
    default TagAppender<E, T> addAll(final Stream<E> elements) {
        elements.forEach(this::add);
        return this;
    }
    
    TagAppender<E, T> addOptional(final E p0);
    
    TagAppender<E, T> addTag(final TagKey<T> p0);
    
    TagAppender<E, T> addOptionalTag(final TagKey<T> p0);
    
    default <T> TagAppender<ResourceKey<T>, T> forBuilder(final TagBuilder builder) {
        return new TagAppender<ResourceKey<T>, T>() {
            @Override
            public TagAppender<ResourceKey<T>, T> add(final ResourceKey<T> element) {
                builder.addElement(element.identifier());
                return this;
            }
            
            @Override
            public TagAppender<ResourceKey<T>, T> addOptional(final ResourceKey<T> element) {
                builder.addOptionalElement(element.identifier());
                return this;
            }
            
            @Override
            public TagAppender<ResourceKey<T>, T> addTag(final TagKey<T> tag) {
                builder.addTag(tag.location());
                return this;
            }
            
            @Override
            public TagAppender<ResourceKey<T>, T> addOptionalTag(final TagKey<T> tag) {
                builder.addOptionalTag(tag.location());
                return this;
            }
        };
    }
    
    default <U> TagAppender<U, T> map(final Function<U, E> mapper) {
        final TagAppender<E, T> tagAppender = this;
        return new TagAppender<U, T>(this) {
            @Override
            public TagAppender<U, T> add(final U element) {
                tagAppender.add(mapper.apply(element));
                return this;
            }
            
            @Override
            public TagAppender<U, T> addOptional(final U element) {
                tagAppender.add(mapper.apply(element));
                return this;
            }
            
            @Override
            public TagAppender<U, T> addTag(final TagKey<T> tag) {
                tagAppender.addTag(tag);
                return this;
            }
            
            @Override
            public TagAppender<U, T> addOptionalTag(final TagKey<T> tag) {
                tagAppender.addOptionalTag(tag);
                return this;
            }
        };
    }
}
