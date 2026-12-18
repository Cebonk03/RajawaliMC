// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.arrow;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.tags.EntityTypeTags;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import com.google.common.collect.Lists;
import net.minecraft.world.item.Item;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import java.util.Objects;
import net.minecraft.world.phys.HitResult;
import java.util.Comparator;
import java.util.Collection;
import net.minecraft.world.phys.EntityHitResult;
import java.util.ArrayList;
import net.minecraft.world.phys.BlockHitResult;
import io.papermc.paper.configuration.type.number.IntOr;
import java.util.Iterator;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import java.util.List;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.Projectile;

public abstract class AbstractArrow extends Projectile
{
    private static final double ARROW_BASE_DAMAGE = 2.0;
    private static final int SHAKE_TIME = 7;
    private static final float WATER_INERTIA = 0.6f;
    private static final float INERTIA = 0.99f;
    private static final short DEFAULT_LIFE = 0;
    private static final byte DEFAULT_SHAKE = 0;
    private static final boolean DEFAULT_IN_GROUND = false;
    private static final boolean DEFAULT_CRIT = false;
    private static final byte DEFAULT_PIERCE_LEVEL = 0;
    public static final EntityDataAccessor<Byte> ID_FLAGS;
    public static final EntityDataAccessor<Byte> PIERCE_LEVEL;
    public static final EntityDataAccessor<Boolean> IN_GROUND;
    private static final int FLAG_CRIT = 1;
    private static final int FLAG_NOPHYSICS = 2;
    private BlockState lastState;
    protected int inGroundTime;
    public Pickup pickup;
    public int shakeTime;
    public int life;
    public double baseDamage;
    private SoundEvent soundEvent;
    private IntOpenHashSet piercingIgnoreEntityIds;
    private List<Entity> piercedAndKilledEntities;
    public ItemStack pickupItemStack;
    public ItemStack firedFromWeapon;
    
    protected AbstractArrow(final EntityType<? extends AbstractArrow> type, final Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
        this.shakeTime = 0;
        this.life = 0;
        this.baseDamage = 2.0;
        this.soundEvent = this.getDefaultHitGroundSoundEvent();
        this.pickupItemStack = this.getDefaultPickupItem();
        this.firedFromWeapon = null;
    }
    
    protected AbstractArrow(final EntityType<? extends AbstractArrow> type, final double x, final double y, final double z, final Level level, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        this(type, x, y, z, level, pickupItemStack, firedFromWeapon, null);
    }
    
    protected AbstractArrow(final EntityType<? extends AbstractArrow> type, final double x, final double y, final double z, final Level level, final ItemStack pickupItemStack, final ItemStack firedFromWeapon, final LivingEntity ownerEntity) {
        this(type, level);
        this.setOwner(ownerEntity);
        this.pickupItemStack = pickupItemStack.copy();
        this.applyComponentsFromItemStack(pickupItemStack);
        final Unit unit = pickupItemStack.remove((DataComponentType<? extends Unit>)DataComponents.INTANGIBLE_PROJECTILE);
        if (unit != null) {
            this.pickup = Pickup.CREATIVE_ONLY;
        }
        this.setPos(x, y, z);
        if (firedFromWeapon != null && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            if (firedFromWeapon.isEmpty()) {
                throw new IllegalArgumentException("Invalid weapon firing an arrow");
            }
            this.firedFromWeapon = firedFromWeapon.copy();
            final int piercingCount = EnchantmentHelper.getPiercingCount(serverLevel, firedFromWeapon, this.pickupItemStack);
            if (piercingCount > 0) {
                this.setPierceLevel((byte)piercingCount);
            }
        }
    }
    
    protected AbstractArrow(final EntityType<? extends AbstractArrow> type, final LivingEntity owner, final Level level, final ItemStack pickupItemStack, final ItemStack firedFromWeapon) {
        this(type, owner.getX(), owner.getEyeY() - 0.10000000149011612, owner.getZ(), level, pickupItemStack, firedFromWeapon, owner);
    }
    
    public void setSoundEvent(final SoundEvent soundEvent) {
        this.soundEvent = soundEvent;
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double d = this.getBoundingBox().getSize() * 10.0;
        if (Double.isNaN(d)) {
            d = 1.0;
        }
        d *= 64.0 * getViewScale();
        return distance < d * d;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(AbstractArrow.ID_FLAGS, (Byte)0);
        builder.define(AbstractArrow.PIERCE_LEVEL, (Byte)0);
        builder.define(AbstractArrow.IN_GROUND, false);
    }
    
    @Override
    public void shoot(final double x, final double y, final double z, final float velocity, final float inaccuracy) {
        super.shoot(x, y, z, velocity, inaccuracy);
        this.life = 0;
    }
    
    @Override
    public void lerpMotion(final Vec3 movement) {
        super.lerpMotion(movement);
        if (!this.level().paperConfig().entities.spawning.maxArrowDespawnInvulnerability.enabled()) {
            this.life = 0;
        }
        if (this.isInGround() && movement.lengthSqr() > 0.0) {
            this.setInGround(false);
        }
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!super.firstTick && this.shakeTime <= 0 && key.equals(AbstractArrow.IN_GROUND) && this.isInGround()) {
            this.shakeTime = 7;
        }
    }
    
    @Override
    public void tick() {
        final boolean flag = !this.isNoPhysics();
        final Vec3 deltaMovement = this.getDeltaMovement();
        final BlockPos blockPos = this.blockPosition();
        final BlockState blockState = this.level().getBlockState(blockPos);
        if (!blockState.isAir() && flag) {
            final VoxelShape collisionShape = blockState.getCollisionShape(this.level(), blockPos);
            if (!collisionShape.isEmpty()) {
                final Vec3 vec3 = this.position();
                for (final AABB aabb : collisionShape.toAabbs()) {
                    if (aabb.move(blockPos).contains(vec3)) {
                        this.setDeltaMovement(Vec3.ZERO);
                        this.setInGround(true);
                        break;
                    }
                }
            }
        }
        if (this.shakeTime > 0) {
            --this.shakeTime;
        }
        if (this.isInWaterOrRain()) {
            this.clearFire();
        }
        if (this.isInGround() && flag) {
            if (!this.level().isClientSide()) {
                if (this.lastState != blockState && this.shouldFall()) {
                    this.startFalling();
                }
                else {
                    this.tickDespawn();
                }
            }
            ++this.inGroundTime;
            if (this.isAlive()) {
                this.applyEffectsFromBlocks();
            }
            if (!this.level().isClientSide()) {
                this.setSharedFlagOnFire(this.getRemainingFireTicks() > 0);
            }
        }
        else {
            final IntOr.Disabled maxArrowDespawnInvulnerability = this.level().paperConfig().entities.spawning.maxArrowDespawnInvulnerability;
            if (maxArrowDespawnInvulnerability.enabled() && super.tickCount > maxArrowDespawnInvulnerability.intValue()) {
                this.tickDespawn();
            }
            this.inGroundTime = 0;
            final Vec3 vec4 = this.position();
            if (this.isInWater()) {
                this.applyInertia(this.getWaterInertia());
                this.addBubbleParticles(vec4);
            }
            if (this.isCritArrow()) {
                for (int i = 0; i < 4; ++i) {
                    this.level().addParticle(ParticleTypes.CRIT, vec4.x + deltaMovement.x * i / 4.0, vec4.y + deltaMovement.y * i / 4.0, vec4.z + deltaMovement.z * i / 4.0, -deltaMovement.x, -deltaMovement.y + 0.2, -deltaMovement.z);
                }
            }
            float f;
            if (!flag) {
                f = (float)(Mth.atan2(-deltaMovement.x, -deltaMovement.z) * 180.0 / 3.1415927410125732);
            }
            else {
                f = (float)(Mth.atan2(deltaMovement.x, deltaMovement.z) * 180.0 / 3.1415927410125732);
            }
            final float f2 = (float)(Mth.atan2(deltaMovement.y, deltaMovement.horizontalDistance()) * 180.0 / 3.1415927410125732);
            this.setXRot(Projectile.lerpRotation(this.getXRot(), f2));
            this.setYRot(Projectile.lerpRotation(this.getYRot(), f));
            this.checkLeftOwner();
            if (flag) {
                final BlockHitResult blockHitResult = this.level().clipIncludingBorder(new ClipContext(vec4, vec4.add(deltaMovement), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                this.stepMoveAndHit(blockHitResult);
            }
            else {
                this.setPos(vec4.add(deltaMovement));
                this.applyEffectsFromBlocks();
            }
            if (!this.isInWater()) {
                this.applyInertia(0.99f);
            }
            if (flag && !this.isInGround()) {
                this.applyGravity();
            }
            super.tick();
        }
    }
    
    private void stepMoveAndHit(final BlockHitResult hitResult) {
        while (this.isAlive()) {
            final Vec3 vec3 = this.position();
            final ArrayList<EntityHitResult> list = new ArrayList<EntityHitResult>(this.findHitEntities(vec3, hitResult.getLocation()));
            list.sort(Comparator.comparingDouble(entityHitResult1 -> vec3.distanceToSqr(entityHitResult1.getEntity().position())));
            final EntityHitResult entityHitResult = list.isEmpty() ? null : list.getFirst();
            final Vec3 location = Objects.requireNonNullElse(entityHitResult, hitResult).getLocation();
            this.setPos(location);
            this.applyEffectsFromBlocks(vec3, location);
            if (super.portalProcess != null && super.portalProcess.isInsidePortalThisTick()) {
                this.handlePortal();
            }
            if (list.isEmpty()) {
                if (this.isAlive() && hitResult.getType() != HitResult.Type.MISS) {
                    this.preHitTargetOrDeflectSelf(hitResult);
                    super.needsSync = true;
                    break;
                }
                break;
            }
            else {
                if (!this.isAlive() || super.noPhysics) {
                    continue;
                }
                final ProjectileDeflection projectileDeflection = this.hitTargetsOrDeflectSelf(list);
                super.needsSync = true;
                if (this.getPierceLevel() > 0 && projectileDeflection == ProjectileDeflection.NONE) {
                    continue;
                }
                break;
            }
        }
    }
    
    private ProjectileDeflection hitTargetsOrDeflectSelf(final Collection<EntityHitResult> hitResults) {
        for (final EntityHitResult entityHitResult : hitResults) {
            final ProjectileDeflection projectileDeflection = this.preHitTargetOrDeflectSelf(entityHitResult);
            if (!this.isAlive() || projectileDeflection != ProjectileDeflection.NONE) {
                return projectileDeflection;
            }
        }
        return ProjectileDeflection.NONE;
    }
    
    private void applyInertia(final float inertia) {
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(deltaMovement.scale(inertia));
    }
    
    private void addBubbleParticles(final Vec3 pos) {
        final Vec3 deltaMovement = this.getDeltaMovement();
        for (int i = 0; i < 4; ++i) {
            final float f = 0.25f;
            this.level().addParticle(ParticleTypes.BUBBLE, pos.x - deltaMovement.x * 0.25, pos.y - deltaMovement.y * 0.25, pos.z - deltaMovement.z * 0.25, deltaMovement.x, deltaMovement.y, deltaMovement.z);
        }
    }
    
    @Override
    public ProjectileDeflection preHitTargetOrDeflectSelf(final HitResult hitResult) {
        if (hitResult instanceof final EntityHitResult entityHitResult) {
            if (super.hitCancelled && this.getPierceLevel() > 0) {
                if (this.piercingIgnoreEntityIds == null) {
                    this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
                }
                this.piercingIgnoreEntityIds.add(entityHitResult.getEntity().getId());
            }
        }
        return super.preHitTargetOrDeflectSelf(hitResult);
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }
    
    private boolean shouldFall() {
        return this.isInGround() && this.level().noCollision(new AABB(this.position(), this.position()).inflate(0.06));
    }
    
    private void startFalling() {
        this.setInGround(false);
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(deltaMovement.multiply(super.random.nextFloat() * 0.2f, super.random.nextFloat() * 0.2f, super.random.nextFloat() * 0.2f));
        if (!this.level().paperConfig().entities.spawning.maxArrowDespawnInvulnerability.enabled()) {
            this.life = 0;
        }
    }
    
    public boolean isInGround() {
        return super.entityData.get(AbstractArrow.IN_GROUND);
    }
    
    protected void setInGround(final boolean inGround) {
        super.entityData.set(AbstractArrow.IN_GROUND, inGround);
    }
    
    @Override
    public boolean isPushedByFluid() {
        return !this.isInGround();
    }
    
    @Override
    public void move(final MoverType type, final Vec3 movement) {
        super.move(type, movement);
        if (type != MoverType.SELF && this.shouldFall()) {
            this.startFalling();
        }
    }
    
    protected void tickDespawn() {
        ++this.life;
        if (this.life >= ((this.pickup == Pickup.CREATIVE_ONLY) ? this.level().paperConfig().entities.spawning.creativeArrowDespawnRate.value() : ((this.pickup == Pickup.DISALLOWED) ? this.level().paperConfig().entities.spawning.nonPlayerArrowDespawnRate.value() : ((this instanceof ThrownTrident) ? this.level().spigotConfig.tridentDespawnRate : this.level().spigotConfig.arrowDespawnRate)))) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    private void resetPiercedEntities() {
        if (this.piercedAndKilledEntities != null) {
            this.piercedAndKilledEntities.clear();
        }
        if (this.piercingIgnoreEntityIds != null) {
            this.piercingIgnoreEntityIds.clear();
        }
    }
    
    public void onItemBreak(final Item item) {
        this.firedFromWeapon = null;
    }
    
    @Override
    public void onAboveBubbleColumn(final boolean downwards, final BlockPos pos) {
        if (!this.isInGround()) {
            super.onAboveBubbleColumn(downwards, pos);
        }
    }
    
    @Override
    public void onInsideBubbleColumn(final boolean downwards) {
        if (!this.isInGround()) {
            super.onInsideBubbleColumn(downwards);
        }
    }
    
    @Override
    public void push(final double x, final double y, final double z, final Entity pushingEntity) {
        if (!this.isInGround()) {
            super.push(x, y, z, pushingEntity);
        }
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        final Entity entity = result.getEntity();
        final float f = (float)this.getDeltaMovement().length();
        double d = this.baseDamage;
        final Entity owner = this.getOwner();
        DamageSource damageSource = this.damageSources().arrow(this, (owner != null) ? owner : this);
        if (this.getWeaponItem() != null) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                d = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, damageSource, (float)d);
            }
        }
        int ceil = Mth.ceil(Mth.clamp(f * d, 0.0, 2.147483647E9));
        if (this.getPierceLevel() > 0) {
            if (this.piercingIgnoreEntityIds == null) {
                this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
            }
            if (this.piercedAndKilledEntities == null) {
                this.piercedAndKilledEntities = (List<Entity>)Lists.newArrayListWithCapacity(5);
            }
            if (this.piercingIgnoreEntityIds.size() >= this.getPierceLevel() + 1) {
                this.discard(EntityRemoveEvent.Cause.HIT);
                return;
            }
            this.piercingIgnoreEntityIds.add(entity.getId());
        }
        if (this.isCritArrow()) {
            final long l = super.random.nextInt(ceil / 2 + 2);
            ceil = (int)Math.min(l + ceil, 2147483647L);
        }
        if (owner instanceof final LivingEntity livingEntity) {
            livingEntity.setLastHurtMob(entity);
        }
        if (this.isCritArrow()) {
            damageSource = damageSource.critical();
        }
        final boolean flag = entity.getType() == EntityType.ENDERMAN;
        final int remainingFireTicks = entity.getRemainingFireTicks();
        if (this.isOnFire() && !flag) {
            final EntityCombustByEntityEvent combustEvent = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 5.0f);
            if (combustEvent.callEvent()) {
                entity.igniteForSeconds(combustEvent.getDuration(), false);
            }
        }
        if (entity.hurtOrSimulate(damageSource, (float)ceil)) {
            if (flag) {
                return;
            }
            if (entity instanceof final LivingEntity livingEntity2) {
                if (!this.level().isClientSide() && this.getPierceLevel() <= 0) {
                    livingEntity2.setArrowCount(livingEntity2.getArrowCount() + 1);
                }
                this.doKnockback(livingEntity2, damageSource);
                final Level level2 = this.level();
                if (level2 instanceof final ServerLevel serverLevel2) {
                    EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel2, livingEntity2, damageSource, this.getWeaponItem());
                }
                this.doPostHurtEffects(livingEntity2);
                if (livingEntity2 instanceof Player && owner instanceof ServerPlayer) {
                    final ServerPlayer serverPlayer = (ServerPlayer)owner;
                    if (!this.isSilent() && livingEntity2 != serverPlayer) {
                        serverPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND, 0.0f));
                    }
                }
                if (!entity.isAlive() && this.piercedAndKilledEntities != null) {
                    this.piercedAndKilledEntities.add(livingEntity2);
                }
                if (!this.level().isClientSide() && owner instanceof ServerPlayer) {
                    final ServerPlayer serverPlayer = (ServerPlayer)owner;
                    if (this.piercedAndKilledEntities != null) {
                        CriteriaTriggers.KILLED_BY_ARROW.trigger(serverPlayer, this.piercedAndKilledEntities, this.firedFromWeapon);
                    }
                    else if (!entity.isAlive()) {
                        CriteriaTriggers.KILLED_BY_ARROW.trigger(serverPlayer, List.of(entity), this.firedFromWeapon);
                    }
                }
            }
            this.playSound(this.soundEvent, 1.0f, 1.2f / (super.random.nextFloat() * 0.2f + 0.9f));
            if (this.getPierceLevel() <= 0) {
                this.discard(EntityRemoveEvent.Cause.HIT);
            }
        }
        else {
            entity.setRemainingFireTicks(remainingFireTicks);
            this.deflect(ProjectileDeflection.REVERSE, entity, super.owner, false);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.2));
            final Level level3 = this.level();
            if (level3 instanceof final ServerLevel serverLevel3) {
                if (this.getDeltaMovement().lengthSqr() < 1.0E-7) {
                    if (this.pickup == Pickup.ALLOWED) {
                        this.spawnAtLocation(serverLevel3, this.getPickupItem(), 0.1f);
                    }
                    this.discard(EntityRemoveEvent.Cause.HIT);
                }
            }
        }
    }
    
    protected void doKnockback(final LivingEntity entity, final DamageSource damageSource) {
        float modifyKnockback = 0.0f;
        Label_0044: {
            if (this.firedFromWeapon != null) {
                final Level level = this.level();
                if (level instanceof final ServerLevel serverLevel) {
                    modifyKnockback = EnchantmentHelper.modifyKnockback(serverLevel, this.firedFromWeapon, entity, damageSource, 0.0f);
                    break Label_0044;
                }
            }
            modifyKnockback = 0.0f;
        }
        final double d = modifyKnockback;
        if (d > 0.0) {
            final double max = Math.max(0.0, 1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            final Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(d * 0.6 * max);
            if (vec3.lengthSqr() > 0.0) {
                entity.push(vec3.x, 0.1, vec3.z, this);
            }
        }
    }
    
    @Override
    protected void onHitBlock(final BlockHitResult result) {
        this.lastState = this.level().getBlockState(result.getBlockPos());
        super.onHitBlock(result);
        final ItemStack weaponItem = this.getWeaponItem();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (weaponItem != null) {
                this.hitBlockEnchantmentEffects(serverLevel, result, weaponItem);
            }
        }
        final Vec3 deltaMovement = this.getDeltaMovement();
        final Vec3 vec3 = new Vec3(Math.signum(deltaMovement.x), Math.signum(deltaMovement.y), Math.signum(deltaMovement.z));
        final Vec3 vec4 = vec3.scale(0.05000000074505806);
        this.setPos(this.position().subtract(vec4));
        this.setDeltaMovement(Vec3.ZERO);
        this.playSound(this.getHitGroundSoundEvent(), 1.0f, 1.2f / (super.random.nextFloat() * 0.2f + 0.9f));
        this.setInGround(true);
        this.shakeTime = 7;
        this.setCritArrow(false);
        this.setPierceLevel((byte)0);
        this.setSoundEvent(SoundEvents.ARROW_HIT);
        this.resetPiercedEntities();
    }
    
    protected void hitBlockEnchantmentEffects(final ServerLevel level, final BlockHitResult hitResult, final ItemStack stack) {
        final Vec3 vec3 = hitResult.getBlockPos().clampLocationWithin(hitResult.getLocation());
        final Entity owner = this.getOwner();
        LivingEntity owner2;
        if (owner instanceof final LivingEntity livingEntity2) {
            final LivingEntity livingEntity = owner2 = livingEntity2;
        }
        else {
            owner2 = null;
        }
        EnchantmentHelper.onHitBlock(level, stack, owner2, this, null, vec3, level.getBlockState(hitResult.getBlockPos()), item -> this.firedFromWeapon = null);
    }
    
    @Override
    public ItemStack getWeaponItem() {
        return this.firedFromWeapon;
    }
    
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.ARROW_HIT;
    }
    
    public final SoundEvent getHitGroundSoundEvent() {
        return this.soundEvent;
    }
    
    protected void doPostHurtEffects(final LivingEntity target) {
    }
    
    protected EntityHitResult findHitEntity(final Vec3 startVec, final Vec3 endVec) {
        return ProjectileUtil.getEntityHitResult(this.level(), this, startVec, endVec, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0), this::canHitEntity);
    }
    
    protected Collection<EntityHitResult> findHitEntities(final Vec3 startVec, final Vec3 endVec) {
        return ProjectileUtil.getManyEntityHitResult(this.level(), this, startVec, endVec, this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0), this::canHitEntity, false);
    }
    
    @Override
    protected boolean canHitEntity(final Entity target) {
        if (target instanceof Player) {
            final Entity owner = this.getOwner();
            if (owner instanceof final Player player) {
                if (!player.canHarmPlayer((Player)target)) {
                    return false;
                }
            }
        }
        if (super.canHitEntity(target) && (this.piercingIgnoreEntityIds == null || !this.piercingIgnoreEntityIds.contains(target.getId()))) {
            return true;
        }
        return false;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putShort("life", (short)this.life);
        output.storeNullable("inBlockState", BlockState.CODEC, this.lastState);
        output.putByte("shake", (byte)this.shakeTime);
        output.putBoolean("inGround", this.isInGround());
        output.store("pickup", Pickup.LEGACY_CODEC, this.pickup);
        output.putDouble("damage", this.baseDamage);
        output.putBoolean("crit", this.isCritArrow());
        output.putByte("PierceLevel", this.getPierceLevel());
        output.store("SoundEvent", BuiltInRegistries.SOUND_EVENT.byNameCodec(), this.soundEvent);
        output.store("item", ItemStack.CODEC, this.pickupItemStack);
        output.storeNullable("weapon", ItemStack.CODEC, this.firedFromWeapon);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getShortOr("life", (short)0);
        this.lastState = input.read("inBlockState", BlockState.CODEC).orElse(null);
        this.shakeTime = (input.getByteOr("shake", (byte)0) & 0xFF);
        this.setInGround(input.getBooleanOr("inGround", false));
        this.baseDamage = input.getDoubleOr("damage", 2.0);
        this.pickup = input.read("pickup", Pickup.LEGACY_CODEC).orElse(Pickup.DISALLOWED);
        this.setCritArrow(input.getBooleanOr("crit", false));
        this.setPierceLevel(input.getByteOr("PierceLevel", (byte)0));
        this.soundEvent = input.read("SoundEvent", BuiltInRegistries.SOUND_EVENT.byNameCodec()).orElse(this.getDefaultHitGroundSoundEvent());
        this.setPickupItemStack(input.read("item", ItemStack.CODEC).orElse(this.getDefaultPickupItem()));
        this.firedFromWeapon = input.read("weapon", ItemStack.CODEC).orElse(null);
    }
    
    @Override
    public void setOwner(final Entity entity) {
        this.setOwner(entity, true);
    }
    
    public void setOwner(final Entity entity, final boolean resetPickup) {
        super.setOwner(entity);
        if (!resetPickup) {
            return;
        }
        int n = 0;
        Pickup pickup = null;
    Label_0099:
        while (true) {
            switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_30.invoke(entity, n)) {
                case 0: {
                    final Player player = (Player)entity;
                    if (this.pickup != Pickup.DISALLOWED) {
                        n = 1;
                        continue;
                    }
                    pickup = Pickup.ALLOWED;
                    break Label_0099;
                }
                case 1: {
                    final OminousItemSpawner ominousItemSpawner = (OminousItemSpawner)entity;
                    pickup = Pickup.DISALLOWED;
                    break Label_0099;
                }
                default: {
                    pickup = this.pickup;
                    break Label_0099;
                }
            }
        }
        this.pickup = pickup;
    }
    
    @Override
    public void playerTouch(final Player entity) {
        if (!this.level().isClientSide() && (this.isInGround() || this.isNoPhysics()) && this.shakeTime <= 0) {
            ItemStack itemstack = this.getPickupItem();
            if (this.pickup == Pickup.ALLOWED && !itemstack.isEmpty() && entity.getInventory().canHold(itemstack) > 0) {
                final ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), itemstack);
                final PlayerPickupArrowEvent event = new PlayerPickupArrowEvent((org.bukkit.entity.Player)entity.getBukkitEntity(), (org.bukkit.entity.Item)item.getBukkitEntity(), (org.bukkit.entity.AbstractArrow)this.getBukkitEntity());
                if (!event.callEvent()) {
                    return;
                }
                itemstack = item.getItem();
            }
            if ((this.pickup == Pickup.ALLOWED && entity.getInventory().add(itemstack)) || (this.pickup == Pickup.CREATIVE_ONLY && entity.getAbilities().instabuild)) {
                entity.take(this, 1);
                this.discard(EntityRemoveEvent.Cause.PICKUP);
            }
        }
    }
    
    protected boolean tryPickup(final Player player) {
        return switch (this.pickup.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> false;
            case 1 -> player.getInventory().add(this.getPickupItem());
            case 2 -> player.hasInfiniteMaterials();
        };
    }
    
    public ItemStack getPickupItem() {
        return this.pickupItemStack.copy();
    }
    
    protected abstract ItemStack getDefaultPickupItem();
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    public ItemStack getPickupItemStackOrigin() {
        return this.pickupItemStack;
    }
    
    public void setBaseDamage(final double baseDamage) {
        this.baseDamage = baseDamage;
    }
    
    @Override
    public boolean isAttackable() {
        return this.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE);
    }
    
    public void setCritArrow(final boolean critArrow) {
        this.setFlag(1, critArrow);
    }
    
    public void setPierceLevel(final byte pierceLevel) {
        super.entityData.set(AbstractArrow.PIERCE_LEVEL, pierceLevel);
    }
    
    private void setFlag(final int id, final boolean value) {
        final byte b = super.entityData.get(AbstractArrow.ID_FLAGS);
        if (value) {
            super.entityData.set(AbstractArrow.ID_FLAGS, (byte)(b | id));
        }
        else {
            super.entityData.set(AbstractArrow.ID_FLAGS, (byte)(b & ~id));
        }
    }
    
    public void setPickupItemStack(final ItemStack pickupItemStack) {
        if (!pickupItemStack.isEmpty()) {
            this.pickupItemStack = pickupItemStack;
        }
        else {
            this.pickupItemStack = this.getDefaultPickupItem();
        }
    }
    
    public boolean isCritArrow() {
        final byte b = super.entityData.get(AbstractArrow.ID_FLAGS);
        return (b & 0x1) != 0x0;
    }
    
    public byte getPierceLevel() {
        return super.entityData.get(AbstractArrow.PIERCE_LEVEL);
    }
    
    public void setBaseDamageFromMob(final float velocity) {
        this.setBaseDamage(velocity * 2.0f + super.random.triangle(this.level().getDifficulty().getId() * 0.11, 0.57425));
    }
    
    protected float getWaterInertia() {
        return 0.6f;
    }
    
    public void setNoPhysics(final boolean noPhysics) {
        this.setFlag(2, super.noPhysics = noPhysics);
    }
    
    public boolean isNoPhysics() {
        return this.level().isClientSide() ? ((super.entityData.get(AbstractArrow.ID_FLAGS) & 0x2) != 0x0) : super.noPhysics;
    }
    
    @Override
    public boolean isPickable() {
        return super.isPickable() && !this.isInGround();
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        return (slot == 0) ? SlotAccess.of(this::getPickupItemStackOrigin, this::setPickupItemStack) : super.getSlot(slot);
    }
    
    @Override
    protected boolean shouldBounceOnWorldBorder() {
        return true;
    }
    
    static {
        ID_FLAGS = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
        PIERCE_LEVEL = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
        IN_GROUND = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BOOLEAN);
    }
    
    public enum Pickup
    {
        DISALLOWED, 
        ALLOWED, 
        CREATIVE_ONLY;
        
        public static final Codec<Pickup> LEGACY_CODEC;
        
        public static Pickup byOrdinal(int ordinal) {
            if (ordinal < 0 || ordinal > values().length) {
                ordinal = 0;
            }
            return values()[ordinal];
        }
        
        static {
            LEGACY_CODEC = Codec.BYTE.xmap((Function<? super Object, ? extends Pickup>)Pickup::byOrdinal, pickup -> Byte.valueOf((byte)pickup.ordinal()));
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_30
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_30.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_30.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_30.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_30.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_30.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), Player.class, OminousItemSpawner.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_30.fence = 1;
                ProcyonInvokeDynamicHelper_30.handle = handle;
                ProcyonInvokeDynamicHelper_30.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_30.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
