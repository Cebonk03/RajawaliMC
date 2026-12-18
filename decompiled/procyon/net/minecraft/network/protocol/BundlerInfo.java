// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.PacketListener;
import java.util.function.Function;

public interface BundlerInfo
{
    public static final int BUNDLE_SIZE_LIMIT = 4096;
    
    default <T extends PacketListener, P extends BundlePacket<? super T>> BundlerInfo createForPacket(final PacketType<P> type, final Function<Iterable<Packet<? super T>>, P> bundler, final BundleDelimiterPacket<? super T> delimiterPacket) {
        return new BundlerInfo() {
            @Override
            public void unbundlePacket(final Packet<?> packet, final Consumer<Packet<?>> consumer) {
                if (packet.type() == type) {
                    final P bundlePacket = (P)(BundlePacket)packet;
                    consumer.accept(delimiterPacket);
                    bundlePacket.subPackets().forEach(consumer);
                    consumer.accept(delimiterPacket);
                }
                else {
                    consumer.accept(packet);
                }
            }
            
            @Override
            public Bundler startPacketBundling(final Packet<?> packet) {
                return (packet == delimiterPacket) ? new Bundler() {
                    private final List<Packet<? super T>> bundlePackets = new ArrayList<Packet<? super T>>();
                    
                    @Override
                    public Packet<?> addPacket(final Packet<?> subPacket) {
                        if (subPacket == delimiterPacket) {
                            return bundler.apply(this.bundlePackets);
                        }
                        if (this.bundlePackets.size() >= 4096) {
                            throw new IllegalStateException("Too many packets in a bundle");
                        }
                        this.bundlePackets.add((Packet<? super T>)subPacket);
                        return null;
                    }
                } : null;
            }
        };
    }
    
    void unbundlePacket(final Packet<?> p0, final Consumer<Packet<?>> p1);
    
    Bundler startPacketBundling(final Packet<?> p0);
    
    public interface Bundler
    {
        Packet<?> addPacket(final Packet<?> p0);
    }
}
