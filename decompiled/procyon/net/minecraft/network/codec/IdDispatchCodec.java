// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.codec;

import java.util.Iterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.VarInt;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.List;
import java.util.function.Function;
import io.netty.buffer.ByteBuf;

public class IdDispatchCodec<B extends ByteBuf, V, T> implements StreamCodec<B, V>
{
    private static final int UNKNOWN_TYPE = -1;
    private final Function<V, ? extends T> typeGetter;
    private final List<Entry<B, V, T>> byId;
    private final Object2IntMap<T> toId;
    
    IdDispatchCodec(final Function<V, ? extends T> typeGetter, final List<Entry<B, V, T>> byId, final Object2IntMap<T> toId) {
        this.typeGetter = typeGetter;
        this.byId = byId;
        this.toId = toId;
    }
    
    @Override
    public V decode(final B buffer) {
        final int i = VarInt.read(buffer);
        if (i >= 0 && i < this.byId.size()) {
            final Entry<B, V, T> entry = this.byId.get(i);
            try {
                return (V)entry.serializer.decode(buffer);
            }
            catch (final Exception var5) {
                if (var5 instanceof DontDecorateException) {
                    throw var5;
                }
                throw new DecoderException("Failed to decode packet '" + String.valueOf(entry.type), (Throwable)var5);
            }
        }
        throw new DecoderException("Received unknown packet id " + i);
    }
    
    @Override
    public void encode(final B buffer, final V value) {
        final T object = (T)this.typeGetter.apply(value);
        final int orDefault = this.toId.getOrDefault(object, -1);
        if (orDefault == -1) {
            throw new EncoderException("Sending unknown packet '" + String.valueOf(object));
        }
        VarInt.write(buffer, orDefault);
        final Entry<B, V, T> entry = this.byId.get(orDefault);
        try {
            final StreamCodec<? super B, V> streamCodec = (StreamCodec<? super B, V>)entry.serializer;
            streamCodec.encode(buffer, value);
        }
        catch (final Exception var7) {
            if (var7 instanceof DontDecorateException) {
                throw var7;
            }
            throw new EncoderException("Failed to encode packet '" + String.valueOf(object), (Throwable)var7);
        }
    }
    
    public static <B extends ByteBuf, V, T> Builder<B, V, T> builder(final Function<V, ? extends T> typeGetter) {
        return new Builder<B, V, T>(typeGetter);
    }
    
    public static class Builder<B extends ByteBuf, V, T>
    {
        private final List<Entry<B, V, T>> entries;
        private final Function<V, ? extends T> typeGetter;
        
        Builder(final Function<V, ? extends T> typeGetter) {
            this.entries = new ArrayList<Entry<B, V, T>>();
            this.typeGetter = typeGetter;
        }
        
        public Builder<B, V, T> add(final T type, final StreamCodec<? super B, ? extends V> serializer) {
            this.entries.add(new Entry<B, V, T>(serializer, type));
            return this;
        }
        
        public IdDispatchCodec<B, V, T> build() {
            final Object2IntOpenHashMap<T> map = new Object2IntOpenHashMap<T>();
            map.defaultReturnValue(-2);
            for (final Entry<B, V, T> entry : this.entries) {
                final int size = map.size();
                final int i = map.putIfAbsent(entry.type, size);
                if (i != -2) {
                    throw new IllegalStateException("Duplicate registration for type " + String.valueOf(entry.type));
                }
            }
            return new IdDispatchCodec<B, V, T>(this.typeGetter, List.copyOf((Collection<? extends Entry<B, V, T>>)this.entries), map);
        }
    }
    
    record Entry<B, V, T>(StreamCodec<? super B, ? extends V> serializer, T type) {}
    
    public interface DontDecorateException
    {
    }
}
