// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types;

import java.util.Set;

public interface MapType
{
    TypeUtil<?> getTypeUtil();
    
    int hashCode();
    
    boolean equals(final Object p0);
    
    int size();
    
    boolean isEmpty();
    
    void clear();
    
    Set<String> keys();
    
    MapType copy();
    
    boolean hasKey(final String p0);
    
    boolean hasKey(final String p0, final ObjectType p1);
    
    void remove(final String p0);
    
    Object getGeneric(final String p0);
    
    Number getNumber(final String p0);
    
    Number getNumber(final String p0, final Number p1);
    
    boolean getBoolean(final String p0);
    
    boolean getBoolean(final String p0, final boolean p1);
    
    void setBoolean(final String p0, final boolean p1);
    
    byte getByte(final String p0);
    
    byte getByte(final String p0, final byte p1);
    
    void setByte(final String p0, final byte p1);
    
    short getShort(final String p0);
    
    short getShort(final String p0, final short p1);
    
    void setShort(final String p0, final short p1);
    
    int getInt(final String p0);
    
    int getInt(final String p0, final int p1);
    
    void setInt(final String p0, final int p1);
    
    long getLong(final String p0);
    
    long getLong(final String p0, final long p1);
    
    void setLong(final String p0, final long p1);
    
    float getFloat(final String p0);
    
    float getFloat(final String p0, final float p1);
    
    void setFloat(final String p0, final float p1);
    
    double getDouble(final String p0);
    
    double getDouble(final String p0, final double p1);
    
    void setDouble(final String p0, final double p1);
    
    byte[] getBytes(final String p0);
    
    byte[] getBytes(final String p0, final byte[] p1);
    
    void setBytes(final String p0, final byte[] p1);
    
    short[] getShorts(final String p0);
    
    short[] getShorts(final String p0, final short[] p1);
    
    void setShorts(final String p0, final short[] p1);
    
    int[] getInts(final String p0);
    
    int[] getInts(final String p0, final int[] p1);
    
    void setInts(final String p0, final int[] p1);
    
    long[] getLongs(final String p0);
    
    long[] getLongs(final String p0, final long[] p1);
    
    void setLongs(final String p0, final long[] p1);
    
    ListType getListUnchecked(final String p0);
    
    ListType getListUnchecked(final String p0, final ListType p1);
    
    default ListType getList(final String key, final ObjectType type) {
        return this.getList(key, type, null);
    }
    
    default ListType getOrCreateList(final String key, final ObjectType type) {
        ListType ret = this.getList(key, type);
        if (ret == null) {
            this.setList(key, ret = this.getTypeUtil().createEmptyList());
        }
        return ret;
    }
    
    default ListType getList(final String key, final ObjectType type, final ListType dfl) {
        final ListType ret = this.getListUnchecked(key, null);
        final ObjectType retType;
        if (ret != null && ((retType = ret.getUniformType()) == type || retType == ObjectType.UNDEFINED || retType == ObjectType.NONE)) {
            return ret;
        }
        return dfl;
    }
    
    void setList(final String p0, final ListType p1);
    
    MapType getMap(final String p0);
    
    default MapType getOrCreateMap(final String key) {
        MapType ret = this.getMap(key);
        if (ret == null) {
            this.setMap(key, ret = this.getTypeUtil().createEmptyMap());
        }
        return ret;
    }
    
    MapType getMap(final String p0, final MapType p1);
    
    void setMap(final String p0, final MapType p1);
    
    String getString(final String p0);
    
    String getString(final String p0, final String p1);
    
    void setString(final String p0, final String p1);
    
    default void setGeneric(final String key, final Object value) {
        if (value instanceof final Boolean bool) {
            this.setBoolean(key, bool);
            return;
        }
        if (value instanceof Number) {
            if (value instanceof final Byte b) {
                this.setByte(key, b);
                return;
            }
            if (value instanceof final Short s) {
                this.setShort(key, s);
                return;
            }
            if (value instanceof final Integer i) {
                this.setInt(key, i);
                return;
            }
            if (value instanceof final Long l) {
                this.setLong(key, l);
                return;
            }
            if (value instanceof final Float f) {
                this.setFloat(key, f);
                return;
            }
            if (value instanceof final Double d) {
                this.setDouble(key, d);
                return;
            }
        }
        else {
            if (value instanceof final MapType map) {
                this.setMap(key, map);
                return;
            }
            if (value instanceof final ListType list) {
                this.setList(key, list);
                return;
            }
            if (value instanceof final String string) {
                this.setString(key, string);
                return;
            }
            if (value.getClass().isArray()) {
                if (value instanceof final byte[]bytes) {
                    this.setBytes(key, bytes);
                    return;
                }
                if (value instanceof final short[]shorts) {
                    this.setShorts(key, shorts);
                    return;
                }
                if (value instanceof final int[]ints) {
                    this.setInts(key, ints);
                    return;
                }
                if (value instanceof final long[]longs) {
                    this.setLongs(key, longs);
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Object " + String.valueOf(value) + " is not a valid type!");
    }
}
