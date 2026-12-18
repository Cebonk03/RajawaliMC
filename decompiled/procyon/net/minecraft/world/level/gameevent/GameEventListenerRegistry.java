// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;

public interface GameEventListenerRegistry
{
    public static final GameEventListenerRegistry NOOP = new GameEventListenerRegistry() {
        @Override
        public boolean isEmpty() {
            return true;
        }
        
        @Override
        public void register(final GameEventListener listener) {
        }
        
        @Override
        public void unregister(final GameEventListener listener) {
        }
        
        @Override
        public boolean visitInRangeListeners(final Holder<GameEvent> gameEvent, final Vec3 pos, final GameEvent.Context context, final ListenerVisitor visitor) {
            return false;
        }
    };
    
    boolean isEmpty();
    
    void register(final GameEventListener p0);
    
    void unregister(final GameEventListener p0);
    
    boolean visitInRangeListeners(final Holder<GameEvent> p0, final Vec3 p1, final GameEvent.Context p2, final ListenerVisitor p3);
    
    @FunctionalInterface
    public interface ListenerVisitor
    {
        void visit(final GameEventListener p0, final Vec3 p1);
    }
}
