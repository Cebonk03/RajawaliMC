// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class SlimeBlock extends HalfTransparentBlock
{
    public static final MapCodec<SlimeBlock> CODEC;
    
    public MapCodec<SlimeBlock> codec() {
        return SlimeBlock.CODEC;
    }
    
    public SlimeBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        if (!entity.isSuppressingBounce()) {
            entity.causeFallDamage(fallDistance, 0.0f, level.damageSources().fall());
        }
    }
    
    @Override
    public void updateEntityMovementAfterFallOn(final BlockGetter level, final Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityMovementAfterFallOn(level, entity);
        }
        else {
            this.bounceUp(entity);
        }
    }
    
    private void bounceUp(final Entity entity) {
        final Vec3 deltaMovement = entity.getDeltaMovement();
        if (deltaMovement.y < 0.0) {
            final double d = (entity instanceof LivingEntity) ? 1.0 : 0.8;
            entity.setDeltaMovement(deltaMovement.x, -deltaMovement.y * d, deltaMovement.z);
        }
    }
    
    @Override
    public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
        final double abs = Math.abs(entity.getDeltaMovement().y);
        if (abs < 0.1 && !entity.isSteppingCarefully()) {
            final double d = 0.4 + abs * 0.2;
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(d, 1.0, d));
        }
        super.stepOn(level, pos, state, entity);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SlimeBlock::new);
    }
}
