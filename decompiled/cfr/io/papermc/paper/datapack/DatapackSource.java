/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datapack;

import io.papermc.paper.datapack.DatapackSourceImpl;
import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface DatapackSource
permits DatapackSourceImpl {
    public static final DatapackSource DEFAULT = DatapackSource.create("default");
    public static final DatapackSource BUILT_IN = DatapackSource.create("built_in");
    public static final DatapackSource FEATURE = DatapackSource.create("feature");
    public static final DatapackSource WORLD = DatapackSource.create("world");
    public static final DatapackSource SERVER = DatapackSource.create("server");
    public static final DatapackSource PLUGIN = DatapackSource.create("plugin");

    private static DatapackSource create(String name) {
        return new DatapackSourceImpl(name);
    }
}

