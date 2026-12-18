// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.eventlog;

import java.nio.channels.ReadableByteChannel;
import java.io.Writer;
import java.nio.channels.WritableByteChannel;
import java.nio.channels.Channels;
import java.nio.charset.StandardCharsets;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import java.io.IOException;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.nio.channels.FileChannel;
import com.mojang.serialization.Codec;
import com.google.gson.Gson;
import java.io.Closeable;

public class JsonEventLog<T> implements Closeable
{
    private static final Gson GSON;
    private final Codec<T> codec;
    final FileChannel channel;
    private final AtomicInteger referenceCount;
    
    public JsonEventLog(final Codec<T> codec, final FileChannel channel) {
        this.referenceCount = new AtomicInteger(1);
        this.codec = codec;
        this.channel = channel;
    }
    
    public static <T> JsonEventLog<T> open(final Codec<T> codec, final Path path) throws IOException {
        final FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.WRITE, StandardOpenOption.READ, StandardOpenOption.CREATE);
        return new JsonEventLog<T>(codec, fileChannel);
    }
    
    public void write(final T data) throws IOException {
        final JsonElement jsonElement = this.codec.encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, data).getOrThrow(IOException::new);
        this.channel.position(this.channel.size());
        final Writer writer = Channels.newWriter(this.channel, StandardCharsets.UTF_8);
        JsonEventLog.GSON.toJson(jsonElement, JsonEventLog.GSON.newJsonWriter(writer));
        writer.write(10);
        writer.flush();
    }
    
    public JsonEventLogReader<T> openReader() throws IOException {
        if (this.referenceCount.get() <= 0) {
            throw new IOException("Event log has already been closed");
        }
        this.referenceCount.incrementAndGet();
        final JsonEventLogReader<T> jsonEventLogReader = JsonEventLogReader.create(this.codec, Channels.newReader(this.channel, StandardCharsets.UTF_8));
        return new JsonEventLogReader<T>() {
            private volatile long position;
            
            @Override
            public T next() throws IOException {
                Object var1;
                try {
                    JsonEventLog.this.channel.position(this.position);
                    var1 = jsonEventLogReader.next();
                }
                finally {
                    this.position = JsonEventLog.this.channel.position();
                }
                return (T)var1;
            }
            
            @Override
            public void close() throws IOException {
                JsonEventLog.this.releaseReference();
            }
        };
    }
    
    @Override
    public void close() throws IOException {
        this.releaseReference();
    }
    
    void releaseReference() throws IOException {
        if (this.referenceCount.decrementAndGet() <= 0) {
            this.channel.close();
        }
    }
    
    static {
        GSON = new Gson();
    }
}
