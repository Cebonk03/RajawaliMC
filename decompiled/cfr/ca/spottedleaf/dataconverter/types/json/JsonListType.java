/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.types.json;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.json.JsonMapType;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

public final class JsonListType
implements ListType {
    final JsonArray array;
    final boolean compressed;
    private static transient /* synthetic */ String hkaREBSAjt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public JsonListType(boolean compressed) {
        this.array = new JsonArray();
        this.compressed = compressed;
    }

    public JsonListType(JsonArray array, boolean compressed) {
        this.array = array;
        this.compressed = compressed;
    }

    public TypeUtil<JsonElement> getTypeUtil() {
        return this.compressed ? Types.JSON_COMPRESSED : Types.JSON;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != JsonListType.class) {
            return false;
        }
        return this.array.equals(((JsonListType)obj).array);
    }

    @Override
    public int hashCode() {
        return this.array.hashCode();
    }

    public String toString() {
        return "JsonListType{array=" + String.valueOf(this.array) + ", compressed=" + this.compressed + "}";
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
    public void remove(int index) {
        this.array.remove(index);
    }

    @Override
    public Object getGeneric(int index) {
        return Types.JSON.baseToGeneric(this.array.get(index));
    }

    @Override
    public Number getNumber(int index) {
        JsonElement element = this.array.get(index);
        if (element instanceof JsonPrimitive) {
            JsonPrimitive primitive = (JsonPrimitive)element;
            if (primitive.isNumber()) {
                return primitive.getAsNumber();
            }
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean() ? Byte.valueOf((byte)1) : Byte.valueOf((byte)0);
            }
            if (this.compressed && primitive.isString()) {
                try {
                    return Integer.parseInt(primitive.getAsString());
                }
                catch (NumberFormatException ex) {
                    return null;
                }
            }
        }
        return null;
    }

    @Override
    public Number getNumber(int index, Number dfl) {
        Number ret = this.getNumber(index);
        return ret == null ? (Number)dfl : (Number)ret;
    }

    @Override
    public byte getByte(int index) {
        Number number = this.getNumber(index);
        return number == null ? (byte)0 : number.byteValue();
    }

    @Override
    public byte getByte(int index, byte dfl) {
        Number number = this.getNumber(index);
        return number == null ? dfl : number.byteValue();
    }

    @Override
    public void setByte(int index, byte to) {
        this.array.set(index, new JsonPrimitive(to));
    }

    @Override
    public short getShort(int index) {
        Number number = this.getNumber(index);
        return number == null ? (short)0 : number.shortValue();
    }

    @Override
    public short getShort(int index, short dfl) {
        Number number = this.getNumber(index);
        return number == null ? dfl : number.shortValue();
    }

    @Override
    public void setShort(int index, short to) {
        this.array.set(index, new JsonPrimitive(to));
    }

    @Override
    public int getInt(int index) {
        Number number = this.getNumber(index);
        return number == null ? 0 : number.intValue();
    }

    @Override
    public int getInt(int index, int dfl) {
        Number number = this.getNumber(index);
        return number == null ? dfl : number.intValue();
    }

    @Override
    public void setInt(int index, int to) {
        this.array.set(index, new JsonPrimitive(to));
    }

    @Override
    public long getLong(int index) {
        Number number = this.getNumber(index);
        return number == null ? 0L : number.longValue();
    }

    @Override
    public long getLong(int index, long dfl) {
        Number number = this.getNumber(index);
        return number == null ? dfl : number.longValue();
    }

    @Override
    public void setLong(int index, long to) {
        this.array.set(index, new JsonPrimitive(to));
    }

    @Override
    public float getFloat(int index) {
        Number number = this.getNumber(index);
        return number == null ? 0.0f : number.floatValue();
    }

    @Override
    public float getFloat(int index, float dfl) {
        Number number = this.getNumber(index);
        return number == null ? dfl : number.floatValue();
    }

    @Override
    public void setFloat(int index, float to) {
        this.array.set(index, new JsonPrimitive(Float.valueOf(to)));
    }

    @Override
    public double getDouble(int index) {
        Number number = this.getNumber(index);
        return number == null ? 0.0 : number.doubleValue();
    }

    @Override
    public double getDouble(int index, double dfl) {
        Number number = this.getNumber(index);
        return number == null ? dfl : number.doubleValue();
    }

    @Override
    public void setDouble(int index, double to) {
        this.array.set(index, new JsonPrimitive(to));
    }

    @Override
    public byte[] getBytes(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte[] getBytes(int index, byte[] dfl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setBytes(int index, byte[] to) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short[] getShorts(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short[] getShorts(int index, short[] dfl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setShorts(int index, short[] to) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int[] getInts(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int[] getInts(int index, int[] dfl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setInts(int index, int[] to) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long[] getLongs(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long[] getLongs(int index, long[] dfl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLongs(int index, long[] to) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ListType getList(int index) {
        JsonElement element = this.array.get(index);
        if (element instanceof JsonArray) {
            return new JsonListType((JsonArray)element, this.compressed);
        }
        return null;
    }

    @Override
    public ListType getList(int index, ListType dfl) {
        ListType ret = this.getList(index);
        return ret == null ? dfl : ret;
    }

    @Override
    public void setList(int index, ListType list) {
        this.array.set(index, ((JsonListType)list).array);
    }

    @Override
    public MapType getMap(int index) {
        JsonElement element = this.array.get(index);
        if (element instanceof JsonObject) {
            return new JsonMapType((JsonObject)element, this.compressed);
        }
        return null;
    }

    @Override
    public MapType getMap(int index, MapType dfl) {
        MapType ret = this.getMap(index);
        return ret == null ? dfl : ret;
    }

    @Override
    public void setMap(int index, MapType to) {
        this.array.set(index, ((JsonMapType)to).map);
    }

    @Override
    public String getString(int index) {
        JsonPrimitive primitive;
        JsonElement element = this.array.get(index);
        if (element instanceof JsonPrimitive && ((primitive = (JsonPrimitive)element).isString() || this.compressed && primitive.isNumber())) {
            return primitive.getAsString();
        }
        return null;
    }

    @Override
    public String getString(int index, String dfl) {
        String ret = this.getString(index);
        return ret == null ? dfl : ret;
    }

    @Override
    public void setString(int index, String to) {
        this.array.set(index, new JsonPrimitive(to));
    }

    @Override
    public void addByte(byte b) {
        this.array.add(b);
    }

    @Override
    public void addByte(int index, byte b) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addShort(short s) {
        this.array.add(s);
    }

    @Override
    public void addShort(int index, short s) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addInt(int i) {
        this.array.add(i);
    }

    @Override
    public void addInt(int index, int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLong(long l) {
        this.array.add(l);
    }

    @Override
    public void addLong(int index, long l) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addFloat(float f) {
        this.array.add(Float.valueOf(f));
    }

    @Override
    public void addFloat(int index, float f) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addDouble(double d) {
        this.array.add(d);
    }

    @Override
    public void addDouble(int index, double d) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addByteArray(byte[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addByteArray(int index, byte[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addShortArray(short[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addShortArray(int index, short[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addIntArray(int[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addIntArray(int index, int[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLongArray(long[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLongArray(int index, long[] arr) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addList(ListType list) {
        this.array.add(((JsonListType)list).array);
    }

    @Override
    public void addList(int index, ListType list) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addMap(MapType map) {
        this.array.add(((JsonMapType)map).map);
    }

    @Override
    public void addMap(int index, MapType map) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addString(String string) {
        this.array.add(string);
    }

    @Override
    public void addString(int index, String string) {
        throw new UnsupportedOperationException();
    }
}

