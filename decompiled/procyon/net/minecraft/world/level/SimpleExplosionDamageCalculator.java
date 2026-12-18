// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import java.util.Optional;

public class SimpleExplosionDamageCalculator extends ExplosionDamageCalculator
{
    private final boolean explodesBlocks;
    private final boolean damagesEntities;
    private final Optional<Float> knockbackMultiplier;
    private final Optional<HolderSet<Block>> immuneBlocks;
    
    public SimpleExplosionDamageCalculator(final boolean explodesBlocks, final boolean damagesEntities, final Optional<Float> knockbackMultiplier, final Optional<HolderSet<Block>> immuneBlocks) {
        this.explodesBlocks = explodesBlocks;
        this.damagesEntities = damagesEntities;
        this.knockbackMultiplier = knockbackMultiplier;
        this.immuneBlocks = immuneBlocks;
    }
    
    @Override
    public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluid) {
        if (this.immuneBlocks.isPresent()) {
            return state.is(this.immuneBlocks.get()) ? Optional.of(3600000.0f) : Optional.empty();
        }
        return super.getBlockExplosionResistance(explosion, level, pos, state, fluid);
    }
    
    @Override
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float power) {
        return this.explodesBlocks;
    }
    
    @Override
    public boolean shouldDamageEntity(final Explosion explosion, final Entity entity) {
        return this.damagesEntities;
    }
    
    @Override
    public float getKnockbackMultiplier(final Entity entity) {
        boolean b = false;
        Label_0027: {
            if (entity instanceof final Player player) {
                if (player.getAbilities().flying) {
                    b = true;
                    break Label_0027;
                }
            }
            b = false;
        }
        final boolean flag = b;
        return flag ? 0.0f : this.knockbackMultiplier.orElseGet(() -> super.getKnockbackMultiplier(entity));
    }
}
