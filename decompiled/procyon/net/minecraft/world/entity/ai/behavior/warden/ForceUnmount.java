// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior.warden;

import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class ForceUnmount extends Behavior<LivingEntity>
{
    public ForceUnmount() {
        super(ImmutableMap.of());
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final LivingEntity owner) {
        return owner.isPassenger();
    }
    
    @Override
    protected void start(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        entity.unRide();
    }
}
