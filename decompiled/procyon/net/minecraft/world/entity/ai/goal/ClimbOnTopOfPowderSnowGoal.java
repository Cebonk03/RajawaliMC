// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.EntityTypeTags;
import java.util.EnumSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;

public class ClimbOnTopOfPowderSnowGoal extends Goal
{
    private final Mob mob;
    private final Level level;
    
    public ClimbOnTopOfPowderSnowGoal(final Mob mob, final Level level) {
        this.mob = mob;
        this.level = level;
        this.setFlags(EnumSet.of(Flag.JUMP));
    }
    
    @Override
    public boolean canUse() {
        final boolean flag = this.mob.wasInPowderSnow || this.mob.isInPowderSnow;
        if (flag && this.mob.getType().is(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)) {
            final BlockPos blockPos = this.mob.blockPosition().above();
            final BlockState blockState = this.level.getBlockState(blockPos);
            return blockState.is(Blocks.POWDER_SNOW) || blockState.getCollisionShape(this.level, blockPos) == Shapes.empty();
        }
        return false;
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
    
    @Override
    public void tick() {
        this.mob.getJumpControl().jump();
    }
}
