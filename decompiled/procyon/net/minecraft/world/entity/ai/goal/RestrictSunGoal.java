// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;

public class RestrictSunGoal extends Goal
{
    private final PathfinderMob mob;
    
    public RestrictSunGoal(final PathfinderMob mob) {
        this.mob = mob;
    }
    
    @Override
    public boolean canUse() {
        return this.mob.level().isBrightOutside() && this.mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && GoalUtils.hasGroundPathNavigation(this.mob);
    }
    
    @Override
    public void start() {
        final PathNavigation navigation = this.mob.getNavigation();
        if (navigation instanceof final GroundPathNavigation groundPathNavigation) {
            groundPathNavigation.setAvoidSun(true);
        }
    }
    
    @Override
    public void stop() {
        if (GoalUtils.hasGroundPathNavigation(this.mob)) {
            final PathNavigation navigation = this.mob.getNavigation();
            if (navigation instanceof final GroundPathNavigation groundPathNavigation) {
                groundPathNavigation.setAvoidSun(false);
            }
        }
    }
}
