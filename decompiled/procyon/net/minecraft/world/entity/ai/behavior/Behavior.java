// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.entity.ai.Brain;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import java.util.Locale;
import io.papermc.paper.util.ObfHelper;
import io.papermc.paper.util.MappingEnvironment;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;

public abstract class Behavior<E extends LivingEntity> implements BehaviorControl<E>
{
    public static final int DEFAULT_DURATION = 60;
    protected final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private Status status;
    private long endTimestamp;
    private final int minDuration;
    private final int maxDuration;
    private final String configKey;
    private long cachedMemoryModCount;
    private boolean cachedHasRequiredMemoryState;
    
    public Behavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition) {
        this(entryCondition, 60);
    }
    
    public Behavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final int duration) {
        this(entryCondition, duration, duration);
    }
    
    public Behavior(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final int minDuration, final int maxDuration) {
        this.status = Status.STOPPED;
        this.cachedMemoryModCount = -1L;
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
        this.entryCondition = new Reference2ObjectOpenHashMap<MemoryModuleType<?>, MemoryStatus>(entryCondition);
        String key = MappingEnvironment.reobf() ? ObfHelper.INSTANCE.deobfClassName(this.getClass().getName()) : this.getClass().getName();
        final int lastSeparator = key.lastIndexOf(46);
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
    public final boolean tryStart(final ServerLevel level, final E owner, final long gameTime) {
        final int tickRate = level.hasLimitedBehaviors ? Objects.requireNonNullElse(level.paperConfig().tickRates.behavior.get(owner.getType(), this.configKey), -1) : -1;
        if (tickRate > -1 && gameTime < this.endTimestamp + tickRate) {
            return false;
        }
        if (this.hasRequiredMemories(owner) && this.checkExtraStartConditions(level, owner)) {
            this.status = Status.RUNNING;
            final int i = this.minDuration + level.getRandom().nextInt(this.maxDuration + 1 - this.minDuration);
            this.endTimestamp = gameTime + i;
            this.start(level, owner, gameTime);
            return true;
        }
        return false;
    }
    
    protected void start(final ServerLevel level, final E entity, final long gameTime) {
    }
    
    @Override
    public final void tickOrStop(final ServerLevel level, final E entity, final long gameTime) {
        if (!this.timedOut(gameTime) && this.canStillUse(level, entity, gameTime)) {
            this.tick(level, entity, gameTime);
        }
        else {
            this.doStop(level, entity, gameTime);
        }
    }
    
    protected void tick(final ServerLevel level, final E owner, final long gameTime) {
    }
    
    @Override
    public final void doStop(final ServerLevel level, final E entity, final long gameTime) {
        this.status = Status.STOPPED;
        this.stop(level, entity, gameTime);
    }
    
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
    }
    
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return false;
    }
    
    protected boolean timedOut(final long gameTime) {
        return gameTime > this.endTimestamp;
    }
    
    protected boolean checkExtraStartConditions(final ServerLevel level, final E owner) {
        return true;
    }
    
    @Override
    public String debugString() {
        return this.getClass().getSimpleName();
    }
    
    protected boolean hasRequiredMemories(final E owner) {
        final Brain<?> brain = owner.getBrain();
        final long modCount = brain.memoryModCount;
        if (this.cachedMemoryModCount == modCount) {
            return this.cachedHasRequiredMemoryState;
        }
        this.cachedMemoryModCount = modCount;
        final ObjectIterator<Reference2ObjectMap.Entry<MemoryModuleType<?>, MemoryStatus>> fastIterator = ((Reference2ObjectOpenHashMap)this.entryCondition).reference2ObjectEntrySet().fastIterator();
        while (fastIterator.hasNext()) {
            final Reference2ObjectMap.Entry<MemoryModuleType<?>, MemoryStatus> entry = fastIterator.next();
            if (!brain.checkMemory(entry.getKey(), entry.getValue())) {
                return this.cachedHasRequiredMemoryState = false;
            }
        }
        return this.cachedHasRequiredMemoryState = true;
    }
    
    public enum Status
    {
        STOPPED, 
        RUNNING;
    }
}
