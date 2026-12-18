/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.debugchart;

import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;
import net.minecraft.util.debug.ServerDebugSubscribers;
import net.minecraft.util.debugchart.AbstractSampleLogger;
import net.minecraft.util.debugchart.RemoteDebugSampleType;

public class RemoteSampleLogger
extends AbstractSampleLogger {
    private final ServerDebugSubscribers subscribers;
    private final RemoteDebugSampleType sampleType;
    private static transient /* synthetic */ String LWYcidClWq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RemoteSampleLogger(int size, ServerDebugSubscribers subscribers, RemoteDebugSampleType sampleType) {
        this(size, subscribers, sampleType, new long[size]);
    }

    public RemoteSampleLogger(int size, ServerDebugSubscribers subscribers, RemoteDebugSampleType sampleType, long[] defaults) {
        super(size, defaults);
        this.subscribers = subscribers;
        this.sampleType = sampleType;
    }

    @Override
    protected void useSample() {
        if (this.subscribers.hasAnySubscriberFor(this.sampleType.subscription())) {
            this.subscribers.broadcastToAll(this.sampleType.subscription(), new ClientboundDebugSamplePacket((long[])this.sample.clone(), this.sampleType));
        }
    }
}

