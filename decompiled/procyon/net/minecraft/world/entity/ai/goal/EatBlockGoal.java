// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import java.util.EnumSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;

public class EatBlockGoal extends Goal
{
    private static final int EAT_ANIMATION_TICKS = 40;
    private static final Predicate<BlockState> IS_EDIBLE;
    private final Mob mob;
    private final Level level;
    private int eatAnimationTick;
    
    public EatBlockGoal(final Mob mob) {
        this.mob = mob;
        this.level = mob.level();
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }
    
    @Override
    public boolean canUse() {
        if (this.mob.getRandom().nextInt(this.adjustedTickDelay(this.mob.isBaby() ? 50 : 1000)) != 0) {
            return false;
        }
        final BlockPos blockPos = this.mob.blockPosition();
        return EatBlockGoal.IS_EDIBLE.test(this.level.getBlockState(blockPos)) || this.level.getBlockState(blockPos.below()).is(Blocks.GRASS_BLOCK);
    }
    
    @Override
    public void start() {
        this.eatAnimationTick = this.adjustedTickDelay(40);
        this.level.broadcastEntityEvent(this.mob, (byte)10);
        this.mob.getNavigation().stop();
    }
    
    @Override
    public void stop() {
        this.eatAnimationTick = 0;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.eatAnimationTick > 0;
    }
    
    public int getEatAnimationTick() {
        return this.eatAnimationTick;
    }
    
    @Override
    public void tick() {
        this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
        if (this.eatAnimationTick == this.adjustedTickDelay(4)) {
            final BlockPos blockPos = this.mob.blockPosition();
            final BlockState blockState = this.level.getBlockState(blockPos);
            if (EatBlockGoal.IS_EDIBLE.test(blockState)) {
                if (CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockPos, blockState.getFluidState().createLegacyBlock(), !Goal.getServerLevel(this.level).getGameRules().get(GameRules.MOB_GRIEFING))) {
                    this.level.destroyBlock(blockPos, false);
                }
                this.mob.ate();
            }
            else {
                final BlockPos blockPos2 = blockPos.below();
                if (this.level.getBlockState(blockPos2).is(Blocks.GRASS_BLOCK)) {
                    if (CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockPos2, Blocks.DIRT.defaultBlockState(), !Goal.getServerLevel(this.level).getGameRules().get(GameRules.MOB_GRIEFING))) {
                        this.level.levelEvent(2001, blockPos2, Block.getId(Blocks.GRASS_BLOCK.defaultBlockState()));
                        this.level.setBlock(blockPos2, Blocks.DIRT.defaultBlockState(), 2);
                    }
                    this.mob.ate();
                }
            }
        }
    }
    
    static {
        IS_EDIBLE = (blockState -> blockState.is(BlockTags.EDIBLE_FOR_SHEEP));
    }
}
