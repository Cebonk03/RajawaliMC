// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.damagesource.DamageSource;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import com.google.common.base.MoreObjects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.HitResult;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.Difficulty;
import java.util.List;
import com.google.common.collect.Lists;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;

public class ShulkerBullet extends Projectile
{
    private static final double SPEED = 0.15;
    private EntityReference<Entity> finalTarget;
    public Direction currentMoveDirection;
    public int flightSteps;
    public double targetDeltaX;
    public double targetDeltaY;
    public double targetDeltaZ;
    
    public ShulkerBullet(final EntityType<? extends ShulkerBullet> type, final Level level) {
        super(type, level);
        super.noPhysics = true;
    }
    
    public ShulkerBullet(final Level level, final LivingEntity shooter, final Entity finalTarget, final Direction.Axis axis) {
        this(EntityType.SHULKER_BULLET, level);
        this.setOwner(shooter);
        final Vec3 center = shooter.getBoundingBox().getCenter();
        this.snapTo(center.x, center.y, center.z, this.getYRot(), this.getXRot());
        this.finalTarget = EntityReference.of(finalTarget);
        this.currentMoveDirection = Direction.UP;
        this.selectNextMoveDirection(axis, finalTarget);
        super.projectileSource = shooter.getBukkitLivingEntity();
    }
    
    public Entity getTarget() {
        return EntityReference.get(this.finalTarget, this.level(), Entity.class);
    }
    
    public void setTarget(final Entity finalTarget) {
        this.finalTarget = ((finalTarget == null) ? null : EntityReference.of(finalTarget));
        this.currentMoveDirection = Direction.UP;
        this.selectNextMoveDirection(Direction.Axis.X, finalTarget);
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.finalTarget != null) {
            output.store("Target", UUIDUtil.CODEC, this.finalTarget.getUUID());
        }
        output.storeNullable("Dir", Direction.LEGACY_ID_CODEC, this.currentMoveDirection);
        output.putInt("Steps", this.flightSteps);
        output.putDouble("TXD", this.targetDeltaX);
        output.putDouble("TYD", this.targetDeltaY);
        output.putDouble("TZD", this.targetDeltaZ);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.flightSteps = input.getIntOr("Steps", 0);
        this.targetDeltaX = input.getDoubleOr("TXD", 0.0);
        this.targetDeltaY = input.getDoubleOr("TYD", 0.0);
        this.targetDeltaZ = input.getDoubleOr("TZD", 0.0);
        this.currentMoveDirection = input.read("Dir", Direction.LEGACY_ID_CODEC).orElse(null);
        this.finalTarget = EntityReference.read(input, "Target");
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
    }
    
    private Direction getMoveDirection() {
        return this.currentMoveDirection;
    }
    
    private void setMoveDirection(final Direction direction) {
        this.currentMoveDirection = direction;
    }
    
    private void selectNextMoveDirection(final Direction.Axis axis, final Entity target) {
        double d = 0.5;
        BlockPos blockPos;
        if (target == null) {
            blockPos = this.blockPosition().below();
        }
        else {
            d = target.getBbHeight() * 0.5;
            blockPos = BlockPos.containing(target.getX(), target.getY() + d, target.getZ());
        }
        double d2 = blockPos.getX() + 0.5;
        double d3 = blockPos.getY() + d;
        double d4 = blockPos.getZ() + 0.5;
        Direction direction = null;
        if (!blockPos.closerToCenterThan(this.position(), 2.0)) {
            final BlockPos blockPos2 = this.blockPosition();
            final List<Direction> list = (List<Direction>)Lists.newArrayList();
            if (axis != Direction.Axis.X) {
                if (blockPos2.getX() < blockPos.getX() && this.level().isEmptyBlock(blockPos2.east())) {
                    list.add(Direction.EAST);
                }
                else if (blockPos2.getX() > blockPos.getX() && this.level().isEmptyBlock(blockPos2.west())) {
                    list.add(Direction.WEST);
                }
            }
            if (axis != Direction.Axis.Y) {
                if (blockPos2.getY() < blockPos.getY() && this.level().isEmptyBlock(blockPos2.above())) {
                    list.add(Direction.UP);
                }
                else if (blockPos2.getY() > blockPos.getY() && this.level().isEmptyBlock(blockPos2.below())) {
                    list.add(Direction.DOWN);
                }
            }
            if (axis != Direction.Axis.Z) {
                if (blockPos2.getZ() < blockPos.getZ() && this.level().isEmptyBlock(blockPos2.south())) {
                    list.add(Direction.SOUTH);
                }
                else if (blockPos2.getZ() > blockPos.getZ() && this.level().isEmptyBlock(blockPos2.north())) {
                    list.add(Direction.NORTH);
                }
            }
            direction = Direction.getRandom(super.random);
            if (list.isEmpty()) {
                for (int i = 5; !this.level().isEmptyBlock(blockPos2.relative(direction)) && i > 0; direction = Direction.getRandom(super.random), --i) {}
            }
            else {
                direction = list.get(super.random.nextInt(list.size()));
            }
            d2 = this.getX() + direction.getStepX();
            d3 = this.getY() + direction.getStepY();
            d4 = this.getZ() + direction.getStepZ();
        }
        this.setMoveDirection(direction);
        final double d5 = d2 - this.getX();
        final double d6 = d3 - this.getY();
        final double d7 = d4 - this.getZ();
        final double squareRoot = Math.sqrt(d5 * d5 + d6 * d6 + d7 * d7);
        if (squareRoot == 0.0) {
            this.targetDeltaX = 0.0;
            this.targetDeltaY = 0.0;
            this.targetDeltaZ = 0.0;
        }
        else {
            this.targetDeltaX = d5 / squareRoot * 0.15;
            this.targetDeltaY = d6 / squareRoot * 0.15;
            this.targetDeltaZ = d7 / squareRoot * 0.15;
        }
        super.needsSync = true;
        this.flightSteps = 10 + super.random.nextInt(5) * 10;
    }
    
    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }
    
    @Override
    public void tick() {
        super.tick();
        final Entity entity = this.level().isClientSide() ? null : EntityReference.getEntity(this.finalTarget, this.level());
        HitResult hitResult = null;
        if (!this.level().isClientSide()) {
            if (entity == null) {
                this.finalTarget = null;
            }
            if (entity == null || !entity.isAlive() || (entity instanceof Player && entity.isSpectator())) {
                this.applyGravity();
            }
            else {
                this.targetDeltaX = Mth.clamp(this.targetDeltaX * 1.025, -1.0, 1.0);
                this.targetDeltaY = Mth.clamp(this.targetDeltaY * 1.025, -1.0, 1.0);
                this.targetDeltaZ = Mth.clamp(this.targetDeltaZ * 1.025, -1.0, 1.0);
                final Vec3 deltaMovement = this.getDeltaMovement();
                this.setDeltaMovement(deltaMovement.add((this.targetDeltaX - deltaMovement.x) * 0.2, (this.targetDeltaY - deltaMovement.y) * 0.2, (this.targetDeltaZ - deltaMovement.z) * 0.2));
            }
            hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        }
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setPos(this.position().add(deltaMovement));
        this.applyEffectsFromBlocks();
        if (super.portalProcess != null && super.portalProcess.isInsidePortalThisTick()) {
            this.handlePortal();
        }
        if (hitResult != null && this.isAlive() && hitResult.getType() != HitResult.Type.MISS) {
            this.preHitTargetOrDeflectSelf(hitResult);
        }
        ProjectileUtil.rotateTowardsMovement(this, 0.5f);
        if (this.level().isClientSide()) {
            this.level().addParticle(ParticleTypes.END_ROD, this.getX() - deltaMovement.x, this.getY() - deltaMovement.y + 0.15, this.getZ() - deltaMovement.z, 0.0, 0.0, 0.0);
        }
        else if (entity != null) {
            if (this.flightSteps > 0) {
                --this.flightSteps;
                if (this.flightSteps == 0) {
                    this.selectNextMoveDirection((this.currentMoveDirection == null) ? null : this.currentMoveDirection.getAxis(), entity);
                }
            }
            if (this.currentMoveDirection != null) {
                final BlockPos blockPos = this.blockPosition();
                final Direction.Axis axis = this.currentMoveDirection.getAxis();
                if (this.level().loadedAndEntityCanStandOn(blockPos.relative(this.currentMoveDirection), this)) {
                    this.selectNextMoveDirection(axis, entity);
                }
                else {
                    final BlockPos blockPos2 = entity.blockPosition();
                    if ((axis == Direction.Axis.X && blockPos.getX() == blockPos2.getX()) || (axis == Direction.Axis.Z && blockPos.getZ() == blockPos2.getZ()) || (axis == Direction.Axis.Y && blockPos.getY() == blockPos2.getY())) {
                        this.selectNextMoveDirection(axis, entity);
                    }
                }
            }
        }
    }
    
    @Override
    public boolean isAffectedByBlocks() {
        return !this.isRemoved();
    }
    
    @Override
    protected boolean canHitEntity(final Entity target) {
        return super.canHitEntity(target) && !target.noPhysics;
    }
    
    @Override
    public boolean isOnFire() {
        return false;
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 16384.0;
    }
    
    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Entity entity = result.getEntity();
        final Entity owner = this.getOwner();
        final LivingEntity livingEntity = (owner instanceof LivingEntity) ? ((LivingEntity)owner) : null;
        final DamageSource damageSource = this.damageSources().mobProjectile(this, livingEntity);
        final boolean flag = entity.hurtOrSimulate(damageSource, 4.0f);
        if (flag) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
            }
            if (entity instanceof final LivingEntity livingEntity2) {
                livingEntity2.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 200), MoreObjects.firstNonNull(owner, this), EntityPotionEffectEvent.Cause.ATTACK);
            }
        }
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        super.onHitBlock(result);
        ((ServerLevel)this.level()).sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
        this.playSound(SoundEvents.SHULKER_BULLET_HIT, 1.0f, 1.0f);
    }
    
    private void destroy() {
        this.destroy(null);
    }
    
    private void destroy(final EntityRemoveEvent.Cause cause) {
        this.discard(cause);
        this.level().gameEvent(GameEvent.ENTITY_DAMAGE, this.position(), GameEvent.Context.of(this));
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        this.destroy(EntityRemoveEvent.Cause.HIT);
    }
    
    @Override
    public boolean isPickable() {
        return true;
    }
    
    @Override
    public boolean hurtClient(final DamageSource damageSource) {
        return true;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, false)) {
            return false;
        }
        this.playSound(SoundEvents.SHULKER_BULLET_HURT, 1.0f, 1.0f);
        level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 15, 0.2, 0.2, 0.2, 0.0);
        this.destroy(EntityRemoveEvent.Cause.DEATH);
        return true;
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDeltaMovement(packet.getMovement());
    }
}
