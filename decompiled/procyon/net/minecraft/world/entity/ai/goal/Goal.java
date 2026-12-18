// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import org.bukkit.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import java.util.Collection;
import java.util.EnumSet;
import com.destroystokyo.paper.entity.ai.PaperGoal;
import ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet;

public abstract class Goal
{
    private final OptimizedSmallEnumSet<Flag> goalTypes;
    private PaperGoal<?> paperGoal;
    
    protected Goal() {
        this.goalTypes = new OptimizedSmallEnumSet<Flag>(Flag.class);
        if (this.goalTypes.size() == 0) {
            this.goalTypes.addUnchecked(Flag.UNKNOWN_BEHAVIOR);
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
    
    public void setFlags(final EnumSet<Flag> flagSet) {
        this.goalTypes.clear();
        this.goalTypes.addAllUnchecked(flagSet);
        if (this.goalTypes.size() == 0) {
            this.goalTypes.addUnchecked(Flag.UNKNOWN_BEHAVIOR);
        }
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }
    
    public OptimizedSmallEnumSet<Flag> getFlags() {
        return this.goalTypes;
    }
    
    public boolean hasFlag(final Flag flag) {
        return this.goalTypes.hasElement(flag);
    }
    
    public void addFlag(final Flag flag) {
        this.goalTypes.addUnchecked(flag);
    }
    
    protected int adjustedTickDelay(final int adjustment) {
        return this.requiresUpdateEveryTick() ? adjustment : reducedTickDelay(adjustment);
    }
    
    protected static int reducedTickDelay(final int reduction) {
        return Mth.positiveCeilDiv(reduction, 2);
    }
    
    protected static ServerLevel getServerLevel(final Entity entity) {
        return (ServerLevel)entity.level();
    }
    
    protected static ServerLevel getServerLevel(final Level level) {
        return (ServerLevel)level;
    }
    
    public <T extends Mob> com.destroystokyo.paper.entity.ai.Goal<T> asPaperGoal() {
        if (this.paperGoal == null) {
            this.paperGoal = new PaperGoal<Object>(this);
        }
        return (com.destroystokyo.paper.entity.ai.Goal<T>)this.paperGoal;
    }
    
    public enum Flag
    {
        UNKNOWN_BEHAVIOR, 
        MOVE, 
        LOOK, 
        JUMP, 
        TARGET;
    }
}
