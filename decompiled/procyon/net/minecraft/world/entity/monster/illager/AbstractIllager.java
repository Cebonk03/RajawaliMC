// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.illager;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raider;

public abstract class AbstractIllager extends Raider
{
    protected AbstractIllager(final EntityType<? extends AbstractIllager> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
    }
    
    public IllagerArmPose getArmPose() {
        return IllagerArmPose.CROSSED;
    }
    
    @Override
    public boolean canAttack(final LivingEntity target) {
        return (!(target instanceof AbstractVillager) || !target.isBaby()) && super.canAttack(target);
    }
    
    @Override
    protected boolean considersEntityAsAlly(final Entity entity) {
        return super.considersEntityAsAlly(entity) || (entity.getType().is(EntityTypeTags.ILLAGER_FRIENDS) && this.getTeam() == null && entity.getTeam() == null);
    }
    
    public enum IllagerArmPose
    {
        CROSSED, 
        ATTACKING, 
        SPELLCASTING, 
        BOW_AND_ARROW, 
        CROSSBOW_HOLD, 
        CROSSBOW_CHARGE, 
        CELEBRATING, 
        NEUTRAL;
    }
    
    protected class RaiderOpenDoorGoal extends OpenDoorGoal
    {
        public RaiderOpenDoorGoal(final Raider mob) {
            super(mob, false);
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && AbstractIllager.this.hasActiveRaid();
        }
    }
}
