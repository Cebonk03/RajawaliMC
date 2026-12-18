// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.eventlog;

import com.google.gson.JsonElement;
import java.io.EOFException;
import com.google.gson.JsonParseException;
import java.util.function.Function;
import java.io.IOException;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import java.io.Reader;
import com.mojang.serialization.Codec;
import java.io.Closeable;

public interface JsonEventLogReader<T> extends Closeable
{
    default <T> JsonEventLogReader<T> create(final Codec<T> codec, final Reader reader) {
        final JsonReader jsonReader = new JsonReader(reader);
        jsonReader.setStrictness(Strictness.LENIENT);
        return new JsonEventLogReader<T>() {
            @Override
            public T next() throws IOException {
                try {
                    if (!jsonReader.hasNext()) {
                        return null;
                    }
                    final JsonElement jsonElement = JsonParser.parseReader(jsonReader);
                    return (T)codec.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(IOException::new);
                }
                catch (final JsonParseException var2) {
                    throw new IOException(var2);
                }
                catch (final EOFException var3) {
                    return null;
                }
            }
            
            @Override
            public void close() throws IOException {
                jsonReader.close();
            }
        };
    }
    
    T next() throws IOException;
}
