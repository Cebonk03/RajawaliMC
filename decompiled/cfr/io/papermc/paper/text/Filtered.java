/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.text;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
public interface Filtered<T> {
    @Contract(value="_, _ -> new", pure=true)
    public static <T> Filtered<T> of(T raw, @Nullable T filtered) {
        @ApiStatus.Internal
        record Instance<T>(T raw, @Nullable T filtered) implements Filtered<T>
        {
            private static transient /* synthetic */ String qiEaNZyLeN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
        }
        return new Instance<T>(raw, filtered);
    }

    @Contract(pure=true)
    public T raw();

    @Contract(pure=true)
    public @Nullable T filtered();
}

