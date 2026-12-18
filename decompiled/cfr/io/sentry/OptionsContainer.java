/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import java.lang.reflect.InvocationTargetException;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
public final class OptionsContainer<T> {
    @NotNull
    private final Class<T> clazz;
    private static transient /* synthetic */ String mDZjLvBCQg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @NotNull
    public static <T> OptionsContainer<T> create(@NotNull Class<T> clazz) {
        return new OptionsContainer<T>(clazz);
    }

    private OptionsContainer(@NotNull Class<T> clazz) {
        this.clazz = clazz;
    }

    @NotNull
    public T createInstance() throws InstantiationException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        return this.clazz.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
    }
}

