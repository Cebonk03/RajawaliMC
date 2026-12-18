/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.goal;

import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet;
import com.universeprojects.util.collection.sets.ObjectLinkedGoalHashSet;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

public class GoalSelector {
    private static final WrappedGoal NO_GOAL = new WrappedGoal(Integer.MAX_VALUE, new Goal(){
        private static transient /* synthetic */ String gkoTAhNfYG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean canUse() {
            return false;
        }
    }){
        private static transient /* synthetic */ String WIThZkiPYS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public boolean isRunning() {
            return false;
        }
    };
    private final Map<Goal.Flag, WrappedGoal> lockedFlags = new EnumMap<Goal.Flag, WrappedGoal>(Goal.Flag.class);
    private final ObjectLinkedGoalHashSet availableGoalsFaster;
    private final Set<WrappedGoal> availableGoals = this.availableGoalsFaster = new ObjectLinkedGoalHashSet();
    private static final Goal.Flag[] GOAL_FLAG_VALUES = Goal.Flag.values();
    private final OptimizedSmallEnumSet<Goal.Flag> goalTypes = new OptimizedSmallEnumSet<Goal.Flag>(Goal.Flag.class);
    private int curRate;
    private final int[] lockedPriorities = new int[GOAL_FLAG_VALUES.length];
    private static transient /* synthetic */ String rnSeqQETgH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void addGoal(int priority, Goal goal) {
        this.availableGoalsFaster.add(new WrappedGoal(priority, goal));
    }

    public void removeAllGoals(Predicate<Goal> filter) {
        this.availableGoalsFaster.removeIf((Predicate<? super WrappedGoal>)((Predicate<WrappedGoal>)wrappedGoal -> filter.test(wrappedGoal.getGoal())));
    }

    public boolean inactiveTick(int tickRate) {
        ++this.curRate;
        return this.curRate % tickRate == 0;
    }

    public boolean hasTasks() {
        ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        WrappedGoal[] elements = availableGoals.a;
        int len = availableGoals.size;
        for (int itr = 0; itr < len; ++itr) {
            WrappedGoal task = elements[itr];
            if (task == null || !task.isRunning()) continue;
            return true;
        }
        return false;
    }

    public void removeGoal(Goal goal) {
        ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        WrappedGoal[] elements = availableGoals.a;
        int len = availableGoals.size;
        for (int itr = 0; itr < len; ++itr) {
            WrappedGoal wrappedGoal = elements[itr];
            if (wrappedGoal == null || wrappedGoal.getGoal() != goal || !wrappedGoal.isRunning()) continue;
            wrappedGoal.stop();
        }
        this.availableGoalsFaster.removeIf((Predicate<? super WrappedGoal>)((Predicate<WrappedGoal>)wrappedGoal1 -> wrappedGoal1.getGoal() == goal));
    }

    private static boolean goalContainsAnyFlags(WrappedGoal goal, OptimizedSmallEnumSet<Goal.Flag> flags) {
        return goal.getFlags().hasCommonElements(flags);
    }

    private static boolean goalCanBeReplacedForAllFlags(WrappedGoal goal, Map<Goal.Flag, WrappedGoal> flag) {
        long flagIterator = goal.getFlags().getBackingSet();
        int wrappedGoalSize = goal.getFlags().size();
        for (int i = 0; i < wrappedGoalSize; ++i) {
            Goal.Flag flag1 = GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
            flagIterator ^= IntegerUtil.getTrailingBit(flagIterator);
            if (flag.getOrDefault((Object)flag1, NO_GOAL).canBeReplacedBy(goal)) continue;
            return false;
        }
        return true;
    }

    public void tick() {
        WrappedGoal goal;
        int i;
        ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        WrappedGoal[] elements = availableGoals.a;
        long disabled = this.goalTypes.getBackingSet();
        int elemSize = availableGoals.size;
        Map<Goal.Flag, WrappedGoal> lockedFlags = this.lockedFlags;
        int[] lockedPriorities = this.lockedPriorities;
        long mask = 0L;
        for (i = 0; i < elemSize; ++i) {
            goal = elements[i];
            if (goal == null || !goal.isRunning() || (disabled & goal.goal.getFlags().getBackingSet()) == 0L && goal.canContinueToUse()) continue;
            goal.stop();
        }
        for (i = 0; i < GOAL_FLAG_VALUES.length; ++i) {
            Goal.Flag flag = GOAL_FLAG_VALUES[i];
            WrappedGoal locked = lockedFlags.get((Object)flag);
            if (locked == null) {
                lockedPriorities[i] = Integer.MAX_VALUE;
                continue;
            }
            if (!locked.isRunning()) {
                lockedFlags.remove((Object)flag);
                lockedPriorities[i] = Integer.MAX_VALUE;
                continue;
            }
            lockedPriorities[i] = locked.isInterruptable() ? locked.getPriority() : Integer.MIN_VALUE;
            mask |= 1L << i;
        }
        for (i = 0; i < elemSize; ++i) {
            goal = elements[i];
            if (goal == null || goal.isRunning()) continue;
            long f = goal.goal.getFlags().getBackingSet();
            int p = goal.getPriority();
            if ((disabled & f) != 0L || (f & mask) != 0L && ((f & 1L) != 0L && p >= lockedPriorities[0] || (f & 2L) != 0L && p >= lockedPriorities[1] || (f & 4L) != 0L && p >= lockedPriorities[2] || (f & 8L) != 0L && p >= lockedPriorities[3] || (f & 0x10L) != 0L && p >= lockedPriorities[4]) || !goal.canUse()) continue;
            for (long iter = f; iter != 0L; iter &= iter - 1L) {
                int j = Long.numberOfTrailingZeros(iter);
                Goal.Flag flag = GOAL_FLAG_VALUES[j];
                WrappedGoal locked = lockedFlags.get((Object)flag);
                if (locked != null) {
                    locked.stop();
                }
                lockedFlags.put(flag, goal);
                lockedPriorities[j] = goal.isInterruptable() ? goal.getPriority() : Integer.MIN_VALUE;
                mask |= 1L << j;
            }
            goal.start();
        }
        this.tickRunningGoals(true);
    }

    public void tickRunningGoals(boolean tickAllRunning) {
        ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        WrappedGoal[] elements = availableGoals.a;
        int len = availableGoals.size;
        for (int itr = 0; itr < len; ++itr) {
            WrappedGoal wrappedGoal = elements[itr];
            if (wrappedGoal == null || !wrappedGoal.isRunning() || !tickAllRunning && !wrappedGoal.requiresUpdateEveryTick()) continue;
            wrappedGoal.tick();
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

