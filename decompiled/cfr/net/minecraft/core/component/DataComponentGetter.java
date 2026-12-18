/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import org.jspecify.annotations.Nullable;

public interface DataComponentGetter {
    public <T> @Nullable T get(DataComponentType<? extends T> var1);

    default public <T> T getOrDefault(DataComponentType<? extends T> component, T defaultValue) {
        T object = this.get(component);
        return object != null ? object : defaultValue;
    }

    default public <T> @Nullable TypedDataComponent<T> getTyped(DataComponentType<T> component) {
        T object = this.get(component);
        return object != null ? new TypedDataComponent<T>(component, object) : null;
    }
}

