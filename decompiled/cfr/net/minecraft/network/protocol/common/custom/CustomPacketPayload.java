/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.common.custom;

import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamMemberEncoder;
import net.minecraft.resources.Identifier;

public interface CustomPacketPayload {
    public Type<? extends CustomPacketPayload> type();

    public static <B extends ByteBuf, T extends CustomPacketPayload> StreamCodec<B, T> codec(StreamMemberEncoder<B, T> encoder, StreamDecoder<B, T> decoder) {
        return StreamCodec.ofMember(encoder, decoder);
    }

    public static <T extends CustomPacketPayload> Type<T> createType(String id) {
        return new Type(Identifier.withDefaultNamespace(id));
    }

    public static <B extends FriendlyByteBuf> StreamCodec<B, CustomPacketPayload> codec(final FallbackProvider<B> fallbackProvider, List<TypeAndCodec<? super B, ?>> typeAndCodecs) {
        final Map<Identifier, StreamCodec> map = typeAndCodecs.stream().collect(Collectors.toUnmodifiableMap(typeAndCodec -> typeAndCodec.type().id(), TypeAndCodec::codec));
        return new StreamCodec<B, CustomPacketPayload>(){
            private static transient /* synthetic */ String QyOofxZRja = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private StreamCodec<? super B, ? extends CustomPacketPayload> findCodec(Identifier typeId) {
                StreamCodec streamCodec = (StreamCodec)map.get(typeId);
                return streamCodec != null ? streamCodec : fallbackProvider.create(typeId);
            }

            private <T extends CustomPacketPayload> void writeCap(B buffer, Type<T> type, CustomPacketPayload payload) {
                ((FriendlyByteBuf)buffer).writeIdentifier(type.id());
                StreamCodec streamCodec = this.findCodec(type.id);
                streamCodec.encode(buffer, payload);
            }

            @Override
            public void encode(B buffer, CustomPacketPayload value) {
                this.writeCap(buffer, value.type(), value);
            }

            @Override
            public CustomPacketPayload decode(B buffer) {
                Identifier identifier = ((FriendlyByteBuf)buffer).readIdentifier();
                return (CustomPacketPayload)this.findCodec(identifier).decode(buffer);
            }
        };
    }

    public record Type<T extends CustomPacketPayload>(Identifier id) {
        private static transient /* synthetic */ String GhUPPfzImK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public static interface FallbackProvider<B extends FriendlyByteBuf> {
        public StreamCodec<B, ? extends CustomPacketPayload> create(Identifier var1);
    }

    public record TypeAndCodec<B extends FriendlyByteBuf, T extends CustomPacketPayload>(Type<T> type, StreamCodec<B, T> codec) {
        private static transient /* synthetic */ String ryavlFHVIy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

