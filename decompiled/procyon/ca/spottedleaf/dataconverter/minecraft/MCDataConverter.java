// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.types.json.JsonMapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.types.nbt.NBTMapType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import com.google.gson.JsonObject;
import net.minecraft.nbt.CompoundTag;
import it.unimi.dsi.fastutil.longs.LongArrayList;

public final class MCDataConverter
{
    private static final LongArrayList BREAKPOINTS;
    
    public static <T> T copy(final T type) {
        if (type instanceof final CompoundTag compoundTag) {
            return (T)compoundTag.copy();
        }
        if (type instanceof final JsonObject jsonObject) {
            return (T)jsonObject.deepCopy();
        }
        return type;
    }
    
    public static CompoundTag convertTag(final MCDataType type, final CompoundTag data, final int fromVersion, final int toVersion) {
        final NBTMapType wrapped = new NBTMapType(data);
        final NBTMapType replaced = convert((DataType<NBTMapType, NBTMapType>)type, wrapped, fromVersion, toVersion);
        return (replaced == null) ? wrapped.getTag() : replaced.getTag();
    }
    
    public static JsonObject convertJson(final MCDataType type, final JsonObject data, final boolean compressed, final int fromVersion, final int toVersion) {
        final JsonMapType wrapped = new JsonMapType(data, compressed);
        final JsonMapType replaced = convert((DataType<JsonMapType, JsonMapType>)type, wrapped, fromVersion, toVersion);
        return (replaced == null) ? wrapped.getJson() : replaced.getJson();
    }
    
    public static <T, R> R convert(final DataType<T, R> type, final T data, final int fromVersion, final int toVersion) {
        return convertWithSubVersion(type, data, DataConverter.encodeVersions(Math.max(fromVersion, 99), Integer.MAX_VALUE), DataConverter.encodeVersions(toVersion, Integer.MAX_VALUE));
    }
    
    public static <T, R> R convertWithSubVersion(final DataType<T, R> type, final T data, final long fromVersion, final long toVersion) {
        Object ret = data;
        long currentVersion = fromVersion;
        for (int i = 0, len = MCDataConverter.BREAKPOINTS.size(); i < len; ++i) {
            final long breakpoint = MCDataConverter.BREAKPOINTS.getLong(i);
            if (currentVersion < breakpoint) {
                final Object converted = type.convert((T)ret, currentVersion, Math.min(toVersion, breakpoint - 1L));
                if (converted != null) {
                    ret = converted;
                }
                currentVersion = Math.min(toVersion, breakpoint - 1L);
                if (currentVersion == toVersion) {
                    break;
                }
            }
        }
        if (currentVersion != toVersion) {
            final Object converted2 = type.convert((T)ret, currentVersion, toVersion);
            if (converted2 != null) {
                ret = converted2;
            }
        }
        return (R)ret;
    }
    
    private MCDataConverter() {
    }
    
    static {
        BREAKPOINTS = MCVersionRegistry.getBreakpoints();
    }
}
