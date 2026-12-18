// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.world.ticker.impl;

import java.util.Iterator;
import net.minecraft.server.MinecraftServer;
import org.bukkit.World;
import org.bukkit.event.world.WorldTickEvent;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import io.papermc.paper.event.entity.EntityMoveEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import net.minecraft.network.protocol.Packet;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.gamerules.GameRules;
import com.universeprojects.util.EventUtils;
import net.minecraft.server.level.ServerLevel;
import java.util.function.BooleanSupplier;
import com.universeprojects.util.thread.world.ticker.IWorldTicker;

public class WorldTicker implements IWorldTicker
{
    @Override
    public void tick(final BooleanSupplier hasTimeLeft, final ServerLevel[] levelsArray, final int tickCount) {
        EventUtils.tick();
        for (int length = levelsArray.length, i = 0; i < length; ++i) {
            final ServerLevel level = levelsArray[i];
            if (!level.inUnloadState) {
                final boolean doDaylight = level.getGameRules().get(GameRules.ADVANCE_TIME);
                final long dayTime = level.getDayTime();
                final long worldTime = level.getGameTime();
                final ClientboundSetTimePacket worldPacket = new ClientboundSetTimePacket(worldTime, dayTime, doDaylight);
                for (final ServerPlayer player : level.players()) {
                    if ((tickCount + player.getId()) % 20 != 0) {
                        continue;
                    }
                    final long playerTime = player.getPlayerTime();
                    final boolean relativeTime = player.relativeTime;
                    final ClientboundSetTimePacket packet = (!UniverseConfig.disableWorldTimePacketReuse && (relativeTime || !doDaylight) && playerTime == dayTime) ? worldPacket : new ClientboundSetTimePacket(worldTime, playerTime, relativeTime && doDaylight);
                    player.connection.send(packet);
                }
                level.hasPhysicsEvent = (BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0);
                level.hasEntityMoveEvent = (EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0);
                level.updateLagCompensationTick();
                HopperBlockEntity.skipHopperEvents = (level.paperConfig().hopper.disableMoveEvent || InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0);
                try {
                    level.tick(hasTimeLeft);
                }
                catch (final Throwable throwable) {
                    final CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception ticking world");
                    level.fillReportDetails(crashReport);
                    throw new ReportedException(crashReport);
                }
                if (WorldTickEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    try {
                        final long tickStart = System.currentTimeMillis();
                        new WorldTickEvent(level.getWorld()).callEvent();
                        final long total = System.currentTimeMillis() - tickStart;
                        if (total > 50L) {
                            MinecraftServer.LOGGER.warn("Level " + level.getWorld().getName() + " took " + total + "ms to process WorldTickEvent");
                        }
                    }
                    catch (final Throwable var4) {
                        MinecraftServer.LOGGER.error("Exception while executing level " + level.getWorld().getName() + " tick event", var4);
                    }
                }
                level.explosionDensityCache.clear();
            }
        }
    }
}
