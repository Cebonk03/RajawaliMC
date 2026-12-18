// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Event;
import java.net.SocketAddress;
import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.Label;
import jdk.jfr.Name;

@Name("minecraft.PacketReceived")
@Label("Network Packet Received")
@DontObfuscate
public class PacketReceivedEvent extends PacketEvent
{
    public static final String NAME = "minecraft.PacketReceived";
    public static final EventType TYPE;
    
    public PacketReceivedEvent(final String protocolId, final String packetDirection, final String packetId, final SocketAddress address, final int bytes) {
        super(protocolId, packetDirection, packetId, address, bytes);
    }
    
    static {
        TYPE = EventType.getEventType(PacketReceivedEvent.class);
    }
}
