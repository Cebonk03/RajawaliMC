// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.io.StringReader;
import java.io.IOException;
import com.google.gson.JsonIOException;
import com.google.gson.stream.MalformedJsonException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonToken;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.JsonElement;
import java.io.Reader;

public class StrictJsonParser
{
    public static JsonElement parse(final Reader reader) throws JsonIOException, JsonSyntaxException {
        try {
            final JsonReader jsonReader = new JsonReader(reader);
            jsonReader.setStrictness(Strictness.STRICT);
            final JsonElement jsonElement = JsonParser.parseReader(jsonReader);
            if (!jsonElement.isJsonNull() && jsonReader.peek() != JsonToken.END_DOCUMENT) {
                throw new JsonSyntaxException("Did not consume the entire document.");
            }
            return jsonElement;
        }
        catch (final NumberFormatException | MalformedJsonException var3) {
            throw new JsonSyntaxException(var3);
        }
        catch (final IOException var4) {
            throw new JsonIOException(var4);
        }
    }
    
    public static JsonElement parse(final String json) throws JsonSyntaxException {
        return parse(new StringReader(json));
    }
}
