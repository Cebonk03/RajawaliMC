// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;

public class RemoveBlockGoal extends MoveToBlockGoal
{
    private final Block blockToRemove;
    private final Mob removerMob;
    private int ticksSinceReachedGoal;
    private static final int WAIT_AFTER_BLOCK_FOUND = 20;
    
    public RemoveBlockGoal(final Block blockToRemove, final PathfinderMob removerMob, final double speedModifier, final int searchRange) {
        super(removerMob, speedModifier, 24, searchRange);
        this.blockToRemove = blockToRemove;
        this.removerMob = removerMob;
    }
    
    @Override
    public boolean canUse() {
        if (!Goal.getServerLevel(this.removerMob).getGameRules().get(GameRules.MOB_GRIEFING)) {
            return false;
        }
        if (super.nextStartTick > 0) {
            --super.nextStartTick;
            return false;
        }
        if (this.findNearestBlock()) {
            super.nextStartTick = Goal.reducedTickDelay(20);
            return true;
        }
        super.nextStartTick = this.nextStartTick(super.mob);
        return false;
    }
    
    @Override
    public void stop() {
        super.stop();
        this.removerMob.fallDistance = 1.0;
    }
    
    @Override
    public void start() {
        super.start();
        this.ticksSinceReachedGoal = 0;
    }
    
    public void playDestroyProgressSound(final LevelAccessor level, final BlockPos pos) {
    }
    
    public void playBreakSound(final Level level, final BlockPos pos) {
    }
    
    @Override
    public void tick() {
        super.tick();
        final Level level = this.removerMob.level();
        final BlockPos blockPos = this.removerMob.blockPosition();
        final BlockPos posWithBlock = this.getPosWithBlock(blockPos, level);
        final RandomSource random = this.removerMob.getRandom();
        if (this.isReachedTarget() && posWithBlock != null) {
            if (this.ticksSinceReachedGoal > 0) {
                final Vec3 deltaMovement = this.removerMob.getDeltaMovement();
                this.removerMob.setDeltaMovement(deltaMovement.x, 0.3, deltaMovement.z);
                if (!level.isClientSide()) {
                    final double d = 0.08;
                    ((ServerLevel)level).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.EGG)), posWithBlock.getX() + 0.5, posWithBlock.getY() + 0.7, posWithBlock.getZ() + 0.5, 3, (random.nextFloat() - 0.5) * 0.08, (random.nextFloat() - 0.5) * 0.08, (random.nextFloat() - 0.5) * 0.08, 0.15000000596046448);
                }
            }
            if (this.ticksSinceReachedGoal % 2 == 0) {
                final Vec3 deltaMovement = this.removerMob.getDeltaMovement();
                this.removerMob.setDeltaMovement(deltaMovement.x, -0.3, deltaMovement.z);
                if (this.ticksSinceReachedGoal % 6 == 0) {
                    this.playDestroyProgressSound(level, super.blockPos);
                }
            }
            if (this.ticksSinceReachedGoal > 60) {
                if (!CraftEventFactory.callEntityInteractEvent(this.removerMob, CraftBlock.at(level, posWithBlock))) {
                    return;
                }
                level.removeBlock(posWithBlock, false);
                if (!level.isClientSide()) {
                    for (int i = 0; i < 20; ++i) {
                        final double d = random.nextGaussian() * 0.02;
                        final double d2 = random.nextGaussian() * 0.02;
                        final double d3 = random.nextGaussian() * 0.02;
                        ((ServerLevel)level).sendParticles(ParticleTypes.POOF, posWithBlock.getX() + 0.5, posWithBlock.getY(), posWithBlock.getZ() + 0.5, 1, d, d2, d3, 0.15000000596046448);
                    }
                    this.playBreakSound(level, posWithBlock);
                }
            }
            ++this.ticksSinceReachedGoal;
        }
    }
    
    private BlockPos getPosWithBlock(final BlockPos pos, final BlockGetter level) {
        final BlockState block = level.getBlockStateIfLoaded(pos);
        if (block == null) {
            return null;
        }
        if (block.is(this.blockToRemove)) {
            return pos;
        }
        final BlockPos[] array;
        final BlockPos[] blockPoss = array = new BlockPos[] { pos.below(), pos.west(), pos.east(), pos.north(), pos.south(), pos.below().below() };
        for (final BlockPos blockPos : array) {
            final BlockState block2 = level.getBlockStateIfLoaded(blockPos);
            if (block2 != null && block2.is(this.blockToRemove)) {
                return blockPos;
            }
        }
        return null;
    }
    
    @Override
    protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
        final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk != null && chunk.getBlockState(pos.getX(), pos.getY(), pos.getZ()).is(this.blockToRemove) && chunk.getBlockState(pos.getX(), pos.getY() + 1, pos.getZ()).isAir() && chunk.getBlockState(pos.getX(), pos.getY() + 2, pos.getZ()).isAir();
    }
}
