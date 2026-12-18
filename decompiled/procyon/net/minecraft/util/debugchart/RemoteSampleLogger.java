// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debugchart;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;
import net.minecraft.util.debug.ServerDebugSubscribers;

public class RemoteSampleLogger extends AbstractSampleLogger
{
    private final ServerDebugSubscribers subscribers;
    private final RemoteDebugSampleType sampleType;
    
    public RemoteSampleLogger(final int size, final ServerDebugSubscribers subscribers, final RemoteDebugSampleType sampleType) {
        this(size, subscribers, sampleType, new long[size]);
    }
    
    public RemoteSampleLogger(final int size, final ServerDebugSubscribers subscribers, final RemoteDebugSampleType sampleType, final long[] defaults) {
        super(size, defaults);
        this.subscribers = subscribers;
        this.sampleType = sampleType;
    }
    
    @Override
    protected void useSample() {
        if (this.subscribers.hasAnySubscriberFor(this.sampleType.subscription())) {
            this.subscribers.broadcastToAll(this.sampleType.subscription(), new ClientboundDebugSamplePacket(super.sample.clone(), this.sampleType));
        }
    }
}
