/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.types;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.TypeUtil;

public interface ListType {
    public TypeUtil<?> getTypeUtil();

    public int hashCode();

    public boolean equals(Object var1);

    public ListType copy();

    public ObjectType getUniformType();

    public int size();

    public void remove(int var1);

    public Object getGeneric(int var1);

    default public void setGeneric(int index, Object to) {
        if (to instanceof Number) {
            if (to instanceof Byte) {
                Byte b = (Byte)to;
                this.setByte(index, b);
                return;
            }
            if (to instanceof Short) {
                Short s = (Short)to;
                this.setShort(index, s);
                return;
            }
            if (to instanceof Integer) {
                Integer i = (Integer)to;
                this.setInt(index, i);
                return;
            }
            if (to instanceof Long) {
                Long l = (Long)to;
                this.setLong(index, l);
                return;
            }
            if (to instanceof Float) {
                Float f = (Float)to;
                this.setFloat(index, f.floatValue());
                return;
            }
            if (to instanceof Double) {
                Double d = (Double)to;
                this.setDouble(index, d);
                return;
            }
        } else {
            if (to instanceof MapType) {
                MapType m = (MapType)to;
                this.setMap(index, m);
                return;
            }
            if (to instanceof ListType) {
                ListType l = (ListType)to;
                this.setList(index, l);
                return;
            }
            if (to instanceof String) {
                String s = (String)to;
                this.setString(index, s);
                return;
            }
            if (to.getClass().isArray()) {
                if (to instanceof byte[]) {
                    byte[] bytes = (byte[])to;
                    this.setBytes(index, bytes);
                    return;
                }
                if (to instanceof short[]) {
                    short[] shorts = (short[])to;
                    this.setShorts(index, shorts);
                    return;
                }
                if (to instanceof int[]) {
                    int[] ints = (int[])to;
                    this.setInts(index, ints);
                    return;
                }
                if (to instanceof long[]) {
                    long[] longs = (long[])to;
                    this.setLongs(index, longs);
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Object " + String.valueOf(to) + " is not a valid type!");
    }

    public Number getNumber(int var1);

    public Number getNumber(int var1, Number var2);

    public byte getByte(int var1);

    public byte getByte(int var1, byte var2);

    public void setByte(int var1, byte var2);

    public short getShort(int var1);

    public short getShort(int var1, short var2);

    public void setShort(int var1, short var2);

    public int getInt(int var1);

    public int getInt(int var1, int var2);

    public void setInt(int var1, int var2);

    public long getLong(int var1);

    public long getLong(int var1, long var2);

    public void setLong(int var1, long var2);

    public float getFloat(int var1);

    public float getFloat(int var1, float var2);

    public void setFloat(int var1, float var2);

    public double getDouble(int var1);

    public double getDouble(int var1, double var2);

    public void setDouble(int var1, double var2);

    public byte[] getBytes(int var1);

    public byte[] getBytes(int var1, byte[] var2);

    public void setBytes(int var1, byte[] var2);

    public short[] getShorts(int var1);

    public short[] getShorts(int var1, short[] var2);

    public void setShorts(int var1, short[] var2);

    public int[] getInts(int var1);

    public int[] getInts(int var1, int[] var2);

    public void setInts(int var1, int[] var2);

    public long[] getLongs(int var1);

    public long[] getLongs(int var1, long[] var2);

    public void setLongs(int var1, long[] var2);

    public ListType getList(int var1);

    public ListType getList(int var1, ListType var2);

    public void setList(int var1, ListType var2);

    public MapType getMap(int var1);

    public MapType getMap(int var1, MapType var2);

    public void setMap(int var1, MapType var2);

    public String getString(int var1);

    public String getString(int var1, String var2);

    public void setString(int var1, String var2);

    default public void addGeneric(Object to) {
        if (to instanceof Number) {
            if (to instanceof Byte) {
                Byte b = (Byte)to;
                this.addByte(b);
                return;
            }
            if (to instanceof Short) {
                Short s = (Short)to;
                this.addShort(s);
                return;
            }
            if (to instanceof Integer) {
                Integer i = (Integer)to;
                this.addInt(i);
                return;
            }
            if (to instanceof Long) {
                Long l = (Long)to;
                this.addLong(l);
                return;
            }
            if (to instanceof Float) {
                Float f = (Float)to;
                this.addFloat(f.floatValue());
                return;
            }
            if (to instanceof Double) {
                Double d = (Double)to;
                this.addDouble(d);
                return;
            }
        } else {
            if (to instanceof MapType) {
                MapType m = (MapType)to;
                this.addMap(m);
                return;
            }
            if (to instanceof ListType) {
                ListType l = (ListType)to;
                this.addList(l);
                return;
            }
            if (to instanceof String) {
                String s = (String)to;
                this.addString(s);
                return;
            }
            if (to.getClass().isArray()) {
                if (to instanceof byte[]) {
                    byte[] bytes = (byte[])to;
                    this.addByteArray(bytes);
                    return;
                }
                if (to instanceof short[]) {
                    short[] shorts = (short[])to;
                    this.addShortArray(shorts);
                    return;
                }
                if (to instanceof int[]) {
                    int[] ints = (int[])to;
                    this.addIntArray(ints);
                    return;
                }
                if (to instanceof long[]) {
                    long[] longs = (long[])to;
                    this.addLongArray(longs);
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Object " + String.valueOf(to) + " is not a valid type!");
    }

    public void addByte(byte var1);

    public void addByte(int var1, byte var2);

    public void addShort(short var1);

    public void addShort(int var1, short var2);

    public void addInt(int var1);

    public void addInt(int var1, int var2);

    public void addLong(long var1);

    public void addLong(int var1, long var2);

    public void addFloat(float var1);

    public void addFloat(int var1, float var2);

    public void addDouble(double var1);

    public void addDouble(int var1, double var2);

    public void addByteArray(byte[] var1);

    public void addByteArray(int var1, byte[] var2);

    public void addShortArray(short[] var1);

    public void addShortArray(int var1, short[] var2);

    public void addIntArray(int[] var1);

    public void addIntArray(int var1, int[] var2);

    public void addLongArray(long[] var1);

    public void addLongArray(int var1, long[] var2);

    public void addList(ListType var1);

    public void addList(int var1, ListType var2);

    public void addMap(MapType var1);

    public void addMap(int var1, MapType var2);

    public void addString(String var1);

    public void addString(int var1, String var2);
}

