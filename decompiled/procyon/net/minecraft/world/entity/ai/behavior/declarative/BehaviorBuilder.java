// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.declarative;

import net.minecraft.world.entity.ai.Brain;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function3;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Const;
import com.mojang.datafixers.kinds.K1;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import com.mojang.datafixers.kinds.IdF;
import java.util.Optional;
import com.mojang.datafixers.kinds.OptionalBox;
import java.util.function.Supplier;
import com.mojang.datafixers.util.Unit;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.OneShot;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.LivingEntity;

public class BehaviorBuilder<E extends LivingEntity, M> implements App<Mu<E>, M>
{
    private final TriggerWithResult<E, M> trigger;
    
    public static <E extends LivingEntity, M> BehaviorBuilder<E, M> unbox(final App<Mu<E>, M> app) {
        return (BehaviorBuilder)app;
    }
    
    public static <E extends LivingEntity> Instance<E> instance() {
        return new Instance<E>();
    }
    
    public static <E extends LivingEntity> OneShot<E> create(final Function<Instance<E>, ? extends App<Mu<E>, Trigger<E>>> initializer) {
        final TriggerWithResult<E, Trigger<E>> triggerWithResult = get((App<Mu<E>, Trigger<E>>)initializer.apply(instance()));
        return new OneShot<E>() {
            @Override
            public boolean trigger(final ServerLevel level, final E entity, final long gameTime) {
                final Trigger<E> trigger = triggerWithResult.tryTrigger(level, entity, gameTime);
                return trigger != null && trigger.trigger(level, entity, gameTime);
            }
            
            @Override
            public String debugString() {
                return "OneShot[" + triggerWithResult.debugString();
            }
            
            @Override
            public String toString() {
                return this.debugString();
            }
        };
    }
    
    public static <E extends LivingEntity> OneShot<E> sequence(final Trigger<? super E> predicateTrigger, final Trigger<? super E> trigger) {
        return create(instance -> instance.group(instance.ifTriggered(predicateTrigger)).apply(instance, unit -> {
            Objects.requireNonNull(trigger);
            return trigger::trigger;
        }));
    }
    
    public static <E extends LivingEntity> OneShot<E> triggerIf(final Predicate<E> predicate, final OneShot<? super E> trigger) {
        return sequence((Trigger<? super E>)triggerIf(predicate), (Trigger<? super E>)trigger);
    }
    
    public static <E extends LivingEntity> OneShot<E> triggerIf(final Predicate<E> predicate) {
        return create(instance -> instance.point((level, entity, gameTime) -> predicate.test(entity)));
    }
    
    public static <E extends LivingEntity> OneShot<E> triggerIf(final BiPredicate<ServerLevel, E> predicate) {
        return create(instance -> instance.point((level, entity, gameTime) -> predicate.test(level, entity)));
    }
    
    static <E extends LivingEntity, M> TriggerWithResult<E, M> get(final App<Mu<E>, M> app) {
        return unbox(app).trigger;
    }
    
    BehaviorBuilder(final TriggerWithResult<E, M> trigger) {
        this.trigger = trigger;
    }
    
    static <E extends LivingEntity, M> BehaviorBuilder<E, M> create(final TriggerWithResult<E, M> trigger) {
        return new BehaviorBuilder<E, M>(trigger);
    }
    
    static final class Constant<E extends LivingEntity, A> extends BehaviorBuilder<E, A>
    {
        Constant(final A value) {
            this(value, () -> "C[" + String.valueOf(value));
        }
        
        Constant(final A value, final Supplier<String> name) {
            super((TriggerWithResult<LivingEntity, Object>)new TriggerWithResult<E, A>() {
                @Override
                public A tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    return value;
                }
                
                @Override
                public String debugString() {
                    return name.get();
                }
                
                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
    }
    
    public static final class Instance<E extends LivingEntity> implements Applicative<BehaviorBuilder.Mu<E>, Mu<E>>
    {
        public <Value> Optional<Value> tryGet(final MemoryAccessor<OptionalBox.Mu, Value> memory) {
            return OptionalBox.unbox((App)memory.value());
        }
        
        public <Value> Value get(final MemoryAccessor<IdF.Mu, Value> memory) {
            return (Value)IdF.get((App)memory.value());
        }
        
        public <Value> BehaviorBuilder<E, MemoryAccessor<OptionalBox.Mu, Value>> registered(final MemoryModuleType<Value> memoryType) {
            return (BehaviorBuilder<E, MemoryAccessor<OptionalBox.Mu, Value>>)new PureMemory((MemoryCondition<K1, Object>)new MemoryCondition.Registered((MemoryModuleType<Object>)memoryType));
        }
        
        public <Value> BehaviorBuilder<E, MemoryAccessor<IdF.Mu, Value>> present(final MemoryModuleType<Value> memoryType) {
            return (BehaviorBuilder<E, MemoryAccessor<IdF.Mu, Value>>)new PureMemory((MemoryCondition<K1, Object>)new MemoryCondition.Present((MemoryModuleType<Object>)memoryType));
        }
        
        public <Value> BehaviorBuilder<E, MemoryAccessor<Const.Mu<Unit>, Value>> absent(final MemoryModuleType<Value> memoryType) {
            return (BehaviorBuilder<E, MemoryAccessor<Const.Mu<Unit>, Value>>)new PureMemory((MemoryCondition<K1, Object>)new MemoryCondition.Absent((MemoryModuleType<Object>)memoryType));
        }
        
        public BehaviorBuilder<E, Unit> ifTriggered(final Trigger<? super E> trigger) {
            return (BehaviorBuilder<E, Unit>)new TriggerWrapper((Trigger<? super LivingEntity>)trigger);
        }
        
        @Override
        public <A> BehaviorBuilder<E, A> point(final A value) {
            return new Constant<E, A>(value);
        }
        
        public <A> BehaviorBuilder<E, A> point(final Supplier<String> name, final A value) {
            return new Constant<E, A>(value, name);
        }
        
        @Override
        public <A, R> Function<App<BehaviorBuilder.Mu<E>, A>, App<BehaviorBuilder.Mu<E>, R>> lift1(final App<BehaviorBuilder.Mu<E>, Function<A, R>> behavior) {
            return (Function<App<BehaviorBuilder.Mu<E>, A>, App<BehaviorBuilder.Mu<E>, R>>)(app -> {
                final TriggerWithResult<E, Object> triggerWithResult = BehaviorBuilder.get((App<BehaviorBuilder.Mu<E>, Object>)app);
                final TriggerWithResult<E, Function<Object, Object>> triggerWithResult2 = BehaviorBuilder.get((App<BehaviorBuilder.Mu<E>, Function<Object, Object>>)behavior);
                return BehaviorBuilder.create((TriggerWithResult<LivingEntity, Object>)new TriggerWithResult<E, R>(this) {
                    final /* synthetic */ TriggerWithResult val$triggerWithResult;
                    final /* synthetic */ TriggerWithResult val$triggerWithResult1;
                    
                    @Override
                    public R tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                        final A object = this.val$triggerWithResult.tryTrigger(level, entity, gameTime);
                        if (object == null) {
                            return null;
                        }
                        final Function<A, R> function = this.val$triggerWithResult1.tryTrigger(level, entity, gameTime);
                        return (function == null) ? null : function.apply(object);
                    }
                    
                    @Override
                    public String debugString() {
                        return this.val$triggerWithResult1.debugString() + " * " + this.val$triggerWithResult.debugString();
                    }
                    
                    @Override
                    public String toString() {
                        return this.debugString();
                    }
                });
            });
        }
        
        @Override
        public <T, R> BehaviorBuilder<E, R> map(final Function<? super T, ? extends R> mapper, final App<BehaviorBuilder.Mu<E>, T> behavior) {
            final TriggerWithResult<E, T> triggerWithResult = BehaviorBuilder.get(behavior);
            return BehaviorBuilder.create((TriggerWithResult<E, R>)new TriggerWithResult<E, R>(this) {
                @Override
                public R tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    final T object = triggerWithResult.tryTrigger(level, entity, gameTime);
                    return (object == null) ? null : mapper.apply(object);
                }
                
                @Override
                public String debugString() {
                    return triggerWithResult.debugString() + ".map[" + String.valueOf(mapper);
                }
                
                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
        
        @Override
        public <A, B, R> BehaviorBuilder<E, R> ap2(final App<BehaviorBuilder.Mu<E>, BiFunction<A, B, R>> mapper, final App<BehaviorBuilder.Mu<E>, A> behavior1, final App<BehaviorBuilder.Mu<E>, B> behavior2) {
            final TriggerWithResult<E, A> triggerWithResult = BehaviorBuilder.get(behavior1);
            final TriggerWithResult<E, B> triggerWithResult2 = BehaviorBuilder.get(behavior2);
            final TriggerWithResult<E, BiFunction<A, B, R>> triggerWithResult3 = BehaviorBuilder.get(mapper);
            return BehaviorBuilder.create((TriggerWithResult<E, R>)new TriggerWithResult<E, R>(this) {
                @Override
                public R tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    final A object = triggerWithResult.tryTrigger(level, entity, gameTime);
                    if (object == null) {
                        return null;
                    }
                    final B object2 = triggerWithResult2.tryTrigger(level, entity, gameTime);
                    if (object2 == null) {
                        return null;
                    }
                    final BiFunction<A, B, R> biFunction = triggerWithResult3.tryTrigger(level, entity, gameTime);
                    return (biFunction == null) ? null : biFunction.apply(object, object2);
                }
                
                @Override
                public String debugString() {
                    return triggerWithResult3.debugString() + " * " + triggerWithResult.debugString() + " * " + triggerWithResult2.debugString();
                }
                
                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
        
        @Override
        public <T1, T2, T3, R> BehaviorBuilder<E, R> ap3(final App<BehaviorBuilder.Mu<E>, Function3<T1, T2, T3, R>> mapper, final App<BehaviorBuilder.Mu<E>, T1> behavior1, final App<BehaviorBuilder.Mu<E>, T2> behavior2, final App<BehaviorBuilder.Mu<E>, T3> behavior3) {
            final TriggerWithResult<E, T1> triggerWithResult = BehaviorBuilder.get(behavior1);
            final TriggerWithResult<E, T2> triggerWithResult2 = BehaviorBuilder.get(behavior2);
            final TriggerWithResult<E, T3> triggerWithResult3 = BehaviorBuilder.get(behavior3);
            final TriggerWithResult<E, Function3<T1, T2, T3, R>> triggerWithResult4 = BehaviorBuilder.get(mapper);
            return BehaviorBuilder.create((TriggerWithResult<E, R>)new TriggerWithResult<E, R>(this) {
                @Override
                public R tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    final T1 object = triggerWithResult.tryTrigger(level, entity, gameTime);
                    if (object == null) {
                        return null;
                    }
                    final T2 object2 = triggerWithResult2.tryTrigger(level, entity, gameTime);
                    if (object2 == null) {
                        return null;
                    }
                    final T3 object3 = triggerWithResult3.tryTrigger(level, entity, gameTime);
                    if (object3 == null) {
                        return null;
                    }
                    final Function3<T1, T2, T3, R> function3 = triggerWithResult4.tryTrigger(level, entity, gameTime);
                    return (function3 == null) ? null : function3.apply(object, object2, object3);
                }
                
                @Override
                public String debugString() {
                    return triggerWithResult4.debugString() + " * " + triggerWithResult.debugString() + " * " + triggerWithResult2.debugString() + " * " + triggerWithResult3.debugString();
                }
                
                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
        
        @Override
        public <T1, T2, T3, T4, R> BehaviorBuilder<E, R> ap4(final App<BehaviorBuilder.Mu<E>, Function4<T1, T2, T3, T4, R>> mapper, final App<BehaviorBuilder.Mu<E>, T1> behavior1, final App<BehaviorBuilder.Mu<E>, T2> behavior2, final App<BehaviorBuilder.Mu<E>, T3> behavior3, final App<BehaviorBuilder.Mu<E>, T4> behavior4) {
            final TriggerWithResult<E, T1> triggerWithResult = BehaviorBuilder.get(behavior1);
            final TriggerWithResult<E, T2> triggerWithResult2 = BehaviorBuilder.get(behavior2);
            final TriggerWithResult<E, T3> triggerWithResult3 = BehaviorBuilder.get(behavior3);
            final TriggerWithResult<E, T4> triggerWithResult4 = BehaviorBuilder.get(behavior4);
            final TriggerWithResult<E, Function4<T1, T2, T3, T4, R>> triggerWithResult5 = BehaviorBuilder.get(mapper);
            return BehaviorBuilder.create((TriggerWithResult<E, R>)new TriggerWithResult<E, R>(this) {
                @Override
                public R tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    final T1 object = triggerWithResult.tryTrigger(level, entity, gameTime);
                    if (object == null) {
                        return null;
                    }
                    final T2 object2 = triggerWithResult2.tryTrigger(level, entity, gameTime);
                    if (object2 == null) {
                        return null;
                    }
                    final T3 object3 = triggerWithResult3.tryTrigger(level, entity, gameTime);
                    if (object3 == null) {
                        return null;
                    }
                    final T4 object4 = triggerWithResult4.tryTrigger(level, entity, gameTime);
                    if (object4 == null) {
                        return null;
                    }
                    final Function4<T1, T2, T3, T4, R> function4 = triggerWithResult5.tryTrigger(level, entity, gameTime);
                    return (function4 == null) ? null : function4.apply(object, object2, object3, object4);
                }
                
                @Override
                public String debugString() {
                    return triggerWithResult5.debugString() + " * " + triggerWithResult.debugString() + " * " + triggerWithResult2.debugString() + " * " + triggerWithResult3.debugString() + " * " + triggerWithResult4.debugString();
                }
                
                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
        
        static final class Mu<E extends LivingEntity> implements Applicative.Mu
        {
            private Mu() {
            }
        }
    }
    
    public static final class Mu<E extends LivingEntity> implements K1
    {
    }
    
    static final class PureMemory<E extends LivingEntity, F extends K1, Value> extends BehaviorBuilder<E, MemoryAccessor<F, Value>>
    {
        PureMemory(final MemoryCondition<F, Value> trigger) {
            super((TriggerWithResult<LivingEntity, Object>)new TriggerWithResult<E, MemoryAccessor<F, Value>>() {
                @Override
                public MemoryAccessor<F, Value> tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    final Brain<?> brain = entity.getBrain();
                    final Optional<Value> memoryInternal = brain.getMemoryInternal(trigger.memory());
                    return (memoryInternal == null) ? null : trigger.createAccessor(brain, memoryInternal);
                }
                
                @Override
                public String debugString() {
                    return "M[" + String.valueOf(trigger);
                }
                
                @Override
                public String toString() {
                    return this.debugString();
                }
            });
        }
    }
    
    static final class TriggerWrapper<E extends LivingEntity> extends BehaviorBuilder<E, Unit>
    {
        TriggerWrapper(final Trigger<? super E> trigger) {
            super((TriggerWithResult<LivingEntity, Object>)new TriggerWithResult<E, Unit>() {
                @Override
                public Unit tryTrigger(final ServerLevel level, final E entity, final long gameTime) {
                    return trigger.trigger(level, entity, gameTime) ? Unit.INSTANCE : null;
                }
                
                @Override
                public String debugString() {
                    return "T[" + String.valueOf(trigger);
                }
            });
        }
    }
    
    interface TriggerWithResult<E extends LivingEntity, R>
    {
        R tryTrigger(final ServerLevel p0, final E p1, final long p2);
        
        String debugString();
    }
}
