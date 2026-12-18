package net.minecraft.world.entity.ai.goal;

import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet;
import com.universeprojects.util.collection.sets.ObjectLinkedGoalHashSet;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class GoalSelector {
   private static final WrappedGoal NO_GOAL = new WrappedGoal(Integer.MAX_VALUE, new Goal() {
      @Override
      public boolean canUse() {
         return false;
      }
   }) {
      @Override
      public boolean isRunning() {
         return false;
      }
   };
   private final Map<Goal.Flag, WrappedGoal> lockedFlags = new EnumMap<>(Goal.Flag.class);
   private final ObjectLinkedGoalHashSet availableGoalsFaster = new ObjectLinkedGoalHashSet();
   private final Set<WrappedGoal> availableGoals = this.availableGoalsFaster;
   private static final Goal.Flag[] GOAL_FLAG_VALUES = Goal.Flag.values();
   private final OptimizedSmallEnumSet<Goal.Flag> goalTypes = new OptimizedSmallEnumSet<>(Goal.Flag.class);
   private int curRate;
   private final int[] lockedPriorities = new int[GOAL_FLAG_VALUES.length];

   public void addGoal(int priority, Goal goal) {
      this.availableGoalsFaster.add(new WrappedGoal(priority, goal));
   }

   public void removeAllGoals(Predicate<Goal> filter) {
      this.availableGoalsFaster.removeIf(wrappedGoal -> filter.test(wrappedGoal.getGoal()));
   }

   public boolean inactiveTick(int tickRate) {
      this.curRate++;
      return this.curRate % tickRate == 0;
   }

   public boolean hasTasks() {
      ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
      WrappedGoal[] elements = availableGoals.a;
      int itr = 0;

      for (int len = availableGoals.size; itr < len; itr++) {
         WrappedGoal task = elements[itr];
         if (task != null && task.isRunning()) {
            return true;
         }
      }

      return false;
   }

   public void removeGoal(Goal goal) {
      ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
      WrappedGoal[] elements = availableGoals.a;
      int itr = 0;

      for (int len = availableGoals.size; itr < len; itr++) {
         WrappedGoal wrappedGoal = elements[itr];
         if (wrappedGoal != null && wrappedGoal.getGoal() == goal && wrappedGoal.isRunning()) {
            wrappedGoal.stop();
         }
      }

      this.availableGoalsFaster.removeIf(wrappedGoal1 -> wrappedGoal1.getGoal() == goal);
   }

   private static boolean goalContainsAnyFlags(WrappedGoal goal, OptimizedSmallEnumSet<Goal.Flag> flags) {
      return goal.getFlags().hasCommonElements(flags);
   }

   private static boolean goalCanBeReplacedForAllFlags(WrappedGoal goal, Map<Goal.Flag, WrappedGoal> flag) {
      long flagIterator = goal.getFlags().getBackingSet();
      int wrappedGoalSize = goal.getFlags().size();

      for (int i = 0; i < wrappedGoalSize; i++) {
         Goal.Flag flag1 = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
         flagIterator ^= IntegerUtil.getTrailingBit(flagIterator);
         if (!flag.getOrDefault(flag1, NO_GOAL).canBeReplacedBy(goal)) {
            return false;
         }
      }

      return true;
   }

   public void tick() {
      ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
      WrappedGoal[] elements = availableGoals.a;
      long disabled = this.goalTypes.getBackingSet();
      int elemSize = availableGoals.size;
      Map<Goal.Flag, WrappedGoal> lockedFlags = this.lockedFlags;
      int[] lockedPriorities = this.lockedPriorities;
      long mask = 0L;

      for (int i = 0; i < elemSize; i++) {
         WrappedGoal goal = elements[i];
         if (goal != null && goal.isRunning() && ((disabled & goal.goal.getFlags().getBackingSet()) != 0L || !goal.canContinueToUse())) {
            goal.stop();
         }
      }

      for (int i = 0; i < GOAL_FLAG_VALUES.length; i++) {
         Goal.Flag flag = GOAL_FLAG_VALUES[i];
         WrappedGoal locked = lockedFlags.get(flag);
         if (locked == null) {
            lockedPriorities[i] = Integer.MAX_VALUE;
         } else if (!locked.isRunning()) {
            lockedFlags.remove(flag);
            lockedPriorities[i] = Integer.MAX_VALUE;
         } else {
            lockedPriorities[i] = locked.isInterruptable() ? locked.getPriority() : Integer.MIN_VALUE;
            mask |= 1L << i;
         }
      }

      for (int i = 0; i < elemSize; i++) {
         WrappedGoal goal = elements[i];
         if (goal != null && !goal.isRunning()) {
            long f = goal.goal.getFlags().getBackingSet();
            int p = goal.getPriority();
            if ((disabled & f) == 0L
               && (
                  (f & mask) == 0L
                     || ((f & 1L) == 0L || p < lockedPriorities[0])
                        && ((f & 2L) == 0L || p < lockedPriorities[1])
                        && ((f & 4L) == 0L || p < lockedPriorities[2])
                        && ((f & 8L) == 0L || p < lockedPriorities[3])
                        && ((f & 16L) == 0L || p < lockedPriorities[4])
               )
               && goal.canUse()) {
               for (long iter = f; iter != 0L; iter &= iter - 1L) {
                  int j = Long.numberOfTrailingZeros(iter);
                  Goal.Flag flag = GOAL_FLAG_VALUES[j];
                  WrappedGoal locked = lockedFlags.get(flag);
                  if (locked != null) {
                     locked.stop();
                  }

                  lockedFlags.put(flag, goal);
                  lockedPriorities[j] = goal.isInterruptable() ? goal.getPriority() : Integer.MIN_VALUE;
                  mask |= 1L << j;
               }

               goal.start();
            }
         }
      }

      this.tickRunningGoals(true);
   }

   public void tickRunningGoals(boolean tickAllRunning) {
      ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
      WrappedGoal[] elements = availableGoals.a;
      int itr = 0;

      for (int len = availableGoals.size; itr < len; itr++) {
         WrappedGoal wrappedGoal = elements[itr];
         if (wrappedGoal != null && wrappedGoal.isRunning() && (tickAllRunning || wrappedGoal.requiresUpdateEveryTick())) {
            wrappedGoal.tick();
         }
      }
   }

   public Set<WrappedGoal> getAvailableGoals() {
      return this.availableGoalsFaster;
   }

   public void disableControlFlag(Goal.Flag flag) {
      this.goalTypes.addUnchecked(flag);
   }

   public void enableControlFlag(Goal.Flag flag) {
      this.goalTypes.removeUnchecked(flag);
   }

   public void setControlFlag(Goal.Flag flag, boolean enabled) {
      if (enabled) {
         this.enableControlFlag(flag);
      } else {
         this.disableControlFlag(flag);
      }
   }
}
