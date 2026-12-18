// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import java.util.function.Function;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.Vec3i;
import org.bukkit.event.entity.EntityRemoveEvent;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;

public abstract class AbstractWindCharge extends AbstractHurtingProjectile implements ItemSupplier
{
    public static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR;
    public static final double JUMP_SCALE = 0.25;
    
    public AbstractWindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level) {
        super(type, level);
        super.accelerationPower = 0.0;
    }
    
    public AbstractWindCharge(final EntityType<? extends AbstractWindCharge> type, final Level level, final Entity owner, final double x, final double y, final double z) {
        super(type, x, y, z, level);
        this.setOwner(owner);
        super.accelerationPower = 0.0;
    }
    
    AbstractWindCharge(final EntityType<? extends AbstractWindCharge> type, final double x, final double y, final double z, final Vec3 movement, final Level level) {
        super(type, x, y, z, movement, level);
        super.accelerationPower = 0.0;
    }
    
    @Override
    protected AABB makeBoundingBox(final Vec3 position) {
        final float f = this.getType().getDimensions().width() / 2.0f;
        final float height = this.getType().getDimensions().height();
        final float f2 = 0.15f;
        return new AABB(position.x - f, position.y - 0.15000000596046448, position.z - f, position.x + f, position.y - 0.15000000596046448 + height, position.z + f);
    }
    
    @Override
    public boolean canCollideWith(final Entity entity) {
        return !(entity instanceof AbstractWindCharge) && super.canCollideWith(entity);
    }
    
    @Override
    protected boolean canHitEntity(final Entity target) {
        return !(target instanceof AbstractWindCharge) && target.getType() != EntityType.END_CRYSTAL && super.canHitEntity(target);
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Entity owner = this.getOwner();
            LivingEntity livingEntity4;
            if (owner instanceof final LivingEntity livingEntity5) {
                final LivingEntity livingEntity = livingEntity4 = livingEntity5;
            }
            else {
                livingEntity4 = null;
            }
            final LivingEntity livingEntity2 = livingEntity4;
            final Entity entity = result.getEntity();
            if (livingEntity2 != null) {
                livingEntity2.setLastHurtMob(entity);
            }
            final DamageSource damageSource = this.damageSources().windCharge(this, livingEntity2);
            if (entity.hurtServer(serverLevel, damageSource, 1.0f) && entity instanceof LivingEntity) {
                final LivingEntity livingEntity3 = (LivingEntity)entity;
                EnchantmentHelper.doPostAttackEffects(serverLevel, livingEntity3, damageSource);
            }
            this.explode(this.position());
        }
    }
    
    @Override
    public void push(final double x, final double y, final double z, final Entity pushingEntity) {
    }
    
    public abstract void explode(final Vec3 p0);
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        if (UniverseConfig.cancelProjectileHitsWhenEventIsCancelled && super.hitCancelled) {
            return;
        }
        if (!this.level().isClientSide()) {
            final Vec3i unitVec3i = result.getDirection().getUnitVec3i();
            final Vec3 vec3 = Vec3.atLowerCornerOf(unitVec3i).multiply(0.25, 0.25, 0.25);
            final Vec3 vec4 = result.getLocation().add(vec3);
            this.explode(vec4);
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    protected boolean shouldBurn() {
        return false;
    }
    
    @Override
    public ItemStack getItem() {
        return ItemStack.EMPTY;
    }
    
    @Override
    protected float getInertia() {
        return 1.0f;
    }
    
    @Override
    protected float getLiquidInertia() {
        return this.getInertia();
    }
    
    @Override
    protected ParticleOptions getTrailParticle() {
        return null;
    }
    
    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.getBlockY() > this.level().getMaxY() + 30) {
            this.explode(this.position());
            this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
        }
        else {
            super.tick();
        }
    }
    
    static {
        EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(true, false, Optional.empty(), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map((Function<? super HolderSet.Named<Block>, ? extends HolderSet<Block>>)Function.identity()));
    }
}
