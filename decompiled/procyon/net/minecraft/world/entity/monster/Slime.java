// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent;
import net.minecraft.world.effect.MobEffects;
import com.destroystokyo.paper.event.entity.SlimeWanderEvent;
import com.destroystokyo.paper.event.entity.SlimeSwimEvent;
import net.minecraft.world.entity.ai.control.MoveControl;
import com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent;
import java.util.EnumSet;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.scores.PlayerTeam;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ConversionType;
import net.minecraft.world.entity.LivingEntity;
import java.util.ArrayList;
import org.bukkit.event.entity.SlimeSplitEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Mob;

public class Slime extends Mob implements Enemy
{
    public static final EntityDataAccessor<Integer> ID_SIZE;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 127;
    public static final int MAX_NATURAL_SIZE = 4;
    private static final boolean DEFAULT_WAS_ON_GROUND = false;
    public float targetSquish;
    public float squish;
    public float oSquish;
    private boolean wasOnGround;
    private boolean canWander;
    
    public Slime(final EntityType<? extends Slime> type, final Level level) {
        super(type, level);
        this.wasOnGround = false;
        this.canWander = true;
        this.fixupDimensions();
        super.moveControl = new SlimeMoveControl(this);
        super.ticksToSkip = 2;
    }
    
    @Override
    public void aiStep() {
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new SlimeFloatGoal(this));
        super.goalSelector.addGoal(2, new SlimeAttackGoal(this));
        super.goalSelector.addGoal(3, new SlimeRandomDirectionGoal(this));
        super.goalSelector.addGoal(5, new SlimeKeepOnJumpingGoal(this));
        super.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Object>(this, Player.class, 10, true, false, (entity, level) -> Math.abs(entity.getY() - this.getY()) <= 4.0));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, true));
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Slime.ID_SIZE, 1);
    }
    
    @VisibleForTesting
    public void setSize(final int size, final boolean resetHealth) {
        final int i = Mth.clamp(size, 1, 127);
        super.entityData.set(Slime.ID_SIZE, i);
        this.reapplyPosition();
        this.refreshDimensions();
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(i * i);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2f + 0.1f * i);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(i);
        if (resetHealth) {
            this.setHealth(this.getMaxHealth());
        }
        super.xpReward = i;
    }
    
    public int getSize() {
        return super.entityData.get(Slime.ID_SIZE);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Size", this.getSize() - 1);
        output.putBoolean("wasOnGround", this.wasOnGround);
        output.putBoolean("Paper.canWander", this.canWander);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setSize(input.getIntOr("Size", 0) + 1, false);
        super.readAdditionalSaveData(input);
        this.wasOnGround = input.getBooleanOr("wasOnGround", false);
        this.canWander = input.getBooleanOr("Paper.canWander", true);
    }
    
    public boolean isTiny() {
        return this.getSize() <= 1;
    }
    
    protected ParticleOptions getParticleType() {
        return ParticleTypes.ITEM_SLIME;
    }
    
    @Override
    public void tick() {
        this.oSquish = this.squish;
        this.squish += (this.targetSquish - this.squish) * 0.5f;
        super.tick();
        if (this.onGround() && !this.wasOnGround) {
            final float f = this.getDimensions(this.getPose()).width() * 2.0f;
            final float f2 = f / 2.0f;
            for (int i = 0; i < f * 16.0f; ++i) {
                final float f3 = super.random.nextFloat() * 6.2831855f;
                final float f4 = super.random.nextFloat() * 0.5f + 0.5f;
                final float f5 = Mth.sin(f3) * f2 * f4;
                final float f6 = Mth.cos(f3) * f2 * f4;
                this.level().addParticle(this.getParticleType(), this.getX() + f5, this.getY(), this.getZ() + f6, 0.0, 0.0, 0.0);
            }
            this.playSound(this.getSquishSound(), this.getSoundVolume(), ((super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f) / 0.8f);
            this.targetSquish = -0.5f;
        }
        else if (!this.onGround() && this.wasOnGround) {
            this.targetSquish = 1.0f;
        }
        this.wasOnGround = this.onGround();
        this.decreaseSquish();
    }
    
    protected void decreaseSquish() {
        this.targetSquish *= 0.6f;
    }
    
    protected int getJumpDelay() {
        return super.random.nextInt(20) + 10;
    }
    
    @Override
    public void refreshDimensions() {
        final double x = this.getX();
        final double y = this.getY();
        final double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Slime.ID_SIZE.equals(key)) {
            this.refreshDimensions();
            this.setYRot(super.yHeadRot);
            super.yBodyRot = super.yHeadRot;
            if (this.isInWater() && super.random.nextInt(20) == 0) {
                this.doWaterSplashEffect();
            }
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public EntityType<? extends Slime> getType() {
        return (EntityType<? extends Slime>)super.getType();
    }
    
    @Override
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause eventCause) {
        final int size = this.getSize();
        if (!this.level().isClientSide() && size > 1 && this.isDeadOrDying()) {
            final float width = this.getDimensions(this.getPose()).width();
            final float f = width / 2.0f;
            final int i = size / 2;
            int i2 = 2 + super.random.nextInt(3);
            final PlayerTeam team = this.getTeam();
            final SlimeSplitEvent event = new SlimeSplitEvent((org.bukkit.entity.Slime)this.getBukkitEntity(), i2);
            if (!event.callEvent() || event.getCount() <= 0) {
                super.remove(reason, eventCause);
                return;
            }
            i2 = event.getCount();
            final List<LivingEntity> slimes = new ArrayList<LivingEntity>(i2);
            for (int i3 = 0; i3 < i2; ++i3) {
                final float f2 = (i3 % 2 - 0.5f) * f;
                final float f3 = (i3 / 2 - 0.5f) * f;
                final Slime converted = this.convertTo((EntityType<Slime>)this.getType(), new ConversionParams(ConversionType.SPLIT_ON_DEATH, false, false, team), EntitySpawnReason.TRIGGERED, mob -> {
                    mob.setSize(i, true);
                    mob.snapTo(this.getX() + f1, this.getY() + 0.5, this.getZ() + f2, super.random.nextFloat() * 360.0f, 0.0f);
                    return;
                }, null, null);
                if (converted != null) {
                    slimes.add(converted);
                }
            }
            if (!slimes.isEmpty() && CraftEventFactory.callEntityTransformEvent(this, slimes, EntityTransformEvent.TransformReason.SPLIT).isCancelled()) {
                super.remove(reason, eventCause);
                return;
            }
            for (final LivingEntity living : slimes) {
                this.level().addFreshEntity(living, CreatureSpawnEvent.SpawnReason.SLIME_SPLIT);
            }
        }
        super.remove(reason, eventCause);
    }
    
    @Override
    public void push(final Entity entity) {
        super.push(entity);
        if (entity instanceof IronGolem && this.isDealsDamage()) {
            this.dealDamage((LivingEntity)entity);
        }
    }
    
    @Override
    public void playerTouch(final Player entity) {
        if (this.isDealsDamage()) {
            this.dealDamage(entity);
        }
    }
    
    protected void dealDamage(final LivingEntity livingEntity) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive() && this.isWithinMeleeAttackRange(livingEntity) && this.hasLineOfSight(livingEntity)) {
                final DamageSource damageSource = this.damageSources().mobAttack(this);
                if (livingEntity.hurtServer(serverLevel, damageSource, this.getAttackDamage())) {
                    this.playSound(SoundEvents.SLIME_ATTACK, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
                    EnchantmentHelper.doPostAttackEffects(serverLevel, livingEntity, damageSource);
                }
            }
        }
    }
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        return new Vec3(0.0, dimensions.height() - 0.015625 * this.getSize() * partialTick, 0.0);
    }
    
    protected boolean isDealsDamage() {
        return !this.isTiny() && this.isEffectiveAi();
    }
    
    protected float getAttackDamage() {
        return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isTiny() ? SoundEvents.SLIME_HURT_SMALL : SoundEvents.SLIME_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isTiny() ? SoundEvents.SLIME_DEATH_SMALL : SoundEvents.SLIME_DEATH;
    }
    
    protected SoundEvent getSquishSound() {
        return this.isTiny() ? SoundEvents.SLIME_SQUISH_SMALL : SoundEvents.SLIME_SQUISH;
    }
    
    public static boolean checkSlimeSpawnRules(final EntityType<Slime> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            if (EntitySpawnReason.isSpawner(spawnReason)) {
                return Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, random);
            }
            final double maxHeightSwamp = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.maximum;
            final double minHeightSwamp = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.surfaceBiome.minimum;
            if (level.getBiome(pos).is(BiomeTags.ALLOWS_SURFACE_SLIME_SPAWNS) && pos.getY() > minHeightSwamp && pos.getY() < maxHeightSwamp) {
                final float value = level.environmentAttributes().getValue(EnvironmentAttributes.SURFACE_SLIME_SPAWN_CHANCE, pos);
                if (random.nextFloat() < value && level.getMaxLocalRawBrightness(pos) <= random.nextInt(8)) {
                    return Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, random);
                }
            }
            if (!(level instanceof WorldGenLevel)) {
                return false;
            }
            final ChunkPos chunkPos = new ChunkPos(pos);
            final boolean isSlimeChunk = UniverseConfig.useSecureSeedLogic ? level.getChunk(chunkPos.x, chunkPos.z).isSlimeChunk() : (WorldgenRandom.seedSlimeChunk(chunkPos.x, chunkPos.z, ((WorldGenLevel)level).getSeed(), level.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0);
            final boolean flag = level.getMinecraftWorld().paperConfig().entities.spawning.allChunksAreSlimeChunks || isSlimeChunk;
            final double maxHeightSlimeChunk = level.getMinecraftWorld().paperConfig().entities.spawning.slimeSpawnHeight.slimeChunk.maximum;
            if (random.nextInt(10) == 0 && flag && pos.getY() < maxHeightSlimeChunk) {
                return Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, random);
            }
        }
        return false;
    }
    
    @Override
    public float getSoundVolume() {
        return 0.4f * this.getSize();
    }
    
    @Override
    public int getMaxHeadXRot() {
        return 0;
    }
    
    protected boolean doPlayJumpSound() {
        return this.getSize() > 0;
    }
    
    @Override
    public void jumpFromGround() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(deltaMovement.x, this.getJumpPower(), deltaMovement.z);
        super.needsSync = true;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        int randomInt = random.nextInt(3);
        if (randomInt < 2 && random.nextFloat() < 0.5f * difficulty.getSpecialMultiplier()) {
            ++randomInt;
        }
        final int i = 1 << randomInt;
        this.setSize(i, true);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    float getSoundPitch() {
        final float f = this.isTiny() ? 1.4f : 0.8f;
        return ((super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f) * f;
    }
    
    protected SoundEvent getJumpSound() {
        return this.isTiny() ? SoundEvents.SLIME_JUMP_SMALL : SoundEvents.SLIME_JUMP;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return super.getDefaultDimensions(pose).scale((float)this.getSize());
    }
    
    public boolean canWander() {
        return this.canWander;
    }
    
    public void setWander(final boolean canWander) {
        this.canWander = canWander;
    }
    
    static {
        ID_SIZE = SynchedEntityData.defineId(Slime.class, EntityDataSerializers.INT);
    }
    
    static class SlimeAttackGoal extends Goal
    {
        private final Slime slime;
        private int growTiredTimer;
        
        public SlimeAttackGoal(final Slime slime) {
            this.slime = slime;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            final LivingEntity target = this.slime.getTarget();
            return target != null && target.isAlive() && this.slime.canAttack(target) && this.slime.getMoveControl() instanceof SlimeMoveControl && this.slime.canWander && new SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime)this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity)target.getBukkitEntity()).callEvent();
        }
        
        @Override
        public void start() {
            this.growTiredTimer = Goal.reducedTickDelay(300);
            super.start();
        }
        
        @Override
        public boolean canContinueToUse() {
            final LivingEntity target = this.slime.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (!this.slime.canAttack(target)) {
                return false;
            }
            final int growTiredTimer = this.growTiredTimer - 1;
            this.growTiredTimer = growTiredTimer;
            return growTiredTimer > 0 && this.slime.canWander && new SlimeTargetLivingEntityEvent((org.bukkit.entity.Slime)this.slime.getBukkitEntity(), (org.bukkit.entity.LivingEntity)target.getBukkitEntity()).callEvent();
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = this.slime.getTarget();
            if (target != null) {
                this.slime.lookAt(target, 10.0f, 10.0f);
            }
            final MoveControl moveControl = this.slime.getMoveControl();
            if (moveControl instanceof final SlimeMoveControl slimeMoveControl) {
                slimeMoveControl.setDirection(this.slime.getYRot(), this.slime.isDealsDamage());
            }
        }
        
        @Override
        public void stop() {
            this.growTiredTimer = 0;
            this.slime.setTarget(null);
        }
    }
    
    static class SlimeFloatGoal extends Goal
    {
        private final Slime slime;
        
        public SlimeFloatGoal(final Slime slime) {
            this.slime = slime;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
            slime.getNavigation().setCanFloat(true);
        }
        
        @Override
        public boolean canUse() {
            return (this.slime.isInWater() || this.slime.isInLava()) && this.slime.getMoveControl() instanceof SlimeMoveControl && this.slime.canWander && new SlimeSwimEvent((org.bukkit.entity.Slime)this.slime.getBukkitEntity()).callEvent();
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            if (this.slime.getRandom().nextFloat() < 0.8f) {
                this.slime.getJumpControl().jump();
            }
            final MoveControl moveControl = this.slime.getMoveControl();
            if (moveControl instanceof final SlimeMoveControl slimeMoveControl) {
                slimeMoveControl.setWantedMovement(1.2);
            }
        }
    }
    
    static class SlimeKeepOnJumpingGoal extends Goal
    {
        private final Slime slime;
        
        public SlimeKeepOnJumpingGoal(final Slime slime) {
            this.slime = slime;
            this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            return !this.slime.isPassenger() && this.slime.canWander && new SlimeWanderEvent((org.bukkit.entity.Slime)this.slime.getBukkitEntity()).callEvent();
        }
        
        @Override
        public void tick() {
            final MoveControl moveControl = this.slime.getMoveControl();
            if (moveControl instanceof final SlimeMoveControl slimeMoveControl) {
                slimeMoveControl.setWantedMovement(1.0);
            }
        }
    }
    
    static class SlimeMoveControl extends MoveControl
    {
        private float yRot;
        private int jumpDelay;
        private final Slime slime;
        private boolean isAggressive;
        
        public SlimeMoveControl(final Slime mob) {
            super(mob);
            this.slime = mob;
            this.yRot = 180.0f * mob.getYRot() / 3.1415927f;
        }
        
        public void setDirection(final float yRot, final boolean aggressive) {
            this.yRot = yRot;
            this.isAggressive = aggressive;
        }
        
        public void setWantedMovement(final double speedModifier) {
            super.speedModifier = speedModifier;
            super.operation = Operation.MOVE_TO;
        }
        
        @Override
        public void tick() {
            super.mob.setYRot(this.rotlerp(super.mob.getYRot(), this.yRot, 90.0f));
            super.mob.yHeadRot = super.mob.getYRot();
            super.mob.yBodyRot = super.mob.getYRot();
            if (super.operation != Operation.MOVE_TO) {
                super.mob.setZza(0.0f);
            }
            else {
                super.operation = Operation.WAIT;
                if (super.mob.onGround()) {
                    super.mob.setSpeed((float)(super.speedModifier * super.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                    if (this.jumpDelay-- <= 0) {
                        this.jumpDelay = this.slime.getJumpDelay();
                        if (this.isAggressive) {
                            this.jumpDelay /= 3;
                        }
                        this.slime.getJumpControl().jump();
                        if (this.slime.doPlayJumpSound()) {
                            this.slime.playSound(this.slime.getJumpSound(), this.slime.getSoundVolume(), this.slime.getSoundPitch());
                        }
                    }
                    else {
                        this.slime.xxa = 0.0f;
                        this.slime.zza = 0.0f;
                        super.mob.setSpeed(0.0f);
                    }
                }
                else {
                    super.mob.setSpeed((float)(super.speedModifier * super.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                }
            }
        }
    }
    
    static class SlimeRandomDirectionGoal extends Goal
    {
        private final Slime slime;
        private float chosenDegrees;
        private int nextRandomizeTime;
        
        public SlimeRandomDirectionGoal(final Slime slime) {
            this.slime = slime;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            return this.slime.getTarget() == null && this.slime.canWander && (this.slime.onGround() || this.slime.isInWater() || this.slime.isInLava() || this.slime.hasEffect(MobEffects.LEVITATION)) && this.slime.getMoveControl() instanceof SlimeMoveControl;
        }
        
        @Override
        public void tick() {
            final int nextRandomizeTime = this.nextRandomizeTime - 1;
            this.nextRandomizeTime = nextRandomizeTime;
            if (nextRandomizeTime <= 0) {
                this.nextRandomizeTime = this.adjustedTickDelay(40 + this.slime.getRandom().nextInt(60));
                this.chosenDegrees = (float)this.slime.getRandom().nextInt(360);
                final SlimeChangeDirectionEvent event = new SlimeChangeDirectionEvent((org.bukkit.entity.Slime)this.slime.getBukkitEntity(), this.chosenDegrees);
                if (!this.slime.canWander || !event.callEvent()) {
                    return;
                }
                this.chosenDegrees = event.getNewYaw();
            }
            final MoveControl moveControl = this.slime.getMoveControl();
            if (moveControl instanceof final SlimeMoveControl slimeMoveControl) {
                slimeMoveControl.setDirection(this.chosenDegrees, false);
            }
        }
    }
}
