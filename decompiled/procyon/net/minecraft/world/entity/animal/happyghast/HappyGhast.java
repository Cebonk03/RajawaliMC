// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.happyghast;

import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import java.util.Iterator;
import gg.hoplite.silvera.event.player.PlayerHappyGhastFreezeEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Leashable;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.phys.Vec2;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public class HappyGhast extends Animal
{
    public static final float BABY_SCALE = 0.2375f;
    public static final int WANDER_GROUND_DISTANCE = 16;
    public static final int SMALL_RESTRICTION_RADIUS = 32;
    public static final int LARGE_RESTRICTION_RADIUS = 64;
    public static final int RESTRICTION_RADIUS_BUFFER = 16;
    public static final int FAST_HEALING_TICKS = 20;
    public static final int SLOW_HEALING_TICKS = 600;
    public static final int MAX_PASSANGERS = 4;
    private static final int STILL_TIMEOUT_ON_LOAD_GRACE_PERIOD = 60;
    private static final int MAX_STILL_TIMEOUT = 10;
    public static final float SPEED_MULTIPLIER_WHEN_PANICKING = 2.0f;
    private int leashHolderTime;
    private int serverStillTimeout;
    public static final EntityDataAccessor<Boolean> IS_LEASH_HOLDER;
    public static final EntityDataAccessor<Boolean> STAYS_STILL;
    private static final float MAX_SCALE = 1.0f;
    
    public HappyGhast(final EntityType<? extends HappyGhast> type, final Level level) {
        super(type, level);
        this.leashHolderTime = 0;
        super.moveControl = new Ghast.GhastMoveControl(this, true, this::isOnStillTimeout);
        super.lookControl = new HappyGhastLookControl();
    }
    
    private void setServerStillTimeout(final int serverStillTimeout) {
        if (this.serverStillTimeout <= 0 && serverStillTimeout > 0) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
                serverLevel.getChunkSource().chunkMap.sendToTrackingPlayers(this, ClientboundEntityPositionSyncPacket.of(this));
            }
        }
        this.serverStillTimeout = serverStillTimeout;
        this.syncStayStillFlag();
    }
    
    private PathNavigation createBabyNavigation(final Level level) {
        return new BabyFlyingPathNavigation(this, level);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(3, new HappyGhastFloatGoal());
        super.goalSelector.addGoal(4, new TemptGoal.ForNonPathfinders((Mob)this, 1.0, itemStack -> (!this.isWearingBodyArmor() && !this.isBaby()) ? itemStack.is(ItemTags.HAPPY_GHAST_TEMPT_ITEMS) : itemStack.is(ItemTags.HAPPY_GHAST_FOOD), false, 7.0));
        super.goalSelector.addGoal(5, new Ghast.RandomFloatAroundGoal(this, 16));
    }
    
    private void adultGhastSetup() {
        super.moveControl = new Ghast.GhastMoveControl(this, true, this::isOnStillTimeout);
        super.lookControl = new HappyGhastLookControl();
        super.navigation = this.createNavigation(this.level());
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.removeAllGoals(goal -> true);
            this.registerGoals();
            super.brain.stopAll(serverLevel, (Object)this);
            super.brain.clearMemories();
        }
    }
    
    private void babyGhastSetup() {
        super.moveControl = new FlyingMoveControl(this, 180, true);
        super.lookControl = new LookControl(this);
        super.navigation = this.createBabyNavigation(this.level());
        this.setServerStillTimeout(0);
        this.removeAllGoals(goal -> true);
    }
    
    @Override
    protected void ageBoundaryReached() {
        if (this.isBaby()) {
            this.babyGhastSetup();
        }
        else {
            this.adultGhastSetup();
        }
        super.ageBoundaryReached();
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.TEMPT_RANGE, 16.0).add(Attributes.FLYING_SPEED, 0.05).add(Attributes.MOVEMENT_SPEED, 0.05).add(Attributes.FOLLOW_RANGE, 16.0).add(Attributes.CAMERA_DISTANCE, 8.0);
    }
    
    @Override
    protected float sanitizeScale(final float scale) {
        return Math.min(scale, 1.0f);
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
    }
    
    @Override
    public boolean onClimbable() {
        return false;
    }
    
    @Override
    public void travel(final Vec3 travelVector) {
        final float f = (float)this.getAttributeValue(Attributes.FLYING_SPEED) * 5.0f / 3.0f;
        this.travelFlying(travelVector, f, f, f);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (!level.isEmptyBlock(pos)) {
            return 0.0f;
        }
        return (level.isEmptyBlock(pos.below()) && !level.isEmptyBlock(pos.below(2))) ? 10.0f : 5.0f;
    }
    
    @Override
    public boolean canBreatheUnderwater() {
        return this.isBaby() || super.canBreatheUnderwater();
    }
    
    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return false;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
    }
    
    @Override
    public float getVoicePitch() {
        return 1.0f;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }
    
    @Override
    public int getAmbientSoundInterval() {
        final int i = super.getAmbientSoundInterval();
        return this.isVehicle() ? (i * 6) : i;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isBaby() ? SoundEvents.GHASTLING_AMBIENT : SoundEvents.HAPPY_GHAST_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isBaby() ? SoundEvents.GHASTLING_HURT : SoundEvents.HAPPY_GHAST_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isBaby() ? SoundEvents.GHASTLING_DEATH : SoundEvents.HAPPY_GHAST_DEATH;
    }
    
    @Override
    public float getSoundVolume() {
        return this.isBaby() ? 1.0f : 4.0f;
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.HAPPY_GHAST.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    public boolean canFallInLove() {
        return false;
    }
    
    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.2375f : 1.0f;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.HAPPY_GHAST_FOOD);
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return (slot != EquipmentSlot.BODY) ? super.canUseSlot(slot) : (this.isAlive() && !this.isBaby());
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        if (this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.isEmpty()) {
            final InteractionResult interactionResult = itemInHand.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
        }
        if (this.isWearingBodyArmor() && !player.isSecondaryUseActive()) {
            this.doPlayerRide(player);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    
    private void doPlayerRide(final Player player) {
        if (!this.level().isClientSide()) {
            player.startRiding(this);
        }
    }
    
    @Override
    protected void addPassenger(final Entity passenger) {
        if (!this.isVehicle()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HARNESS_GOGGLES_DOWN, this.getSoundSource(), 1.0f, 1.0f);
        }
        super.addPassenger(passenger);
        if (!this.level().isClientSide()) {
            if (!this.scanPlayerAboveGhast()) {
                this.setServerStillTimeout(0);
            }
            else if (this.serverStillTimeout > 10) {
                this.setServerStillTimeout(10);
            }
        }
    }
    
    @Override
    protected boolean removePassenger(final Entity passenger, final boolean suppressCancellation) {
        if (!super.removePassenger(passenger, suppressCancellation)) {
            return false;
        }
        if (!this.level().isClientSide()) {
            this.setServerStillTimeout(10);
        }
        if (!this.isVehicle()) {
            this.clearHome();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HARNESS_GOGGLES_UP, this.getSoundSource(), 1.0f, 1.0f);
        }
        return true;
    }
    
    @Override
    protected boolean canAddPassenger(final Entity passenger) {
        return this.getPassengers().size() < 4;
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isWearingBodyArmor() && !this.isOnStillTimeout()) {
            final Entity firstPassenger = this.getFirstPassenger();
            if (firstPassenger instanceof Player) {
                final LivingEntity controllingPassenger;
                final Player player = (Player)(controllingPassenger = (Player)firstPassenger);
                return controllingPassenger;
            }
        }
        return super.getControllingPassenger();
    }
    
    @Override
    public boolean hasControllingPassenger() {
        return (this.isWearingBodyArmor() && !this.isOnStillTimeout() && this.getFirstPassenger() instanceof Player) || super.hasControllingPassenger();
    }
    
    @Override
    protected Vec3 getRiddenInput(final Player player, final Vec3 travelVector) {
        final float f = player.xxa;
        float f2 = 0.0f;
        float f3 = 0.0f;
        if (player.zza != 0.0f) {
            float cos = Mth.cos(player.getXRot() * 0.017453292f);
            float f4 = -Mth.sin(player.getXRot() * 0.017453292f);
            if (player.zza < 0.0f) {
                cos *= -0.5f;
                f4 *= -0.5f;
            }
            f3 = f4;
            f2 = cos;
        }
        if (player.isJumping()) {
            f3 += 0.5f;
        }
        return new Vec3(f, f3, f2).scale(3.9000000953674316 * this.getAttributeValue(Attributes.FLYING_SPEED));
    }
    
    protected Vec2 getRiddenRotation(final LivingEntity entity) {
        return new Vec2(entity.getXRot() * 0.5f, entity.getYRot());
    }
    
    @Override
    protected void tickRidden(final Player player, final Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        final Vec2 riddenRotation = this.getRiddenRotation(player);
        float yRot = this.getYRot();
        final float f = Mth.wrapDegrees(riddenRotation.y - yRot);
        final float f2 = 0.08f;
        yRot += f * 0.08f;
        this.setRot(yRot, riddenRotation.x);
        final float yRotO = yRot;
        super.yHeadRot = yRotO;
        super.yBodyRot = yRotO;
        super.yRotO = yRotO;
    }
    
    @Override
    protected Brain.Provider<HappyGhast> brainProvider() {
        return HappyGhastAi.brainProvider();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return HappyGhastAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        if (this.isBaby()) {
            super.brain.tick(level, (Object)this);
            HappyGhastAi.updateActivity(this);
        }
        this.checkRestriction();
        super.customServerAiStep(level);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (this.leashHolderTime > 0) {
                --this.leashHolderTime;
            }
            this.setLeashHolder(this.leashHolderTime > 0);
            if (this.serverStillTimeout > 0) {
                if (super.tickCount > 60) {
                    --this.serverStillTimeout;
                }
                this.setServerStillTimeout(this.serverStillTimeout);
            }
            if (this.scanPlayerAboveGhast()) {
                this.setServerStillTimeout(10);
            }
        }
    }
    
    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            this.setRequiresPrecisePosition(this.isOnStillTimeout());
        }
        super.aiStep();
        this.continuousHeal();
    }
    
    private int getHappyGhastRestrictionRadius() {
        return (!this.isBaby() && this.getItemBySlot(EquipmentSlot.BODY).isEmpty()) ? 64 : 32;
    }
    
    private void checkRestriction() {
        if (!this.isLeashed() && !this.isVehicle()) {
            final int happyGhastRestrictionRadius = this.getHappyGhastRestrictionRadius();
            if (!this.hasHome() || !this.getHomePosition().closerThan(this.blockPosition(), happyGhastRestrictionRadius + 16) || happyGhastRestrictionRadius != this.getHomeRadius()) {
                this.setHomeTo(this.blockPosition(), happyGhastRestrictionRadius);
            }
        }
    }
    
    private void continuousHeal() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive() && super.deathTime == 0 && this.getMaxHealth() != this.getHealth()) {
                final boolean flag = this.isInClouds() || serverLevel.precipitationAt(this.blockPosition()) != Biome.Precipitation.NONE;
                if (super.tickCount % (flag ? 20 : 600) == 0) {
                    this.heal(1.0f);
                }
            }
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HappyGhast.IS_LEASH_HOLDER, false);
        builder.define(HappyGhast.STAYS_STILL, false);
    }
    
    private void setLeashHolder(final boolean leashHolder) {
        super.entityData.set(HappyGhast.IS_LEASH_HOLDER, leashHolder);
    }
    
    public boolean isLeashHolder() {
        return super.entityData.get(HappyGhast.IS_LEASH_HOLDER);
    }
    
    private void syncStayStillFlag() {
        super.entityData.set(HappyGhast.STAYS_STILL, this.serverStillTimeout > 0);
    }
    
    public boolean staysStill() {
        return super.entityData.get(HappyGhast.STAYS_STILL);
    }
    
    @Override
    public boolean supportQuadLeashAsHolder() {
        return true;
    }
    
    @Override
    public Vec3[] getQuadLeashHolderOffsets() {
        return Leashable.createQuadLeashOffsets(this, -0.03125, 0.4375, 0.46875, 0.03125);
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return Vec3.ZERO;
    }
    
    @Override
    public double leashElasticDistance() {
        return 10.0;
    }
    
    @Override
    public double leashSnapDistance() {
        return 16.0;
    }
    
    @Override
    public void onElasticLeashPull() {
        super.onElasticLeashPull();
        this.getMoveControl().setWait();
    }
    
    @Override
    public void notifyLeashHolder(final Leashable leashHolder) {
        if (leashHolder.supportQuadLeash()) {
            this.leashHolderTime = 5;
        }
    }
    
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("still_timeout", this.serverStillTimeout);
    }
    
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setServerStillTimeout(input.getIntOr("still_timeout", 0));
    }
    
    public boolean isOnStillTimeout() {
        return this.staysStill() || this.serverStillTimeout > 0;
    }
    
    private boolean scanPlayerAboveGhast() {
        final AABB boundingBox = this.getBoundingBox();
        final AABB aabb = new AABB(boundingBox.minX - 1.0, boundingBox.maxY - 9.999999747378752E-6, boundingBox.minZ - 1.0, boundingBox.maxX + 1.0, boundingBox.maxY + boundingBox.getYsize() / 2.0, boundingBox.maxZ + 1.0);
        for (final Player player : this.level().players()) {
            if (!player.isSpectator()) {
                final Entity rootVehicle = player.getRootVehicle();
                if (!(rootVehicle instanceof HappyGhast) && aabb.contains(rootVehicle.position()) && new PlayerHappyGhastFreezeEvent((org.bukkit.entity.Player)player.getBukkitEntity()).callEvent()) {
                    return true;
                }
                continue;
            }
        }
        return false;
    }
    
    @Override
    protected BodyRotationControl createBodyControl() {
        return new HappyGhastBodyRotationControl();
    }
    
    @Override
    public boolean canBeCollidedWith(final Entity entity) {
        return !this.isBaby() && this.isAlive() && ((this.level().isClientSide() && entity instanceof Player && entity.position().y >= this.getBoundingBox().maxY) || (this.isVehicle() && entity instanceof HappyGhast) || this.isOnStillTimeout());
    }
    
    @Override
    public boolean isFlyingVehicle() {
        return !this.isBaby();
    }
    
    @Override
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
    }
    
    static {
        IS_LEASH_HOLDER = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.BOOLEAN);
        STAYS_STILL = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.BOOLEAN);
    }
    
    static class BabyFlyingPathNavigation extends FlyingPathNavigation
    {
        public BabyFlyingPathNavigation(final HappyGhast ghast, final Level level) {
            super(ghast, level);
            this.setCanOpenDoors(false);
            this.setCanFloat(true);
            this.setRequiredPathLength(48.0f);
        }
        
        @Override
        protected boolean canMoveDirectly(final Vec3 currentPos, final Vec3 nextPos) {
            return PathNavigation.isClearForMovementBetween(super.mob, currentPos, nextPos, false);
        }
    }
    
    class HappyGhastBodyRotationControl extends BodyRotationControl
    {
        public HappyGhastBodyRotationControl() {
            super(HappyGhast.this);
        }
        
        @Override
        public void clientTick() {
            if (HappyGhast.this.isVehicle()) {
                HappyGhast.this.yHeadRot = HappyGhast.this.getYRot();
                HappyGhast.this.yBodyRot = HappyGhast.this.yHeadRot;
            }
            super.clientTick();
        }
    }
    
    class HappyGhastFloatGoal extends FloatGoal
    {
        public HappyGhastFloatGoal() {
            super(HappyGhast.this);
        }
        
        @Override
        public boolean canUse() {
            return !HappyGhast.this.isOnStillTimeout() && super.canUse();
        }
    }
    
    class HappyGhastLookControl extends LookControl
    {
        HappyGhastLookControl() {
            super(HappyGhast.this);
        }
        
        @Override
        public void tick() {
            if (HappyGhast.this.isOnStillTimeout()) {
                final float f = wrapDegrees90(HappyGhast.this.getYRot());
                HappyGhast.this.setYRot(HappyGhast.this.getYRot() - f);
                HappyGhast.this.setYHeadRot(HappyGhast.this.getYRot());
            }
            else if (super.lookAtCooldown > 0) {
                --super.lookAtCooldown;
                final double d = super.wantedX - HappyGhast.this.getX();
                final double d2 = super.wantedZ - HappyGhast.this.getZ();
                HappyGhast.this.setYRot(-(float)Mth.atan2(d, d2) * 57.295776f);
                HappyGhast.this.yBodyRot = HappyGhast.this.getYRot();
                HappyGhast.this.yHeadRot = HappyGhast.this.yBodyRot;
            }
            else {
                Ghast.faceMovementDirection(super.mob);
            }
        }
        
        public static float wrapDegrees90(final float degrees) {
            float f = degrees % 90.0f;
            if (f >= 45.0f) {
                f -= 90.0f;
            }
            if (f < -45.0f) {
                f += 90.0f;
            }
            return f;
        }
    }
}
