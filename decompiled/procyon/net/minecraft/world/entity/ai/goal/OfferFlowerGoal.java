// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.Mob;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class OfferFlowerGoal extends Goal
{
    private static final TargetingConditions OFFER_TARGET_CONTEXT;
    private static final Item OFFER_ITEM;
    public static final int OFFER_TICKS = 400;
    private final IronGolem golem;
    private LivingEntity entity;
    private int tick;
    
    public OfferFlowerGoal(final IronGolem golem) {
        this.golem = golem;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        if (!this.golem.level().isBrightOutside()) {
            return false;
        }
        if (this.golem.getRandom().nextInt(8000) != 0) {
            return false;
        }
        this.entity = Goal.getServerLevel(this.golem).getNearestEntity(EntityTypeTags.CANDIDATE_FOR_IRON_GOLEM_GIFT, OfferFlowerGoal.OFFER_TARGET_CONTEXT, this.golem, this.golem.getX(), this.golem.getY(), this.golem.getZ(), this.getGolemBoundingBox());
        return this.entity != null;
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.tick > 0;
    }
    
    @Override
    public void start() {
        this.tick = this.adjustedTickDelay(400);
        this.golem.offerFlower(true);
    }
    
    @Override
    public void stop() {
        this.golem.offerFlower(false);
        if (this.tick == 0) {
            final LivingEntity entity = this.entity;
            if (entity instanceof final Mob mob) {
                if (mob.getType().is(EntityTypeTags.ACCEPTS_IRON_GOLEM_GIFT) && mob.getItemBySlot(CopperGolem.EQUIPMENT_SLOT_ANTENNA).isEmpty() && this.getGolemBoundingBox().intersects(mob.getBoundingBox())) {
                    mob.setItemSlot(CopperGolem.EQUIPMENT_SLOT_ANTENNA, OfferFlowerGoal.OFFER_ITEM.getDefaultInstance());
                    mob.setGuaranteedDrop(CopperGolem.EQUIPMENT_SLOT_ANTENNA);
                }
            }
        }
        this.entity = null;
    }
    
    @Override
    public void tick() {
        if (this.entity != null) {
            this.golem.getLookControl().setLookAt(this.entity, 30.0f, 30.0f);
        }
        --this.tick;
    }
    
    private AABB getGolemBoundingBox() {
        return this.golem.getBoundingBox().inflate(6.0, 2.0, 6.0);
    }
    
    static {
        OFFER_TARGET_CONTEXT = TargetingConditions.forNonCombat().range(6.0);
        OFFER_ITEM = Items.POPPY;
    }
}
