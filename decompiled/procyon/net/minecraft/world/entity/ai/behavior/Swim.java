// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.Mob;

public class Swim<T extends Mob> extends Behavior<T>
{
    private final float chance;
    
    public Swim(final float chance) {
        super(ImmutableMap.of());
        this.chance = chance;
    }
    
    public static <T extends Mob> boolean shouldSwim(final T mob) {
        return (mob.isInWater() && mob.getFluidHeight(FluidTags.WATER) > mob.getFluidJumpThreshold()) || mob.isInLava();
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Mob owner) {
        return shouldSwim(owner);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Mob entity, final long gameTime) {
        return this.checkExtraStartConditions(level, entity);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Mob owner, final long gameTime) {
        if (owner.getRandom().nextFloat() < this.chance) {
            owner.getJumpControl().jump();
        }
    }
}
