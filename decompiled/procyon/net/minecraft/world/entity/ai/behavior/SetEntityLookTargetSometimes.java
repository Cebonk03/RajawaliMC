// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.valueproviders.UniformInt;

@Deprecated
public class SetEntityLookTargetSometimes
{
    public static BehaviorControl<LivingEntity> create(final float maxDist, final UniformInt interval) {
        return create(maxDist, interval, entity -> true);
    }
    
    public static BehaviorControl<LivingEntity> create(final EntityType<?> entityType, final float maxDist, final UniformInt interval) {
        return create(maxDist, interval, entity -> entityType.equals(entity.getType()));
    }
    
    private static BehaviorControl<LivingEntity> create(final float maxDist, final UniformInt interval, final Predicate<LivingEntity> canLookAtTarget) {
        final float f = maxDist * maxDist;
        final Ticker ticker = new Ticker(interval);
        return BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.LOOK_TARGET), instance.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(instance, (lookTarget, nearestVisibleLivingEntities) -> (level, entity, gameTime) -> {
            final Optional<LivingEntity> optional = instance.get(nearestVisibleLivingEntities).findClosest(canLookAtTarget.and(target -> target.distanceToSqr(entity) <= f));
            if (optional.isEmpty()) {
                return 0;
            }
            else if (!ticker.tickDownAndCheck(level.random)) {
                return 0;
            }
            else {
                lookTarget.set(new EntityTracker(optional.get(), true));
                return 1;
            }
        }));
    }
    
    public static final class Ticker
    {
        private final UniformInt interval;
        private int ticksUntilNextStart;
        
        public Ticker(final UniformInt interval) {
            if (interval.getMinValue() <= 1) {
                throw new IllegalArgumentException();
            }
            this.interval = interval;
        }
        
        public boolean tickDownAndCheck(final RandomSource random) {
            if (this.ticksUntilNextStart == 0) {
                this.ticksUntilNextStart = this.interval.sample(random) - 1;
                return false;
            }
            final int ticksUntilNextStart = this.ticksUntilNextStart - 1;
            this.ticksUntilNextStart = ticksUntilNextStart;
            return ticksUntilNextStart == 0;
        }
    }
}
