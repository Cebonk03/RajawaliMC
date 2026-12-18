/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.world.ticker.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.EventUtils;
import com.universeprojects.util.thread.world.WorldThread;
import com.universeprojects.util.thread.world.ticker.IWorldTicker;
import io.papermc.paper.event.entity.EntityMoveEvent;
import java.util.ArrayDeque;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.function.BooleanSupplier;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;

public class AsyncWorldTicker
implements IWorldTicker {
    private final Semaphore tickingSemaphore = new Semaphore(UniverseConfig.parallelWorldTickingThreads);
    private static transient /* synthetic */ String aXMYRbwNbJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void tick(BooleanSupplier hasTimeLeft, ServerLevel[] levelsArray, int tickCount) {
        EventUtils.tick();
        ArrayDeque<Future<ServerLevel>> tasks = new ArrayDeque<Future<ServerLevel>>();
        try {
            Future tickingFuture;
            for (ServerLevel level : levelsArray) {
                if (level.inUnloadState) continue;
                boolean doDaylight = level.getGameRules().get(GameRules.ADVANCE_TIME);
                long dayTime = level.getDayTime();
                long worldTime = level.getGameTime();
                ClientboundSetTimePacket worldPacket = new ClientboundSetTimePacket(worldTime, dayTime, doDaylight);
                for (ServerPlayer player : level.players()) {
                    if ((tickCount + player.getId()) % 20 != 0) continue;
                    long playerTime = player.getPlayerTime();
                    boolean relativeTime = player.relativeTime;
                    ClientboundSetTimePacket packet = !UniverseConfig.disableWorldTimePacketReuse && (relativeTime || !doDaylight) && playerTime == dayTime ? worldPacket : new ClientboundSetTimePacket(worldTime, playerTime, relativeTime && doDaylight);
                    player.connection.send(packet);
                }
                level.hasPhysicsEvent = BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0;
                level.hasEntityMoveEvent = EntityMoveEvent.getHandlerList().getRegisteredListeners().length > 0;
                level.updateLagCompensationTick();
                HopperBlockEntity.skipHopperEvents = level.paperConfig().hopper.disableMoveEvent || InventoryMoveItemEvent.getHandlerList().getRegisteredListeners().length == 0;
                this.tickingSemaphore.acquire();
                tasks.add(level.tickExecutor.submit(() -> {
                    try {
                        WorldThread currentThread = (WorldThread)Thread.currentThread();
                        currentThread.tickingLevel = level;
                        long beforeTickNanos = Util.getNanos();
                        level.tick(hasTimeLeft);
                        long afterTickNanos = Util.getNanos() - beforeTickNanos;
                        level.tickTimes5s.add(tickCount, afterTickNanos);
                        level.tickTimes10s.add(tickCount, afterTickNanos);
                        level.tickTimes60s.add(tickCount, afterTickNanos);
                    }
                    catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception ticking world");
                        level.fillReportDetails(crashReport);
                        throw new ReportedException(crashReport);
                    }
                    finally {
                        this.tickingSemaphore.release();
                    }
                }, level));
                level.explosionDensityCache.clear();
            }
            while ((tickingFuture = (Future)tasks.pollFirst()) != null) {
                ServerLevel serverLevel = (ServerLevel)tickingFuture.get();
            }
        }
        catch (InterruptedException | ExecutionException exception) {
            throw new RuntimeException(exception);
        }
    }
}

