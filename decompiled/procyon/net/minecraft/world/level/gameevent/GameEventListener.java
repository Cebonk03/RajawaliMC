// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;

public interface GameEventListener
{
    PositionSource getListenerSource();
    
    int getListenerRadius();
    
    default boolean listensToEvent(final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
        return true;
    }
    
    boolean handleGameEvent(final ServerLevel p0, final Holder<GameEvent> p1, final GameEvent.Context p2, final Vec3 p3);
    
    default DeliveryMode getDeliveryMode() {
        return DeliveryMode.UNSPECIFIED;
    }
    
    public enum DeliveryMode
    {
        UNSPECIFIED, 
        BY_DISTANCE;
    }
    
    public interface Provider<T extends GameEventListener>
    {
        T getListener();
    }
}
