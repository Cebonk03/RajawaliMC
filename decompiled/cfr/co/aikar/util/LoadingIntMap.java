/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.util;

import com.google.common.base.Function;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public class LoadingIntMap<V>
extends Int2ObjectOpenHashMap<V> {
    private final Function<Integer, V> loader;
    private static transient /* synthetic */ String MFSTGDSTZH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LoadingIntMap(@NotNull Function<Integer, V> loader) {
        this.loader = loader;
    }

    public LoadingIntMap(int expectedSize, @NotNull Function<Integer, V> loader) {
        super(expectedSize);
        this.loader = loader;
    }

    public LoadingIntMap(int expectedSize, float loadFactor, @NotNull Function<Integer, V> loader) {
        super(expectedSize, loadFactor);
        this.loader = loader;
    }

    @Override
    @Nullable
    public V get(int key) {
        Object res = super.get(key);
        if (res == null && (res = this.loader.apply(key)) != null) {
            this.put(key, res);
        }
        return res;
    }

    public static abstract class Feeder<T>
    implements Function<T, T> {
        @Override
        @Nullable
        public T apply(@Nullable Object input) {
            return this.apply();
        }

        @Nullable
        public abstract T apply();
    }
}

