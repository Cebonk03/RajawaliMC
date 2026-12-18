// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

record DiscardedPayload(Identifier id, byte[] data) implements CustomPacketPayload {
    public static <T extends FriendlyByteBuf> StreamCodec<T, DiscardedPayload> codec(final Identifier id, final int maxSize) {
        return CustomPacketPayload.codec((value, output) -> output.writeBytes(value.data), buffer -> {
            final int i = buffer.readableBytes();
            if (i >= 0 && i <= maxSize) {
                final byte[] data = new byte[i];
                buffer.readBytes(data);
                return new DiscardedPayload(id, data);
            }
            else {
                throw new IllegalArgumentException("Payload may not be larger than " + maxSize + " bytes");
            }
        });
    }
    
    @Override
    public Type<DiscardedPayload> type() {
        return new Type<DiscardedPayload>(this.id);
    }
}
