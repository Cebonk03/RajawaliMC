// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.breeze;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class Slide extends Behavior<Breeze>
{
    public Slide() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_JUMP_COOLDOWN, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<LivingEntity>)MemoryModuleType.BREEZE_SHOOT, MemoryStatus.VALUE_ABSENT));
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Breeze owner) {
        return owner.onGround() && !owner.isInWater() && owner.getPose() == Pose.STANDING;
    }
    
    @Override
    protected void start(final ServerLevel level, final Breeze entity, final long gameTime) {
        final LivingEntity livingEntity = entity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if (livingEntity != null) {
            final boolean flag = entity.withinInnerCircleRange(livingEntity.position());
            Vec3 vec3 = null;
            if (flag) {
                final Vec3 posAway = DefaultRandomPos.getPosAway(entity, 5, 5, livingEntity.position());
                if (posAway != null && BreezeUtil.hasLineOfSight(entity, posAway) && livingEntity.distanceToSqr(posAway.x, posAway.y, posAway.z) > livingEntity.distanceToSqr(entity)) {
                    vec3 = posAway;
                }
            }
            if (vec3 == null) {
                vec3 = (entity.getRandom().nextBoolean() ? BreezeUtil.randomPointBehindTarget(livingEntity, entity.getRandom()) : randomPointInMiddleCircle(entity, livingEntity));
            }
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(BlockPos.containing(vec3), 0.6f, 1));
        }
    }
    
    private static Vec3 randomPointInMiddleCircle(final Breeze breeze, final LivingEntity target) {
        final Vec3 vec3 = target.position().subtract(breeze.position());
        final double d = vec3.length() - Mth.lerp(breeze.getRandom().nextDouble(), 8.0, 4.0);
        final Vec3 vec4 = vec3.normalize().multiply(d, d, d);
        return breeze.position().add(vec4);
    }
}
