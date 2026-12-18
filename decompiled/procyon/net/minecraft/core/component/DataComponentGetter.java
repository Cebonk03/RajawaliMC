// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

public interface DataComponentGetter
{
     <T> T get(final DataComponentType<? extends T> p0);
    
    default <T> T getOrDefault(final DataComponentType<? extends T> component, final T defaultValue) {
        final T object = this.get(component);
        return (object != null) ? object : defaultValue;
    }
    
    default <T> TypedDataComponent<T> getTyped(final DataComponentType<T> component) {
        final T object = this.get((DataComponentType<? extends T>)component);
        return (object != null) ? new TypedDataComponent<T>(component, object) : null;
    }
}
