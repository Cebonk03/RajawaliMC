// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import java.util.Map;

@Deprecated(since = "1.19", forRemoval = true)
public enum TreeSpecies
{
    GENERIC(0), 
    REDWOOD(1), 
    BIRCH(2), 
    JUNGLE(3), 
    ACACIA(4), 
    DARK_OAK(5);
    
    private final byte data;
    private static final Map<Byte, TreeSpecies> BY_DATA;
    
    private TreeSpecies(final int data) {
        this.data = (byte)data;
    }
    
    @Deprecated(since = "1.6.2")
    public byte getData() {
        return this.data;
    }
    
    @Deprecated(since = "1.6.2")
    @Nullable
    public static TreeSpecies getByData(final byte data) {
        return TreeSpecies.BY_DATA.get(data);
    }
    
    static {
        BY_DATA = Maps.newHashMap();
        for (final TreeSpecies species : values()) {
            TreeSpecies.BY_DATA.put(species.data, species);
        }
    }
}
