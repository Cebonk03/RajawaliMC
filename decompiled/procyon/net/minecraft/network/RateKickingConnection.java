// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public class RateKickingConnection extends Connection
{
    private static final Logger LOGGER;
    private static final Component EXCEED_REASON;
    private final int rateLimitPacketsPerSecond;
    
    public RateKickingConnection(final int rateLimitPacketsPerSecond) {
        super(PacketFlow.SERVERBOUND);
        this.rateLimitPacketsPerSecond = rateLimitPacketsPerSecond;
    }
    
    @Override
    protected void tickSecond() {
        super.tickSecond();
        final float averageReceivedPackets = this.getAverageReceivedPackets();
        if (averageReceivedPackets > this.rateLimitPacketsPerSecond) {
            RateKickingConnection.LOGGER.warn("Player exceeded rate-limit (sent {} packets per second)", (Object)averageReceivedPackets);
            this.send(new ClientboundDisconnectPacket(RateKickingConnection.EXCEED_REASON), PacketSendListener.thenRun(() -> this.disconnect(RateKickingConnection.EXCEED_REASON)));
            this.setReadOnly();
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EXCEED_REASON = Component.translatable("disconnect.exceeded_packet_rate");
    }
}
