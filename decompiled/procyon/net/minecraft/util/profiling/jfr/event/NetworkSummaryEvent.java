// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.event;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import jdk.jfr.DataAmount;
import jdk.jfr.EventType;
import net.minecraft.obfuscate.DontObfuscate;
import jdk.jfr.Period;
import jdk.jfr.StackTrace;
import jdk.jfr.Category;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Event;

@Name("minecraft.NetworkSummary")
@Label("Network Summary")
@Category({ "Minecraft", "Network" })
@StackTrace(false)
@Period("10 s")
@DontObfuscate
public class NetworkSummaryEvent extends Event
{
    public static final String EVENT_NAME = "minecraft.NetworkSummary";
    public static final EventType TYPE;
    @Name("remoteAddress")
    @Label("Remote Address")
    public final String remoteAddress;
    @Name("sentBytes")
    @Label("Sent Bytes")
    @DataAmount
    public long sentBytes;
    @Name("sentPackets")
    @Label("Sent Packets")
    public int sentPackets;
    @Name("receivedBytes")
    @Label("Received Bytes")
    @DataAmount
    public long receivedBytes;
    @Name("receivedPackets")
    @Label("Received Packets")
    public int receivedPackets;
    
    public NetworkSummaryEvent(final String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }
    
    static {
        TYPE = EventType.getEventType(NetworkSummaryEvent.class);
    }
    
    public static final class Fields
    {
        public static final String REMOTE_ADDRESS = "remoteAddress";
        public static final String SENT_BYTES = "sentBytes";
        private static final String SENT_PACKETS = "sentPackets";
        public static final String RECEIVED_BYTES = "receivedBytes";
        private static final String RECEIVED_PACKETS = "receivedPackets";
        
        private Fields() {
        }
    }
    
    public static final class SumAggregation
    {
        private final AtomicLong sentBytes;
        private final AtomicInteger sentPackets;
        private final AtomicLong receivedBytes;
        private final AtomicInteger receivedPackets;
        private final NetworkSummaryEvent event;
        
        public SumAggregation(final String remoteAddress) {
            this.sentBytes = new AtomicLong();
            this.sentPackets = new AtomicInteger();
            this.receivedBytes = new AtomicLong();
            this.receivedPackets = new AtomicInteger();
            (this.event = new NetworkSummaryEvent(remoteAddress)).begin();
        }
        
        public void trackSentPacket(final int delta) {
            this.sentPackets.incrementAndGet();
            this.sentBytes.addAndGet(delta);
        }
        
        public void trackReceivedPacket(final int delta) {
            this.receivedPackets.incrementAndGet();
            this.receivedBytes.addAndGet(delta);
        }
        
        public void commitEvent() {
            this.event.sentBytes = this.sentBytes.get();
            this.event.sentPackets = this.sentPackets.get();
            this.event.receivedBytes = this.receivedBytes.get();
            this.event.receivedPackets = this.receivedPackets.get();
            this.event.commit();
        }
    }
}
