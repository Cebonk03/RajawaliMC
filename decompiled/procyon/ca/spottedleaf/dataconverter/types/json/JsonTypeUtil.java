// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types.json;

import java.util.Iterator;
import java.util.Map;
import java.math.BigDecimal;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonNull;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.CopyHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ListType;
import com.google.gson.JsonElement;
import ca.spottedleaf.dataconverter.types.TypeUtil;

public final class JsonTypeUtil implements TypeUtil<JsonElement>
{
    private final boolean compressed;
    
    public JsonTypeUtil(final boolean compressed) {
        this.compressed = compressed;
    }
    
    public boolean isCompressed() {
        return this.compressed;
    }
    
    @Override
    public ListType createEmptyList() {
        return new JsonListType(this.compressed);
    }
    
    @Override
    public MapType createEmptyMap() {
        return new JsonMapType(this.compressed);
    }
    
    @Override
    public Object convertTo(final Object valueGeneric, final TypeUtil<?> to) {
        if (valueGeneric == null || valueGeneric instanceof String || valueGeneric instanceof Boolean) {
            return valueGeneric;
        }
        if (valueGeneric instanceof final Number number) {
            if (CopyHelper.sanitizeNumber(number) == null) {
                throw new IllegalStateException("Unknown type: " + String.valueOf(number));
            }
            return number;
        }
        else {
            if (valueGeneric instanceof final JsonListType listType) {
                return convertJson(to, listType.array, this.compressed);
            }
            if (valueGeneric instanceof final JsonMapType mapType) {
                return convertJson(to, mapType.map, this.compressed);
            }
            throw new IllegalStateException("Unknown type: " + String.valueOf(valueGeneric));
        }
    }
    
    @Override
    public Object convertFromBaseToGeneric(final JsonElement input, final TypeUtil<?> to) {
        return convertJsonToGeneric(to, input, this.compressed);
    }
    
    @Override
    public Object baseToGeneric(final JsonElement input) {
        if (input == null) {
            return null;
        }
        if (input instanceof final JsonObject jsonObject) {
            return new JsonMapType(jsonObject, this.compressed);
        }
        if (input instanceof final JsonArray array) {
            return new JsonListType(array, this.compressed);
        }
        if (input instanceof JsonNull) {
            return null;
        }
        final JsonPrimitive primitive = (JsonPrimitive)input;
        if (primitive.isBoolean()) {
            return primitive.getAsBoolean();
        }
        if (primitive.isNumber()) {
            final Number number = CopyHelper.sanitizeNumber(primitive.getAsNumber());
            return (number != null) ? number : convertBDToGeneric(primitive.getAsBigDecimal());
        }
        if (primitive.isString()) {
            return primitive.getAsString();
        }
        throw new IllegalStateException("Unrecognized type " + String.valueOf(input));
    }
    
    @Override
    public JsonElement genericToBase(final Object input) {
        if (input == null) {
            return JsonNull.INSTANCE;
        }
        if (input instanceof final JsonMapType mapType) {
            return mapType.map;
        }
        if (input instanceof final JsonListType listType) {
            return listType.array;
        }
        if (input instanceof final Boolean bool) {
            return new JsonPrimitive(bool);
        }
        if (input instanceof final Number number) {
            return new JsonPrimitive(number);
        }
        if (input instanceof final String string) {
            return new JsonPrimitive(string);
        }
        throw new IllegalStateException("Unrecognized type " + String.valueOf(input));
    }
    
    private static Number convertBDToGeneric(final BigDecimal input) {
        try {
            final long l = input.longValueExact();
            final byte b = (byte)l;
            final short s = (short)l;
            final int i = (int)l;
            if (b == l) {
                return b;
            }
            if (s == l) {
                return s;
            }
            if (i == l) {
                return i;
            }
            return l;
        }
        catch (final ArithmeticException ex) {
            final double d = input.doubleValue();
            final float f = (float)d;
            return (f == d) ? f : d;
        }
    }
    
    private static Object convertJsonToGeneric(final TypeUtil<?> to, final JsonElement element, final boolean compressed) {
        if (element == null) {
            return null;
        }
        if (element instanceof final JsonObject jsonObject) {
            return convertJson(to, jsonObject, compressed);
        }
        if (element instanceof final JsonArray array) {
            return convertJson(to, array, compressed);
        }
        if (element instanceof JsonNull) {
            return null;
        }
        final JsonPrimitive primitive = (JsonPrimitive)element;
        if (primitive.isBoolean()) {
            return primitive.getAsBoolean();
        }
        if (primitive.isNumber()) {
            final Number number = CopyHelper.sanitizeNumber(primitive.getAsNumber());
            return (number != null) ? number : convertBDToGeneric(primitive.getAsBigDecimal());
        }
        if (primitive.isString()) {
            return primitive.getAsString();
        }
        throw new IllegalStateException("Unrecognized type " + String.valueOf(element));
    }
    
    private static MapType convertJson(final TypeUtil<?> to, final JsonObject json, final boolean compressed) {
        final MapType ret = to.createEmptyMap();
        for (final Map.Entry<String, JsonElement> entry : json.entrySet()) {
            final Object obj = convertJsonToGeneric(to, entry.getValue(), compressed);
            if (obj == null) {
                continue;
            }
            ret.setGeneric(entry.getKey(), obj);
        }
        return ret;
    }
    
    private static ListType convertJson(final TypeUtil<?> to, final JsonArray json, final boolean compressed) {
        final ListType ret = to.createEmptyList();
        for (int i = 0, len = json.size(); i < len; ++i) {
            ret.addGeneric(convertJsonToGeneric(to, json.get(i), compressed));
        }
        return ret;
    }
}
