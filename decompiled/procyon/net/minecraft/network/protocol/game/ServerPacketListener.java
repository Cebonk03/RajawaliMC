// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import com.mojang.logging.LogUtils;
import net.minecraft.ReportedException;
import net.minecraft.network.protocol.Packet;
import org.slf4j.Logger;
import net.minecraft.network.ServerboundPacketListener;

public interface ServerPacketListener extends ServerboundPacketListener
{
    public static final Logger LOGGER = LogUtils.getLogger();
    
    default void onPacketError(final Packet packet, final Exception exception) throws ReportedException {
        ServerPacketListener.LOGGER.error("Failed to handle packet {}, suppressing error", packet, exception);
    }
}
