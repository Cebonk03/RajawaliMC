// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class ThrownExperienceBottle extends ThrowableItemProjectile
{
    public ThrownExperienceBottle(final EntityType<? extends ThrownExperienceBottle> type, final Level level) {
        super(type, level);
    }
    
    public ThrownExperienceBottle(final Level level, final LivingEntity owner, final ItemStack item) {
        super(EntityType.EXPERIENCE_BOTTLE, owner, level, item);
    }
    
    public ThrownExperienceBottle(final Level level, final double x, final double y, final double z, final ItemStack item) {
        super(EntityType.EXPERIENCE_BOTTLE, x, y, z, level, item);
    }
    
    @Override
    public Item getDefaultItem() {
        return Items.EXPERIENCE_BOTTLE;
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.07;
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            int i = 3 + serverLevel.random.nextInt(5) + serverLevel.random.nextInt(5);
            final ExpBottleEvent event = CraftEventFactory.callExpBottleEvent(this, result, i);
            i = event.getExperience();
            if (result instanceof final BlockHitResult blockHitResult) {
                final Vec3 unitVec3 = blockHitResult.getDirection().getUnitVec3();
                net.minecraft.world.entity.ExperienceOrb.awardWithDirection(serverLevel, result.getLocation(), unitVec3, i, ExperienceOrb.SpawnReason.EXP_BOTTLE, this.getOwner(), this);
            }
            else {
                net.minecraft.world.entity.ExperienceOrb.awardWithDirection(serverLevel, result.getLocation(), this.getDeltaMovement().scale(-1.0), i, ExperienceOrb.SpawnReason.EXP_BOTTLE, this.getOwner(), this);
            }
            if (event.getShowEffect()) {
                this.level().levelEvent(2002, this.blockPosition(), -13083194);
            }
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
}
