// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.wither;

import java.util.EnumSet;
import com.google.common.collect.ImmutableList;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.Difficulty;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.Event;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.server.level.ServerBossEvent;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Monster;

public class WitherBoss extends Monster implements RangedAttackMob
{
    public static final EntityDataAccessor<Integer> DATA_TARGET_A;
    public static final EntityDataAccessor<Integer> DATA_TARGET_B;
    public static final EntityDataAccessor<Integer> DATA_TARGET_C;
    private static final List<EntityDataAccessor<Integer>> DATA_TARGETS;
    public static final EntityDataAccessor<Integer> DATA_ID_INV;
    private static final int INVULNERABLE_TICKS = 220;
    private static final int DEFAULT_INVULNERABLE_TICKS = 0;
    private final float[] xRotHeads;
    private final float[] yRotHeads;
    private final float[] xRotOHeads;
    private final float[] yRotOHeads;
    private final int[] nextHeadUpdate;
    private final int[] idleHeadUpdates;
    private int destroyBlocksTick;
    private boolean canPortal;
    public final ServerBossEvent bossEvent;
    private static final TargetingConditions.Selector LIVING_ENTITY_SELECTOR;
    private static final TargetingConditions TARGETING_CONDITIONS;
    
    public WitherBoss(final EntityType<? extends WitherBoss> type, final Level level) {
        super(type, level);
        this.xRotHeads = new float[2];
        this.yRotHeads = new float[2];
        this.xRotOHeads = new float[2];
        this.yRotOHeads = new float[2];
        this.nextHeadUpdate = new int[2];
        this.idleHeadUpdates = new int[2];
        this.canPortal = false;
        this.bossEvent = (ServerBossEvent)new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS).setDarkenScreen(true);
        super.moveControl = new FlyingMoveControl(this, 10, false);
        this.setHealth(this.getMaxHealth());
        super.xpReward = 50;
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        final FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        return flyingPathNavigation;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new WitherDoNothingGoal());
        super.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 20.0f));
        super.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        super.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, LivingEntity.class, 0, false, false, WitherBoss.LIVING_ENTITY_SELECTOR));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WitherBoss.DATA_TARGET_A, 0);
        builder.define(WitherBoss.DATA_TARGET_B, 0);
        builder.define(WitherBoss.DATA_TARGET_C, 0);
        builder.define(WitherBoss.DATA_ID_INV, 0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Invul", this.getInvulnerableTicks());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setInvulnerableTicks(input.getIntOr("Invul", 0));
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }
    
    @Override
    public void setCustomName(final Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }
    
    @Override
    public boolean shouldCheckForSuffocation() {
        return true;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.WITHER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }
    
    @Override
    public void aiStep() {
        Vec3 vec3 = this.getDeltaMovement().multiply(1.0, 0.6, 1.0);
        if (!this.level().isClientSide() && this.getAlternativeTarget(0) > 0) {
            final Entity entity = this.level().getEntity(this.getAlternativeTarget(0));
            if (entity != null) {
                double d = vec3.y;
                if (this.getY() < entity.getY() || (!this.isPowered() && this.getY() < entity.getY() + 5.0)) {
                    d = Math.max(0.0, d);
                    d += 0.3 - d * 0.6000000238418579;
                }
                vec3 = new Vec3(vec3.x, d, vec3.z);
                final Vec3 vec4 = new Vec3(entity.getX() - this.getX(), 0.0, entity.getZ() - this.getZ());
                if (vec4.horizontalDistanceSqr() > 9.0) {
                    final Vec3 vec5 = vec4.normalize();
                    vec3 = vec3.add(vec5.x * 0.3 - vec3.x * 0.6, 0.0, vec5.z * 0.3 - vec3.z * 0.6);
                }
            }
        }
        this.setDeltaMovement(vec3);
        if (vec3.horizontalDistanceSqr() > 0.05) {
            this.setYRot((float)Mth.atan2(vec3.z, vec3.x) * 57.295776f - 90.0f);
        }
        super.aiStep();
        for (int i = 0; i < 2; ++i) {
            this.yRotOHeads[i] = this.yRotHeads[i];
            this.xRotOHeads[i] = this.xRotHeads[i];
        }
        for (int i = 0; i < 2; ++i) {
            final int alternativeTarget = this.getAlternativeTarget(i + 1);
            Entity entity2 = null;
            if (alternativeTarget > 0) {
                entity2 = this.level().getEntity(alternativeTarget);
            }
            if (entity2 != null) {
                final double headX = this.getHeadX(i + 1);
                final double headY = this.getHeadY(i + 1);
                final double headZ = this.getHeadZ(i + 1);
                final double d2 = entity2.getX() - headX;
                final double d3 = entity2.getEyeY() - headY;
                final double d4 = entity2.getZ() - headZ;
                final double squareRoot = Math.sqrt(d2 * d2 + d4 * d4);
                final float f = (float)(Mth.atan2(d4, d2) * 180.0 / 3.1415927410125732) - 90.0f;
                final float f2 = (float)(-(Mth.atan2(d3, squareRoot) * 180.0 / 3.1415927410125732));
                this.xRotHeads[i] = this.rotlerp(this.xRotHeads[i], f2, 40.0f);
                this.yRotHeads[i] = this.rotlerp(this.yRotHeads[i], f, 10.0f);
            }
            else {
                this.yRotHeads[i] = this.rotlerp(this.yRotHeads[i], super.yBodyRot, 10.0f);
            }
        }
        final boolean isPowered = this.isPowered();
        for (int alternativeTargetx = 0; alternativeTargetx < 3; ++alternativeTargetx) {
            final double headX2 = this.getHeadX(alternativeTargetx);
            final double headY2 = this.getHeadY(alternativeTargetx);
            final double headZ2 = this.getHeadZ(alternativeTargetx);
            final float f3 = 0.3f * this.getScale();
            this.level().addParticle(ParticleTypes.SMOKE, headX2 + super.random.nextGaussian() * f3, headY2 + super.random.nextGaussian() * f3, headZ2 + super.random.nextGaussian() * f3, 0.0, 0.0, 0.0);
            if (isPowered && this.level().random.nextInt(4) == 0) {
                this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7f, 0.7f, 0.5f), headX2 + super.random.nextGaussian() * f3, headY2 + super.random.nextGaussian() * f3, headZ2 + super.random.nextGaussian() * f3, 0.0, 0.0, 0.0);
            }
        }
        if (this.getInvulnerableTicks() > 0) {
            final float f4 = 3.3f * this.getScale();
            for (int i2 = 0; i2 < 3; ++i2) {
                this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7f, 0.7f, 0.9f), this.getX() + super.random.nextGaussian(), this.getY() + super.random.nextFloat() * f4, this.getZ() + super.random.nextGaussian(), 0.0, 0.0, 0.0);
            }
        }
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        if (this.getInvulnerableTicks() > 0) {
            final int i = this.getInvulnerableTicks() - 1;
            this.bossEvent.setProgress(1.0f - i / 220.0f);
            if (i <= 0) {
                final ExplosionPrimeEvent event = new ExplosionPrimeEvent(this.getBukkitEntity(), 7.0f, false);
                level.getCraftServer().getPluginManager().callEvent(event);
                if (!event.isCancelled()) {
                    level.explode(this, this.getX(), this.getEyeY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB);
                }
                if (!this.isSilent()) {
                    final int viewDistance = level.getCraftServer().getViewDistance() * 16;
                    for (final ServerPlayer player : level.getPlayersForGlobalSoundGamerule()) {
                        final double deltaX = this.getX() - player.getX();
                        final double deltaZ = this.getZ() - player.getZ();
                        final double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                        final double soundRadiusSquared = level.getGlobalSoundRangeSquared(config -> config.witherSpawnSoundRadius);
                        if (!level.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) {
                            continue;
                        }
                        if (distanceSquared > Mth.square(viewDistance)) {
                            final double deltaLength = Math.sqrt(distanceSquared);
                            final double relativeX = player.getX() + deltaX / deltaLength * viewDistance;
                            final double relativeZ = player.getZ() + deltaZ / deltaLength * viewDistance;
                            player.connection.send(new ClientboundLevelEventPacket(1023, new BlockPos((int)relativeX, (int)this.getY(), (int)relativeZ), 0, true));
                        }
                        else {
                            player.connection.send(new ClientboundLevelEventPacket(1023, this.blockPosition(), 0, true));
                        }
                    }
                }
            }
            this.setInvulnerableTicks(i);
            if (super.tickCount % 10 == 0) {
                this.heal(10.0f, EntityRegainHealthEvent.RegainReason.WITHER_SPAWN);
            }
        }
        else {
            super.customServerAiStep(level);
            for (int ix = 1; ix < 3; ++ix) {
                if (super.tickCount >= this.nextHeadUpdate[ix - 1]) {
                    this.nextHeadUpdate[ix - 1] = super.tickCount + 10 + super.random.nextInt(10);
                    if ((level.getDifficulty() == Difficulty.NORMAL || level.getDifficulty() == Difficulty.HARD) && this.idleHeadUpdates[ix - 1]++ > 15) {
                        final float f = 10.0f;
                        final float f2 = 5.0f;
                        final double randomDouble = Mth.nextDouble(super.random, this.getX() - 10.0, this.getX() + 10.0);
                        final double randomDouble2 = Mth.nextDouble(super.random, this.getY() - 5.0, this.getY() + 5.0);
                        final double randomDouble3 = Mth.nextDouble(super.random, this.getZ() - 10.0, this.getZ() + 10.0);
                        this.performRangedAttack(ix + 1, randomDouble, randomDouble2, randomDouble3, true);
                        this.idleHeadUpdates[ix - 1] = 0;
                    }
                    final int alternativeTarget = this.getAlternativeTarget(ix);
                    if (alternativeTarget > 0) {
                        final LivingEntity livingEntity = (LivingEntity)level.getEntity(alternativeTarget);
                        if (livingEntity != null && this.canAttack(livingEntity) && this.distanceToSqr(livingEntity) <= 900.0 && this.hasLineOfSight(livingEntity)) {
                            this.performRangedAttack(ix + 1, livingEntity);
                            this.nextHeadUpdate[ix - 1] = super.tickCount + 40 + super.random.nextInt(20);
                            this.idleHeadUpdates[ix - 1] = 0;
                        }
                        else {
                            this.setAlternativeTarget(ix, 0);
                        }
                    }
                    else {
                        final List<LivingEntity> nearbyEntities = level.getNearbyEntities(LivingEntity.class, WitherBoss.TARGETING_CONDITIONS, this, this.getBoundingBox().inflate(20.0, 8.0, 20.0));
                        if (!nearbyEntities.isEmpty()) {
                            final LivingEntity livingEntity2 = nearbyEntities.get(super.random.nextInt(nearbyEntities.size()));
                            if (!CraftEventFactory.callEntityTargetLivingEvent(this, livingEntity2, EntityTargetEvent.TargetReason.CLOSEST_ENTITY).isCancelled()) {
                                this.setAlternativeTarget(ix, livingEntity2.getId());
                            }
                        }
                    }
                }
            }
            if (this.getTarget() != null) {
                this.setAlternativeTarget(0, this.getTarget().getId());
            }
            else {
                this.setAlternativeTarget(0, 0);
            }
            if (this.destroyBlocksTick > 0) {
                --this.destroyBlocksTick;
                if (this.destroyBlocksTick == 0 && level.getGameRules().get(GameRules.MOB_GRIEFING)) {
                    boolean flag = false;
                    final int alternativeTarget = Mth.floor(this.getBbWidth() / 2.0f + 1.0f);
                    final int floor = Mth.floor(this.getBbHeight());
                    for (final BlockPos blockPos : BlockPos.betweenClosed(this.getBlockX() - alternativeTarget, this.getBlockY(), this.getBlockZ() - alternativeTarget, this.getBlockX() + alternativeTarget, this.getBlockY() + floor, this.getBlockZ() + alternativeTarget)) {
                        final BlockState blockState = level.getBlockState(blockPos);
                        if (canDestroy(blockState)) {
                            if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, blockState.getFluidState().createLegacyBlock())) {
                                continue;
                            }
                            flag = (level.destroyBlock(blockPos, true, this) || flag);
                        }
                    }
                    if (flag) {
                        level.levelEvent(null, 1022, this.blockPosition(), 0);
                    }
                }
            }
            if (super.tickCount % 20 == 0) {
                this.heal(1.0f, EntityRegainHealthEvent.RegainReason.REGEN);
            }
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        }
    }
    
    public static boolean canDestroy(final BlockState state) {
        return !state.isAir() && !state.is(BlockTags.WITHER_IMMUNE);
    }
    
    public void makeInvulnerable() {
        this.setInvulnerableTicks(220);
        this.bossEvent.setProgress(0.0f);
        this.setHealth(this.getMaxHealth() / 3.0f);
    }
    
    @Override
    public void makeStuckInBlock(final BlockState state, final Vec3 motionMultiplier) {
    }
    
    @Override
    public void startSeenByPlayer(final ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }
    
    @Override
    public void stopSeenByPlayer(final ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }
    
    private double getHeadX(final int head) {
        if (head <= 0) {
            return this.getX();
        }
        final float f = (super.yBodyRot + 180 * (head - 1)) * 0.017453292f;
        final float cos = Mth.cos(f);
        return this.getX() + cos * 1.3 * this.getScale();
    }
    
    private double getHeadY(final int head) {
        final float f = (head <= 0) ? 3.0f : 2.2f;
        return this.getY() + f * this.getScale();
    }
    
    private double getHeadZ(final int head) {
        if (head <= 0) {
            return this.getZ();
        }
        final float f = (super.yBodyRot + 180 * (head - 1)) * 0.017453292f;
        final float sin = Mth.sin(f);
        return this.getZ() + sin * 1.3 * this.getScale();
    }
    
    private float rotlerp(final float angle, final float targetAngle, final float max) {
        float f = Mth.wrapDegrees(targetAngle - angle);
        if (f > max) {
            f = max;
        }
        if (f < -max) {
            f = -max;
        }
        return angle + f;
    }
    
    private void performRangedAttack(final int head, final LivingEntity target) {
        this.performRangedAttack(head, target.getX(), target.getY() + target.getEyeHeight() * 0.5, target.getZ(), head == 0 && super.random.nextFloat() < 0.001f);
    }
    
    private void performRangedAttack(final int head, final double x, final double y, final double z, final boolean isDangerous) {
        if (!this.isSilent()) {
            this.level().levelEvent(null, 1024, this.blockPosition(), 0);
        }
        final double headX = this.getHeadX(head);
        final double headY = this.getHeadY(head);
        final double headZ = this.getHeadZ(head);
        final double d = x - headX;
        final double d2 = y - headY;
        final double d3 = z - headZ;
        final Vec3 vec3 = new Vec3(d, d2, d3);
        final WitherSkull witherSkull = new WitherSkull(this.level(), this, vec3.normalize());
        witherSkull.setOwner(this);
        if (isDangerous) {
            witherSkull.setDangerous(true);
        }
        witherSkull.setPos(headX, headY, headZ);
        this.level().addFreshEntity(witherSkull);
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        this.performRangedAttack(0, target);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        if (damageSource.is(DamageTypeTags.WITHER_IMMUNE_TO) || damageSource.getEntity() instanceof WitherBoss) {
            return false;
        }
        if (this.getInvulnerableTicks() > 0 && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (this.isPowered()) {
            final Entity directEntity = damageSource.getDirectEntity();
            if (directEntity instanceof AbstractArrow || directEntity instanceof WindCharge) {
                return false;
            }
        }
        final Entity directEntity = damageSource.getEntity();
        if (directEntity != null && directEntity.getType().is(EntityTypeTags.WITHER_FRIENDS)) {
            return false;
        }
        if (this.destroyBlocksTick <= 0) {
            this.destroyBlocksTick = 20;
        }
        for (int i = 0; i < this.idleHeadUpdates.length; ++i) {
            this.idleHeadUpdates[i] += 3;
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    protected void dropCustomDeathLoot(final ServerLevel level, final DamageSource damageSource, final boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        final ItemEntity itemEntity = this.spawnAtLocation(level, new ItemStack(Items.NETHER_STAR), Vec3.ZERO, ItemEntity::setExtendedLifetime);
        if (itemEntity != null) {
            itemEntity.setExtendedLifetime();
        }
    }
    
    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else {
            super.noActionTime = 0;
        }
    }
    
    @Override
    public boolean addEffect(final MobEffectInstance effectInstance, final Entity entity) {
        return false;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.MOVEMENT_SPEED, 0.6000000238418579).add(Attributes.FLYING_SPEED, 0.6000000238418579).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.ARMOR, 4.0);
    }
    
    public float[] getHeadYRots() {
        return this.yRotHeads;
    }
    
    public float[] getHeadXRots() {
        return this.xRotHeads;
    }
    
    public int getInvulnerableTicks() {
        return super.entityData.get(WitherBoss.DATA_ID_INV);
    }
    
    public void setInvulnerableTicks(final int invulnerableTicks) {
        super.entityData.set(WitherBoss.DATA_ID_INV, invulnerableTicks);
    }
    
    public int getAlternativeTarget(final int head) {
        return super.entityData.get(WitherBoss.DATA_TARGETS.get(head));
    }
    
    public void setAlternativeTarget(final int targetOffset, final int newId) {
        super.entityData.set(WitherBoss.DATA_TARGETS.get(targetOffset), newId);
    }
    
    public boolean isPowered() {
        return this.getHealth() <= this.getMaxHealth() / 2.0f;
    }
    
    @Override
    protected boolean canRide(final Entity entity) {
        return false;
    }
    
    @Override
    public boolean canUsePortal(final boolean allowPassengers) {
        return this.canPortal;
    }
    
    public void setCanTravelThroughPortals(final boolean canPortal) {
        this.canPortal = canPortal;
    }
    
    @Override
    public boolean canBeAffected(final MobEffectInstance effectInstance) {
        return (!effectInstance.is(MobEffects.WITHER) || !this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.wither) && super.canBeAffected(effectInstance);
    }
    
    static {
        DATA_TARGET_A = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        DATA_TARGET_B = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        DATA_TARGET_C = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        DATA_TARGETS = ImmutableList.of(WitherBoss.DATA_TARGET_A, WitherBoss.DATA_TARGET_B, WitherBoss.DATA_TARGET_C);
        DATA_ID_INV = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
        LIVING_ENTITY_SELECTOR = ((entity, level) -> !entity.getType().is(EntityTypeTags.WITHER_FRIENDS) && entity.attackable());
        TARGETING_CONDITIONS = TargetingConditions.forCombat().range(20.0).selector(WitherBoss.LIVING_ENTITY_SELECTOR);
    }
    
    class WitherDoNothingGoal extends Goal
    {
        public WitherDoNothingGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            return WitherBoss.this.getInvulnerableTicks() > 0;
        }
    }
}
