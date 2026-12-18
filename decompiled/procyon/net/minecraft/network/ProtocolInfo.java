// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;

public interface ProtocolInfo<T extends PacketListener>
{
    ConnectionProtocol id();
    
    PacketFlow flow();
    
    StreamCodec<ByteBuf, Packet<? super T>> codec();
    
    BundlerInfo bundlerInfo();
    
    public interface DetailsProvider
    {
        Details details();
    }
    
    public interface Details
    {
        ConnectionProtocol id();
        
        PacketFlow flow();
        
        @VisibleForDebug
        void listPackets(final PacketVisitor p0);
        
        @FunctionalInterface
        public interface PacketVisitor
        {
            void accept(final PacketType<?> p0, final int p1);
        }
    }
}
