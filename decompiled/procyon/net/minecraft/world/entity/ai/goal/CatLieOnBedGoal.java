// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import java.util.EnumSet;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.feline.Cat;

public class CatLieOnBedGoal extends MoveToBlockGoal
{
    private final Cat cat;
    
    public CatLieOnBedGoal(final Cat cat, final double speedModifier, final int searchRange) {
        super(cat, speedModifier, searchRange, 6);
        this.cat = cat;
        super.verticalSearchStart = -2;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        return this.cat.isTame() && !this.cat.isOrderedToSit() && !this.cat.isLying() && super.canUse();
    }
    
    @Override
    public void start() {
        super.start();
        this.cat.setInSittingPose(false);
    }
    
    @Override
    protected int nextStartTick(final PathfinderMob creature) {
        return 40;
    }
    
    @Override
    public void stop() {
        super.stop();
        this.cat.setLying(false);
    }
    
    @Override
    public void tick() {
        super.tick();
        this.cat.setInSittingPose(false);
        if (!this.isReachedTarget()) {
            this.cat.setLying(false);
        }
        else if (!this.cat.isLying()) {
            this.cat.setLying(true);
        }
    }
    
    @Override
    protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
        final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk != null && chunk.getBlockState(pos.above()).isAir() && chunk.getBlockState(pos).is(BlockTags.BEDS);
    }
}
