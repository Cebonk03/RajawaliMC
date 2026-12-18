// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import ca.spottedleaf.concurrentutil.util.IntegerUtil;
import java.util.function.Predicate;
import java.util.EnumMap;
import ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet;
import java.util.Set;
import com.universeprojects.util.collection.sets.ObjectLinkedGoalHashSet;
import java.util.Map;

public class GoalSelector
{
    private static final WrappedGoal NO_GOAL;
    private final Map<Goal.Flag, WrappedGoal> lockedFlags;
    private final ObjectLinkedGoalHashSet availableGoalsFaster;
    private final Set<WrappedGoal> availableGoals;
    private static final Goal.Flag[] GOAL_FLAG_VALUES;
    private final OptimizedSmallEnumSet<Goal.Flag> goalTypes;
    private int curRate;
    private final int[] lockedPriorities;
    
    public GoalSelector() {
        this.lockedFlags = new EnumMap<Goal.Flag, WrappedGoal>(Goal.Flag.class);
        this.availableGoalsFaster = new ObjectLinkedGoalHashSet();
        this.availableGoals = this.availableGoalsFaster;
        this.goalTypes = new OptimizedSmallEnumSet<Goal.Flag>(Goal.Flag.class);
        this.lockedPriorities = new int[GoalSelector.GOAL_FLAG_VALUES.length];
    }
    
    public void addGoal(final int priority, final Goal goal) {
        this.availableGoalsFaster.add(new WrappedGoal(priority, goal));
    }
    
    public void removeAllGoals(final Predicate<Goal> filter) {
        this.availableGoalsFaster.removeIf(wrappedGoal -> filter.test(wrappedGoal.getGoal()));
    }
    
    public boolean inactiveTick(final int tickRate) {
        ++this.curRate;
        return this.curRate % tickRate == 0;
    }
    
    public boolean hasTasks() {
        final ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        final WrappedGoal[] elements = availableGoals.a;
        for (int itr = 0, len = availableGoals.size; itr < len; ++itr) {
            final WrappedGoal task = elements[itr];
            if (task != null && task.isRunning()) {
                return true;
            }
        }
        return false;
    }
    
    public void removeGoal(final Goal goal) {
        final ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        final WrappedGoal[] elements = availableGoals.a;
        for (int itr = 0, len = availableGoals.size; itr < len; ++itr) {
            final WrappedGoal wrappedGoal = elements[itr];
            if (wrappedGoal != null && wrappedGoal.getGoal() == goal && wrappedGoal.isRunning()) {
                wrappedGoal.stop();
            }
        }
        this.availableGoalsFaster.removeIf(wrappedGoal1 -> wrappedGoal1.getGoal() == goal);
    }
    
    private static boolean goalContainsAnyFlags(final WrappedGoal goal, final OptimizedSmallEnumSet<Goal.Flag> flags) {
        return goal.getFlags().hasCommonElements(flags);
    }
    
    private static boolean goalCanBeReplacedForAllFlags(final WrappedGoal goal, final Map<Goal.Flag, WrappedGoal> flag) {
        long flagIterator = goal.getFlags().getBackingSet();
        for (int wrappedGoalSize = goal.getFlags().size(), i = 0; i < wrappedGoalSize; ++i) {
            final Goal.Flag flag2 = GoalSelector.GOAL_FLAG_VALUES[Long.numberOfTrailingZeros(flagIterator)];
            flagIterator ^= IntegerUtil.getTrailingBit(flagIterator);
            if (!flag.getOrDefault(flag2, GoalSelector.NO_GOAL).canBeReplacedBy(goal)) {
                return false;
            }
        }
        return true;
    }
    
    public void tick() {
        final ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        final WrappedGoal[] elements = availableGoals.a;
        final long disabled = this.goalTypes.getBackingSet();
        final int elemSize = availableGoals.size;
        final Map<Goal.Flag, WrappedGoal> lockedFlags = this.lockedFlags;
        final int[] lockedPriorities = this.lockedPriorities;
        long mask = 0L;
        for (final WrappedGoal goal : elements) {
            if (goal != null && goal.isRunning() && ((disabled & goal.goal.getFlags().getBackingSet()) != 0x0L || !goal.canContinueToUse())) {
                goal.stop();
            }
        }
        for (int i = 0; i < GoalSelector.GOAL_FLAG_VALUES.length; ++i) {
            final Goal.Flag flag = GoalSelector.GOAL_FLAG_VALUES[i];
            final WrappedGoal locked = lockedFlags.get(flag);
            if (locked == null) {
                lockedPriorities[i] = Integer.MAX_VALUE;
            }
            else if (!locked.isRunning()) {
                lockedFlags.remove(flag);
                lockedPriorities[i] = Integer.MAX_VALUE;
            }
            else {
                lockedPriorities[i] = (locked.isInterruptable() ? locked.getPriority() : Integer.MIN_VALUE);
                mask |= 1L << i;
            }
        }
        for (final WrappedGoal goal : elements) {
            Label_0514: {
                if (goal != null) {
                    if (!goal.isRunning()) {
                        final long f = goal.goal.getFlags().getBackingSet();
                        final int p = goal.getPriority();
                        if ((disabled & f) == 0x0L) {
                            if ((f & mask) != 0x0L) {
                                if (((f & 0x1L) != 0x0L && p >= lockedPriorities[0]) || ((f & 0x2L) != 0x0L && p >= lockedPriorities[1]) || ((f & 0x4L) != 0x0L && p >= lockedPriorities[2]) || ((f & 0x8L) != 0x0L && p >= lockedPriorities[3])) {
                                    break Label_0514;
                                }
                                if ((f & 0x10L) != 0x0L && p >= lockedPriorities[4]) {
                                    break Label_0514;
                                }
                            }
                            if (goal.canUse()) {
                                for (long iter = f; iter != 0L; iter &= iter - 1L) {
                                    final int j = Long.numberOfTrailingZeros(iter);
                                    final Goal.Flag flag2 = GoalSelector.GOAL_FLAG_VALUES[j];
                                    final WrappedGoal locked2 = lockedFlags.get(flag2);
                                    if (locked2 != null) {
                                        locked2.stop();
                                    }
                                    lockedFlags.put(flag2, goal);
                                    lockedPriorities[j] = (goal.isInterruptable() ? goal.getPriority() : Integer.MIN_VALUE);
                                    mask |= 1L << j;
                                }
                                goal.start();
                            }
                        }
                    }
                }
            }
        }
        this.tickRunningGoals(true);
    }
    
    public void tickRunningGoals(final boolean tickAllRunning) {
        final ObjectLinkedGoalHashSet availableGoals = this.availableGoalsFaster;
        final WrappedGoal[] elements = availableGoals.a;
        for (int itr = 0, len = availableGoals.size; itr < len; ++itr) {
            final WrappedGoal wrappedGoal = elements[itr];
            if (wrappedGoal != null && wrappedGoal.isRunning() && (tickAllRunning || wrappedGoal.requiresUpdateEveryTick())) {
                wrappedGoal.tick();
            }
        }
    }
    
    public Set<WrappedGoal> getAvailableGoals() {
        return this.availableGoalsFaster;
    }
    
    public void disableControlFlag(final Goal.Flag flag) {
        this.goalTypes.addUnchecked(flag);
    }
    
    public void enableControlFlag(final Goal.Flag flag) {
        this.goalTypes.removeUnchecked(flag);
    }
    
    public void setControlFlag(final Goal.Flag flag, final boolean enabled) {
        if (enabled) {
            this.enableControlFlag(flag);
        }
        else {
            this.disableControlFlag(flag);
        }
    }
    
    static {
        NO_GOAL = new WrappedGoal((Goal)new Goal() {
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
        GOAL_FLAG_VALUES = Goal.Flag.values();
    }
}
