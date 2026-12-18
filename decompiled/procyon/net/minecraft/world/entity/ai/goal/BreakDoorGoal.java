// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Position;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.Difficulty;
import java.util.function.Predicate;

public class BreakDoorGoal extends DoorInteractGoal
{
    private static final int DEFAULT_DOOR_BREAK_TIME = 240;
    private final Predicate<Difficulty> validDifficulties;
    protected int breakTime;
    protected int lastBreakProgress;
    protected int doorBreakTime;
    
    public BreakDoorGoal(final Mob mob, final Predicate<Difficulty> validDifficulties) {
        super(mob);
        this.lastBreakProgress = -1;
        this.doorBreakTime = -1;
        this.validDifficulties = validDifficulties;
    }
    
    public BreakDoorGoal(final Mob mob, final int doorBreakTime, final Predicate<Difficulty> validDifficulties) {
        this(mob, validDifficulties);
        this.doorBreakTime = doorBreakTime;
    }
    
    protected int getDoorBreakTime() {
        return Math.max(240, this.doorBreakTime);
    }
    
    @Override
    public boolean canUse() {
        return super.canUse() && Goal.getServerLevel(super.mob).getGameRules().get(GameRules.MOB_GRIEFING) && this.isValidDifficulty(super.mob.level().getDifficulty()) && !this.isOpen();
    }
    
    @Override
    public void start() {
        super.start();
        this.breakTime = 0;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.breakTime <= this.getDoorBreakTime() && !this.isOpen() && super.doorPos.closerToCenterThan(super.mob.position(), 2.0) && this.isValidDifficulty(super.mob.level().getDifficulty());
    }
    
    @Override
    public void stop() {
        super.stop();
        super.mob.level().destroyBlockProgress(super.mob.getId(), super.doorPos, -1);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (super.mob.getRandom().nextInt(20) == 0) {
            super.mob.level().levelEvent(1019, super.doorPos, 0);
            if (!super.mob.swinging) {
                super.mob.swing(super.mob.getUsedItemHand());
            }
        }
        ++this.breakTime;
        final int i = (int)(this.breakTime / (float)this.getDoorBreakTime() * 10.0f);
        if (i != this.lastBreakProgress) {
            super.mob.level().destroyBlockProgress(super.mob.getId(), super.doorPos, i);
            this.lastBreakProgress = i;
        }
        if (this.breakTime == this.getDoorBreakTime() && this.isValidDifficulty(super.mob.level().getDifficulty())) {
            if (CraftEventFactory.callEntityBreakDoorEvent(super.mob, super.doorPos, super.mob.level().getFluidState(super.doorPos).createLegacyBlock()).isCancelled()) {
                this.start();
                return;
            }
            final BlockState oldState = super.mob.level().getBlockState(super.doorPos);
            super.mob.level().removeBlock(super.doorPos, false);
            super.mob.level().levelEvent(1021, super.doorPos, 0);
            super.mob.level().levelEvent(2001, super.doorPos, Block.getId(oldState));
        }
    }
    
    private boolean isValidDifficulty(final Difficulty difficulty) {
        return this.validDifficulties.test(difficulty);
    }
}
