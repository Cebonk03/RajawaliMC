// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import java.util.Map;

public enum WorldType
{
    NORMAL("DEFAULT"), 
    FLAT("FLAT"), 
    LARGE_BIOMES("LARGEBIOMES"), 
    AMPLIFIED("AMPLIFIED");
    
    private static final Map<String, WorldType> BY_NAME;
    private final String name;
    
    private WorldType(final String name) {
        this.name = name;
    }
    
    @NotNull
    public String getName() {
        return this.name;
    }
    
    @Nullable
    public static WorldType getByName(@NotNull final String name) {
        return WorldType.BY_NAME.get(name.toUpperCase(Locale.ROOT));
    }
    
    static {
        BY_NAME = Maps.newHashMap();
        for (final WorldType type : values()) {
            WorldType.BY_NAME.put(type.name, type);
        }
    }
}
