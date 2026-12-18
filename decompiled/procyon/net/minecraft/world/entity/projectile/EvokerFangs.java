// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.Entity;

public class EvokerFangs extends Entity implements TraceableEntity
{
    public static final int ATTACK_DURATION = 20;
    public static final int LIFE_OFFSET = 2;
    public static final int ATTACK_TRIGGER_TICKS = 14;
    private static final int DEFAULT_WARMUP_DELAY = 0;
    public int warmupDelayTicks;
    private boolean sentSpikeEvent;
    private int lifeTicks;
    private boolean clientSideAttackStarted;
    private EntityReference<LivingEntity> owner;
    
    public EvokerFangs(final EntityType<? extends EvokerFangs> type, final Level level) {
        super(type, level);
        this.warmupDelayTicks = 0;
        this.lifeTicks = 22;
    }
    
    public EvokerFangs(final Level level, final double x, final double y, final double z, final float yRot, final int warmupDelay, final LivingEntity owner) {
        this(EntityType.EVOKER_FANGS, level);
        this.warmupDelayTicks = warmupDelay;
        this.setOwner(owner);
        this.setYRot(yRot * 57.295776f);
        this.setPos(x, y, z);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
    }
    
    public void setOwner(final LivingEntity owner) {
        this.owner = EntityReference.of(owner);
    }
    
    @Override
    public LivingEntity getOwner() {
        return EntityReference.getLivingEntity(this.owner, this.level());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.warmupDelayTicks = input.getIntOr("Warmup", 0);
        this.owner = EntityReference.read(input, "Owner");
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putInt("Warmup", this.warmupDelayTicks);
        EntityReference.store(this.owner, output, "Owner");
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.clientSideAttackStarted) {
                --this.lifeTicks;
                if (this.lifeTicks == 14) {
                    for (int i = 0; i < 12; ++i) {
                        final double d = this.getX() + (super.random.nextDouble() * 2.0 - 1.0) * this.getBbWidth() * 0.5;
                        final double d2 = this.getY() + 0.05 + super.random.nextDouble();
                        final double d3 = this.getZ() + (super.random.nextDouble() * 2.0 - 1.0) * this.getBbWidth() * 0.5;
                        final double d4 = (super.random.nextDouble() * 2.0 - 1.0) * 0.3;
                        final double d5 = 0.3 + super.random.nextDouble() * 0.3;
                        final double d6 = (super.random.nextDouble() * 2.0 - 1.0) * 0.3;
                        this.level().addParticle(ParticleTypes.CRIT, d, d2 + 1.0, d3, d4, d5, d6);
                    }
                }
            }
        }
        else if (--this.warmupDelayTicks < 0) {
            if (this.warmupDelayTicks == -8) {
                for (final LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2, 0.0, 0.2))) {
                    this.dealDamageTo(livingEntity);
                }
            }
            if (!this.sentSpikeEvent) {
                this.level().broadcastEntityEvent(this, (byte)4);
                this.sentSpikeEvent = true;
            }
            if (--this.lifeTicks < 0) {
                this.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
        }
    }
    
    private void dealDamageTo(final LivingEntity target) {
        final LivingEntity owner = this.getOwner();
        if (target.isAlive() && !target.isInvulnerable() && target != owner) {
            if (owner == null) {
                target.hurt(this.damageSources().magic().eventEntityDamager(this), 6.0f);
            }
            else {
                if (owner.isAlliedTo(target)) {
                    return;
                }
                final DamageSource damageSource = this.damageSources().indirectMagic(this, owner);
                final Level level = this.level();
                if (level instanceof final ServerLevel serverLevel) {
                    if (target.hurtServer(serverLevel, damageSource, 6.0f)) {
                        EnchantmentHelper.doPostAttackEffects(serverLevel, target, damageSource);
                    }
                }
            }
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        super.handleEntityEvent(id);
        if (id == 4) {
            this.clientSideAttackStarted = true;
            if (!this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.EVOKER_FANGS_ATTACK, this.getSoundSource(), 1.0f, super.random.nextFloat() * 0.2f + 0.85f, false);
            }
        }
    }
    
    public float getAnimationProgress(final float partialTick) {
        if (!this.clientSideAttackStarted) {
            return 0.0f;
        }
        final int i = this.lifeTicks - 2;
        return (i <= 0) ? 1.0f : (1.0f - (i - partialTick) / 20.0f);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
}
