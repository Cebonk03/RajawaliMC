// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.golem;

import net.minecraft.util.TimeUtil;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.DefendVillageTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.GolemRandomStrollInVillageGoal;
import net.minecraft.world.entity.ai.goal.MoveBackToVillageGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.NeutralMob;

public class IronGolem extends AbstractGolem implements NeutralMob
{
    public static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    private static final int IRON_INGOT_HEAL_AMOUNT = 25;
    private static final boolean DEFAULT_PLAYER_CREATED = false;
    private int attackAnimationTick;
    private int offerFlowerTick;
    private static final UniformInt PERSISTENT_ANGER_TIME;
    private long persistentAngerEndTime;
    private EntityReference<LivingEntity> persistentAngerTarget;
    
    public IronGolem(final EntityType<? extends IronGolem> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        super.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 0.9, 32.0f));
        super.goalSelector.addGoal(2, new MoveBackToVillageGoal(this, 0.6, false));
        super.goalSelector.addGoal(4, new GolemRandomStrollInVillageGoal(this, 0.6));
        super.goalSelector.addGoal(5, new OfferFlowerGoal(this));
        super.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new DefendVillageTargetGoal(this));
        super.targetSelector.addGoal(2, new HurtByTargetGoal(this, (Class<?>[])new Class[0]));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, Player.class, 10, true, false, this::isAngryAt));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, Mob.class, 5, false, false, (entity, level) -> entity instanceof Enemy && !(entity instanceof Creeper)));
        super.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<Object>(this, false));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IronGolem.DATA_FLAGS_ID, (Byte)0);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    @Override
    protected int decreaseAirSupply(final int air) {
        return air;
    }
    
    @Override
    protected void doPush(final Entity entity) {
        if (entity instanceof Enemy && !(entity instanceof Creeper) && this.getRandom().nextInt(20) == 0) {
            this.setTarget((LivingEntity)entity, EntityTargetEvent.TargetReason.COLLISION);
        }
        super.doPush(entity);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.attackAnimationTick > 0) {
            --this.attackAnimationTick;
        }
        if (this.offerFlowerTick > 0) {
            --this.offerFlowerTick;
        }
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel)this.level(), true);
        }
    }
    
    @Override
    public boolean canSpawnSprintParticle() {
        return this.getDeltaMovement().horizontalDistanceSqr() > 2.500000277905201E-7 && super.random.nextInt(5) == 0;
    }
    
    @Override
    public boolean canAttackType(final EntityType<?> type) {
        return (!this.isPlayerCreated() || type != EntityType.PLAYER) && type != EntityType.CREEPER && super.canAttackType(type);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("PlayerCreated", this.isPlayerCreated());
        this.addPersistentAngerSaveData(output);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setPlayerCreated(input.getBooleanOr("PlayerCreated", false));
        this.readPersistentAngerSaveData(this.level(), input);
    }
    
    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(IronGolem.PERSISTENT_ANGER_TIME.sample(super.random));
    }
    
    @Override
    public void setPersistentAngerEndTime(final long absoluteTime) {
        this.persistentAngerEndTime = absoluteTime;
    }
    
    @Override
    public long getPersistentAngerEndTime() {
        return this.persistentAngerEndTime;
    }
    
    @Override
    public void setPersistentAngerTarget(final EntityReference<LivingEntity> target) {
        this.persistentAngerTarget = target;
    }
    
    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }
    
    private float getAttackDamage() {
        return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        this.attackAnimationTick = 10;
        level.broadcastEntityEvent(this, (byte)4);
        final float attackDamage = this.getAttackDamage();
        final float f = ((int)attackDamage > 0) ? (attackDamage / 2.0f + super.random.nextInt((int)attackDamage)) : attackDamage;
        final DamageSource damageSource = this.damageSources().mobAttack(this);
        final boolean flag = target.hurtServer(level, damageSource, f);
        if (flag) {
            double attributeValue;
            if (target instanceof final LivingEntity livingEntity) {
                attributeValue = livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            }
            else {
                attributeValue = 0.0;
            }
            final double d = attributeValue;
            final double max = Math.max(0.0, 1.0 - d);
            target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.4000000059604645 * max, 0.0));
            EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
        }
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f);
        return flag;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final Crackiness.Level crackiness = this.getCrackiness();
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag && this.getCrackiness() != crackiness) {
            this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 1.0f, 1.0f);
        }
        return flag;
    }
    
    public Crackiness.Level getCrackiness() {
        return Crackiness.GOLEM.byFraction(this.getHealth() / this.getMaxHealth());
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.attackAnimationTick = 10;
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f);
        }
        else if (id == 11) {
            this.offerFlowerTick = 400;
        }
        else if (id == 34) {
            this.offerFlowerTick = 0;
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public int getAttackAnimationTick() {
        return this.attackAnimationTick;
    }
    
    public void offerFlower(final boolean offeringFlower) {
        if (offeringFlower) {
            this.offerFlowerTick = 400;
            this.level().broadcastEntityEvent(this, (byte)11);
        }
        else {
            this.offerFlowerTick = 0;
            this.level().broadcastEntityEvent(this, (byte)34);
        }
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.IRON_GOLEM_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.is(Items.IRON_INGOT)) {
            return InteractionResult.PASS;
        }
        final float health = this.getHealth();
        this.heal(25.0f);
        if (this.getHealth() == health) {
            return InteractionResult.PASS;
        }
        final float f = 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f;
        this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0f, f);
        itemInHand.consume(1, player);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0f, 1.0f);
    }
    
    public int getOfferFlowerTick() {
        return this.offerFlowerTick;
    }
    
    public boolean isPlayerCreated() {
        return (super.entityData.get(IronGolem.DATA_FLAGS_ID) & 0x1) != 0x0;
    }
    
    public void setPlayerCreated(final boolean playerCreated) {
        final byte b = super.entityData.get(IronGolem.DATA_FLAGS_ID);
        if (playerCreated) {
            super.entityData.set(IronGolem.DATA_FLAGS_ID, (byte)(b | 0x1));
        }
        else {
            super.entityData.set(IronGolem.DATA_FLAGS_ID, (byte)(b & 0xFFFFFFFE));
        }
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        super.die(damageSource);
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        final BlockPos blockPos = this.blockPosition();
        final BlockPos blockPos2 = blockPos.below();
        final BlockState blockState = level.getBlockState(blockPos2);
        if (!blockState.entityCanStandOn(level, blockPos2, this) && !this.level().paperConfig().entities.spawning.ironGolemsCanSpawnInAir) {
            return false;
        }
        for (int i = 1; i < 3; ++i) {
            final BlockPos blockPos3 = blockPos.above(i);
            final BlockState blockState2 = level.getBlockState(blockPos3);
            if (!NaturalSpawner.isValidEmptySpawnBlock(level, blockPos3, blockState2, blockState2.getFluidState(), EntityType.IRON_GOLEM)) {
                return false;
            }
        }
        return NaturalSpawner.isValidEmptySpawnBlock(level, blockPos, level.getBlockState(blockPos), Fluids.EMPTY.defaultFluidState(), EntityType.IRON_GOLEM) && level.isUnobstructed(this);
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.875f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    static {
        DATA_FLAGS_ID = SynchedEntityData.defineId(IronGolem.class, EntityDataSerializers.BYTE);
        PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    }
}
