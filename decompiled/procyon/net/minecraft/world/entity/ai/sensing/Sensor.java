// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import java.util.Locale;
import io.papermc.paper.util.ObfHelper;
import io.papermc.paper.util.MappingEnvironment;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

public abstract class Sensor<E extends LivingEntity>
{
    private static final RandomSource RANDOM;
    private static final int DEFAULT_SCAN_RATE = 20;
    private static final int DEFAULT_TARGETING_RANGE = 16;
    private static final TargetingConditions TARGET_CONDITIONS;
    private static final TargetingConditions TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING;
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS;
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING;
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT;
    private static final TargetingConditions ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT;
    private final int scanRate;
    private long timeToTick;
    private final String configKey;
    
    public Sensor(final int scanRate) {
        String key = MappingEnvironment.reobf() ? ObfHelper.INSTANCE.deobfClassName(this.getClass().getName()) : this.getClass().getName();
        final int lastSeparator = key.lastIndexOf(46);
        if (lastSeparator != -1) {
            key = key.substring(lastSeparator + 1);
        }
        this.configKey = key.toLowerCase(Locale.ROOT);
        this.scanRate = scanRate;
        this.timeToTick = Sensor.RANDOM.nextInt(scanRate);
    }
    
    public Sensor() {
        this(20);
    }
    
    public final void tick(final ServerLevel level, final E entity) {
        final long timeToTick = this.timeToTick - 1L;
        this.timeToTick = timeToTick;
        if (timeToTick <= 0L) {
            this.timeToTick = (long)(level.hasLimitedSensors ? Objects.requireNonNullElse(level.paperConfig().tickRates.sensor.get(entity.getType(), this.configKey), this.scanRate) : ((long)this.scanRate));
            this.updateTargetingConditionRanges(entity);
            this.doTick(level, entity);
        }
    }
    
    private void updateTargetingConditionRanges(final E entity) {
        final double attributeValue = entity.getAttributeValue(Attributes.FOLLOW_RANGE);
        Sensor.TARGET_CONDITIONS.range(attributeValue);
        Sensor.TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(attributeValue);
        Sensor.ATTACK_TARGET_CONDITIONS.range(attributeValue);
        Sensor.ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.range(attributeValue);
        Sensor.ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.range(attributeValue);
        Sensor.ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.range(attributeValue);
    }
    
    protected abstract void doTick(final ServerLevel p0, final E p1);
    
    public abstract Set<MemoryModuleType<?>> requires();
    
    public static boolean isEntityTargetable(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        return entity.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target) ? Sensor.TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(level, entity, target) : Sensor.TARGET_CONDITIONS.test(level, entity, target);
    }
    
    public static boolean isEntityAttackable(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        return entity.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target) ? Sensor.ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING.test(level, entity, target) : Sensor.ATTACK_TARGET_CONDITIONS.test(level, entity, target);
    }
    
    public static BiPredicate<ServerLevel, LivingEntity> wasEntityAttackableLastNTicks(final LivingEntity entity, final int ticks) {
        return rememberPositives(ticks, (level, target) -> isEntityAttackable(level, entity, target));
    }
    
    public static boolean isEntityAttackableIgnoringLineOfSight(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        return entity.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target) ? Sensor.ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT.test(level, entity, target) : Sensor.ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT.test(level, entity, target);
    }
    
    static <T, U> BiPredicate<T, U> rememberPositives(final int ticks, final BiPredicate<T, U> predicate) {
        final AtomicInteger atomicInteger = new AtomicInteger(0);
        return (object, object1) -> {
            if (predicate.test(object, object1)) {
                atomicInteger.set(ticks);
                return true;
            }
            else {
                return atomicInteger.decrementAndGet() >= 0;
            }
        };
    }
    
    static {
        RANDOM = RandomSource.createThreadSafe();
        TARGET_CONDITIONS = TargetingConditions.forNonCombat().range(16.0);
        TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions.forNonCombat().range(16.0).ignoreInvisibilityTesting();
        ATTACK_TARGET_CONDITIONS = TargetingConditions.forCombat().range(16.0);
        ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_TESTING = TargetingConditions.forCombat().range(16.0).ignoreInvisibilityTesting();
        ATTACK_TARGET_CONDITIONS_IGNORE_LINE_OF_SIGHT = TargetingConditions.forCombat().range(16.0).ignoreLineOfSight();
        ATTACK_TARGET_CONDITIONS_IGNORE_INVISIBILITY_AND_LINE_OF_SIGHT = TargetingConditions.forCombat().range(16.0).ignoreLineOfSight().ignoreInvisibilityTesting();
    }
}
