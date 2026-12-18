// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.dolphin;

import java.util.List;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.StructureTags;
import java.util.EnumSet;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.MoverType;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.ai.goal.FollowBoatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.DolphinJumpGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.BreathAirGoal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import java.util.Objects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.AgeableWaterCreature;

public class Dolphin extends AgeableWaterCreature
{
    public static final EntityDataAccessor<Boolean> GOT_FISH;
    public static final EntityDataAccessor<Integer> MOISTNESS_LEVEL;
    static final TargetingConditions SWIM_WITH_PLAYER_TARGETING;
    public static final int TOTAL_AIR_SUPPLY = 4800;
    private static final int TOTAL_MOISTNESS_LEVEL = 2400;
    public static final Predicate<ItemEntity> ALLOWED_ITEMS;
    public static final float BABY_SCALE = 0.65f;
    private static final boolean DEFAULT_GOT_FISH = false;
    public BlockPos treasurePos;
    
    public Dolphin(final EntityType<? extends Dolphin> type, final Level level) {
        super(type, level);
        super.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, true);
        super.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.setCanPickUpLoot(true);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.setAirSupply(this.getMaxAirSupply());
        this.setXRot(0.0f);
        final SpawnGroupData spawnGroupData2 = Objects.requireNonNullElseGet(spawnGroupData, () -> new AgeableMobGroupData(0.1f));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData2);
    }
    
    @Override
    public Dolphin getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.DOLPHIN.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    public int getDefaultMaxAirSupply() {
        return 4800;
    }
    
    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.65f : 1.0f;
    }
    
    @Override
    protected void handleAirSupply(final int airSupply) {
    }
    
    public boolean gotFish() {
        return super.entityData.get(Dolphin.GOT_FISH);
    }
    
    public void setGotFish(final boolean gotFish) {
        super.entityData.set(Dolphin.GOT_FISH, gotFish);
    }
    
    public int getMoistnessLevel() {
        return super.entityData.get(Dolphin.MOISTNESS_LEVEL);
    }
    
    public void setMoisntessLevel(final int moistnessLevel) {
        super.entityData.set(Dolphin.MOISTNESS_LEVEL, moistnessLevel);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Dolphin.GOT_FISH, false);
        builder.define(Dolphin.MOISTNESS_LEVEL, 2400);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("GotFish", this.gotFish());
        output.putInt("Moistness", this.getMoistnessLevel());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setGotFish(input.getBooleanOr("GotFish", false));
        this.setMoisntessLevel(input.getIntOr("Moistness", 2400));
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new BreathAirGoal(this));
        super.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        if (!UniverseConfig.disableDolphinTreasureGoal) {
            super.goalSelector.addGoal(1, new DolphinSwimToTreasureGoal(this));
        }
        super.goalSelector.addGoal(2, new DolphinSwimWithPlayerGoal(this, 4.0));
        super.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0, 10));
        super.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        super.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(5, new DolphinJumpGoal(this, 10));
        super.goalSelector.addGoal(6, new MeleeAttackGoal(this, 1.2000000476837158, true));
        super.goalSelector.addGoal(8, new PlayWithItemsGoal());
        super.goalSelector.addGoal(8, new FollowBoatGoal(this));
        super.goalSelector.addGoal(9, new AvoidEntityGoal<Object>(this, Guardian.class, 8.0f, 1.0, 1.0));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Guardian.class }).setAlertOthers((Class<?>[])new Class[0]));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 1.2000000476837158).add(Attributes.ATTACK_DAMAGE, 3.0);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }
    
    public void playAttackSound() {
        this.playSound(SoundEvents.DOLPHIN_ATTACK, 1.0f, 1.0f);
    }
    
    @Override
    public boolean canAttack(final LivingEntity target) {
        return !this.isBaby() && super.canAttack(target);
    }
    
    @Override
    public int getMaxAirSupply() {
        return super.maxAirTicks;
    }
    
    @Override
    protected int increaseAirSupply(final int currentAirSupply) {
        return this.getMaxAirSupply();
    }
    
    @Override
    public int getMaxHeadXRot() {
        return 1;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 1;
    }
    
    @Override
    protected boolean canRide(final Entity entity) {
        return true;
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && this.canPickUpLoot();
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        if (this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            ItemStack item = entity.getItem();
            if (this.canHoldItem(item)) {
                if (CraftEventFactory.callEntityPickupItemEvent(this, entity, 0).isCancelled()) {
                    return;
                }
                item = entity.getItem();
                this.onItemPickup(entity);
                this.setItemSlot(EquipmentSlot.MAINHAND, item);
                this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
                this.take(entity, item.getCount());
                entity.discard(EntityRemoveEvent.Cause.PICKUP);
            }
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.isNoAi()) {
            this.setAirSupply(this.getMaxAirSupply());
        }
        else {
            if (this.isInWaterOrRain()) {
                this.setMoisntessLevel(2400);
            }
            else {
                this.setMoisntessLevel(this.getMoistnessLevel() - 1);
                if (this.getMoistnessLevel() <= 0) {
                    this.hurt(this.damageSources().dryOut(), 1.0f);
                }
                if (this.onGround()) {
                    this.setDeltaMovement(this.getDeltaMovement().add((super.random.nextFloat() * 2.0f - 1.0f) * 0.2f, 0.5, (super.random.nextFloat() * 2.0f - 1.0f) * 0.2f));
                    this.setYRot(super.random.nextFloat() * 360.0f);
                    this.setOnGround(false);
                    super.needsSync = true;
                }
            }
            if (this.level().isClientSide() && this.isInWater() && this.getDeltaMovement().lengthSqr() > 0.03) {
                final Vec3 viewVector = this.getViewVector(0.0f);
                final float f = Mth.cos(this.getYRot() * 0.017453292f) * 0.3f;
                final float f2 = Mth.sin(this.getYRot() * 0.017453292f) * 0.3f;
                final float f3 = 1.2f - super.random.nextFloat() * 0.7f;
                for (int i = 0; i < 2; ++i) {
                    this.level().addParticle(ParticleTypes.DOLPHIN, this.getX() - viewVector.x * f3 + f, this.getY() - viewVector.y, this.getZ() - viewVector.z * f3 + f2, 0.0, 0.0, 0.0);
                    this.level().addParticle(ParticleTypes.DOLPHIN, this.getX() - viewVector.x * f3 - f, this.getY() - viewVector.y, this.getZ() - viewVector.z * f3 - f2, 0.0, 0.0, 0.0);
                }
            }
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 38) {
            this.addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    private void addParticlesAroundSelf(final ParticleOptions options) {
        for (int i = 0; i < 7; ++i) {
            final double d = super.random.nextGaussian() * 0.01;
            final double d2 = super.random.nextGaussian() * 0.01;
            final double d3 = super.random.nextGaussian() * 0.01;
            this.level().addParticle(options, this.getRandomX(1.0), this.getRandomY() + 0.2, this.getRandomZ(1.0), d, d2, d3);
        }
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.isEmpty() && itemInHand.is(ItemTags.FISHES)) {
            if (!this.level().isClientSide()) {
                this.playSound(SoundEvents.DOLPHIN_EAT, 1.0f, 1.0f);
            }
            if (this.isBaby()) {
                itemInHand.consume(1, player);
                this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-super.age), true);
            }
            else {
                this.setGotFish(true);
                itemInHand.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.DOLPHIN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
    }
    
    @Override
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.DOLPHIN_SPLASH;
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.DOLPHIN_SWIM;
    }
    
    protected boolean closeToNextPos() {
        final BlockPos targetPos = this.getNavigation().getTargetPos();
        return targetPos != null && targetPos.closerToCenterThan(this.position(), 12.0);
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        this.moveRelative(this.getSpeed(), travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        if (this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
        }
    }
    
    @Override
    public boolean canBeLeashed() {
        return true;
    }
    
    static {
        GOT_FISH = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.BOOLEAN);
        MOISTNESS_LEVEL = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.INT);
        SWIM_WITH_PLAYER_TARGETING = TargetingConditions.forNonCombat().range(10.0).ignoreLineOfSight();
        ALLOWED_ITEMS = (itemEntity -> !itemEntity.hasPickUpDelay() && itemEntity.isAlive() && itemEntity.isInWater());
    }
    
    static class DolphinSwimToTreasureGoal extends Goal
    {
        private final Dolphin dolphin;
        private boolean stuck;
        
        DolphinSwimToTreasureGoal(final Dolphin dolphin) {
            this.dolphin = dolphin;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean isInterruptable() {
            return false;
        }
        
        @Override
        public boolean canUse() {
            return this.dolphin.gotFish() && this.dolphin.getAirSupply() >= 100;
        }
        
        @Override
        public boolean canContinueToUse() {
            final BlockPos blockPos = this.dolphin.treasurePos;
            return blockPos != null && !BlockPos.containing(blockPos.getX(), this.dolphin.getY(), blockPos.getZ()).closerToCenterThan(this.dolphin.position(), 4.0) && !this.stuck && this.dolphin.getAirSupply() >= 100;
        }
        
        @Override
        public void start() {
            if (this.dolphin.level() instanceof final ServerLevel serverLevel) {
                this.stuck = false;
                this.dolphin.getNavigation().stop();
                final BlockPos blockPos = this.dolphin.blockPosition();
                final BlockPos blockPos2 = serverLevel.findNearestMapStructure(StructureTags.DOLPHIN_LOCATED, blockPos, 50, false);
                if (blockPos2 != null) {
                    this.dolphin.treasurePos = blockPos2;
                    serverLevel.broadcastEntityEvent(this.dolphin, (byte)38);
                }
                else {
                    this.stuck = true;
                }
            }
        }
        
        @Override
        public void stop() {
            final BlockPos blockPos = this.dolphin.treasurePos;
            if (blockPos == null || BlockPos.containing(blockPos.getX(), this.dolphin.getY(), blockPos.getZ()).closerToCenterThan(this.dolphin.position(), 4.0) || this.stuck) {
                this.dolphin.setGotFish(false);
            }
        }
        
        @Override
        public void tick() {
            if (this.dolphin.treasurePos != null) {
                final Level level = this.dolphin.level();
                if (this.dolphin.closeToNextPos() || this.dolphin.getNavigation().isDone()) {
                    final Vec3 vec3 = Vec3.atCenterOf(this.dolphin.treasurePos);
                    Vec3 posTowards = DefaultRandomPos.getPosTowards(this.dolphin, 16, 1, vec3, 0.39269909262657166);
                    if (posTowards == null) {
                        posTowards = DefaultRandomPos.getPosTowards(this.dolphin, 8, 4, vec3, 1.5707963705062866);
                    }
                    if (posTowards != null) {
                        final BlockPos blockPos = BlockPos.containing(posTowards);
                        if (!level.getFluidState(blockPos).is(FluidTags.WATER) || !level.getBlockState(blockPos).isPathfindable(PathComputationType.WATER)) {
                            posTowards = DefaultRandomPos.getPosTowards(this.dolphin, 8, 5, vec3, 1.5707963705062866);
                        }
                    }
                    if (posTowards == null) {
                        this.stuck = true;
                        return;
                    }
                    this.dolphin.getLookControl().setLookAt(posTowards.x, posTowards.y, posTowards.z, (float)(this.dolphin.getMaxHeadYRot() + 20), (float)this.dolphin.getMaxHeadXRot());
                    this.dolphin.getNavigation().moveTo(posTowards.x, posTowards.y, posTowards.z, 1.3);
                    if (level.random.nextInt(this.adjustedTickDelay(80)) == 0) {
                        level.broadcastEntityEvent(this.dolphin, (byte)38);
                    }
                }
            }
        }
    }
    
    static class DolphinSwimWithPlayerGoal extends Goal
    {
        private final Dolphin dolphin;
        private final double speedModifier;
        private Player player;
        
        DolphinSwimWithPlayerGoal(final Dolphin dolphin, final double speedModifier) {
            this.dolphin = dolphin;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            this.player = Goal.getServerLevel(this.dolphin).getNearestPlayer(Dolphin.SWIM_WITH_PLAYER_TARGETING, this.dolphin);
            return this.player != null && this.player.isSwimming() && this.dolphin.getTarget() != this.player;
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.player != null && this.player.isSwimming() && this.dolphin.distanceToSqr(this.player) < 256.0;
        }
        
        @Override
        public void start() {
            this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin, EntityPotionEffectEvent.Cause.DOLPHIN);
        }
        
        @Override
        public void stop() {
            this.player = null;
            this.dolphin.getNavigation().stop();
        }
        
        @Override
        public void tick() {
            this.dolphin.getLookControl().setLookAt(this.player, (float)(this.dolphin.getMaxHeadYRot() + 20), (float)this.dolphin.getMaxHeadXRot());
            if (this.dolphin.distanceToSqr(this.player) < 6.25) {
                this.dolphin.getNavigation().stop();
            }
            else {
                this.dolphin.getNavigation().moveTo(this.player, this.speedModifier);
            }
            if (this.player.isSwimming() && this.player.level().random.nextInt(6) == 0) {
                this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin, EntityPotionEffectEvent.Cause.DOLPHIN);
            }
        }
    }
    
    class PlayWithItemsGoal extends Goal
    {
        private int cooldown;
        
        @Override
        public boolean canUse() {
            if (this.cooldown > Dolphin.this.tickCount) {
                return false;
            }
            final List<ItemEntity> entitiesOfClass = Dolphin.this.level().getEntitiesOfClass(ItemEntity.class, Dolphin.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Dolphin.ALLOWED_ITEMS);
            return !entitiesOfClass.isEmpty() || !Dolphin.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
        }
        
        @Override
        public void start() {
            final List<ItemEntity> entitiesOfClass = Dolphin.this.level().getEntitiesOfClass(ItemEntity.class, Dolphin.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Dolphin.ALLOWED_ITEMS);
            if (!entitiesOfClass.isEmpty()) {
                Dolphin.this.getNavigation().moveTo(entitiesOfClass.get(0), 1.2000000476837158);
                Dolphin.this.playSound(SoundEvents.DOLPHIN_PLAY, 1.0f, 1.0f);
            }
            this.cooldown = 0;
        }
        
        @Override
        public void stop() {
            final ItemStack itemBySlot = Dolphin.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!itemBySlot.isEmpty()) {
                this.drop(itemBySlot);
                Dolphin.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                this.cooldown = Dolphin.this.tickCount + Dolphin.this.random.nextInt(100);
            }
        }
        
        @Override
        public void tick() {
            final List<ItemEntity> entitiesOfClass = Dolphin.this.level().getEntitiesOfClass(ItemEntity.class, Dolphin.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Dolphin.ALLOWED_ITEMS);
            final ItemStack itemBySlot = Dolphin.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!itemBySlot.isEmpty()) {
                this.drop(itemBySlot);
                Dolphin.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
            else if (!entitiesOfClass.isEmpty()) {
                Dolphin.this.getNavigation().moveTo(entitiesOfClass.get(0), 1.2000000476837158);
            }
        }
        
        private void drop(final ItemStack stack) {
            if (!stack.isEmpty()) {
                final double d = Dolphin.this.getEyeY() - 0.30000001192092896;
                final ItemEntity itemEntity = new ItemEntity(Dolphin.this.level(), Dolphin.this.getX(), d, Dolphin.this.getZ(), stack);
                itemEntity.setPickUpDelay(40);
                itemEntity.setThrower(Dolphin.this);
                final float f = 0.3f;
                final float f2 = Dolphin.this.random.nextFloat() * 6.2831855f;
                final float f3 = 0.02f * Dolphin.this.random.nextFloat();
                itemEntity.setDeltaMovement(0.3f * -Mth.sin(Dolphin.this.getYRot() * 0.017453292f) * Mth.cos(Dolphin.this.getXRot() * 0.017453292f) + Mth.cos(f2) * f3, 0.3f * Mth.sin(Dolphin.this.getXRot() * 0.017453292f) * 1.5f, 0.3f * Mth.cos(Dolphin.this.getYRot() * 0.017453292f) * Mth.cos(Dolphin.this.getXRot() * 0.017453292f) + Mth.sin(f2) * f3);
                Dolphin.this.spawnAtLocation(Goal.getServerLevel(Dolphin.this), itemEntity);
            }
        }
    }
}
