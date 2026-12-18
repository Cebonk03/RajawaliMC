// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.util.Iterator;
import java.util.function.Supplier;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import com.google.common.collect.Lists;
import java.util.List;

public class GameTestSequence
{
    final GameTestInfo parent;
    private final List<GameTestEvent> events;
    private int lastTick;
    
    GameTestSequence(final GameTestInfo parent) {
        this.events = (List<GameTestEvent>)Lists.newArrayList();
        this.parent = parent;
        this.lastTick = parent.getTick();
    }
    
    public GameTestSequence thenWaitUntil(final Runnable task) {
        this.events.add(GameTestEvent.create(task));
        return this;
    }
    
    public GameTestSequence thenWaitUntil(final long expectedDelay, final Runnable task) {
        this.events.add(GameTestEvent.create(expectedDelay, task));
        return this;
    }
    
    public GameTestSequence thenIdle(final int tick) {
        return this.thenExecuteAfter(tick, () -> {});
    }
    
    public GameTestSequence thenExecute(final Runnable task) {
        this.events.add(GameTestEvent.create(() -> this.executeWithoutFail(task)));
        return this;
    }
    
    public GameTestSequence thenExecuteAfter(final int tick, final Runnable task) {
        this.events.add(GameTestEvent.create(() -> {
            if (this.parent.getTick() < this.lastTick + tick) {
                throw new GameTestAssertException(Component.translatable("test.error.sequence.not_completed"), this.parent.getTick());
            }
            else {
                this.executeWithoutFail(task);
                return;
            }
        }));
        return this;
    }
    
    public GameTestSequence thenExecuteFor(final int tick, final Runnable task) {
        this.events.add(GameTestEvent.create(() -> {
            if (this.parent.getTick() < this.lastTick + tick) {
                this.executeWithoutFail(task);
                throw new GameTestAssertException(Component.translatable("test.error.sequence.not_completed"), this.parent.getTick());
            }
            else {
                return;
            }
        }));
        return this;
    }
    
    public void thenSucceed() {
        final List<GameTestEvent> events = this.events;
        final GameTestInfo parent = this.parent;
        Objects.requireNonNull(parent);
        events.add(GameTestEvent.create(parent::succeed));
    }
    
    public void thenFail(final Supplier<GameTestException> exception) {
        this.events.add(GameTestEvent.create(() -> this.parent.fail(exception.get())));
    }
    
    public Condition thenTrigger() {
        final Condition condition = new Condition();
        this.events.add(GameTestEvent.create(() -> condition.trigger(this.parent.getTick())));
        return condition;
    }
    
    public void tickAndContinue(final int tickCount) {
        try {
            this.tick(tickCount);
        }
        catch (final GameTestAssertException ex) {}
    }
    
    public void tickAndFailIfNotComplete(final int tickCount) {
        try {
            this.tick(tickCount);
        }
        catch (final GameTestAssertException var3) {
            this.parent.fail(var3);
        }
    }
    
    private void executeWithoutFail(final Runnable task) {
        try {
            task.run();
        }
        catch (final GameTestAssertException var3) {
            this.parent.fail(var3);
        }
    }
    
    private void tick(final int tickCount) {
        final Iterator<GameTestEvent> iterator = this.events.iterator();
        while (iterator.hasNext()) {
            final GameTestEvent gameTestEvent = iterator.next();
            gameTestEvent.assertion.run();
            iterator.remove();
            final int i = tickCount - this.lastTick;
            final int i2 = this.lastTick;
            this.lastTick = tickCount;
            if (gameTestEvent.expectedDelay != null && gameTestEvent.expectedDelay != i) {
                this.parent.fail(new GameTestAssertException(Component.translatable("test.error.sequence.invalid_tick", i2 + gameTestEvent.expectedDelay), tickCount));
                break;
            }
        }
    }
    
    public class Condition
    {
        private static final int NOT_TRIGGERED = -1;
        private int triggerTime;
        
        public Condition() {
            this.triggerTime = -1;
        }
        
        void trigger(final int triggerTime) {
            if (this.triggerTime != -1) {
                throw new IllegalStateException("Condition already triggered at " + this.triggerTime);
            }
            this.triggerTime = triggerTime;
        }
        
        public void assertTriggeredThisTick() {
            final int tick = GameTestSequence.this.parent.getTick();
            if (this.triggerTime == tick) {
                return;
            }
            if (this.triggerTime == -1) {
                throw new GameTestAssertException(Component.translatable("test.error.sequence.condition_not_triggered"), tick);
            }
            throw new GameTestAssertException(Component.translatable("test.error.sequence.condition_already_triggered", this.triggerTime), tick);
        }
    }
}
