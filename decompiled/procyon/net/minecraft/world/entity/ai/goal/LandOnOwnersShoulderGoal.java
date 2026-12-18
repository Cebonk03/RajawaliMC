// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.parrot.ShoulderRidingEntity;

public class LandOnOwnersShoulderGoal extends Goal
{
    private final ShoulderRidingEntity entity;
    private boolean isSittingOnShoulder;
    
    public LandOnOwnersShoulderGoal(final ShoulderRidingEntity entity) {
        this.entity = entity;
    }
    
    @Override
    public boolean canUse() {
        final LivingEntity owner = this.entity.getOwner();
        if (owner instanceof final ServerPlayer serverPlayer) {
            final boolean flag = !serverPlayer.isSpectator() && !serverPlayer.getAbilities().flying && !serverPlayer.isInWater() && !serverPlayer.isInPowderSnow;
            return !this.entity.isOrderedToSit() && flag && this.entity.canSitOnShoulder();
        }
        return false;
    }
    
    @Override
    public boolean isInterruptable() {
        return !this.isSittingOnShoulder;
    }
    
    @Override
    public void start() {
        this.isSittingOnShoulder = false;
    }
    
    @Override
    public void tick() {
        if (!this.isSittingOnShoulder && !this.entity.isInSittingPose() && !this.entity.isLeashed()) {
            final LivingEntity owner = this.entity.getOwner();
            if (owner instanceof final ServerPlayer serverPlayer) {
                if (this.entity.getBoundingBox().intersects(serverPlayer.getBoundingBox())) {
                    this.isSittingOnShoulder = this.entity.setEntityOnShoulder(serverPlayer);
                }
            }
        }
    }
}
