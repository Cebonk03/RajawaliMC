// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.camel;

import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.Mob;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.Container;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.annotations.VisibleForTesting;
import io.papermc.paper.event.entity.EntityToggleSitEvent;
import net.minecraft.util.Mth;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

public class Camel extends AbstractHorse
{
    public static final float BABY_SCALE = 0.45f;
    public static final int DASH_COOLDOWN_TICKS = 55;
    public static final int MAX_HEAD_Y_ROT = 30;
    private static final float RUNNING_SPEED_BONUS = 0.1f;
    private static final float DASH_VERTICAL_MOMENTUM = 1.4285f;
    private static final float DASH_HORIZONTAL_MOMENTUM = 22.2222f;
    private static final int DASH_MINIMUM_DURATION_TICKS = 5;
    private static final int SITDOWN_DURATION_TICKS = 40;
    private static final int STANDUP_DURATION_TICKS = 52;
    private static final int IDLE_MINIMAL_DURATION_TICKS = 80;
    private static final float SITTING_HEIGHT_DIFFERENCE = 1.43f;
    private static final long DEFAULT_LAST_POSE_CHANGE_TICK = 0L;
    public static final EntityDataAccessor<Boolean> DASH;
    public static final EntityDataAccessor<Long> LAST_POSE_CHANGE_TICK;
    public final AnimationState sitAnimationState;
    public final AnimationState sitPoseAnimationState;
    public final AnimationState sitUpAnimationState;
    public final AnimationState idleAnimationState;
    public final AnimationState dashAnimationState;
    private static final EntityDimensions SITTING_DIMENSIONS;
    private int dashCooldown;
    private int idleAnimationTimeout;
    
    public Camel(final EntityType<? extends Camel> type, final Level level) {
        super(type, level);
        this.sitAnimationState = new AnimationState();
        this.sitPoseAnimationState = new AnimationState();
        this.sitUpAnimationState = new AnimationState();
        this.idleAnimationState = new AnimationState();
        this.dashAnimationState = new AnimationState();
        this.dashCooldown = 0;
        this.idleAnimationTimeout = 0;
        super.moveControl = new CamelMoveControl();
        super.lookControl = new CamelLookControl();
        final GroundPathNavigation groundPathNavigation = (GroundPathNavigation)this.getNavigation();
        groundPathNavigation.setCanFloat(true);
        groundPathNavigation.setCanWalkOverFences(true);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("LastPoseTick", super.entityData.get(Camel.LAST_POSE_CHANGE_TICK));
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final long longOr = input.getLongOr("LastPoseTick", 0L);
        if (longOr < 0L) {
            this.setPose(Pose.SITTING);
        }
        this.resetLastPoseChangeTick(longOr);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 32.0).add(Attributes.MOVEMENT_SPEED, 0.09000000357627869).add(Attributes.JUMP_STRENGTH, 0.41999998688697815).add(Attributes.STEP_HEIGHT, 1.5);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Camel.DASH, false);
        builder.define(Camel.LAST_POSE_CHANGE_TICK, 0L);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        CamelAi.initMemories(this, level.getRandom());
        this.resetLastPoseChangeTickToFullStand(level.getLevel().getGameTime());
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public static boolean checkCamelSpawnRules(final EntityType<Camel> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.CAMELS_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    @Override
    protected Brain.Provider<Camel> brainProvider() {
        return CamelAi.brainProvider();
    }
    
    @Override
    protected void registerGoals() {
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return CamelAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return (pose == Pose.SITTING) ? Camel.SITTING_DIMENSIONS.scale(this.getAgeScale()) : super.getDefaultDimensions(pose);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        final Brain<?> brain = this.getBrain();
        brain.tick(level, this);
        CamelAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.isDashing() && this.dashCooldown < 50 && (this.onGround() || this.isInLiquid() || this.isPassenger())) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0) {
            --this.dashCooldown;
            if (this.dashCooldown == 0) {
                this.level().playSound(null, this.blockPosition(), this.getDashReadySound(), SoundSource.NEUTRAL, 1.0f, 1.0f);
            }
        }
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
        }
        if (this.refuseToMove()) {
            this.clampHeadRotationToBody();
        }
        if (this.isCamelSitting() && this.isInWater()) {
            this.standUpInstantly();
        }
    }
    
    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = super.random.nextInt(40) + 80;
            this.idleAnimationState.start(super.tickCount);
        }
        else {
            --this.idleAnimationTimeout;
        }
        if (this.isCamelVisuallySitting()) {
            this.sitUpAnimationState.stop();
            this.dashAnimationState.stop();
            if (this.isVisuallySittingDown()) {
                this.sitAnimationState.startIfStopped(super.tickCount);
                this.sitPoseAnimationState.stop();
            }
            else {
                this.sitAnimationState.stop();
                this.sitPoseAnimationState.startIfStopped(super.tickCount);
            }
        }
        else {
            this.sitAnimationState.stop();
            this.sitPoseAnimationState.stop();
            this.dashAnimationState.animateWhen(this.isDashing(), super.tickCount);
            this.sitUpAnimationState.animateWhen(this.isInPoseTransition() && this.getPoseTime() >= 0L, super.tickCount);
        }
    }
    
    @Override
    protected void updateWalkAnimation(final float partialTick) {
        float min;
        if (this.getPose() == Pose.STANDING && !this.dashAnimationState.isStarted()) {
            min = Math.min(partialTick * 6.0f, 1.0f);
        }
        else {
            min = 0.0f;
        }
        super.walkAnimation.update(min, 0.2f, this.isBaby() ? 3.0f : 1.0f);
    }
    
    @Override
    public void travel(Vec3 travelVector) {
        if (this.refuseToMove() && this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
            travelVector = travelVector.multiply(0.0, 1.0, 0.0);
        }
        super.travel(travelVector);
    }
    
    @Override
    protected void tickRidden(final Player player, final Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (player.zza > 0.0f && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
    }
    
    public boolean refuseToMove() {
        return this.isCamelSitting() || this.isInPoseTransition();
    }
    
    @Override
    protected float getRiddenSpeed(final Player player) {
        final float f = (player.isSprinting() && this.getJumpCooldown() == 0) ? 0.1f : 0.0f;
        return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) + f;
    }
    
    @Override
    protected Vec2 getRiddenRotation(final LivingEntity entity) {
        return this.refuseToMove() ? new Vec2(this.getXRot(), this.getYRot()) : super.getRiddenRotation(entity);
    }
    
    @Override
    protected Vec3 getRiddenInput(final Player player, final Vec3 travelVector) {
        return this.refuseToMove() ? Vec3.ZERO : super.getRiddenInput(player, travelVector);
    }
    
    @Override
    public boolean canJump() {
        return !this.refuseToMove() && super.canJump();
    }
    
    @Override
    public void onPlayerJump(final int jumpPower) {
        if (this.isSaddled() && this.dashCooldown <= 0 && this.onGround()) {
            super.onPlayerJump(jumpPower);
        }
    }
    
    @Override
    public boolean canSprint() {
        return true;
    }
    
    @Override
    protected void executeRidersJump(final float playerJumpPendingScale, final Vec3 travelVector) {
        final double d = this.getJumpPower();
        this.addDeltaMovement(this.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(22.2222f * playerJumpPendingScale * this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.getBlockSpeedFactor()).add(0.0, 1.4285f * playerJumpPendingScale * d, 0.0));
        this.dashCooldown = 55;
        this.setDashing(true);
        super.needsSync = true;
    }
    
    public boolean isDashing() {
        return super.entityData.get(Camel.DASH);
    }
    
    public void setDashing(final boolean dashing) {
        super.entityData.set(Camel.DASH, dashing);
    }
    
    @Override
    public void handleStartJump(final int jumpPower) {
        this.makeSound(this.getDashingSound());
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.setDashing(true);
    }
    
    protected SoundEvent getDashingSound() {
        return SoundEvents.CAMEL_DASH;
    }
    
    protected SoundEvent getDashReadySound() {
        return SoundEvents.CAMEL_DASH_READY;
    }
    
    @Override
    public void handleStopJump() {
    }
    
    @Override
    public int getJumpCooldown() {
        return this.dashCooldown;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.CAMEL_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.CAMEL_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.CAMEL_HURT;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        if (block.is(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS)) {
            this.playSound(SoundEvents.CAMEL_STEP_SAND, 1.0f, 1.0f);
        }
        else {
            this.playSound(SoundEvents.CAMEL_STEP, 1.0f, 1.0f);
        }
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.CAMEL_FOOD);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (player.isSecondaryUseActive() && !this.isBaby()) {
            this.openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }
        final InteractionResult interactionResult = itemInHand.interactLivingEntity(player, this, hand);
        if (interactionResult.consumesAction()) {
            return interactionResult;
        }
        if (this.isFood(itemInHand)) {
            return this.fedFood(player, itemInHand);
        }
        if (this.getPassengers().size() < 2 && !this.isBaby()) {
            this.doPlayerRide(player);
        }
        return InteractionResult.CONSUME;
    }
    
    @Override
    public void onElasticLeashPull() {
        super.onElasticLeashPull();
        if (this.isCamelSitting() && !this.isInPoseTransition() && this.canCamelChangePose()) {
            this.standUp();
        }
    }
    
    @Override
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.02, 0.48, 0.25, 0.82);
    }
    
    public boolean canCamelChangePose() {
        return this.wouldNotSuffocateAtTargetPose(this.isCamelSitting() ? Pose.STANDING : Pose.SITTING);
    }
    
    @Override
    protected boolean handleEating(final Player player, final ItemStack stack) {
        if (!this.isFood(stack)) {
            return false;
        }
        final boolean flag = this.getHealth() < this.getMaxHealth();
        if (flag) {
            this.heal(2.0f, EntityRegainHealthEvent.RegainReason.EATING);
        }
        final boolean flag2 = this.isTamed() && this.getAge() == 0 && this.canFallInLove();
        if (flag2) {
            this.setInLove(player, stack.copy());
        }
        final boolean isBaby = this.isBaby();
        if (isBaby) {
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
            if (!this.level().isClientSide()) {
                this.ageUp(10);
            }
        }
        if (!flag && !flag2 && !isBaby) {
            return false;
        }
        if (!this.isSilent()) {
            final SoundEvent eatingSound = this.getEatingSound();
            if (eatingSound != null) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), eatingSound, this.getSoundSource(), 1.0f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
            }
        }
        this.gameEvent(GameEvent.EAT);
        return true;
    }
    
    @Override
    protected boolean canPerformRearing() {
        return false;
    }
    
    @Override
    public boolean canMate(final Animal partner) {
        if (partner != this && partner instanceof Camel) {
            final Camel camel = (Camel)partner;
            if (this.canParent() && camel.canParent()) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public Camel getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.CAMEL.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    protected SoundEvent getEatingSound() {
        return SoundEvents.CAMEL_EAT;
    }
    
    @Override
    public boolean actuallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount, final EntityDamageEvent event) {
        final boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
        if (!damageResult) {
            return false;
        }
        this.standUpInstantly();
        return true;
    }
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        final int max = Math.max(this.getPassengers().indexOf(entity), 0);
        final boolean flag = max == 0;
        float f = 0.5f;
        final float f2 = (float)(this.isRemoved() ? 0.009999999776482582 : this.getBodyAnchorAnimationYOffset(flag, 0.0f, dimensions, partialTick));
        if (this.getPassengers().size() > 1) {
            if (!flag) {
                f = -0.7f;
            }
            if (entity instanceof Animal) {
                f += 0.2f;
            }
        }
        return new Vec3(0.0, f2, f * partialTick).yRot(-this.getYRot() * 0.017453292f);
    }
    
    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.45f : 1.0f;
    }
    
    private double getBodyAnchorAnimationYOffset(final boolean firstPassenger, final float partialTick, final EntityDimensions dimensions, final float scale) {
        double d = dimensions.height() - 0.375f * scale;
        final float f = scale * 1.43f;
        final float f2 = f - scale * 0.2f;
        final float f3 = f - f2;
        final boolean isInPoseTransition = this.isInPoseTransition();
        final boolean isCamelSitting = this.isCamelSitting();
        if (isInPoseTransition) {
            final int i = isCamelSitting ? 40 : 52;
            int i2;
            float f4;
            if (isCamelSitting) {
                i2 = 28;
                f4 = (firstPassenger ? 0.5f : 0.1f);
            }
            else {
                i2 = (firstPassenger ? 24 : 32);
                f4 = (firstPassenger ? 0.6f : 0.35f);
            }
            final float f5 = Mth.clamp(this.getPoseTime() + partialTick, 0.0f, (float)i);
            final boolean flag = f5 < i2;
            final float f6 = flag ? (f5 / i2) : ((f5 - i2) / (i - i2));
            final float f7 = f - f4 * f2;
            d += (isCamelSitting ? Mth.lerp(f6, flag ? f : f7, flag ? f7 : f3) : ((double)Mth.lerp(f6, flag ? (f3 - f) : (f3 - f7), flag ? (f3 - f7) : 0.0f)));
        }
        if (isCamelSitting && !isInPoseTransition) {
            d += f3;
        }
        return d;
    }
    
    @Override
    public Vec3 getLeashOffset(final float partialTick) {
        final EntityDimensions dimensions = this.getDimensions(this.getPose());
        final float ageScale = this.getAgeScale();
        return new Vec3(0.0, this.getBodyAnchorAnimationYOffset(true, partialTick, dimensions, ageScale) - 0.2f * ageScale, dimensions.width() * 0.56f);
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 30;
    }
    
    @Override
    protected boolean canAddPassenger(final Entity passenger) {
        return this.getPassengers().size() <= 2;
    }
    
    public boolean isCamelSitting() {
        return super.entityData.get(Camel.LAST_POSE_CHANGE_TICK) < 0L;
    }
    
    public boolean isCamelVisuallySitting() {
        return this.getPoseTime() < 0L != this.isCamelSitting();
    }
    
    public boolean isInPoseTransition() {
        final long poseTime = this.getPoseTime();
        return poseTime < (this.isCamelSitting() ? 40 : 52);
    }
    
    private boolean isVisuallySittingDown() {
        return this.isCamelSitting() && this.getPoseTime() < 40L && this.getPoseTime() >= 0L;
    }
    
    public void sitDown() {
        if (!this.isCamelSitting() && new EntityToggleSitEvent(this.getBukkitEntity(), true).callEvent()) {
            this.makeSound(this.getSitDownSound());
            this.setPose(Pose.SITTING);
            this.gameEvent(GameEvent.ENTITY_ACTION);
            this.resetLastPoseChangeTick(-this.level().getGameTime());
        }
    }
    
    public void standUp() {
        if (this.isCamelSitting() && new EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) {
            this.makeSound(this.getStandUpSound());
            this.setPose(Pose.STANDING);
            this.gameEvent(GameEvent.ENTITY_ACTION);
            this.resetLastPoseChangeTick(this.level().getGameTime());
        }
    }
    
    protected SoundEvent getStandUpSound() {
        return SoundEvents.CAMEL_STAND;
    }
    
    protected SoundEvent getSitDownSound() {
        return SoundEvents.CAMEL_SIT;
    }
    
    public void standUpInstantly() {
        if (this.isCamelSitting() && !new EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) {
            return;
        }
        this.setPose(Pose.STANDING);
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.resetLastPoseChangeTickToFullStand(this.level().getGameTime());
    }
    
    @VisibleForTesting
    public void resetLastPoseChangeTick(final long lastPoseChangeTick) {
        super.entityData.set(Camel.LAST_POSE_CHANGE_TICK, lastPoseChangeTick);
    }
    
    private void resetLastPoseChangeTickToFullStand(final long lastPoseChangedTick) {
        this.resetLastPoseChangeTick(Math.max(0L, lastPoseChangedTick - 52L - 1L));
    }
    
    public long getPoseTime() {
        return this.level().getGameTime() - Math.abs(super.entityData.get(Camel.LAST_POSE_CHANGE_TICK));
    }
    
    @Override
    protected Holder<SoundEvent> getEquipSound(final EquipmentSlot slot, final ItemStack stack, final Equippable equippable) {
        return (slot == EquipmentSlot.SADDLE) ? this.getSaddleSound() : super.getEquipSound(slot, stack, equippable);
    }
    
    protected Holder.Reference<SoundEvent> getSaddleSound() {
        return SoundEvents.CAMEL_SADDLE;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (!super.firstTick && Camel.DASH.equals(key)) {
            this.dashCooldown = ((this.dashCooldown == 0) ? 55 : this.dashCooldown);
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public boolean isTamed() {
        return true;
    }
    
    @Override
    public void openCustomInventoryScreen(final Player player) {
        if (!this.level().isClientSide()) {
            player.openHorseInventory(this, super.inventory);
        }
    }
    
    @Override
    protected BodyRotationControl createBodyControl() {
        return new CamelBodyRotationControl(this);
    }
    
    static {
        DASH = SynchedEntityData.defineId(Camel.class, EntityDataSerializers.BOOLEAN);
        LAST_POSE_CHANGE_TICK = SynchedEntityData.defineId(Camel.class, EntityDataSerializers.LONG);
        SITTING_DIMENSIONS = EntityDimensions.scalable(EntityType.CAMEL.getWidth(), EntityType.CAMEL.getHeight() - 1.43f).withEyeHeight(0.845f);
    }
    
    class CamelBodyRotationControl extends BodyRotationControl
    {
        public CamelBodyRotationControl(final Camel mob) {
            super(mob);
        }
        
        @Override
        public void clientTick() {
            if (!Camel.this.refuseToMove()) {
                super.clientTick();
            }
        }
    }
    
    class CamelLookControl extends LookControl
    {
        CamelLookControl() {
            super(Camel.this);
        }
        
        @Override
        public void tick() {
            if (!Camel.this.hasControllingPassenger()) {
                super.tick();
            }
        }
    }
    
    class CamelMoveControl extends MoveControl
    {
        public CamelMoveControl() {
            super(Camel.this);
        }
        
        @Override
        public void tick() {
            if (super.operation == Operation.MOVE_TO && !Camel.this.isLeashed() && Camel.this.isCamelSitting() && !Camel.this.isInPoseTransition() && Camel.this.canCamelChangePose()) {
                Camel.this.standUp();
            }
            super.tick();
        }
    }
}
