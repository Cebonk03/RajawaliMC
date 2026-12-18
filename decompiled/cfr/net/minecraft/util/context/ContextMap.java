/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.context;

import java.util.Map;
import java.util.NoSuchElementException;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

public class ContextMap {
    private final Object[] params;
    private static transient /* synthetic */ String KMxDnZfnTq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ContextMap(Object[] params) {
        this.params = params;
    }

    ContextMap(Map<ContextKey<?>, Object> params) {
        this.params = new Object[ContextKey.CONTEXT_KEY_COUNTER];
        for (Map.Entry<ContextKey<?>, Object> entry : params.entrySet()) {
            this.params[entry.getKey().id] = entry.getValue();
        }
    }

    public boolean has(ContextKey<?> key) {
        return this.params[key.id] != null;
    }

    public <T> T getOrThrow(ContextKey<T> key) {
        Object object = this.params[key.id];
        if (object == null) {
            throw new NoSuchElementException(key.name().toString());
        }
        return (T)object;
    }

    public <T> @Nullable T getOptional(ContextKey<T> key) {
        return (T)this.params[key.id];
    }

    @Contract(value="_,!null->!null; _,_->_")
    public <T> @Nullable T getOrDefault(ContextKey<T> key, @Nullable T defaultValue) {
        Object value = this.params[key.id];
        if (value != null) {
            return (T)value;
        }
        return defaultValue;
    }

    public static class Builder {
        private final Object[] params = new Object[ContextKey.CONTEXT_KEY_COUNTER];
        private static transient /* synthetic */ String zgxFsAoITy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public <T> Builder withParameter(ContextKey<T> key, T value) {
            this.params[key.id] = value;
            return this;
        }

        public <T> Builder withOptionalParameter(ContextKey<T> key, @Nullable T value) {
            this.params[key.id] = value;
            return this;
        }

        public <T> T getParameter(ContextKey<T> key) {
            Object object = this.params[key.id];
            if (object == null) {
                throw new NoSuchElementException(key.name().toString());
            }
            return (T)object;
        }

        public <T> @Nullable T getOptionalParameter(ContextKey<T> key) {
            return (T)this.params[key.id];
        }

        public ContextMap create(ContextKeySet contextKeySet) {
            return new ContextMap(this.params);
        }
    }
}

