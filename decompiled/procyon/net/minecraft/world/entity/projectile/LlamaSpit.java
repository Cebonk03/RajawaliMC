// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class LlamaSpit extends Projectile
{
    public LlamaSpit(final EntityType<? extends LlamaSpit> type, final Level level) {
        super(type, level);
    }
    
    public LlamaSpit(final Level level, final Llama spitter) {
        this(EntityType.LLAMA_SPIT, level);
        this.setOwner(spitter);
        this.setPos(spitter.getX() - (spitter.getBbWidth() + 1.0f) * 0.5 * Mth.sin(spitter.yBodyRot * 0.017453292f), spitter.getEyeY() - 0.10000000149011612, spitter.getZ() + (spitter.getBbWidth() + 1.0f) * 0.5 * Mth.cos(spitter.yBodyRot * 0.017453292f));
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.06;
    }
    
    @Override
    public void tick() {
        super.tick();
        final Vec3 deltaMovement = this.getDeltaMovement();
        final HitResult hitResultOnMoveVector = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        this.preHitTargetOrDeflectSelf(hitResultOnMoveVector);
        final double d = this.getX() + deltaMovement.x;
        final double d2 = this.getY() + deltaMovement.y;
        final double d3 = this.getZ() + deltaMovement.z;
        this.updateRotation();
        final float f = 0.99f;
        if (this.level().getBlockStates(this.getBoundingBox()).noneMatch(BlockBehaviour.BlockStateBase::isAir)) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else if (this.isInWater()) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else {
            this.setDeltaMovement(deltaMovement.scale(0.9900000095367432));
            this.applyGravity();
            this.setPos(d, d2, d3);
        }
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Entity owner = this.getOwner();
        if (owner instanceof final LivingEntity livingEntity) {
            final Entity entity = result.getEntity();
            final DamageSource damageSource = this.damageSources().spit(this, livingEntity);
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (entity.hurtServer(serverLevel, damageSource, 1.0f)) {
                    EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
                }
            }
        }
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        final Vec3 movement = packet.getMovement();
        for (int i = 0; i < 7; ++i) {
            final double d = 0.4 + 0.1 * i;
            this.level().addParticle(ParticleTypes.SPIT, this.getX(), this.getY(), this.getZ(), movement.x * d, movement.y, movement.z * d);
        }
        this.setDeltaMovement(movement);
    }
}
