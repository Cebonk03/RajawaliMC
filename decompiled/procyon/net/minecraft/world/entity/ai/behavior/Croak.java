// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.frog.Frog;

public class Croak extends Behavior<Frog>
{
    private static final int CROAK_TICKS = 60;
    private static final int TIME_OUT_DURATION = 100;
    private int croakCounter;
    
    public Croak() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), 100);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Frog owner) {
        return owner.getPose() == Pose.STANDING;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Frog entity, final long gameTime) {
        return this.croakCounter < 60;
    }
    
    @Override
    protected void start(final ServerLevel level, final Frog entity, final long gameTime) {
        if (!entity.isInLiquid()) {
            entity.setPose(Pose.CROAKING);
            this.croakCounter = 0;
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Frog entity, final long gameTime) {
        entity.setPose(Pose.STANDING);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Frog owner, final long gameTime) {
        ++this.croakCounter;
    }
}
