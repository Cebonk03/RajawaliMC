package net.minecraft.world.entity.ai.goal;

import ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet;
import com.destroystokyo.paper.entity.ai.PaperGoal;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.bukkit.entity.Mob;

public abstract class Goal {
   private final OptimizedSmallEnumSet<Goal.Flag> goalTypes = new OptimizedSmallEnumSet<>(Goal.Flag.class);
   private PaperGoal<?> paperGoal;

   protected Goal() {
      if (this.goalTypes.size() == 0) {
         this.goalTypes.addUnchecked(Goal.Flag.UNKNOWN_BEHAVIOR);
      }
   }

   public abstract boolean canUse();

   public boolean canContinueToUse() {
      return this.canUse();
   }

   public boolean isInterruptable() {
      return true;
   }

   public void start() {
   }

   public void stop() {
   }

   public boolean requiresUpdateEveryTick() {
      return false;
   }

   public void tick() {
   }

   public void setFlags(EnumSet<Goal.Flag> flagSet) {
      this.goalTypes.clear();
      this.goalTypes.addAllUnchecked(flagSet);
      if (this.goalTypes.size() == 0) {
         this.goalTypes.addUnchecked(Goal.Flag.UNKNOWN_BEHAVIOR);
      }
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName();
   }

   public OptimizedSmallEnumSet<Goal.Flag> getFlags() {
      return this.goalTypes;
   }

   public boolean hasFlag(Goal.Flag flag) {
      return this.goalTypes.hasElement(flag);
   }

   public void addFlag(Goal.Flag flag) {
      this.goalTypes.addUnchecked(flag);
   }

   protected int adjustedTickDelay(int adjustment) {
      return this.requiresUpdateEveryTick() ? adjustment : reducedTickDelay(adjustment);
   }

   protected static int reducedTickDelay(int reduction) {
      return Mth.positiveCeilDiv(reduction, 2);
   }

   protected static ServerLevel getServerLevel(Entity entity) {
      return (ServerLevel)entity.level();
   }

   protected static ServerLevel getServerLevel(Level level) {
      return (ServerLevel)level;
   }

   public <T extends Mob> com.destroystokyo.paper.entity.ai.Goal<T> asPaperGoal() {
      if (this.paperGoal == null) {
         this.paperGoal = new PaperGoal(this);
      }

      return (com.destroystokyo.paper.entity.ai.Goal<T>)this.paperGoal;
   }

   public enum Flag {
      UNKNOWN_BEHAVIOR,
      MOVE,
      LOOK,
      JUMP,
      TARGET;
   }
}
