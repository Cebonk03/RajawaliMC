// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;
import java.util.Optional;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.debug.DebugGameEventListenerInfo;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import java.util.HashMap;
import com.google.common.collect.Lists;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import java.util.List;

public class EuclideanGameEventListenerRegistry implements GameEventListenerRegistry
{
    private final List<GameEventListener> listeners;
    private final Map<GameEventListener, Object> listenersToRemove;
    static final Object PRESENT;
    private final List<GameEventListener> listenersToAdd;
    private boolean processing;
    private final ServerLevel level;
    private final int sectionY;
    private final OnEmptyAction onEmptyAction;
    
    public EuclideanGameEventListenerRegistry(final ServerLevel level, final int sectionY, final OnEmptyAction onEmptyAction) {
        this.listeners = (List<GameEventListener>)Lists.newArrayList();
        this.listenersToRemove = new HashMap<GameEventListener, Object>();
        this.listenersToAdd = (List<GameEventListener>)Lists.newArrayList();
        this.level = level;
        this.sectionY = sectionY;
        this.onEmptyAction = onEmptyAction;
    }
    
    @Override
    public boolean isEmpty() {
        return this.listeners.isEmpty();
    }
    
    @Override
    public void register(final GameEventListener listener) {
        if (this.processing) {
            this.listenersToAdd.add(listener);
        }
        else {
            this.listeners.add(listener);
        }
        sendDebugInfo(this.level, listener);
    }
    
    private static void sendDebugInfo(final ServerLevel level, final GameEventListener listener) {
        if (level.debugSynchronizers().hasAnySubscriberFor(DebugSubscriptions.GAME_EVENT_LISTENERS)) {
            final DebugGameEventListenerInfo debugGameEventListenerInfo = new DebugGameEventListenerInfo(listener.getListenerRadius());
            final PositionSource listenerSource = listener.getListenerSource();
            if (listenerSource instanceof final BlockPositionSource blockPositionSource) {
                level.debugSynchronizers().sendBlockValue(blockPositionSource.pos(), DebugSubscriptions.GAME_EVENT_LISTENERS, debugGameEventListenerInfo);
            }
            else if (listenerSource instanceof final EntityPositionSource entityPositionSource) {
                final Entity entity = level.getEntity(entityPositionSource.getUuid());
                if (entity != null) {
                    level.debugSynchronizers().sendEntityValue(entity, DebugSubscriptions.GAME_EVENT_LISTENERS, debugGameEventListenerInfo);
                }
            }
        }
    }
    
    @Override
    public void unregister(final GameEventListener listener) {
        if (this.processing) {
            this.listenersToRemove.put(listener, EuclideanGameEventListenerRegistry.PRESENT);
        }
        else {
            this.listeners.remove(listener);
        }
        if (this.listeners.isEmpty()) {
            this.onEmptyAction.apply(this.sectionY);
        }
    }
    
    @Override
    public boolean visitInRangeListeners(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context, final ListenerVisitor visitor) {
        this.processing = true;
        boolean flag = false;
        try {
            final Iterator<GameEventListener> iterator = this.listeners.iterator();
            while (iterator.hasNext()) {
                final GameEventListener gameEventListener = iterator.next();
                if (!this.listenersToRemove.isEmpty() && this.listenersToRemove.remove(gameEventListener) == EuclideanGameEventListenerRegistry.PRESENT) {
                    iterator.remove();
                }
                else {
                    final Optional<Vec3> postableListenerPosition = getPostableListenerPosition(this.level, pos, gameEventListener);
                    if (!postableListenerPosition.isPresent()) {
                        continue;
                    }
                    visitor.visit(gameEventListener, postableListenerPosition.get());
                    flag = true;
                }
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
    
    private static Optional<Vec3> getPostableListenerPosition(final ServerLevel level, final Vec3 pos, final GameEventListener listener) {
        final Optional<Vec3> position = listener.getListenerSource().getPosition(level);
        if (position.isEmpty()) {
            return Optional.empty();
        }
        final double d = BlockPos.containing(position.get()).distSqr(BlockPos.containing(pos));
        final int i = listener.getListenerRadius() * listener.getListenerRadius();
        return (d > i) ? Optional.empty() : position;
    }
    
    static {
        PRESENT = new Object();
    }
    
    @FunctionalInterface
    public interface OnEmptyAction
    {
        void apply(final int p0);
    }
}
