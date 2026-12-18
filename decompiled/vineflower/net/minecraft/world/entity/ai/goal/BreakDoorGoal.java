package net.minecraft.world.entity.ai.goal;

import java.util.function.Predicate;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.craftbukkit.event.CraftEventFactory;

public class BreakDoorGoal extends DoorInteractGoal {
   private static final int DEFAULT_DOOR_BREAK_TIME = 240;
   private final Predicate<Difficulty> validDifficulties;
   protected int breakTime;
   protected int lastBreakProgress = -1;
   protected int doorBreakTime = -1;

   public BreakDoorGoal(Mob mob, Predicate<Difficulty> validDifficulties) {
      super(mob);
      this.validDifficulties = validDifficulties;
   }

   public BreakDoorGoal(Mob mob, int doorBreakTime, Predicate<Difficulty> validDifficulties) {
      this(mob, validDifficulties);
      this.doorBreakTime = doorBreakTime;
   }

   protected int getDoorBreakTime() {
      return Math.max(240, this.doorBreakTime);
   }

   @Override
   public boolean canUse() {
      return super.canUse()
         && getServerLevel(super.mob).getGameRules().get(GameRules.MOB_GRIEFING)
         && this.isValidDifficulty(super.mob.level().getDifficulty())
         && !this.isOpen();
   }

   @Override
   public void start() {
      super.start();
      this.breakTime = 0;
   }

   @Override
   public boolean canContinueToUse() {
      return this.breakTime <= this.getDoorBreakTime()
         && !this.isOpen()
         && super.doorPos.closerToCenterThan(super.mob.position(), 2.0)
         && this.isValidDifficulty(super.mob.level().getDifficulty());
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

      this.breakTime++;
      int i = (int)((float)this.breakTime / this.getDoorBreakTime() * 10.0F);
      if (i != this.lastBreakProgress) {
         super.mob.level().destroyBlockProgress(super.mob.getId(), super.doorPos, i);
         this.lastBreakProgress = i;
      }

      if (this.breakTime == this.getDoorBreakTime() && this.isValidDifficulty(super.mob.level().getDifficulty())) {
         if (CraftEventFactory.callEntityBreakDoorEvent(super.mob, super.doorPos, super.mob.level().getFluidState(super.doorPos).createLegacyBlock())
            .isCancelled()) {
            this.start();
            return;
         }

         BlockState oldState = super.mob.level().getBlockState(super.doorPos);
         super.mob.level().removeBlock(super.doorPos, false);
         super.mob.level().levelEvent(1021, super.doorPos, 0);
         super.mob.level().levelEvent(2001, super.doorPos, Block.getId(oldState));
      }
   }

   private boolean isValidDifficulty(Difficulty difficulty) {
      return this.validDifficulties.test(difficulty);
   }
}
