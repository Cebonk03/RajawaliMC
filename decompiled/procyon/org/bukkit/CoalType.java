// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Nullable;
import java.util.Map;

@Deprecated(forRemoval = true, since = "1.13")
public enum CoalType
{
    COAL(0), 
    CHARCOAL(1);
    
    private final byte data;
    private static final Map<Byte, CoalType> BY_DATA;
    
    private CoalType(final int data) {
        this.data = (byte)data;
    }
    
    @Deprecated(since = "1.6.2")
    public byte getData() {
        return this.data;
    }
    
    @Deprecated(since = "1.6.2")
    @Nullable
    public static CoalType getByData(final byte data) {
        return CoalType.BY_DATA.get(data);
    }
    
    static {
        BY_DATA = Maps.newHashMap();
        for (final CoalType type : values()) {
            CoalType.BY_DATA.put(type.data, type);
        }
    }
}
