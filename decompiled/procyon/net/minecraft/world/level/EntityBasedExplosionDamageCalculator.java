// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.Optional;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public class EntityBasedExplosionDamageCalculator extends ExplosionDamageCalculator
{
    private final Entity source;
    
    public EntityBasedExplosionDamageCalculator(final Entity source) {
        this.source = source;
    }
    
    @Override
    public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluid) {
        final Optional<Float> optionalBlastResistance = super.getBlockExplosionResistance(explosion, level, pos, state, fluid);
        if (optionalBlastResistance.isPresent()) {
            final float resistance = optionalBlastResistance.get();
            final float effectiveExplosionResistance = this.source.getBlockExplosionResistance(explosion, level, pos, state, fluid, resistance);
            if (effectiveExplosionResistance != resistance) {
                return Optional.of(effectiveExplosionResistance);
            }
        }
        return optionalBlastResistance;
    }
    
    @Override
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
        return this.source.shouldBlockExplode(explosion, level, pos, state, power);
    }
}
