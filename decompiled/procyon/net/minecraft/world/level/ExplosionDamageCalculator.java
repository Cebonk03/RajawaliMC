// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import java.util.Optional;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class ExplosionDamageCalculator
{
    public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluid) {
        return (state.isAir() && fluid.isEmpty()) ? Optional.empty() : Optional.of(Math.max(state.getBlock().getExplosionResistance(), fluid.getExplosionResistance()));
    }
    
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
        return true;
    }
    
    public boolean shouldDamageEntity(final Explosion explosion, final Entity entity) {
        return true;
    }
    
    public float getKnockbackMultiplier(final Entity entity) {
        return 1.0f;
    }
    
    public float getEntityDamageAmount(final Explosion explosion, final Entity entity, final float seenPercent) {
        final float f = explosion.radius() * 2.0f;
        final Vec3 vec3 = explosion.center();
        final double d = Math.sqrt(entity.distanceToSqr(vec3)) / f;
        final double d2 = (1.0 - d) * seenPercent;
        return (float)((d2 * d2 + d2) / 2.0 * 7.0 * f + 1.0);
    }
}
