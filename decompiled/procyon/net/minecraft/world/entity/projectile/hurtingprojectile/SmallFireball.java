// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile;

import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.bukkit.event.Event;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class SmallFireball extends Fireball
{
    public SmallFireball(final EntityType<? extends SmallFireball> type, final Level level) {
        super(type, level);
    }
    
    public SmallFireball(final Level level, final LivingEntity owner, final Vec3 movement) {
        super(EntityType.SMALL_FIREBALL, owner, movement, level);
        if (this.getOwner() != null && this.getOwner() instanceof Mob) {
            boolean isIncendiary = false;
            Label_0066: {
                if (level instanceof final ServerLevel serverLevel) {
                    if (serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                        isIncendiary = true;
                        break Label_0066;
                    }
                }
                isIncendiary = false;
            }
            super.isIncendiary = isIncendiary;
        }
    }
    
    public SmallFireball(final Level level, final double x, final double y, final double z, final Vec3 movement) {
        super(EntityType.SMALL_FIREBALL, x, y, z, movement, level);
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Entity var7 = result.getEntity();
            final Entity owner = this.getOwner();
            final int remainingFireTicks = var7.getRemainingFireTicks();
            final EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), var7.getBukkitEntity(), 5.0f);
            var7.level().getCraftServer().getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                var7.igniteForSeconds(event.getDuration(), false);
            }
            final DamageSource damageSource = this.damageSources().fireball(this, owner);
            if (!var7.hurtServer(serverLevel, damageSource, 5.0f)) {
                var7.setRemainingFireTicks(remainingFireTicks);
            }
            else {
                EnchantmentHelper.doPostAttackEffects(serverLevel, var7, damageSource);
            }
        }
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Entity owner = this.getOwner();
            if (super.isIncendiary) {
                final BlockPos blockPos = result.getBlockPos().relative(result.getDirection());
                if (this.level().isEmptyBlock(blockPos) && !CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos, this).isCancelled()) {
                    this.level().setBlockAndUpdate(blockPos, BaseFireBlock.getState(this.level(), blockPos));
                }
            }
        }
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
}
