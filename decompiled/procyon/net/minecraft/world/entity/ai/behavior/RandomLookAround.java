// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Mob;

public class RandomLookAround extends Behavior<Mob>
{
    private final IntProvider interval;
    private final float maxYaw;
    private final float minPitch;
    private final float pitchRange;
    
    public RandomLookAround(final IntProvider interval, final float maxYaw, final float minPitch, final float maxPitch) {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<PositionTracker>)MemoryModuleType.GAZE_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT));
        if (minPitch > maxPitch) {
            throw new IllegalArgumentException("Minimum pitch is larger than maximum pitch! " + minPitch + " > " + maxPitch);
        }
        this.interval = interval;
        this.maxYaw = maxYaw;
        this.minPitch = minPitch;
        this.pitchRange = maxPitch - minPitch;
    }
    
    @Override
    protected void start(final ServerLevel level, final Mob entity, final long gameTime) {
        final RandomSource random = entity.getRandom();
        final float f = Mth.clamp(random.nextFloat() * this.pitchRange + this.minPitch, -90.0f, 90.0f);
        final float f2 = Mth.wrapDegrees(entity.getYRot() + 2.0f * random.nextFloat() * this.maxYaw - this.maxYaw);
        final Vec3 vec3 = Vec3.directionFromRotation(f, f2);
        entity.getBrain().setMemory((MemoryModuleType<BlockPosTracker>)MemoryModuleType.LOOK_TARGET, new BlockPosTracker(entity.getEyePosition().add(vec3)));
        entity.getBrain().setMemory(MemoryModuleType.GAZE_COOLDOWN_TICKS, this.interval.sample(random));
    }
}
