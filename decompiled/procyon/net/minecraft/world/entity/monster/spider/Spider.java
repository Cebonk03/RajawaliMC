// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.spider;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Entity;
import io.papermc.paper.FeatureHooks;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.Monster;

public class Spider extends Monster
{
    public static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    private static final float SPIDER_SPECIAL_EFFECT_CHANCE = 0.1f;
    
    public Spider(final EntityType<? extends Spider> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(2, new AvoidEntityGoal<Object>(this, Armadillo.class, 6.0f, 1.0, 1.2, livingEntity -> !((Armadillo)livingEntity).isScared()));
        super.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4f));
        super.goalSelector.addGoal(4, new SpiderAttackGoal(this));
        super.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        super.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new SpiderTargetGoal<Object>(this, Player.class));
        super.targetSelector.addGoal(3, new SpiderTargetGoal<Object>(this, IronGolem.class));
    }
    
    @Override
    public void aiStep() {
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new WallClimberNavigation(this, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Spider.DATA_FLAGS_ID, (Byte)0);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.setClimbing(super.horizontalCollision && (this.level().paperConfig().entities.behavior.allowSpiderWorldBorderClimbing || !FeatureHooks.isSpiderCollidingWithWorldBorder(this) || !this.level().getWorldBorder().isInsideCloseToBorder(this, this.getBoundingBox())));
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SPIDER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }
    
    @Override
    public void makeStuckInBlock(final BlockState state, final Vec3 motionMultiplier) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, motionMultiplier);
        }
    }
    
    @Override
    public boolean canBeAffected(final MobEffectInstance effectInstance) {
        return (!effectInstance.is(MobEffects.POISON) || !this.level().paperConfig().entities.mobEffects.spidersImmuneToPoisonEffect) && super.canBeAffected(effectInstance);
    }
    
    public boolean isClimbing() {
        return (super.entityData.get(Spider.DATA_FLAGS_ID) & 0x1) != 0x0;
    }
    
    public void setClimbing(final boolean climbing) {
        byte b = super.entityData.get(Spider.DATA_FLAGS_ID);
        if (climbing) {
            b |= 0x1;
        }
        else {
            b &= 0xFFFFFFFE;
        }
        super.entityData.set(Spider.DATA_FLAGS_ID, b);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        spawnGroupData = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        final RandomSource random = level.getRandom();
        if (random.nextInt(100) == 0) {
            final Skeleton skeleton = EntityType.SKELETON.create(this.level(), EntitySpawnReason.JOCKEY);
            if (skeleton != null) {
                skeleton.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
                skeleton.finalizeSpawn(level, difficulty, spawnReason, null);
                skeleton.startRiding(this, false, false);
            }
        }
        if (spawnGroupData == null) {
            spawnGroupData = new SpiderEffectsGroupData();
            if (level.getDifficulty() == Difficulty.HARD && random.nextFloat() < 0.1f * difficulty.getSpecialMultiplier()) {
                ((SpiderEffectsGroupData)spawnGroupData).setRandomEffect(random);
            }
        }
        if (spawnGroupData instanceof final SpiderEffectsGroupData spiderEffectsGroupData) {
            final Holder<MobEffect> holder = spiderEffectsGroupData.effect;
            if (holder != null) {
                this.addEffect(new MobEffectInstance(holder, -1), null, EntityPotionEffectEvent.Cause.SPIDER_SPAWN, level instanceof ServerLevel);
            }
        }
        return spawnGroupData;
    }
    
    @Override
    public Vec3 getVehicleAttachmentPoint(final Entity entity) {
        return (entity.getBbWidth() <= this.getBbWidth()) ? new Vec3(0.0, 0.3125 * this.getScale(), 0.0) : super.getVehicleAttachmentPoint(entity);
    }
    
    static {
        DATA_FLAGS_ID = SynchedEntityData.defineId(Spider.class, EntityDataSerializers.BYTE);
    }
    
    static class SpiderAttackGoal extends MeleeAttackGoal
    {
        public SpiderAttackGoal(final Spider spider) {
            super(spider, 1.0, true);
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && !super.mob.isVehicle();
        }
        
        @Override
        public boolean canContinueToUse() {
            final float lightLevelDependentMagicValue = super.mob.getLightLevelDependentMagicValue();
            if (lightLevelDependentMagicValue >= 0.5f && super.mob.getRandom().nextInt(100) == 0) {
                super.mob.setTarget(null);
                return false;
            }
            return super.canContinueToUse();
        }
    }
    
    public static class SpiderEffectsGroupData implements SpawnGroupData
    {
        public Holder<MobEffect> effect;
        
        public void setRandomEffect(final RandomSource random) {
            final int randomInt = random.nextInt(5);
            if (randomInt <= 1) {
                this.effect = MobEffects.SPEED;
            }
            else if (randomInt <= 2) {
                this.effect = MobEffects.STRENGTH;
            }
            else if (randomInt <= 3) {
                this.effect = MobEffects.REGENERATION;
            }
            else if (randomInt <= 4) {
                this.effect = MobEffects.INVISIBILITY;
            }
        }
    }
    
    static class SpiderTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T>
    {
        public SpiderTargetGoal(final Spider spider, final Class<T> entityTypeToTarget) {
            super(spider, entityTypeToTarget, true);
        }
        
        @Override
        public boolean canUse() {
            final float lightLevelDependentMagicValue = super.mob.getLightLevelDependentMagicValue();
            return lightLevelDependentMagicValue < 0.5f && super.canUse();
        }
    }
}
