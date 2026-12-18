// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types;

public interface ListType
{
    TypeUtil<?> getTypeUtil();
    
    int hashCode();
    
    boolean equals(final Object p0);
    
    ListType copy();
    
    ObjectType getUniformType();
    
    int size();
    
    void remove(final int p0);
    
    Object getGeneric(final int p0);
    
    default void setGeneric(final int index, final Object to) {
        if (to instanceof Number) {
            if (to instanceof final Byte b) {
                this.setByte(index, b);
                return;
            }
            if (to instanceof final Short s) {
                this.setShort(index, s);
                return;
            }
            if (to instanceof final Integer i) {
                this.setInt(index, i);
                return;
            }
            if (to instanceof final Long l) {
                this.setLong(index, l);
                return;
            }
            if (to instanceof final Float f) {
                this.setFloat(index, f);
                return;
            }
            if (to instanceof final Double d) {
                this.setDouble(index, d);
                return;
            }
        }
        else {
            if (to instanceof final MapType m) {
                this.setMap(index, m);
                return;
            }
            if (to instanceof final ListType j) {
                this.setList(index, j);
                return;
            }
            if (to instanceof final String s2) {
                this.setString(index, s2);
                return;
            }
            if (to.getClass().isArray()) {
                if (to instanceof final byte[]bytes) {
                    this.setBytes(index, bytes);
                    return;
                }
                if (to instanceof final short[]shorts) {
                    this.setShorts(index, shorts);
                    return;
                }
                if (to instanceof final int[]ints) {
                    this.setInts(index, ints);
                    return;
                }
                if (to instanceof final long[]longs) {
                    this.setLongs(index, longs);
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Object " + String.valueOf(to) + " is not a valid type!");
    }
    
    Number getNumber(final int p0);
    
    Number getNumber(final int p0, final Number p1);
    
    byte getByte(final int p0);
    
    byte getByte(final int p0, final byte p1);
    
    void setByte(final int p0, final byte p1);
    
    short getShort(final int p0);
    
    short getShort(final int p0, final short p1);
    
    void setShort(final int p0, final short p1);
    
    int getInt(final int p0);
    
    int getInt(final int p0, final int p1);
    
    void setInt(final int p0, final int p1);
    
    long getLong(final int p0);
    
    long getLong(final int p0, final long p1);
    
    void setLong(final int p0, final long p1);
    
    float getFloat(final int p0);
    
    float getFloat(final int p0, final float p1);
    
    void setFloat(final int p0, final float p1);
    
    double getDouble(final int p0);
    
    double getDouble(final int p0, final double p1);
    
    void setDouble(final int p0, final double p1);
    
    byte[] getBytes(final int p0);
    
    byte[] getBytes(final int p0, final byte[] p1);
    
    void setBytes(final int p0, final byte[] p1);
    
    short[] getShorts(final int p0);
    
    short[] getShorts(final int p0, final short[] p1);
    
    void setShorts(final int p0, final short[] p1);
    
    int[] getInts(final int p0);
    
    int[] getInts(final int p0, final int[] p1);
    
    void setInts(final int p0, final int[] p1);
    
    long[] getLongs(final int p0);
    
    long[] getLongs(final int p0, final long[] p1);
    
    void setLongs(final int p0, final long[] p1);
    
    ListType getList(final int p0);
    
    ListType getList(final int p0, final ListType p1);
    
    void setList(final int p0, final ListType p1);
    
    MapType getMap(final int p0);
    
    MapType getMap(final int p0, final MapType p1);
    
    void setMap(final int p0, final MapType p1);
    
    String getString(final int p0);
    
    String getString(final int p0, final String p1);
    
    void setString(final int p0, final String p1);
    
    default void addGeneric(final Object to) {
        if (to instanceof Number) {
            if (to instanceof final Byte b) {
                this.addByte(b);
                return;
            }
            if (to instanceof final Short s) {
                this.addShort(s);
                return;
            }
            if (to instanceof final Integer i) {
                this.addInt(i);
                return;
            }
            if (to instanceof final Long l) {
                this.addLong(l);
                return;
            }
            if (to instanceof final Float f) {
                this.addFloat(f);
                return;
            }
            if (to instanceof final Double d) {
                this.addDouble(d);
                return;
            }
        }
        else {
            if (to instanceof final MapType m) {
                this.addMap(m);
                return;
            }
            if (to instanceof final ListType j) {
                this.addList(j);
                return;
            }
            if (to instanceof final String s2) {
                this.addString(s2);
                return;
            }
            if (to.getClass().isArray()) {
                if (to instanceof final byte[]bytes) {
                    this.addByteArray(bytes);
                    return;
                }
                if (to instanceof final short[]shorts) {
                    this.addShortArray(shorts);
                    return;
                }
                if (to instanceof final int[]ints) {
                    this.addIntArray(ints);
                    return;
                }
                if (to instanceof final long[]longs) {
                    this.addLongArray(longs);
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Object " + String.valueOf(to) + " is not a valid type!");
    }
    
    void addByte(final byte p0);
    
    void addByte(final int p0, final byte p1);
    
    void addShort(final short p0);
    
    void addShort(final int p0, final short p1);
    
    void addInt(final int p0);
    
    void addInt(final int p0, final int p1);
    
    void addLong(final long p0);
    
    void addLong(final int p0, final long p1);
    
    void addFloat(final float p0);
    
    void addFloat(final int p0, final float p1);
    
    void addDouble(final double p0);
    
    void addDouble(final int p0, final double p1);
    
    void addByteArray(final byte[] p0);
    
    void addByteArray(final int p0, final byte[] p1);
    
    void addShortArray(final short[] p0);
    
    void addShortArray(final int p0, final short[] p1);
    
    void addIntArray(final int[] p0);
    
    void addIntArray(final int p0, final int[] p1);
    
    void addLongArray(final long[] p0);
    
    void addLongArray(final int p0, final long[] p1);
    
    void addList(final ListType p0);
    
    void addList(final int p0, final ListType p1);
    
    void addMap(final MapType p0);
    
    void addMap(final int p0, final MapType p1);
    
    void addString(final String p0);
    
    void addString(final int p0, final String p1);
}
