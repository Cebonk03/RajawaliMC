// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.damagesource.DamageSource;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.Difficulty;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public class WitherSkull extends AbstractHurtingProjectile
{
    public static final EntityDataAccessor<Boolean> DATA_DANGEROUS;
    private static final boolean DEFAULT_DANGEROUS = false;
    
    public WitherSkull(final EntityType<? extends WitherSkull> type, final Level level) {
        super(type, level);
    }
    
    public WitherSkull(final Level level, final LivingEntity owner, final Vec3 movement) {
        super(EntityType.WITHER_SKULL, owner, movement, level);
    }
    
    @Override
    protected float getInertia() {
        return this.isDangerous() ? 0.73f : super.getInertia();
    }
    
    @Override
    public boolean isOnFire() {
        return false;
    }
    
    @Override
    public float getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState, final float explosionPower) {
        return (this.isDangerous() && WitherBoss.canDestroy(state)) ? Math.min(0.8f, explosionPower) : explosionPower;
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Entity var8 = result.getEntity();
            final Entity owner = this.getOwner();
            boolean flag;
            if (owner instanceof final LivingEntity livingEntity) {
                final DamageSource damageSource = this.damageSources().witherSkull(this, livingEntity);
                flag = var8.hurtServer(serverLevel, damageSource, 8.0f);
                if (flag) {
                    if (var8.isAlive()) {
                        EnchantmentHelper.doPostAttackEffects(serverLevel, var8, damageSource);
                    }
                    else {
                        livingEntity.heal(5.0f, EntityRegainHealthEvent.RegainReason.WITHER);
                    }
                }
            }
            else {
                flag = var8.hurtServer(serverLevel, this.damageSources().magic().eventEntityDamager(this), 5.0f);
            }
            if (flag && var8 instanceof LivingEntity) {
                final LivingEntity livingEntityx = (LivingEntity)var8;
                int i = 0;
                if (this.level().getDifficulty() == Difficulty.NORMAL) {
                    i = 10;
                }
                else if (this.level().getDifficulty() == Difficulty.HARD) {
                    i = 40;
                }
                if (i > 0) {
                    livingEntityx.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * i, 1), this.getEffectSource(), EntityPotionEffectEvent.Cause.ATTACK);
                }
            }
        }
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            final ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 1.0f, false);
            if (event.callEvent()) {
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
            }
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(WitherSkull.DATA_DANGEROUS, false);
    }
    
    public boolean isDangerous() {
        return super.entityData.get(WitherSkull.DATA_DANGEROUS);
    }
    
    public void setDangerous(final boolean invulnerable) {
        super.entityData.set(WitherSkull.DATA_DANGEROUS, invulnerable);
    }
    
    @Override
    protected boolean shouldBurn() {
        return false;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("dangerous", this.isDangerous());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setDangerous(input.getBooleanOr("dangerous", false));
    }
    
    static {
        DATA_DANGEROUS = SynchedEntityData.defineId(WitherSkull.class, EntityDataSerializers.BOOLEAN);
    }
}
