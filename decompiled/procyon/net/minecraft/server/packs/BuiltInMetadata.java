// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import net.minecraft.server.packs.metadata.MetadataSectionType;
import java.util.Map;

public class BuiltInMetadata
{
    private static final BuiltInMetadata EMPTY;
    private final Map<MetadataSectionType<?>, ?> values;
    
    private BuiltInMetadata(final Map<MetadataSectionType<?>, ?> values) {
        this.values = values;
    }
    
    public <T> T get(final MetadataSectionType<T> type) {
        return (T)this.values.get(type);
    }
    
    public static BuiltInMetadata of() {
        return BuiltInMetadata.EMPTY;
    }
    
    public static <T> BuiltInMetadata of(final MetadataSectionType<T> type, final T value) {
        return new BuiltInMetadata((Map<MetadataSectionType<?>, ?>)Map.of(type, value));
    }
    
    public static <T1, T2> BuiltInMetadata of(final MetadataSectionType<T1> type1, final T1 value1, final MetadataSectionType<T2> type2, final T2 value2) {
        return new BuiltInMetadata((Map<MetadataSectionType<?>, ?>)Map.of(type1, value1, (MetadataSectionType<T1>)type2, value2));
    }
    
    static {
        EMPTY = new BuiltInMetadata(Map.of());
    }
}
