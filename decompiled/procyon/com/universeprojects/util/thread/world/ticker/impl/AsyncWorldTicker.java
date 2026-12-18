// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.world.ticker.impl;

import java.util.Iterator;
import java.util.concurrent.ExecutionException;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import net.minecraft.util.Util;
import com.universeprojects.util.thread.world.WorldThread;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import io.papermc.paper.event.entity.EntityMoveEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.concurrent.Future;
import java.util.ArrayDeque;
import com.universeprojects.util.EventUtils;
import net.minecraft.server.level.ServerLevel;
import java.util.function.BooleanSupplier;
import com.universeprojects.config.UniverseConfig;
import java.util.concurrent.Semaphore;
import com.universeprojects.util.thread.world.ticker.IWorldTicker;

public class AsyncWorldTicker implements IWorldTicker
{
    private final Semaphore tickingSemaphore;
    
    public AsyncWorldTicker() {
        this.tickingSemaphore = new Semaphore(UniverseConfig.parallelWorldTickingThreads);
    }
    
    @Override
    public void tick(final BooleanSupplier hasTimeLeft, final ServerLevel[] levelsArray, final int tickCount) {
        EventUtils.tick();
        final ArrayDeque<Future<ServerLevel>> tasks = new ArrayDeque<Future<ServerLevel>>();
        try {
            for (final ServerLevel level : levelsArray) {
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
                        ClientboundSetTimePacket clientboundSetTimePacket;
                        if (!UniverseConfig.disableWorldTimePacketReuse && (relativeTime || !doDaylight) && playerTime == dayTime) {
                            clientboundSetTimePacket = worldPacket;
                        }
                        else {
                            final ClientboundSetTimePacket clientboundSetTimePacket2;
                            clientboundSetTimePacket = clientboundSetTimePacket2;
                            clientboundSetTimePacket2 = new ClientboundSetTimePacket(worldTime, playerTime, relativeTime && doDaylight);
                        }
                        final ClientboundSetTimePacket packet = clientboundSetTimePacket;
                        player.connection.send(packet);
                    }
                    level.hasPhysicsEvent = (BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0);
                    level.hasEntityMoveEvent = (EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0);
                    level.updateLagCompensationTick();
                    HopperBlockEntity.skipHopperEvents = (level.paperConfig().hopper.disableMoveEvent || InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0);
                    this.tickingSemaphore.acquire();
                    tasks.add(level.tickExecutor.submit(() -> {
                        try {
                            final WorldThread currentThread = (WorldThread)Thread.currentThread();
                            currentThread.tickingLevel = level;
                            final long beforeTickNanos = Util.getNanos();
                            level.tick(hasTimeLeft);
                            final long afterTickNanos = Util.getNanos() - beforeTickNanos;
                            level.tickTimes5s.add(tickCount, afterTickNanos);
                            level.tickTimes10s.add(tickCount, afterTickNanos);
                            level.tickTimes60s.add(tickCount, afterTickNanos);
                        }
                        catch (final Throwable throwable) {
                            final CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception ticking world");
                            level.fillReportDetails(crashReport);
                            throw new ReportedException(crashReport);
                        }
                        finally {
                            this.tickingSemaphore.release();
                        }
                        return;
                    }, level));
                    level.explosionDensityCache.clear();
                }
            }
            Future<ServerLevel> tickingFuture;
            while ((tickingFuture = tasks.pollFirst()) != null) {
                final ServerLevel serverLevel = tickingFuture.get();
            }
        }
        catch (final InterruptedException | ExecutionException exception) {
            throw new RuntimeException(exception);
        }
    }
}
