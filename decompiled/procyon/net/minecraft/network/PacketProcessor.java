// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.ReportedException;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.network.protocol.Packet;
import com.google.common.collect.Queues;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.Queue;
import org.slf4j.Logger;

public class PacketProcessor implements AutoCloseable
{
    static final Logger LOGGER;
    private final Queue<ListenerAndPacket<?>> packetsToBeHandled;
    private final Thread runningThread;
    private boolean closed;
    public static final ConcurrentLinkedDeque<PacketListener> packetProcessing;
    static final AtomicLong totalMainThreadPacketsProcessed;
    
    public PacketProcessor(final Thread runningThread) {
        this.packetsToBeHandled = (Queue<ListenerAndPacket<?>>)Queues.newConcurrentLinkedQueue();
        this.runningThread = runningThread;
    }
    
    public final boolean executeSinglePacket() {
        if (this.closed) {
            return false;
        }
        final ListenerAndPacket<?> task = this.packetsToBeHandled.poll();
        if (task == null) {
            return false;
        }
        task.handle();
        return true;
    }
    
    public boolean isSameThread() {
        return Thread.currentThread() == this.runningThread;
    }
    
    public <T extends PacketListener> void scheduleIfPossible(final T listener, final Packet<T> packet) {
        if (this.closed) {
            throw new RejectedExecutionException("Server already shutting down");
        }
        final boolean isEmpty = this.packetsToBeHandled.isEmpty();
        final ListenerAndPacket<T> toAdd = new ListenerAndPacket<T>(listener, packet);
        this.packetsToBeHandled.add(toAdd);
        if (isEmpty || this.packetsToBeHandled.peek() == toAdd) {
            LockSupport.unpark(this.runningThread);
        }
    }
    
    public void processQueuedPackets() {
        if (!this.closed) {
            while (!this.packetsToBeHandled.isEmpty()) {
                this.packetsToBeHandled.poll().handle();
            }
        }
    }
    
    @Override
    public void close() {
        this.closed = true;
    }
    
    public static long getTotalProcessedPackets() {
        return PacketProcessor.totalMainThreadPacketsProcessed.get();
    }
    
    public static List<PacketListener> getCurrentPacketProcessors() {
        final List<PacketListener> listeners = new ArrayList<PacketListener>(4);
        for (final PacketListener listener : PacketProcessor.packetProcessing) {
            listeners.add(listener);
        }
        return listeners;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        packetProcessing = new ConcurrentLinkedDeque<PacketListener>();
        totalMainThreadPacketsProcessed = new AtomicLong();
    }
    
    record ListenerAndPacket<T extends PacketListener>(T listener, Packet<T> packet) {
        public void handle() {
            final PacketListener listener = this.listener;
            if (listener instanceof final ServerCommonPacketListenerImpl serverCommonPacketListener) {
                if (serverCommonPacketListener.processedDisconnect) {
                    return;
                }
            }
            if (this.listener.shouldHandleMessage(this.packet)) {
                try {
                    this.packet.handle(this.listener);
                }
                catch (final Exception var3) {
                    if (var3 instanceof final ReportedException reportedException) {
                        if (reportedException.getCause() instanceof OutOfMemoryError) {
                            throw PacketUtils.makeReportedException(var3, this.packet, this.listener);
                        }
                    }
                    this.listener.onPacketError(this.packet, var3);
                }
            }
            else {
                PacketProcessor.LOGGER.debug("Ignoring packet due to disconnection: {}", this.packet);
            }
        }
    }
}
