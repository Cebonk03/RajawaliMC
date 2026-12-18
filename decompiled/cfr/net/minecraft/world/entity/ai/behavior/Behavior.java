/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.util.MappingEnvironment;
import io.papermc.paper.util.ObfHelper;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public abstract class Behavior<E extends LivingEntity>
implements BehaviorControl<E> {
    public static final int DEFAULT_DURATION = 60;
    protected final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private Status status = Status.STOPPED;
    private long endTimestamp;
    private final int minDuration;
    private final int maxDuration;
    private final String configKey;
    private long cachedMemoryModCount = -1L;
    private boolean cachedHasRequiredMemoryState;

    public Behavior(Map<MemoryModuleType<?>, MemoryStatus> entryCondition) {
        this(entryCondition, 60);
    }

    public Behavior(Map<MemoryModuleType<?>, MemoryStatus> entryCondition, int duration) {
        this(entryCondition, duration, duration);
    }

    public Behavior(Map<MemoryModuleType<?>, MemoryStatus> entryCondition, int minDuration, int maxDuration) {
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
        this.entryCondition = new Reference2ObjectOpenHashMap(entryCondition);
        String key = MappingEnvironment.reobf() ? ObfHelper.INSTANCE.deobfClassName(this.getClass().getName()) : this.getClass().getName();
        int lastSeparator = key.lastIndexOf(46);
        if (lastSeparator != -1) {
            key = key.substring(lastSeparator + 1);
        }
        this.configKey = key.toLowerCase(Locale.ROOT);
    }

    @Override
    public Status getStatus() {
        return this.status;
    }

    @Override
    public final boolean tryStart(ServerLevel level, E owner, long gameTime) {
        int tickRate;
        int n = tickRate = level.hasLimitedBehaviors ? Objects.requireNonNullElse(level.paperConfig().tickRates.behavior.get(((Entity)owner).getType(), this.configKey), -1) : -1;
        if (tickRate > -1 && gameTime < this.endTimestamp + (long)tickRate) {
            return false;
        }
        if (this.hasRequiredMemories(owner) && this.checkExtraStartConditions(level, owner)) {
            this.status = Status.RUNNING;
            int i = this.minDuration + level.getRandom().nextInt(this.maxDuration + 1 - this.minDuration);
            this.endTimestamp = gameTime + (long)i;
            this.start(level, owner, gameTime);
            return true;
        }
        return false;
    }

    protected void start(ServerLevel level, E entity, long gameTime) {
    }

    @Override
    public final void tickOrStop(ServerLevel level, E entity, long gameTime) {
        if (!this.timedOut(gameTime) && this.canStillUse(level, entity, gameTime)) {
            this.tick(level, entity, gameTime);
        } else {
            this.doStop(level, entity, gameTime);
        }
    }

    protected void tick(ServerLevel level, E owner, long gameTime) {
    }

    @Override
    public final void doStop(ServerLevel level, E entity, long gameTime) {
        this.status = Status.STOPPED;
        this.stop(level, entity, gameTime);
    }

    protected void stop(ServerLevel level, E entity, long gameTime) {
    }

    protected boolean canStillUse(ServerLevel level, E entity, long gameTime) {
        return false;
    }

    protected boolean timedOut(long gameTime) {
        return gameTime > this.endTimestamp;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return true;
    }

    @Override
    public String debugString() {
        return this.getClass().getSimpleName();
    }

    protected boolean hasRequiredMemories(E owner) {
        Brain<?> brain = ((LivingEntity)owner).getBrain();
        long modCount = brain.memoryModCount;
        if (this.cachedMemoryModCount == modCount) {
            return this.cachedHasRequiredMemoryState;
        }
        this.cachedMemoryModCount = modCount;
        ObjectIterator fastIterator = ((Reference2ObjectOpenHashMap)this.entryCondition).reference2ObjectEntrySet().fastIterator();
        while (fastIterator.hasNext()) {
            Reference2ObjectMap.Entry entry = (Reference2ObjectMap.Entry)fastIterator.next();
            if (brain.checkMemory((MemoryModuleType)entry.getKey(), (MemoryStatus)((Object)entry.getValue()))) continue;
            this.cachedHasRequiredMemoryState = false;
            return false;
        }
        this.cachedHasRequiredMemoryState = true;
        return true;
    }

    public static enum Status {
        STOPPED,
        RUNNING;

    }
}

