/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.gameevent;

import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.debug.DebugGameEventListenerInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.GameEventListenerRegistry;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;

public class EuclideanGameEventListenerRegistry
implements GameEventListenerRegistry {
    private final List<GameEventListener> listeners = Lists.newArrayList();
    private final Map<GameEventListener, Object> listenersToRemove = new HashMap<GameEventListener, Object>();
    static final Object PRESENT = new Object();
    private final List<GameEventListener> listenersToAdd = Lists.newArrayList();
    private boolean processing;
    private final ServerLevel level;
    private final int sectionY;
    private final OnEmptyAction onEmptyAction;
    private static transient /* synthetic */ String FIJlHBZNMp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EuclideanGameEventListenerRegistry(ServerLevel level, int sectionY, OnEmptyAction onEmptyAction) {
        this.level = level;
        this.sectionY = sectionY;
        this.onEmptyAction = onEmptyAction;
    }

    @Override
    public boolean isEmpty() {
        return this.listeners.isEmpty();
    }

    @Override
    public void register(GameEventListener listener) {
        if (this.processing) {
            this.listenersToAdd.add(listener);
        } else {
            this.listeners.add(listener);
        }
        EuclideanGameEventListenerRegistry.sendDebugInfo(this.level, listener);
    }

    private static void sendDebugInfo(ServerLevel level, GameEventListener listener) {
        if (level.debugSynchronizers().hasAnySubscriberFor(DebugSubscriptions.GAME_EVENT_LISTENERS)) {
            EntityPositionSource entityPositionSource;
            Entity entity;
            DebugGameEventListenerInfo debugGameEventListenerInfo = new DebugGameEventListenerInfo(listener.getListenerRadius());
            PositionSource listenerSource = listener.getListenerSource();
            if (listenerSource instanceof BlockPositionSource) {
                BlockPositionSource blockPositionSource = (BlockPositionSource)listenerSource;
                level.debugSynchronizers().sendBlockValue(blockPositionSource.pos(), DebugSubscriptions.GAME_EVENT_LISTENERS, debugGameEventListenerInfo);
            } else if (listenerSource instanceof EntityPositionSource && (entity = level.getEntity((entityPositionSource = (EntityPositionSource)listenerSource).getUuid())) != null) {
                level.debugSynchronizers().sendEntityValue(entity, DebugSubscriptions.GAME_EVENT_LISTENERS, debugGameEventListenerInfo);
            }
        }
    }

    @Override
    public void unregister(GameEventListener listener) {
        if (this.processing) {
            this.listenersToRemove.put(listener, PRESENT);
        } else {
            this.listeners.remove(listener);
        }
        if (this.listeners.isEmpty()) {
            this.onEmptyAction.apply(this.sectionY);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean visitInRangeListeners(Holder<GameEvent> gameEvent, Vec3 pos, GameEvent.Context context, GameEventListenerRegistry.ListenerVisitor visitor) {
        this.processing = true;
        boolean flag = false;
        try {
            Iterator<GameEventListener> iterator = this.listeners.iterator();
            while (iterator.hasNext()) {
                GameEventListener gameEventListener = iterator.next();
                if (!this.listenersToRemove.isEmpty() && this.listenersToRemove.remove(gameEventListener) == PRESENT) {
                    iterator.remove();
                    continue;
                }
                Optional<Vec3> postableListenerPosition = EuclideanGameEventListenerRegistry.getPostableListenerPosition(this.level, pos, gameEventListener);
                if (!postableListenerPosition.isPresent()) continue;
                visitor.visit(gameEventListener, postableListenerPosition.get());
                flag = true;
            }
        }
        finally {
            this.processing = false;
        }
        if (!this.listenersToAdd.isEmpty()) {
            this.listeners.addAll(this.listenersToAdd);
            this.listenersToAdd.clear();
        }
        if (!this.listenersToRemove.isEmpty()) {
            this.listeners.removeAll(this.listenersToRemove.keySet());
            this.listenersToRemove.clear();
        }
        return flag;
    }

    private static Optional<Vec3> getPostableListenerPosition(ServerLevel level, Vec3 pos, GameEventListener listener) {
        int i;
        Optional<Vec3> position = listener.getListenerSource().getPosition(level);
        if (position.isEmpty()) {
            return Optional.empty();
        }
        double d = BlockPos.containing(position.get()).distSqr(BlockPos.containing(pos));
        return d > (double)(i = listener.getListenerRadius() * listener.getListenerRadius()) ? Optional.empty() : position;
    }

    @FunctionalInterface
    public static interface OnEmptyAction {
        public void apply(int var1);
    }
}

