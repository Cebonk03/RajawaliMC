// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import net.minecraft.network.codec.StreamCodec;
import java.util.function.Function;
import net.minecraft.network.codec.IdDispatchCodec;
import net.minecraft.network.PacketListener;
import io.netty.buffer.ByteBuf;

public class ProtocolCodecBuilder<B extends ByteBuf, L extends PacketListener>
{
    private final IdDispatchCodec.Builder<B, Packet<? super L>, PacketType<? extends Packet<? super L>>> dispatchBuilder;
    private final PacketFlow flow;
    
    public ProtocolCodecBuilder(final PacketFlow flow) {
        this.dispatchBuilder = IdDispatchCodec.builder((Function<Packet<? super L>, ? extends PacketType<? extends Packet<? super L>>>)Packet::type);
        this.flow = flow;
    }
    
    public <T extends Packet<? super L>> ProtocolCodecBuilder<B, L> add(final PacketType<T> packetType, final StreamCodec<? super B, T> codec) {
        if (packetType.flow() != this.flow) {
            throw new IllegalArgumentException("Invalid packet flow for packet " + String.valueOf(packetType) + ", expected " + this.flow.name());
        }
        this.dispatchBuilder.add(packetType, codec);
        return this;
    }
    
    public StreamCodec<B, Packet<? super L>> build() {
        return this.dispatchBuilder.build();
    }
}
