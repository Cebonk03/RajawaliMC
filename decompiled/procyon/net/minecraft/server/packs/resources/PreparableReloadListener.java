// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.Objects;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@FunctionalInterface
public interface PreparableReloadListener
{
    CompletableFuture<Void> reload(final SharedState p0, final Executor p1, final PreparationBarrier p2, final Executor p3);
    
    default void prepareSharedState(final SharedState state) {
    }
    
    default String getName() {
        return this.getClass().getSimpleName();
    }
    
    public static final class SharedState
    {
        private final ResourceManager manager;
        private final Map<StateKey<?>, Object> state;
        
        public SharedState(final ResourceManager manager) {
            this.state = new IdentityHashMap<StateKey<?>, Object>();
            this.manager = manager;
        }
        
        public ResourceManager resourceManager() {
            return this.manager;
        }
        
        public <T> void set(final StateKey<T> key, final T value) {
            this.state.put(key, value);
        }
        
        public <T> T get(final StateKey<T> key) {
            return Objects.requireNonNull(this.state.get(key));
        }
    }
    
    public static final class StateKey<T>
    {
    }
    
    @FunctionalInterface
    public interface PreparationBarrier
    {
         <T> CompletableFuture<T> wait(final T p0);
    }
}
