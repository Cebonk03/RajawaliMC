// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface DatapackSource permits DatapackSourceImpl
{
    public static final DatapackSource DEFAULT = create("default");
    public static final DatapackSource BUILT_IN = create("built_in");
    public static final DatapackSource FEATURE = create("feature");
    public static final DatapackSource WORLD = create("world");
    public static final DatapackSource SERVER = create("server");
    public static final DatapackSource PLUGIN = create("plugin");
    
    default DatapackSource create(final String name) {
        return new DatapackSourceImpl(name);
    }
}
