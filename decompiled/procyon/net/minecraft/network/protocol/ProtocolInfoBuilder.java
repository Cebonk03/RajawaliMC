// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import net.minecraft.network.ClientboundPacketListener;
import net.minecraft.network.ServerboundPacketListener;
import net.minecraft.util.Unit;
import java.util.function.Consumer;
import java.util.Collection;
import net.minecraft.network.ProtocolInfo.Details;
import net.minecraft.network.ProtocolInfo;
import java.util.Iterator;
import java.util.function.Function;
import net.minecraft.network.codec.StreamCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.ConnectionProtocol;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketListener;

public class ProtocolInfoBuilder<T extends PacketListener, B extends ByteBuf, C>
{
    final ConnectionProtocol protocol;
    final PacketFlow flow;
    private final List<CodecEntry<T, ?, B, C>> codecs;
    private BundlerInfo bundlerInfo;
    
    public ProtocolInfoBuilder(final ConnectionProtocol protocol, final PacketFlow flow) {
        this.codecs = new ArrayList<CodecEntry<T, ?, B, C>>();
        this.protocol = protocol;
        this.flow = flow;
    }
    
    public <P extends Packet<? super T>> ProtocolInfoBuilder<T, B, C> addPacket(final PacketType<P> type, final StreamCodec<? super B, P> serializer) {
        this.codecs.add(new CodecEntry<T, Object, B, C>((PacketType<Object>)type, (StreamCodec<? super B, Object>)serializer, null));
        return this;
    }
    
    public <P extends Packet<? super T>> ProtocolInfoBuilder<T, B, C> addPacket(final PacketType<P> type, final StreamCodec<? super B, P> serializer, final CodecModifier<B, P, C> modifier) {
        this.codecs.add(new CodecEntry<T, Object, B, C>((PacketType<Object>)type, (StreamCodec<? super B, Object>)serializer, (CodecModifier<B, Object, C>)modifier));
        return this;
    }
    
    public <P extends BundlePacket<? super T>, D extends BundleDelimiterPacket<? super T>> ProtocolInfoBuilder<T, B, C> withBundlePacket(final PacketType<P> type, final Function<Iterable<Packet<? super T>>, P> bundler, final D packet) {
        final StreamCodec<ByteBuf, D> streamCodec = StreamCodec.unit(packet);
        final PacketType<D> packetType = (PacketType<D>)packet.type();
        this.codecs.add(new CodecEntry<T, Object, B, C>((PacketType<Object>)packetType, (StreamCodec<? super B, Object>)streamCodec, null));
        this.bundlerInfo = BundlerInfo.createForPacket(type, (Function<Iterable<Packet<? super PacketListener>>, P>)bundler, (BundleDelimiterPacket<? super PacketListener>)packet);
        return this;
    }
    
    StreamCodec<ByteBuf, Packet<? super T>> buildPacketCodec(final Function<ByteBuf, B> bufferFactory, final List<CodecEntry<T, ?, B, C>> entries, final C context) {
        final ProtocolCodecBuilder<ByteBuf, T> protocolCodecBuilder = new ProtocolCodecBuilder<ByteBuf, T>(this.flow);
        for (final CodecEntry<T, ?, B, C> codecEntry : entries) {
            codecEntry.addToBuilder(protocolCodecBuilder, bufferFactory, context);
        }
        return protocolCodecBuilder.build();
    }
    
    private static ProtocolInfo.Details buildDetails(final ConnectionProtocol protocol, final PacketFlow flow, final List<? extends CodecEntry<?, ?, ?, ?>> entries) {
        return new ProtocolInfo.Details() {
            @Override
            public ConnectionProtocol id() {
                return protocol;
            }
            
            @Override
            public PacketFlow flow() {
                return flow;
            }
            
            @Override
            public void listPackets(final PacketVisitor visitor) {
                for (int i = 0; i < entries.size(); ++i) {
                    final CodecEntry<?, ?, ?, ?> codecEntry = entries.get(i);
                    visitor.accept(codecEntry.type, i);
                }
            }
        };
    }
    
    public SimpleUnboundProtocol<T, B> buildUnbound(final C context) {
        final List<CodecEntry<T, ?, B, C>> list = List.copyOf((Collection<? extends CodecEntry<T, ?, B, C>>)this.codecs);
        final BundlerInfo bundlerInfo = this.bundlerInfo;
        final ProtocolInfo.Details details = buildDetails(this.protocol, this.flow, list);
        return new SimpleUnboundProtocol<T, B>() {
            @Override
            public ProtocolInfo<T> bind(final Function<ByteBuf, B> bufferFactory) {
                return new Implementation<T>(ProtocolInfoBuilder.this.protocol, ProtocolInfoBuilder.this.flow, ProtocolInfoBuilder.this.buildPacketCodec(bufferFactory, list, context), bundlerInfo);
            }
            
            @Override
            public ProtocolInfo.Details details() {
                return details;
            }
        };
    }
    
    public UnboundProtocol<T, B, C> buildUnbound() {
        final List<CodecEntry<T, ?, B, C>> list = List.copyOf((Collection<? extends CodecEntry<T, ?, B, C>>)this.codecs);
        final BundlerInfo bundlerInfo = this.bundlerInfo;
        final ProtocolInfo.Details details = buildDetails(this.protocol, this.flow, list);
        return new UnboundProtocol<T, B, C>() {
            @Override
            public ProtocolInfo<T> bind(final Function<ByteBuf, B> bufferFactory, final C context) {
                return new Implementation<T>(ProtocolInfoBuilder.this.protocol, ProtocolInfoBuilder.this.flow, ProtocolInfoBuilder.this.buildPacketCodec(bufferFactory, list, context), bundlerInfo);
            }
            
            @Override
            public ProtocolInfo.Details details() {
                return details;
            }
        };
    }
    
    private static <L extends PacketListener, B extends ByteBuf> SimpleUnboundProtocol<L, B> protocol(final ConnectionProtocol protocol, final PacketFlow flow, final Consumer<ProtocolInfoBuilder<L, B, Unit>> packetAdder) {
        final ProtocolInfoBuilder<L, B, Unit> protocolInfoBuilder = new ProtocolInfoBuilder<L, B, Unit>(protocol, flow);
        packetAdder.accept(protocolInfoBuilder);
        return protocolInfoBuilder.buildUnbound(Unit.INSTANCE);
    }
    
    public static <T extends ServerboundPacketListener, B extends ByteBuf> SimpleUnboundProtocol<T, B> serverboundProtocol(final ConnectionProtocol protocol, final Consumer<ProtocolInfoBuilder<T, B, Unit>> packetAdder) {
        return protocol(protocol, PacketFlow.SERVERBOUND, packetAdder);
    }
    
    public static <T extends ClientboundPacketListener, B extends ByteBuf> SimpleUnboundProtocol<T, B> clientboundProtocol(final ConnectionProtocol protocol, final Consumer<ProtocolInfoBuilder<T, B, Unit>> packetAdder) {
        return protocol(protocol, PacketFlow.CLIENTBOUND, packetAdder);
    }
    
    private static <L extends PacketListener, B extends ByteBuf, C> UnboundProtocol<L, B, C> contextProtocol(final ConnectionProtocol protocol, final PacketFlow flow, final Consumer<ProtocolInfoBuilder<L, B, C>> packetAdder) {
        final ProtocolInfoBuilder<L, B, C> protocolInfoBuilder = new ProtocolInfoBuilder<L, B, C>(protocol, flow);
        packetAdder.accept(protocolInfoBuilder);
        return protocolInfoBuilder.buildUnbound();
    }
    
    public static <T extends ServerboundPacketListener, B extends ByteBuf, C> UnboundProtocol<T, B, C> contextServerboundProtocol(final ConnectionProtocol protocol, final Consumer<ProtocolInfoBuilder<T, B, C>> packetAdder) {
        return contextProtocol(protocol, PacketFlow.SERVERBOUND, packetAdder);
    }
    
    public static <T extends ClientboundPacketListener, B extends ByteBuf, C> UnboundProtocol<T, B, C> contextClientboundProtocol(final ConnectionProtocol protocol, final Consumer<ProtocolInfoBuilder<T, B, C>> packetAdder) {
        return contextProtocol(protocol, PacketFlow.CLIENTBOUND, packetAdder);
    }
    
    record CodecEntry<T extends PacketListener, P extends Packet<? super T>, B extends ByteBuf, C>(PacketType<P> type, StreamCodec<? super B, P> serializer, CodecModifier<B, P, C> modifier) {
        public void addToBuilder(final ProtocolCodecBuilder<ByteBuf, T> builder, final Function<ByteBuf, B> bufferFactory, final C context) {
            StreamCodec<? super B, P> streamCodec;
            if (this.modifier != null) {
                streamCodec = this.modifier.apply(this.serializer, context);
            }
            else {
                streamCodec = this.serializer;
            }
            final StreamCodec<ByteBuf, P> streamCodec2 = streamCodec.mapStream((Function<ByteBuf, ? extends B>)bufferFactory);
            builder.add(this.type, streamCodec2);
        }
    }
    
    record Implementation<L extends PacketListener>(ConnectionProtocol id, PacketFlow flow, StreamCodec<ByteBuf, Packet<? super L>> codec, BundlerInfo bundlerInfo) implements ProtocolInfo<L> {}
}
