// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Iterator;
import net.minecraft.world.item.component.FireworkExplosion;
import java.util.List;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import java.util.OptionalInt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;

public class FireworkRocketEntity extends Projectile implements ItemSupplier
{
    public static final EntityDataAccessor<ItemStack> DATA_ID_FIREWORKS_ITEM;
    public static final EntityDataAccessor<OptionalInt> DATA_ATTACHED_TO_TARGET;
    public static final EntityDataAccessor<Boolean> DATA_SHOT_AT_ANGLE;
    private static final int DEFAULT_LIFE = 0;
    private static final int DEFAULT_LIFE_TIME = 0;
    private static final boolean DEFAULT_SHOT_AT_ANGLE = false;
    public int life;
    public int lifetime;
    public LivingEntity attachedToEntity;
    public UUID spawningEntity;
    
    public FireworkRocketEntity(final EntityType<? extends FireworkRocketEntity> type, final Level level) {
        super(type, level);
        this.life = 0;
        this.lifetime = 0;
    }
    
    public FireworkRocketEntity(final Level level, final double x, final double y, final double z, final ItemStack stack) {
        super(EntityType.FIREWORK_ROCKET, level);
        this.life = 0;
        this.lifetime = 0;
        this.life = 0;
        this.setPos(x, y, z);
        super.entityData.set(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM, stack.copy());
        int i = 1;
        final Fireworks fireworks = stack.get((DataComponentType<? extends Fireworks>)DataComponents.FIREWORKS);
        if (fireworks != null) {
            i += fireworks.flightDuration();
        }
        this.setDeltaMovement(super.random.triangle(0.0, 0.002297), 0.05, super.random.triangle(0.0, 0.002297));
        this.lifetime = 10 * i + super.random.nextInt(6) + super.random.nextInt(7);
    }
    
    public FireworkRocketEntity(final Level level, final Entity shooter, final double x, final double y, final double z, final ItemStack stack) {
        this(level, x, y, z, stack);
        this.setOwner(shooter);
    }
    
    public FireworkRocketEntity(final Level level, final ItemStack stack, final LivingEntity shooter) {
        this(level, shooter, shooter.getX(), shooter.getY(), shooter.getZ(), stack);
        super.entityData.set(FireworkRocketEntity.DATA_ATTACHED_TO_TARGET, OptionalInt.of(shooter.getId()));
        this.attachedToEntity = shooter;
    }
    
    public FireworkRocketEntity(final Level level, final ItemStack stack, final double x, final double y, final double z, final boolean shotAtAngle) {
        this(level, x, y, z, stack);
        super.entityData.set(FireworkRocketEntity.DATA_SHOT_AT_ANGLE, shotAtAngle);
    }
    
    public FireworkRocketEntity(final Level level, final ItemStack stack, final Entity shooter, final double x, final double y, final double z, final boolean shotAtAngle) {
        this(level, stack, x, y, z, shotAtAngle);
        this.setOwner(shooter);
    }
    
    @Override
    public boolean shouldBeSaved() {
        return !UniverseConfig.disableSavingFireworks;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM, getDefaultItem());
        builder.define(FireworkRocketEntity.DATA_ATTACHED_TO_TARGET, OptionalInt.empty());
        builder.define(FireworkRocketEntity.DATA_SHOT_AT_ANGLE, false);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 4096.0 && !this.isAttachedToEntity();
    }
    
    @Override
    public boolean shouldRender(final double x, final double y, final double z) {
        return super.shouldRender(x, y, z) && !this.isAttachedToEntity();
    }
    
    @Override
    public void inactiveTick() {
        ++this.life;
        if (this.life > this.lifetime) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (CraftEventFactory.callFireworkExplodeEvent(this)) {
                    this.explode(serverLevel);
                }
            }
        }
        super.inactiveTick();
    }
    
    @Override
    public void tick() {
        super.tick();
        HitResult hitResultOnMoveVector;
        if (this.isAttachedToEntity()) {
            if (this.attachedToEntity == null) {
                super.entityData.get(FireworkRocketEntity.DATA_ATTACHED_TO_TARGET).ifPresent(target -> {
                    final Entity entity = this.level().getEntity(target);
                    if (entity instanceof final LivingEntity livingEntity) {
                        this.attachedToEntity = livingEntity;
                    }
                    return;
                });
            }
            if (this.attachedToEntity != null) {
                Vec3 handHoldingItemAngle;
                if (this.attachedToEntity.isFallFlying()) {
                    final Vec3 lookAngle = this.attachedToEntity.getLookAngle();
                    final double d = 1.5;
                    final double d2 = 0.1;
                    final Vec3 deltaMovement = this.attachedToEntity.getDeltaMovement();
                    this.attachedToEntity.setDeltaMovement(deltaMovement.add(lookAngle.x * 0.1 + (lookAngle.x * 1.5 - deltaMovement.x) * 0.5, lookAngle.y * 0.1 + (lookAngle.y * 1.5 - deltaMovement.y) * 0.5, lookAngle.z * 0.1 + (lookAngle.z * 1.5 - deltaMovement.z) * 0.5));
                    handHoldingItemAngle = this.attachedToEntity.getHandHoldingItemAngle(Items.FIREWORK_ROCKET);
                }
                else {
                    handHoldingItemAngle = Vec3.ZERO;
                }
                this.setPos(this.attachedToEntity.getX() + handHoldingItemAngle.x, this.attachedToEntity.getY() + handHoldingItemAngle.y, this.attachedToEntity.getZ() + handHoldingItemAngle.z);
                this.setDeltaMovement(this.attachedToEntity.getDeltaMovement());
            }
            hitResultOnMoveVector = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        }
        else {
            if (!this.isShotAtAngle()) {
                final double d3 = super.horizontalCollision ? 1.0 : 1.15;
                this.setDeltaMovement(this.getDeltaMovement().multiply(d3, 1.0, d3).add(0.0, 0.04, 0.0));
            }
            final Vec3 handHoldingItemAngle = this.getDeltaMovement();
            hitResultOnMoveVector = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            this.move(MoverType.SELF, handHoldingItemAngle);
            this.applyEffectsFromBlocks();
            this.setDeltaMovement(handHoldingItemAngle);
        }
        if (!super.noPhysics && this.isAlive() && hitResultOnMoveVector.getType() != HitResult.Type.MISS) {
            this.preHitTargetOrDeflectSelf(hitResultOnMoveVector);
            super.needsSync = true;
        }
        this.updateRotation();
        if (this.life == 0 && !this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0f, 1.0f);
        }
        ++this.life;
        if (this.level().isClientSide() && this.life % 2 < 2) {
            this.level().addParticle(ParticleTypes.FIREWORK, this.getX(), this.getY(), this.getZ(), super.random.nextGaussian() * 0.05, -this.getDeltaMovement().y * 0.5, super.random.nextGaussian() * 0.05);
        }
        if (this.life > this.lifetime) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (CraftEventFactory.callFireworkExplodeEvent(this)) {
                    this.explode(serverLevel);
                }
            }
        }
    }
    
    private void explode(final ServerLevel level) {
        level.broadcastEntityEvent(this, (byte)17);
        this.gameEvent(GameEvent.EXPLODE, this.getOwner());
        this.dealExplosionDamage(level);
        this.discard(EntityRemoveEvent.Cause.EXPLODE);
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (CraftEventFactory.callFireworkExplodeEvent(this)) {
                this.explode(serverLevel);
            }
        }
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        final BlockPos blockPos = new BlockPos(result.getBlockPos());
        this.level().getBlockState(blockPos).entityInside(this.level(), blockPos, this, InsideBlockEffectApplier.NOOP, true);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.hasExplosion() && CraftEventFactory.callFireworkExplodeEvent(this)) {
                this.explode(serverLevel);
            }
        }
        super.onHitBlock(result);
    }
    
    private boolean hasExplosion() {
        return !this.getExplosions().isEmpty();
    }
    
    private void dealExplosionDamage(final ServerLevel level) {
        float f = 0.0f;
        final List<FireworkExplosion> explosions = this.getExplosions();
        if (!explosions.isEmpty()) {
            f = 5.0f + explosions.size() * 2;
        }
        if (f > 0.0f) {
            if (this.attachedToEntity != null) {
                this.attachedToEntity.hurtServer(level, this.damageSources().fireworks(this, this.getOwner()), 5.0f + explosions.size() * 2);
            }
            final double d = 5.0;
            final Vec3 vec3 = this.position();
            for (final LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0))) {
                if (livingEntity != this.attachedToEntity && this.distanceToSqr(livingEntity) <= 25.0) {
                    boolean flag = false;
                    for (int i = 0; i < 2; ++i) {
                        final Vec3 vec4 = new Vec3(livingEntity.getX(), livingEntity.getY(0.5 * i), livingEntity.getZ());
                        final HitResult hitResult = this.level().clip(new ClipContext(vec3, vec4, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                        if (hitResult.getType() == HitResult.Type.MISS) {
                            flag = true;
                            break;
                        }
                    }
                    if (!flag) {
                        continue;
                    }
                    final float f2 = f * (float)Math.sqrt((5.0 - this.distanceTo(livingEntity)) / 5.0);
                    livingEntity.hurtServer(level, this.damageSources().fireworks(this, this.getOwner()), f2);
                }
            }
        }
    }
    
    private boolean isAttachedToEntity() {
        return super.entityData.get(FireworkRocketEntity.DATA_ATTACHED_TO_TARGET).isPresent();
    }
    
    public boolean isShotAtAngle() {
        return super.entityData.get(FireworkRocketEntity.DATA_SHOT_AT_ANGLE);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 17 && this.level().isClientSide()) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            this.level().createFireworks(this.getX(), this.getY(), this.getZ(), deltaMovement.x, deltaMovement.y, deltaMovement.z, this.getExplosions());
        }
        super.handleEntityEvent(id);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Life", this.life);
        output.putInt("LifeTime", this.lifetime);
        output.store("FireworksItem", ItemStack.CODEC, this.getItem());
        output.putBoolean("ShotAtAngle", super.entityData.get(FireworkRocketEntity.DATA_SHOT_AT_ANGLE));
        output.storeNullable("SpawningEntity", UUIDUtil.CODEC, this.spawningEntity);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getIntOr("Life", 0);
        this.lifetime = input.getIntOr("LifeTime", 0);
        super.entityData.set(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM, input.read("FireworksItem", ItemStack.CODEC).orElse(getDefaultItem()));
        super.entityData.set(FireworkRocketEntity.DATA_SHOT_AT_ANGLE, input.getBooleanOr("ShotAtAngle", false));
        this.spawningEntity = input.read("SpawningEntity", UUIDUtil.CODEC).orElse(null);
    }
    
    private List<FireworkExplosion> getExplosions() {
        final ItemStack itemStack = super.entityData.get(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM);
        final Fireworks fireworks = itemStack.get((DataComponentType<? extends Fireworks>)DataComponents.FIREWORKS);
        return (fireworks != null) ? fireworks.explosions() : List.of();
    }
    
    @Override
    public ItemStack getItem() {
        return super.entityData.get(FireworkRocketEntity.DATA_ID_FIREWORKS_ITEM);
    }
    
    @Override
    public boolean isAttackable() {
        return false;
    }
    
    public static ItemStack getDefaultItem() {
        return new ItemStack(Items.FIREWORK_ROCKET);
    }
    
    @Override
    public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(final LivingEntity entity, final DamageSource damageSource) {
        final double d = entity.position().x - this.position().x;
        final double d2 = entity.position().z - this.position().z;
        return DoubleDoubleImmutablePair.of(d, d2);
    }
    
    static {
        DATA_ID_FIREWORKS_ITEM = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.ITEM_STACK);
        DATA_ATTACHED_TO_TARGET = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
        DATA_SHOT_AT_ANGLE = SynchedEntityData.defineId(FireworkRocketEntity.class, EntityDataSerializers.BOOLEAN);
    }
}
