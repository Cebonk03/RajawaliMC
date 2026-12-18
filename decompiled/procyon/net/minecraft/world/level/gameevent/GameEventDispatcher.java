// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import java.util.Iterator;
import java.util.Collections;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.List;
import net.minecraft.util.debug.DebugGameEventInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import java.util.ArrayList;
import net.minecraft.core.SectionPos;
import org.bukkit.entity.Entity;
import org.bukkit.event.world.GenericGameEvent;
import org.bukkit.Bukkit;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import com.universeprojects.util.EventUtils;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;

public class GameEventDispatcher
{
    private final ServerLevel level;
    
    public GameEventDispatcher(final ServerLevel level) {
        this.level = level;
    }
    
    public void post(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context) {
        int notificationRadius = gameEvent.value().notificationRadius();
        final BlockPos blockPos = BlockPos.containing(pos);
        if (EventUtils.HAS_GAME_EVENT_LISTENERS) {
            final GenericGameEvent apiEvent = new GenericGameEvent(gameEvent.value().asBukkitEvent, CraftLocation.toBukkit(blockPos, this.level), (context.sourceEntity() == null) ? null : context.sourceEntity().getBukkitEntity(), notificationRadius, !Bukkit.isPrimaryThread());
            if (!apiEvent.callEvent()) {
                return;
            }
            notificationRadius = apiEvent.getRadius();
        }
        final int sectionPosCoord = SectionPos.blockToSectionCoord(blockPos.getX() - notificationRadius);
        final int sectionPosCoord2 = SectionPos.blockToSectionCoord(blockPos.getY() - notificationRadius);
        final int sectionPosCoord3 = SectionPos.blockToSectionCoord(blockPos.getZ() - notificationRadius);
        final int sectionPosCoord4 = SectionPos.blockToSectionCoord(blockPos.getX() + notificationRadius);
        final int sectionPosCoord5 = SectionPos.blockToSectionCoord(blockPos.getY() + notificationRadius);
        final int sectionPosCoord6 = SectionPos.blockToSectionCoord(blockPos.getZ() + notificationRadius);
        final List<GameEvent.ListenerInfo> list = new ArrayList<GameEvent.ListenerInfo>();
        final GameEventListenerRegistry.ListenerVisitor listenerVisitor = (listener, pos1) -> {
            if (!listener.listensToEvent(gameEvent, context)) {
                return;
            }
            else {
                if (listener.getDeliveryMode() == GameEventListener.DeliveryMode.BY_DISTANCE) {
                    list.add(new GameEvent.ListenerInfo(gameEvent, pos, context, listener, pos1));
                }
                else {
                    listener.handleGameEvent(this.level, gameEvent, context, pos);
                }
                return;
            }
        };
        boolean flag = false;
        for (int i = sectionPosCoord; i <= sectionPosCoord4; ++i) {
            for (int i2 = sectionPosCoord3; i2 <= sectionPosCoord6; ++i2) {
                final ChunkAccess chunkNow = this.level.getChunkIfLoadedImmediately(i, i2);
                if (chunkNow != null) {
                    for (int i3 = sectionPosCoord2; i3 <= sectionPosCoord5; ++i3) {
                        flag |= chunkNow.getListenerRegistry(i3).visitInRangeListeners(gameEvent, pos, context, listenerVisitor);
                    }
                }
            }
        }
        if (!list.isEmpty()) {
            this.handleGameEventMessagesInQueue(list);
        }
        if (flag) {
            this.level.debugSynchronizers().broadcastEventToTracking(BlockPos.containing(pos), DebugSubscriptions.GAME_EVENTS, new DebugGameEventInfo(gameEvent, pos));
        }
    }
    
    private void handleGameEventMessagesInQueue(final List<GameEvent.ListenerInfo> listenerInfos) {
        Collections.sort(listenerInfos);
        for (final GameEvent.ListenerInfo listenerInfo : listenerInfos) {
            final GameEventListener gameEventListener = listenerInfo.recipient();
            gameEventListener.handleGameEvent(this.level, listenerInfo.gameEvent(), listenerInfo.context(), listenerInfo.source());
        }
    }
}
