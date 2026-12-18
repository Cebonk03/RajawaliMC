// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import com.google.common.base.Preconditions;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Guardian;

public class CraftGuardian extends CraftMonster implements Guardian
{
    private static final int MINIMUM_ATTACK_TICKS = -10;
    
    public CraftGuardian(final CraftServer server, final net.minecraft.world.entity.monster.Guardian entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.Guardian getHandle() {
        return (net.minecraft.world.entity.monster.Guardian)super.entity;
    }
    
    @Override
    public void setTarget(final LivingEntity target) {
        super.setTarget(target);
        if (target == null) {
            this.getHandle().setActiveAttackTarget(0);
        }
    }
    
    @Override
    public boolean setLaser(final boolean activated) {
        if (activated) {
            final LivingEntity target = this.getTarget();
            if (target == null) {
                return false;
            }
            this.getHandle().setActiveAttackTarget(target.getEntityId());
        }
        else {
            this.getHandle().setActiveAttackTarget(0);
        }
        return true;
    }
    
    @Override
    public boolean hasLaser() {
        return this.getHandle().hasActiveAttackTarget();
    }
    
    @Override
    public int getLaserDuration() {
        return this.getHandle().getAttackDuration();
    }
    
    @Override
    public void setLaserTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= -10, "ticks must be >= %s. Given %s", -10, ticks);
        final net.minecraft.world.entity.monster.Guardian.GuardianAttackGoal goal = this.getHandle().guardianAttackGoal;
        if (goal != null) {
            goal.attackTime = ticks;
        }
    }
    
    @Override
    public int getLaserTicks() {
        final net.minecraft.world.entity.monster.Guardian.GuardianAttackGoal goal = this.getHandle().guardianAttackGoal;
        return (goal != null) ? goal.attackTime : -10;
    }
    
    @Override
    public boolean isElder() {
        return false;
    }
    
    @Override
    public void setElder(final boolean shouldBeElder) {
        throw new UnsupportedOperationException("Not supported.");
    }
    
    @Override
    public boolean isMoving() {
        return this.getHandle().isMoving();
    }
}
