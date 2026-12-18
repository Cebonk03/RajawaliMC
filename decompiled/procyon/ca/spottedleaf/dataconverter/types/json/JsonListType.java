// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types.json;

import com.google.gson.JsonObject;
import ca.spottedleaf.dataconverter.types.MapType;
import com.google.gson.JsonPrimitive;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import com.google.gson.JsonElement;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import com.google.gson.JsonArray;
import ca.spottedleaf.dataconverter.types.ListType;

public final class JsonListType implements ListType
{
    final JsonArray array;
    final boolean compressed;
    
    public JsonListType(final boolean compressed) {
        this.array = new JsonArray();
        this.compressed = compressed;
    }
    
    public JsonListType(final JsonArray array, final boolean compressed) {
        this.array = array;
        this.compressed = compressed;
    }
    
    @Override
    public TypeUtil<JsonElement> getTypeUtil() {
        return this.compressed ? Types.JSON_COMPRESSED : Types.JSON;
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj != null && obj.getClass() == JsonListType.class && this.array.equals(((JsonListType)obj).array));
    }
    
    @Override
    public int hashCode() {
        return this.array.hashCode();
    }
    
    @Override
    public String toString() {
        return "JsonListType{array=" + String.valueOf(this.array) + ", compressed=" + this.compressed;
    }
    
    public JsonArray getJson() {
        return this.array;
    }
    
    @Override
    public ListType copy() {
        return new JsonListType(this.array.deepCopy(), this.compressed);
    }
    
    @Override
    public ObjectType getUniformType() {
        return ObjectType.UNDEFINED;
    }
    
    @Override
    public int size() {
        return this.array.size();
    }
    
    @Override
    public void remove(final int index) {
        this.array.remove(index);
    }
    
    @Override
    public Object getGeneric(final int index) {
        return Types.JSON.baseToGeneric(this.array.get(index));
    }
    
    @Override
    public Number getNumber(final int index) {
        final JsonElement element = this.array.get(index);
        if (element instanceof final JsonPrimitive primitive) {
            if (primitive.isNumber()) {
                return primitive.getAsNumber();
            }
            if (primitive.isBoolean()) {
                return (Number)(primitive.getAsBoolean() ? 1 : ((Byte)0));
            }
            if (this.compressed && primitive.isString()) {
                try {
                    return Integer.parseInt(primitive.getAsString());
                }
                catch (final NumberFormatException ex) {
                    return null;
                }
            }
        }
        return null;
    }
    
    @Override
    public Number getNumber(final int index, final Number dfl) {
        final Number ret = this.getNumber(index);
        return (ret == null) ? dfl : ret;
    }
    
    @Override
    public byte getByte(final int index) {
        final Number number = this.getNumber(index);
        return (byte)((number == null) ? 0 : number.byteValue());
    }
    
    @Override
    public byte getByte(final int index, final byte dfl) {
        final Number number = this.getNumber(index);
        return (number == null) ? dfl : number.byteValue();
    }
    
    @Override
    public void setByte(final int index, final byte to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public short getShort(final int index) {
        final Number number = this.getNumber(index);
        return (short)((number == null) ? 0 : number.shortValue());
    }
    
    @Override
    public short getShort(final int index, final short dfl) {
        final Number number = this.getNumber(index);
        return (number == null) ? dfl : number.shortValue();
    }
    
    @Override
    public void setShort(final int index, final short to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public int getInt(final int index) {
        final Number number = this.getNumber(index);
        return (number == null) ? 0 : number.intValue();
    }
    
    @Override
    public int getInt(final int index, final int dfl) {
        final Number number = this.getNumber(index);
        return (number == null) ? dfl : number.intValue();
    }
    
    @Override
    public void setInt(final int index, final int to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public long getLong(final int index) {
        final Number number = this.getNumber(index);
        return (number == null) ? 0L : number.longValue();
    }
    
    @Override
    public long getLong(final int index, final long dfl) {
        final Number number = this.getNumber(index);
        return (number == null) ? dfl : number.longValue();
    }
    
    @Override
    public void setLong(final int index, final long to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public float getFloat(final int index) {
        final Number number = this.getNumber(index);
        return (number == null) ? 0.0f : number.floatValue();
    }
    
    @Override
    public float getFloat(final int index, final float dfl) {
        final Number number = this.getNumber(index);
        return (number == null) ? dfl : number.floatValue();
    }
    
    @Override
    public void setFloat(final int index, final float to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public double getDouble(final int index) {
        final Number number = this.getNumber(index);
        return (number == null) ? 0.0 : number.doubleValue();
    }
    
    @Override
    public double getDouble(final int index, final double dfl) {
        final Number number = this.getNumber(index);
        return (number == null) ? dfl : number.doubleValue();
    }
    
    @Override
    public void setDouble(final int index, final double to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public byte[] getBytes(final int index) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public byte[] getBytes(final int index, final byte[] dfl) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void setBytes(final int index, final byte[] to) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public short[] getShorts(final int index) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public short[] getShorts(final int index, final short[] dfl) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void setShorts(final int index, final short[] to) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public int[] getInts(final int index) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public int[] getInts(final int index, final int[] dfl) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void setInts(final int index, final int[] to) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public long[] getLongs(final int index) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public long[] getLongs(final int index, final long[] dfl) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void setLongs(final int index, final long[] to) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public ListType getList(final int index) {
        final JsonElement element = this.array.get(index);
        if (element instanceof final JsonArray jsonArray) {
            return new JsonListType(jsonArray, this.compressed);
        }
        return null;
    }
    
    @Override
    public ListType getList(final int index, final ListType dfl) {
        final ListType ret = this.getList(index);
        return (ret == null) ? dfl : ret;
    }
    
    @Override
    public void setList(final int index, final ListType list) {
        this.array.set(index, ((JsonListType)list).array);
    }
    
    @Override
    public MapType getMap(final int index) {
        final JsonElement element = this.array.get(index);
        if (element instanceof final JsonObject jsonObject) {
            return new JsonMapType(jsonObject, this.compressed);
        }
        return null;
    }
    
    @Override
    public MapType getMap(final int index, final MapType dfl) {
        final MapType ret = this.getMap(index);
        return (ret == null) ? dfl : ret;
    }
    
    @Override
    public void setMap(final int index, final MapType to) {
        this.array.set(index, ((JsonMapType)to).map);
    }
    
    @Override
    public String getString(final int index) {
        final JsonElement element = this.array.get(index);
        if (element instanceof final JsonPrimitive primitive) {
            if (primitive.isString() || (this.compressed && primitive.isNumber())) {
                return primitive.getAsString();
            }
        }
        return null;
    }
    
    @Override
    public String getString(final int index, final String dfl) {
        final String ret = this.getString(index);
        return (ret == null) ? dfl : ret;
    }
    
    @Override
    public void setString(final int index, final String to) {
        this.array.set(index, new JsonPrimitive(to));
    }
    
    @Override
    public void addByte(final byte b) {
        this.array.add(b);
    }
    
    @Override
    public void addByte(final int index, final byte b) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addShort(final short s) {
        this.array.add(s);
    }
    
    @Override
    public void addShort(final int index, final short s) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addInt(final int i) {
        this.array.add(i);
    }
    
    @Override
    public void addInt(final int index, final int i) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addLong(final long l) {
        this.array.add(l);
    }
    
    @Override
    public void addLong(final int index, final long l) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addFloat(final float f) {
        this.array.add(f);
    }
    
    @Override
    public void addFloat(final int index, final float f) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addDouble(final double d) {
        this.array.add(d);
    }
    
    @Override
    public void addDouble(final int index, final double d) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addByteArray(final byte[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addByteArray(final int index, final byte[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addShortArray(final short[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addShortArray(final int index, final short[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addIntArray(final int[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addIntArray(final int index, final int[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addLongArray(final long[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addLongArray(final int index, final long[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addList(final ListType list) {
        this.array.add(((JsonListType)list).array);
    }
    
    @Override
    public void addList(final int index, final ListType list) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addMap(final MapType map) {
        this.array.add(((JsonMapType)map).map);
    }
    
    @Override
    public void addMap(final int index, final MapType map) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addString(final String string) {
        this.array.add(string);
    }
    
    @Override
    public void addString(final int index, final String string) {
        throw new UnsupportedOperationException();
    }
}
