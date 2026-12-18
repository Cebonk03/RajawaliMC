// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import java.util.EnumSet;
import net.minecraft.world.entity.animal.equine.Llama;

public class LlamaFollowCaravanGoal extends Goal
{
    public final Llama llama;
    private double speedModifier;
    private static final int CARAVAN_LIMIT = 8;
    private int distCheckCounter;
    
    public LlamaFollowCaravanGoal(final Llama llama, final double speedModifier) {
        this.llama = llama;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        if (this.llama.isLeashed() || this.llama.inCaravan()) {
            return false;
        }
        final List<Entity> entities = this.llama.level().getEntities(this.llama, this.llama.getBoundingBox().inflate(9.0, 4.0, 9.0), entity1 -> {
            final EntityType<?> type = entity1.getType();
            return type == EntityType.LLAMA || type == EntityType.TRADER_LLAMA;
        });
        Llama llama = null;
        double d = Double.MAX_VALUE;
        for (final Entity entity : entities) {
            final Llama llama2 = (Llama)entity;
            if (llama2.inCaravan() && !llama2.hasCaravanTail()) {
                final double d2 = this.llama.distanceToSqr(llama2);
                if (d2 > d) {
                    continue;
                }
                d = d2;
                llama = llama2;
            }
        }
        if (llama == null) {
            for (final Entity entityx : entities) {
                final Llama llama2 = (Llama)entityx;
                if (llama2.isLeashed() && !llama2.hasCaravanTail()) {
                    final double d2 = this.llama.distanceToSqr(llama2);
                    if (d2 > d) {
                        continue;
                    }
                    d = d2;
                    llama = llama2;
                }
            }
        }
        if (llama == null) {
            return false;
        }
        if (d < 4.0) {
            return false;
        }
        if (!llama.isLeashed() && !this.firstIsLeashed(llama, 1)) {
            return false;
        }
        this.llama.joinCaravan(llama);
        return true;
    }
    
    @Override
    public boolean canContinueToUse() {
        if (this.llama.inCaravan() && this.llama.getCaravanHead().isAlive() && this.firstIsLeashed(this.llama, 0)) {
            final double d = this.llama.distanceToSqr(this.llama.getCaravanHead());
            if (d > 676.0) {
                if (this.speedModifier <= 3.0) {
                    this.speedModifier *= 1.2;
                    this.distCheckCounter = Goal.reducedTickDelay(40);
                    return true;
                }
                if (this.distCheckCounter == 0) {
                    return false;
                }
            }
            if (this.distCheckCounter > 0) {
                --this.distCheckCounter;
            }
            return true;
        }
        return false;
    }
    
    @Override
    public void stop() {
        this.llama.leaveCaravan();
        this.speedModifier = 2.1;
    }
    
    @Override
    public void tick() {
        if (this.llama.inCaravan() && !(this.llama.getLeashHolder() instanceof LeashFenceKnotEntity)) {
            final Llama caravanHead = this.llama.getCaravanHead();
            final double d = this.llama.distanceTo(caravanHead);
            final float f = 2.0f;
            final Vec3 vec3 = new Vec3(caravanHead.getX() - this.llama.getX(), caravanHead.getY() - this.llama.getY(), caravanHead.getZ() - this.llama.getZ()).normalize().scale(Math.max(d - 2.0, 0.0));
            this.llama.getNavigation().moveTo(this.llama.getX() + vec3.x, this.llama.getY() + vec3.y, this.llama.getZ() + vec3.z, this.speedModifier);
        }
    }
    
    private boolean firstIsLeashed(final Llama llama, int leashedQueuePosition) {
        return leashedQueuePosition <= 8 && llama.inCaravan() && (llama.getCaravanHead().isLeashed() || this.firstIsLeashed(llama.getCaravanHead(), ++leashedQueuePosition));
    }
}
