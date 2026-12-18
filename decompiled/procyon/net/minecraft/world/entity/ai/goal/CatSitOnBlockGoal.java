// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.feline.Cat;

public class CatSitOnBlockGoal extends MoveToBlockGoal
{
    private final Cat cat;
    
    public CatSitOnBlockGoal(final Cat cat, final double speedModifier) {
        super(cat, speedModifier, 8);
        this.cat = cat;
    }
    
    @Override
    public boolean canUse() {
        return this.cat.isTame() && !this.cat.isOrderedToSit() && super.canUse();
    }
    
    @Override
    public void start() {
        super.start();
        this.cat.setInSittingPose(false);
    }
    
    @Override
    public void stop() {
        super.stop();
        this.cat.setInSittingPose(false);
    }
    
    @Override
    public void tick() {
        super.tick();
        this.cat.setInSittingPose(this.isReachedTarget());
    }
    
    @Override
    protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
        final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null || !chunk.getBlockState(pos.above()).isAir()) {
            return false;
        }
        final BlockState blockState = chunk.getBlockState(pos);
        return blockState.is(Blocks.CHEST) ? (ChestBlockEntity.getOpenCount(level, pos) < 1) : ((blockState.is(Blocks.FURNACE) && blockState.getValue((Property<Boolean>)AbstractFurnaceBlock.LIT)) || blockState.is(BlockTags.BEDS, state -> state.getOptionalValue(BedBlock.PART).map(bedPart -> bedPart != BedPart.HEAD).orElse(true)));
    }
}
