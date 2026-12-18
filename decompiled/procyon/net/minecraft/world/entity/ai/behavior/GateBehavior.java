// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import java.util.function.Consumer;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;

public class GateBehavior<E extends LivingEntity> implements BehaviorControl<E>
{
    private final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private final Set<MemoryModuleType<?>> exitErasedMemories;
    private final OrderPolicy orderPolicy;
    private final RunningPolicy runningPolicy;
    private final ShufflingList<BehaviorControl<? super E>> behaviors;
    private Behavior.Status status;
    
    public GateBehavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final Set<MemoryModuleType<?>> exitErasedMemories, final OrderPolicy orderPolicy, final RunningPolicy runningPolicy, final List<Pair<? extends BehaviorControl<? super E>, Integer>> durations) {
        this.behaviors = new ShufflingList<BehaviorControl<? super E>>(false);
        this.status = Behavior.Status.STOPPED;
        this.entryCondition = entryCondition;
        this.exitErasedMemories = exitErasedMemories;
        this.orderPolicy = orderPolicy;
        this.runningPolicy = runningPolicy;
        durations.forEach(pair -> this.behaviors.add(pair.getFirst(), pair.getSecond()));
    }
    
    @Override
    public Behavior.Status getStatus() {
        return this.status;
    }
    
    private boolean hasRequiredMemories(final E entity) {
        for (final Map.Entry<MemoryModuleType<?>, MemoryStatus> entry : this.entryCondition.entrySet()) {
            final MemoryModuleType<?> memoryModuleType = entry.getKey();
            final MemoryStatus memoryStatus = entry.getValue();
            if (!entity.getBrain().checkMemory(memoryModuleType, memoryStatus)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public final boolean tryStart(final ServerLevel level, final E entity, final long gameTime) {
        if (this.hasRequiredMemories(entity)) {
            this.status = Behavior.Status.RUNNING;
            this.orderPolicy.apply(this.behaviors);
            this.runningPolicy.apply(this.behaviors, level, entity, gameTime);
            return true;
        }
        return false;
    }
    
    @Override
    public final void tickOrStop(final ServerLevel level, final E entity, final long gameTime) {
        boolean hasOneTaskRunning = false;
        for (final BehaviorControl<? super E> behavior : this.behaviors) {
            if (behavior.getStatus() == Behavior.Status.RUNNING) {
                behavior.tickOrStop(level, entity, gameTime);
                hasOneTaskRunning |= (behavior.getStatus() == Behavior.Status.RUNNING);
            }
        }
        if (!hasOneTaskRunning) {
            this.doStop(level, entity, gameTime);
        }
    }
    
    @Override
    public final void doStop(final ServerLevel level, final E entity, final long gameTime) {
        this.status = Behavior.Status.STOPPED;
        for (final BehaviorControl<? super E> behavior : this.behaviors) {
            if (behavior.getStatus() == Behavior.Status.RUNNING) {
                behavior.doStop(level, entity, gameTime);
            }
        }
        for (final MemoryModuleType<?> exitErasedMemory : this.exitErasedMemories) {
            entity.getBrain().eraseMemory(exitErasedMemory);
        }
    }
    
    @Override
    public String debugString() {
        return this.getClass().getSimpleName();
    }
    
    @Override
    public String toString() {
        final Set<? extends BehaviorControl<? super E>> set = this.behaviors.stream().filter(behavior -> behavior.getStatus() == Behavior.Status.RUNNING).collect((Collector<? super BehaviorControl<? super E>, ?, Set<? extends BehaviorControl<? super E>>>)Collectors.toSet());
        return "(" + this.getClass().getSimpleName() + "): " + String.valueOf(set);
    }
    
    public enum OrderPolicy
    {
        ORDERED(consumer -> {}), 
        SHUFFLED(ShufflingList::shuffle);
        
        private final Consumer<ShufflingList<?>> consumer;
        
        private OrderPolicy(final Consumer<ShufflingList<?>> consumer) {
            this.consumer = consumer;
        }
        
        public void apply(final ShufflingList<?> list) {
            this.consumer.accept(list);
        }
    }
    
    public enum RunningPolicy permits GateBehavior$RunningPolicy$1, GateBehavior$RunningPolicy$2
    {
        RUN_ONE {
            @Override
            public <E extends LivingEntity> void apply(final ShufflingList<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E owner, final long gameTime) {
                for (final BehaviorControl<? super E> behavior : behaviors) {
                    if (behavior.getStatus() == Behavior.Status.STOPPED && behavior.tryStart(level, owner, gameTime)) {
                        break;
                    }
                }
            }
        }, 
        TRY_ALL {
            @Override
            public <E extends LivingEntity> void apply(final ShufflingList<BehaviorControl<? super E>> behaviors, final ServerLevel level, final E owner, final long gameTime) {
                for (final BehaviorControl<? super E> behavior : behaviors) {
                    if (behavior.getStatus() == Behavior.Status.STOPPED) {
                        behavior.tryStart(level, owner, gameTime);
                    }
                }
            }
        };
        
        public abstract <E extends LivingEntity> void apply(final ShufflingList<BehaviorControl<? super E>> p0, final ServerLevel p1, final E p2, final long p3);
    }
}
