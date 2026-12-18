// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import java.util.function.Function;
import java.util.stream.Stream;

public interface DataComponentHolder extends DataComponentGetter
{
    DataComponentMap getComponents();
    
    default <T> T get(final DataComponentType<? extends T> component) {
        return this.getComponents().get(component);
    }
    
    default <T> Stream<T> getAllOfType(final Class<? extends T> type) {
        return this.getComponents().stream().map((Function<? super TypedDataComponent<?>, ?>)TypedDataComponent::value).filter(object -> type.isAssignableFrom(object.getClass())).map(object -> object);
    }
    
    default <T> T getOrDefault(final DataComponentType<? extends T> component, final T defaultValue) {
        return this.getComponents().getOrDefault(component, defaultValue);
    }
    
    default boolean has(final DataComponentType<?> component) {
        return this.getComponents().has(component);
    }
}
