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

@Name("minecraft.PacketSent")
@Label("Network Packet Sent")
@DontObfuscate
public class PacketSentEvent extends PacketEvent
{
    public static final String NAME = "minecraft.PacketSent";
    public static final EventType TYPE;
    
    public PacketSentEvent(final String protocolId, final String packetDirection, final String packetId, final SocketAddress address, final int bytes) {
        super(protocolId, packetDirection, packetId, address, bytes);
    }
    
    static {
        TYPE = EventType.getEventType(PacketSentEvent.class);
    }
}
