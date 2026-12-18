/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.world.ticker.impl;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.EventUtils;
import com.universeprojects.util.thread.world.ticker.IWorldTicker;
import io.papermc.paper.event.entity.EntityMoveEvent;
import java.util.function.BooleanSupplier;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.world.WorldTickEvent;

public class WorldTicker
implements IWorldTicker {
    private static transient /* synthetic */ String ejqhyyFHCQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void tick(BooleanSupplier hasTimeLeft, ServerLevel[] levelsArray, int tickCount) {
        EventUtils.tick();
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
            try {
                level.tick(hasTimeLeft);
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception ticking world");
                level.fillReportDetails(crashReport);
                throw new ReportedException(crashReport);
            }
            if (WorldTickEvent.getHandlerList().getRegisteredListeners().length > 0) {
                try {
                    long tickStart = System.currentTimeMillis();
                    new WorldTickEvent(level.getWorld()).callEvent();
                    long total = System.currentTimeMillis() - tickStart;
                    if (total > 50L) {
                        MinecraftServer.LOGGER.warn("Level " + level.getWorld().getName() + " took " + total + "ms to process WorldTickEvent");
                    }
                }
                catch (Throwable var4) {
                    MinecraftServer.LOGGER.error("Exception while executing level " + level.getWorld().getName() + " tick event", var4);
                }
            }
            level.explosionDensityCache.clear();
        }
    }
}

