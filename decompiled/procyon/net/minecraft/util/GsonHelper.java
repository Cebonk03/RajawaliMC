// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.google.gson.GsonBuilder;
import java.io.UncheckedIOException;
import com.google.gson.internal.Streams;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Collection;
import java.util.Comparator;
import java.io.Writer;
import com.google.gson.stream.JsonWriter;
import java.io.StringWriter;
import java.io.StringReader;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import java.io.Reader;
import com.google.gson.JsonPrimitive;
import org.apache.commons.lang3.StringUtils;
import java.lang.reflect.Type;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonArray;
import java.math.BigInteger;
import java.math.BigDecimal;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.Contract;
import com.google.gson.JsonSyntaxException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Gson;

public class GsonHelper
{
    private static final Gson GSON;
    
    public static boolean isStringValue(final JsonObject json, final String memberName) {
        return isValidPrimitive(json, memberName) && json.getAsJsonPrimitive(memberName).isString();
    }
    
    public static boolean isStringValue(final JsonElement json) {
        return json.isJsonPrimitive() && json.getAsJsonPrimitive().isString();
    }
    
    public static boolean isNumberValue(final JsonObject json, final String memberName) {
        return isValidPrimitive(json, memberName) && json.getAsJsonPrimitive(memberName).isNumber();
    }
    
    public static boolean isNumberValue(final JsonElement json) {
        return json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber();
    }
    
    public static boolean isBooleanValue(final JsonObject json, final String memberName) {
        return isValidPrimitive(json, memberName) && json.getAsJsonPrimitive(memberName).isBoolean();
    }
    
    public static boolean isBooleanValue(final JsonElement json) {
        return json.isJsonPrimitive() && json.getAsJsonPrimitive().isBoolean();
    }
    
    public static boolean isArrayNode(final JsonObject json, final String memberName) {
        return isValidNode(json, memberName) && json.get(memberName).isJsonArray();
    }
    
    public static boolean isObjectNode(final JsonObject json, final String memberName) {
        return isValidNode(json, memberName) && json.get(memberName).isJsonObject();
    }
    
    public static boolean isValidPrimitive(final JsonObject json, final String memberName) {
        return isValidNode(json, memberName) && json.get(memberName).isJsonPrimitive();
    }
    
    public static boolean isValidNode(final JsonObject json, final String memberName) {
        return json != null && json.get(memberName) != null;
    }
    
    public static JsonElement getNonNull(final JsonObject json, final String memberName) {
        final JsonElement jsonElement = json.get(memberName);
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            return jsonElement;
        }
        throw new JsonSyntaxException("Missing field " + memberName);
    }
    
    public static String convertToString(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive()) {
            return json.getAsString();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a string, was " + getType(json));
    }
    
    public static String getAsString(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToString(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a string");
    }
    
    @Contract("_,_,!null->!null;_,_,null->_")
    public static String getAsString(final JsonObject json, final String memberName, final String fallback) {
        return json.has(memberName) ? convertToString(json.get(memberName), memberName) : fallback;
    }
    
    public static Holder<Item> convertToItem(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive()) {
            final String asString = json.getAsString();
            return (Holder)BuiltInRegistries.ITEM.get(Identifier.parse(asString)).orElseThrow(() -> new JsonSyntaxException("Expected " + memberName + " to be an item, was unknown string '" + asString));
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be an item, was " + getType(json));
    }
    
    public static Holder<Item> getAsItem(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToItem(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find an item");
    }
    
    @Contract("_,_,!null->!null;_,_,null->_")
    public static Holder<Item> getAsItem(final JsonObject json, final String memberName, final Holder<Item> fallback) {
        return json.has(memberName) ? convertToItem(json.get(memberName), memberName) : fallback;
    }
    
    public static boolean convertToBoolean(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive()) {
            return json.getAsBoolean();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Boolean, was " + getType(json));
    }
    
    public static boolean getAsBoolean(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToBoolean(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Boolean");
    }
    
    public static boolean getAsBoolean(final JsonObject json, final String memberName, final boolean fallback) {
        return json.has(memberName) ? convertToBoolean(json.get(memberName), memberName) : fallback;
    }
    
    public static double convertToDouble(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsDouble();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Double, was " + getType(json));
    }
    
    public static double getAsDouble(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToDouble(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Double");
    }
    
    public static double getAsDouble(final JsonObject json, final String memberName, final double fallback) {
        return json.has(memberName) ? convertToDouble(json.get(memberName), memberName) : fallback;
    }
    
    public static float convertToFloat(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsFloat();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Float, was " + getType(json));
    }
    
    public static float getAsFloat(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToFloat(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Float");
    }
    
    public static float getAsFloat(final JsonObject json, final String memberName, final float fallback) {
        return json.has(memberName) ? convertToFloat(json.get(memberName), memberName) : fallback;
    }
    
    public static long convertToLong(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsLong();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Long, was " + getType(json));
    }
    
    public static long getAsLong(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToLong(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Long");
    }
    
    public static long getAsLong(final JsonObject json, final String memberName, final long fallback) {
        return json.has(memberName) ? convertToLong(json.get(memberName), memberName) : fallback;
    }
    
    public static int convertToInt(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsInt();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Int, was " + getType(json));
    }
    
    public static int getAsInt(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToInt(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Int");
    }
    
    public static int getAsInt(final JsonObject json, final String memberName, final int fallback) {
        return json.has(memberName) ? convertToInt(json.get(memberName), memberName) : fallback;
    }
    
    public static byte convertToByte(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsByte();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Byte, was " + getType(json));
    }
    
    public static byte getAsByte(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToByte(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Byte");
    }
    
    public static byte getAsByte(final JsonObject json, final String memberName, final byte fallback) {
        return json.has(memberName) ? convertToByte(json.get(memberName), memberName) : fallback;
    }
    
    public static char convertToCharacter(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsCharacter();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Character, was " + getType(json));
    }
    
    public static char getAsCharacter(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToCharacter(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Character");
    }
    
    public static char getAsCharacter(final JsonObject json, final String memberName, final char fallback) {
        return json.has(memberName) ? convertToCharacter(json.get(memberName), memberName) : fallback;
    }
    
    public static BigDecimal convertToBigDecimal(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsBigDecimal();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a BigDecimal, was " + getType(json));
    }
    
    public static BigDecimal getAsBigDecimal(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToBigDecimal(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a BigDecimal");
    }
    
    public static BigDecimal getAsBigDecimal(final JsonObject json, final String memberName, final BigDecimal fallback) {
        return json.has(memberName) ? convertToBigDecimal(json.get(memberName), memberName) : fallback;
    }
    
    public static BigInteger convertToBigInteger(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsBigInteger();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a BigInteger, was " + getType(json));
    }
    
    public static BigInteger getAsBigInteger(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToBigInteger(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a BigInteger");
    }
    
    public static BigInteger getAsBigInteger(final JsonObject json, final String memberName, final BigInteger fallback) {
        return json.has(memberName) ? convertToBigInteger(json.get(memberName), memberName) : fallback;
    }
    
    public static short convertToShort(final JsonElement json, final String memberName) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
            return json.getAsShort();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a Short, was " + getType(json));
    }
    
    public static short getAsShort(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToShort(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a Short");
    }
    
    public static short getAsShort(final JsonObject json, final String memberName, final short fallback) {
        return json.has(memberName) ? convertToShort(json.get(memberName), memberName) : fallback;
    }
    
    public static JsonObject convertToJsonObject(final JsonElement json, final String memberName) {
        if (json.isJsonObject()) {
            return json.getAsJsonObject();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a JsonObject, was " + getType(json));
    }
    
    public static JsonObject getAsJsonObject(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToJsonObject(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a JsonObject");
    }
    
    @Contract("_,_,!null->!null;_,_,null->_")
    public static JsonObject getAsJsonObject(final JsonObject json, final String memberName, final JsonObject fallback) {
        return json.has(memberName) ? convertToJsonObject(json.get(memberName), memberName) : fallback;
    }
    
    public static JsonArray convertToJsonArray(final JsonElement json, final String memberName) {
        if (json.isJsonArray()) {
            return json.getAsJsonArray();
        }
        throw new JsonSyntaxException("Expected " + memberName + " to be a JsonArray, was " + getType(json));
    }
    
    public static JsonArray getAsJsonArray(final JsonObject json, final String memberName) {
        if (json.has(memberName)) {
            return convertToJsonArray(json.get(memberName), memberName);
        }
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a JsonArray");
    }
    
    @Contract("_,_,!null->!null;_,_,null->_")
    public static JsonArray getAsJsonArray(final JsonObject json, final String memberName, final JsonArray fallback) {
        return json.has(memberName) ? convertToJsonArray(json.get(memberName), memberName) : fallback;
    }
    
    public static <T> T convertToObject(final JsonElement json, final String memberName, final JsonDeserializationContext context, final Class<? extends T> adapter) {
        if (json != null) {
            return context.deserialize(json, adapter);
        }
        throw new JsonSyntaxException("Missing " + memberName);
    }
    
    public static <T> T getAsObject(final JsonObject json, final String memberName, final JsonDeserializationContext context, final Class<? extends T> adapter) {
        if (json.has(memberName)) {
            return convertToObject(json.get(memberName), memberName, context, adapter);
        }
        throw new JsonSyntaxException("Missing " + memberName);
    }
    
    @Contract("_,_,!null,_,_->!null;_,_,null,_,_->_")
    public static <T> T getAsObject(final JsonObject json, final String memberName, final T fallback, final JsonDeserializationContext context, final Class<? extends T> adapter) {
        return json.has(memberName) ? convertToObject(json.get(memberName), memberName, context, adapter) : fallback;
    }
    
    public static String getType(final JsonElement json) {
        final String string = StringUtils.abbreviateMiddle(String.valueOf(json), "...", 10);
        if (json == null) {
            return "null (missing)";
        }
        if (json.isJsonNull()) {
            return "null (json)";
        }
        if (json.isJsonArray()) {
            return "an array (" + string;
        }
        if (json.isJsonObject()) {
            return "an object (" + string;
        }
        if (json.isJsonPrimitive()) {
            final JsonPrimitive asJsonPrimitive = json.getAsJsonPrimitive();
            if (asJsonPrimitive.isNumber()) {
                return "a number (" + string;
            }
            if (asJsonPrimitive.isBoolean()) {
                return "a boolean (" + string;
            }
        }
        return string;
    }
    
    public static <T> T fromJson(final Gson gson, final Reader reader, final Class<T> adapter) {
        try {
            final JsonReader jsonReader = new JsonReader(reader);
            jsonReader.setStrictness(Strictness.STRICT);
            final T object = gson.getAdapter(adapter).read(jsonReader);
            if (object == null) {
                throw new JsonParseException("JSON data was null or empty");
            }
            return object;
        }
        catch (final IOException var5) {
            throw new JsonParseException(var5);
        }
    }
    
    public static <T> T fromNullableJson(final Gson gson, final Reader reader, final TypeToken<T> token) {
        try {
            final JsonReader jsonReader = new JsonReader(reader);
            jsonReader.setStrictness(Strictness.STRICT);
            return gson.getAdapter(token).read(jsonReader);
        }
        catch (final IOException var4) {
            throw new JsonParseException(var4);
        }
    }
    
    public static <T> T fromJson(final Gson gson, final Reader reader, final TypeToken<T> type) {
        final T object = (T)fromNullableJson(gson, reader, (TypeToken<Object>)type);
        if (object == null) {
            throw new JsonParseException("JSON data was null or empty");
        }
        return object;
    }
    
    public static <T> T fromNullableJson(final Gson gson, final String json, final TypeToken<T> type) {
        return fromNullableJson(gson, new StringReader(json), type);
    }
    
    public static <T> T fromJson(final Gson gson, final String json, final Class<T> adapter) {
        return fromJson(gson, new StringReader(json), adapter);
    }
    
    public static JsonObject parse(final String json) {
        return parse(new StringReader(json));
    }
    
    public static JsonObject parse(final Reader reader) {
        return fromJson(GsonHelper.GSON, reader, JsonObject.class);
    }
    
    public static JsonArray parseArray(final String string) {
        return parseArray(new StringReader(string));
    }
    
    public static JsonArray parseArray(final Reader reader) {
        return fromJson(GsonHelper.GSON, reader, JsonArray.class);
    }
    
    public static String toStableString(final JsonElement json) {
        final StringWriter stringWriter = new StringWriter();
        final JsonWriter jsonWriter = new JsonWriter(stringWriter);
        try {
            writeValue(jsonWriter, json, Comparator.naturalOrder());
        }
        catch (final IOException var4) {
            throw new AssertionError((Object)var4);
        }
        return stringWriter.toString();
    }
    
    public static void writeValue(final JsonWriter writer, final JsonElement jsonElement, final Comparator<String> sorter) throws IOException {
        if (jsonElement == null || jsonElement.isJsonNull()) {
            writer.nullValue();
        }
        else if (jsonElement.isJsonPrimitive()) {
            final JsonPrimitive asJsonPrimitive = jsonElement.getAsJsonPrimitive();
            if (asJsonPrimitive.isNumber()) {
                writer.value(asJsonPrimitive.getAsNumber());
            }
            else if (asJsonPrimitive.isBoolean()) {
                writer.value(asJsonPrimitive.getAsBoolean());
            }
            else {
                writer.value(asJsonPrimitive.getAsString());
            }
        }
        else if (jsonElement.isJsonArray()) {
            writer.beginArray();
            for (final JsonElement jsonElement2 : jsonElement.getAsJsonArray()) {
                writeValue(writer, jsonElement2, sorter);
            }
            writer.endArray();
        }
        else {
            if (!jsonElement.isJsonObject()) {
                throw new IllegalArgumentException("Couldn't write " + String.valueOf(jsonElement.getClass()));
            }
            writer.beginObject();
            for (final Map.Entry<String, JsonElement> entry : sortByKeyIfNeeded(jsonElement.getAsJsonObject().entrySet(), sorter)) {
                writer.name(entry.getKey());
                writeValue(writer, entry.getValue(), sorter);
            }
            writer.endObject();
        }
    }
    
    private static Collection<Map.Entry<String, JsonElement>> sortByKeyIfNeeded(final Collection<Map.Entry<String, JsonElement>> entries, final Comparator<String> sorter) {
        if (sorter == null) {
            return entries;
        }
        final List<Map.Entry<String, JsonElement>> list = new ArrayList<Map.Entry<String, JsonElement>>(entries);
        list.sort((Comparator<? super Map.Entry<String, JsonElement>>)Map.Entry.comparingByKey((Comparator<? super Object>)sorter));
        return list;
    }
    
    public static boolean encodesLongerThan(final JsonElement element, final int maxLength) {
        try {
            Streams.write(element, new JsonWriter(Streams.writerForAppendable(new CountedAppendable(maxLength))));
            return false;
        }
        catch (final IllegalStateException var3) {
            return true;
        }
        catch (final IOException var4) {
            throw new UncheckedIOException(var4);
        }
    }
    
    static {
        GSON = new GsonBuilder().create();
    }
    
    static class CountedAppendable implements Appendable
    {
        private int totalCount;
        private final int limit;
        
        public CountedAppendable(final int limit) {
            this.limit = limit;
        }
        
        private Appendable accountChars(final int count) {
            this.totalCount += count;
            if (this.totalCount > this.limit) {
                throw new IllegalStateException("Character count over limit: " + this.totalCount + " > " + this.limit);
            }
            return this;
        }
        
        @Override
        public Appendable append(final CharSequence sequence) {
            return this.accountChars(sequence.length());
        }
        
        @Override
        public Appendable append(final CharSequence sequence, final int start, final int end) {
            return this.accountChars(end - start);
        }
        
        @Override
        public Appendable append(final char character) {
            return this.accountChars(1);
        }
    }
}
