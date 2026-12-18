// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common.custom;

import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamMemberEncoder;

public interface CustomPacketPayload
{
    Type<? extends CustomPacketPayload> type();
    
    default <B extends ByteBuf, T extends CustomPacketPayload> StreamCodec<B, T> codec(final StreamMemberEncoder<B, T> encoder, final StreamDecoder<B, T> decoder) {
        return StreamCodec.ofMember(encoder, decoder);
    }
    
    default <T extends CustomPacketPayload> Type<T> createType(final String id) {
        return new Type<T>(Identifier.withDefaultNamespace(id));
    }
    
    default <B extends FriendlyByteBuf> StreamCodec<B, CustomPacketPayload> codec(final FallbackProvider<B> fallbackProvider, final List<TypeAndCodec<? super B, ?>> typeAndCodecs) {
        final Map<Identifier, StreamCodec<? super B, ? extends CustomPacketPayload>> map = typeAndCodecs.stream().collect(Collectors.toUnmodifiableMap(typeAndCodec -> typeAndCodec.type().id(), (Function<? super Object, ? extends StreamCodec<? super B, ? extends CustomPacketPayload>>)TypeAndCodec::codec));
        return new StreamCodec<B, CustomPacketPayload>() {
            private StreamCodec<? super B, ? extends CustomPacketPayload> findCodec(final Identifier typeId) {
                final StreamCodec<? super B, ? extends CustomPacketPayload> streamCodec = map.get(typeId);
                return (streamCodec != null) ? streamCodec : fallbackProvider.create(typeId);
            }
            
            private <T extends CustomPacketPayload> void writeCap(final B buffer, final Type<T> type, final CustomPacketPayload payload) {
                buffer.writeIdentifier(type.id());
                final StreamCodec<B, T> streamCodec = (StreamCodec<B, T>)this.findCodec(type.id);
                streamCodec.encode(buffer, (T)payload);
            }
            
            @Override
            public void encode(final B buffer, final CustomPacketPayload value) {
                this.writeCap(buffer, value.type(), value);
            }
            
            @Override
            public CustomPacketPayload decode(final B buffer) {
                final Identifier identifier = buffer.readIdentifier();
                return this.findCodec(identifier).decode(buffer);
            }
        };
    }
    
    record Type<T extends CustomPacketPayload>(Identifier id) {}
    
    record TypeAndCodec<B extends FriendlyByteBuf, T extends CustomPacketPayload>(Type<T> type, StreamCodec<B, T> codec) {}
    
    public interface FallbackProvider<B extends FriendlyByteBuf>
    {
        StreamCodec<B, ? extends CustomPacketPayload> create(final Identifier p0);
    }
}
