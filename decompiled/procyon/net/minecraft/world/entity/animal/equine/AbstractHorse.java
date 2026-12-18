// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.AABB;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.core.Direction;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import java.util.function.DoubleSupplier;
import java.util.function.IntUnaryOperator;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.Equippable;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStandGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.SimpleContainer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.animal.Animal;

public abstract class AbstractHorse extends Animal implements HasCustomInventoryScreen, OwnableEntity, PlayerRideableJumping
{
    public static final int CHEST_SLOT_OFFSET = 499;
    public static final int INVENTORY_SLOT_OFFSET = 500;
    public static final double BREEDING_CROSS_FACTOR = 0.15;
    private static final float MIN_MOVEMENT_SPEED;
    private static final float MAX_MOVEMENT_SPEED;
    private static final float MIN_JUMP_STRENGTH;
    private static final float MAX_JUMP_STRENGTH;
    private static final float MIN_HEALTH;
    private static final float MAX_HEALTH;
    private static final float BACKWARDS_MOVE_SPEED_FACTOR = 0.25f;
    private static final float SIDEWAYS_MOVE_SPEED_FACTOR = 0.5f;
    private static final TargetingConditions.Selector PARENT_HORSE_SELECTOR;
    private static final TargetingConditions MOMMY_TARGETING;
    public static final EntityDataAccessor<Byte> DATA_ID_FLAGS;
    private static final int FLAG_TAME = 2;
    private static final int FLAG_BRED = 8;
    private static final int FLAG_EATING = 16;
    private static final int FLAG_STANDING = 32;
    private static final int FLAG_OPEN_MOUTH = 64;
    public static final int INVENTORY_ROWS = 3;
    private static final int DEFAULT_TEMPER = 0;
    private static final boolean DEFAULT_EATING_HAYSTACK = false;
    private static final boolean DEFAULT_BRED = false;
    private static final boolean DEFAULT_TAME = false;
    private int eatingCounter;
    private int mouthCounter;
    private int standCounter;
    public int tailCounter;
    public int sprintCounter;
    public SimpleContainer inventory;
    protected int temper;
    protected float playerJumpPendingScale;
    protected boolean allowStandSliding;
    private float eatAnim;
    private float eatAnimO;
    private float standAnim;
    private float standAnimO;
    private float mouthAnim;
    private float mouthAnimO;
    protected boolean canGallop;
    protected int gallopSoundCounter;
    public EntityReference<LivingEntity> owner;
    public int maxDomestication;
    
    protected AbstractHorse(final EntityType<? extends AbstractHorse> type, final Level level) {
        super(type, level);
        this.temper = 0;
        this.canGallop = true;
        this.maxDomestication = 100;
        this.createInventory();
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new MountPanicGoal(1.2));
        super.goalSelector.addGoal(1, new RunAroundLikeCrazyGoal(this, 1.2));
        super.goalSelector.addGoal(2, new BreedGoal(this, 1.0, AbstractHorse.class));
        super.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0));
        super.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        super.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        if (this.canPerformRearing()) {
            super.goalSelector.addGoal(9, new RandomStandGoal(this));
        }
        this.addBehaviourGoals();
    }
    
    protected void addBehaviourGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(3, new TemptGoal(this, 1.25, GlobalTemptationLookup.HORSE_FOOD, false));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractHorse.DATA_ID_FLAGS, (Byte)0);
    }
    
    protected boolean getFlag(final int flagId) {
        return (super.entityData.get(AbstractHorse.DATA_ID_FLAGS) & flagId) != 0x0;
    }
    
    protected void setFlag(final int flagId, final boolean value) {
        final byte b = super.entityData.get(AbstractHorse.DATA_ID_FLAGS);
        if (value) {
            super.entityData.set(AbstractHorse.DATA_ID_FLAGS, (byte)(b | flagId));
        }
        else {
            super.entityData.set(AbstractHorse.DATA_ID_FLAGS, (byte)(b & ~flagId));
        }
    }
    
    public boolean isTamed() {
        return this.getFlag(2);
    }
    
    @Override
    public EntityReference<LivingEntity> getOwnerReference() {
        return this.owner;
    }
    
    public void setOwner(final LivingEntity owner) {
        this.owner = EntityReference.of(owner);
    }
    
    public void setTamed(final boolean tamed) {
        this.setFlag(2, tamed);
    }
    
    @Override
    public void onElasticLeashPull() {
        super.onElasticLeashPull();
        if (this.isEating()) {
            this.setEating(false);
        }
    }
    
    @Override
    public boolean supportQuadLeash() {
        return true;
    }
    
    @Override
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.04, 0.52, 0.23, 0.87);
    }
    
    public boolean isEating() {
        return this.getFlag(16);
    }
    
    public boolean isStanding() {
        return this.getFlag(32);
    }
    
    public boolean isBred() {
        return this.getFlag(8);
    }
    
    public void setBred(final boolean breeding) {
        this.setFlag(8, breeding);
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return (slot != EquipmentSlot.SADDLE) ? super.canUseSlot(slot) : (this.isAlive() && !this.isBaby() && this.isTamed());
    }
    
    public void equipBodyArmor(final Player player, final ItemStack stack) {
        if (this.isEquippableInSlot(stack, EquipmentSlot.BODY)) {
            this.setBodyArmorItem(stack.consumeAndReturn(1, player));
        }
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return ((slot == EquipmentSlot.BODY || slot == EquipmentSlot.SADDLE) && this.isTamed()) || super.canDispenserEquipIntoSlot(slot);
    }
    
    public int getTemper() {
        return this.temper;
    }
    
    public void setTemper(final int temper) {
        this.temper = temper;
    }
    
    public int modifyTemper(final int addedTemper) {
        final int i = Mth.clamp(this.getTemper() + addedTemper, 0, this.getMaxTemper());
        this.setTemper(i);
        return i;
    }
    
    @Override
    public boolean isCollidable(final boolean ignoreClimbing) {
        return !this.isVehicle();
    }
    
    private void eating() {
        this.openMouth();
        if (!this.isSilent()) {
            final SoundEvent eatingSound = this.getEatingSound();
            if (eatingSound != null) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), eatingSound, this.getSoundSource(), 1.0f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
            }
        }
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (fallDistance > 1.0) {
            this.playSound(SoundEvents.HORSE_LAND, 0.4f, 1.0f);
        }
        final int i = this.calculateFallDamage(fallDistance, damageMultiplier);
        if (i <= 0) {
            return false;
        }
        this.hurt(damageSource, (float)i);
        this.propagateFallToPassengers(fallDistance, damageMultiplier, damageSource);
        this.playBlockFallSound();
        return true;
    }
    
    public final int getInventorySize() {
        return AbstractMountInventoryMenu.getInventorySize(this.getInventoryColumns());
    }
    
    public void createInventory() {
        final SimpleContainer simpleContainer = this.inventory;
        this.inventory = new SimpleContainer(this.getInventorySize(), (InventoryHolder)this.getBukkitEntity());
        if (simpleContainer != null) {
            for (int min = Math.min(simpleContainer.getContainerSize(), this.inventory.getContainerSize()), i = 0; i < min; ++i) {
                final ItemStack item = simpleContainer.getItem(i);
                if (!item.isEmpty()) {
                    this.inventory.setItem(i, item.copy());
                }
            }
        }
    }
    
    @Override
    protected Holder<SoundEvent> getEquipSound(final EquipmentSlot slot, final ItemStack stack, final Equippable equippable) {
        return (slot == EquipmentSlot.SADDLE) ? SoundEvents.HORSE_SADDLE : super.getEquipSound(slot, stack, equippable);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag && super.random.nextInt(3) == 0) {
            this.standIfPossible();
        }
        return flag;
    }
    
    protected boolean canPerformRearing() {
        return true;
    }
    
    protected SoundEvent getEatingSound() {
        return null;
    }
    
    protected SoundEvent getAngrySound() {
        return null;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        if (!block.liquid()) {
            final BlockState blockState = this.level().getBlockState(pos.above());
            SoundType soundType = block.getSoundType();
            if (blockState.is(Blocks.SNOW)) {
                soundType = blockState.getSoundType();
            }
            if (this.isVehicle() && this.canGallop) {
                ++this.gallopSoundCounter;
                if (this.gallopSoundCounter > 5 && this.gallopSoundCounter % 3 == 0) {
                    this.playGallopSound(soundType);
                }
                else if (this.gallopSoundCounter <= 5) {
                    this.playSound(SoundEvents.HORSE_STEP_WOOD, soundType.getVolume() * 0.15f, soundType.getPitch());
                }
            }
            else if (this.isWoodSoundType(soundType)) {
                this.playSound(SoundEvents.HORSE_STEP_WOOD, soundType.getVolume() * 0.15f, soundType.getPitch());
            }
            else {
                this.playSound(SoundEvents.HORSE_STEP, soundType.getVolume() * 0.15f, soundType.getPitch());
            }
        }
    }
    
    private boolean isWoodSoundType(final SoundType soundType) {
        return soundType == SoundType.WOOD || soundType == SoundType.NETHER_WOOD || soundType == SoundType.STEM || soundType == SoundType.CHERRY_WOOD || soundType == SoundType.BAMBOO_WOOD;
    }
    
    protected void playGallopSound(final SoundType soundType) {
        this.playSound(SoundEvents.HORSE_GALLOP, soundType.getVolume() * 0.15f, soundType.getPitch());
    }
    
    public static AttributeSupplier.Builder createBaseHorseAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.JUMP_STRENGTH, 0.7).add(Attributes.MAX_HEALTH, 53.0).add(Attributes.MOVEMENT_SPEED, 0.22499999403953552).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.SAFE_FALL_DISTANCE, 6.0).add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.5);
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return 6;
    }
    
    public int getMaxTemper() {
        return this.maxDomestication;
    }
    
    @Override
    public float getSoundVolume() {
        return 0.8f;
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }
    
    @Override
    public void openCustomInventoryScreen(final Player player) {
        if (!this.level().isClientSide() && (!this.isVehicle() || this.hasPassenger(player)) && this.isTamed()) {
            player.openHorseInventory(this, this.inventory);
        }
    }
    
    public InteractionResult fedFood(final Player player, final ItemStack stack) {
        final boolean flag = this.handleEating(player, stack);
        if (flag) {
            stack.consume(1, player);
        }
        return (!flag && !this.level().isClientSide()) ? InteractionResult.PASS : InteractionResult.SUCCESS_SERVER;
    }
    
    protected boolean handleEating(final Player player, final ItemStack stack) {
        boolean flag = false;
        float f = 0.0f;
        int i = 0;
        int i2 = 0;
        if (stack.is(Items.WHEAT)) {
            f = 2.0f;
            i = 20;
            i2 = 3;
        }
        else if (stack.is(Items.SUGAR)) {
            f = 1.0f;
            i = 30;
            i2 = 3;
        }
        else if (stack.is(Blocks.HAY_BLOCK.asItem())) {
            f = 20.0f;
            i = 180;
        }
        else if (stack.is(Items.APPLE)) {
            f = 3.0f;
            i = 60;
            i2 = 3;
        }
        else if (stack.is(Items.RED_MUSHROOM)) {
            f = 3.0f;
            i = 0;
            i2 = 3;
        }
        else if (stack.is(Items.CARROT)) {
            f = 3.0f;
            i = 60;
            i2 = 3;
        }
        else if (stack.is(Items.GOLDEN_CARROT)) {
            f = 4.0f;
            i = 60;
            i2 = 5;
            if (!this.level().isClientSide() && this.isTamed() && this.getAge() == 0 && !this.isInLove()) {
                flag = true;
                this.setInLove(player, stack.copy());
            }
        }
        else if (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            f = 10.0f;
            i = 240;
            i2 = 10;
            if (!this.level().isClientSide() && this.isTamed() && this.getAge() == 0 && !this.isInLove()) {
                flag = true;
                this.setInLove(player, stack.copy());
            }
        }
        if (this.getHealth() < this.getMaxHealth() && f > 0.0f) {
            this.heal(f, EntityRegainHealthEvent.RegainReason.EATING);
            flag = true;
        }
        if (this.isBaby() && i > 0) {
            this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
            if (!this.level().isClientSide()) {
                this.ageUp(i);
                flag = true;
            }
        }
        if (i2 > 0 && (flag || !this.isTamed()) && this.getTemper() < this.getMaxTemper() && !this.level().isClientSide()) {
            this.modifyTemper(i2);
            flag = true;
        }
        if (flag) {
            this.eating();
            this.gameEvent(GameEvent.EAT);
        }
        return flag;
    }
    
    protected void doPlayerRide(final Player player) {
        this.setEating(false);
        this.clearStanding();
        if (!this.level().isClientSide()) {
            player.setYRot(this.getYRot());
            player.setXRot(this.getXRot());
            player.startRiding(this);
        }
    }
    
    public boolean isImmobile() {
        return (super.isImmobile() && this.isVehicle() && this.isSaddled()) || this.isEating() || this.isStanding();
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.HORSE_FOOD);
    }
    
    private void moveTail() {
        this.tailCounter = 1;
    }
    
    @Override
    protected void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        if (this.inventory != null) {
            for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
                final ItemStack item = this.inventory.getItem(i);
                if (!item.isEmpty() && !EnchantmentHelper.has(item, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                    this.spawnAtLocation(level, item);
                }
            }
        }
    }
    
    @Override
    public void aiStep() {
        if (super.random.nextInt(200) == 0) {
            this.moveTail();
        }
        super.aiStep();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive()) {
                if (super.random.nextInt(900) == 0 && super.deathTime == 0) {
                    this.heal(1.0f, EntityRegainHealthEvent.RegainReason.REGEN);
                }
                if (this.canEatGrass()) {
                    if (!this.isEating() && !this.isVehicle() && super.random.nextInt(300) == 0 && serverLevel.getBlockState(this.blockPosition().below()).is(Blocks.GRASS_BLOCK)) {
                        this.setEating(true);
                    }
                    if (this.isEating() && ++this.eatingCounter > 50) {
                        this.eatingCounter = 0;
                        this.setEating(false);
                    }
                }
                this.followMommy(serverLevel);
            }
        }
    }
    
    protected void followMommy(final ServerLevel level) {
        if (this.isBred() && this.isBaby() && !this.isEating()) {
            final LivingEntity nearestEntity = level.getNearestEntity((Class<? extends LivingEntity>)AbstractHorse.class, AbstractHorse.MOMMY_TARGETING, (LivingEntity)this, this.getX(), this.getY(), this.getZ(), this.getBoundingBox().inflate(16.0));
            if (nearestEntity != null && this.distanceToSqr(nearestEntity) > 4.0) {
                super.navigation.createPath(nearestEntity, 0);
            }
        }
    }
    
    public boolean canEatGrass() {
        return true;
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
            this.mouthCounter = 0;
            this.setFlag(64, false);
        }
        if (this.standCounter > 0 && --this.standCounter <= 0) {
            this.clearStanding();
        }
        if (this.tailCounter > 0 && ++this.tailCounter > 8) {
            this.tailCounter = 0;
        }
        if (this.sprintCounter > 0) {
            ++this.sprintCounter;
            if (this.sprintCounter > 300) {
                this.sprintCounter = 0;
            }
        }
        this.eatAnimO = this.eatAnim;
        if (this.isEating()) {
            this.eatAnim += (1.0f - this.eatAnim) * 0.4f + 0.05f;
            if (this.eatAnim > 1.0f) {
                this.eatAnim = 1.0f;
            }
        }
        else {
            this.eatAnim += (0.0f - this.eatAnim) * 0.4f - 0.05f;
            if (this.eatAnim < 0.0f) {
                this.eatAnim = 0.0f;
            }
        }
        this.standAnimO = this.standAnim;
        if (this.isStanding()) {
            this.eatAnim = 0.0f;
            this.eatAnimO = this.eatAnim;
            this.standAnim += (1.0f - this.standAnim) * 0.4f + 0.05f;
            if (this.standAnim > 1.0f) {
                this.standAnim = 1.0f;
            }
        }
        else {
            this.allowStandSliding = false;
            this.standAnim += (0.8f * this.standAnim * this.standAnim * this.standAnim - this.standAnim) * 0.6f - 0.05f;
            if (this.standAnim < 0.0f) {
                this.standAnim = 0.0f;
            }
        }
        this.mouthAnimO = this.mouthAnim;
        if (this.getFlag(64)) {
            this.mouthAnim += (1.0f - this.mouthAnim) * 0.7f + 0.05f;
            if (this.mouthAnim > 1.0f) {
                this.mouthAnim = 1.0f;
            }
        }
        else {
            this.mouthAnim += (0.0f - this.mouthAnim) * 0.7f - 0.05f;
            if (this.mouthAnim < 0.0f) {
                this.mouthAnim = 0.0f;
            }
        }
    }
    
    public void setMouthOpen(final boolean open) {
        this.setFlag(64, open);
    }
    
    public boolean isMouthOpen() {
        return this.getFlag(64);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        if (this.isVehicle() || this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (this.isTamed() && player.isSecondaryUseActive()) {
            this.openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.isEmpty()) {
            final InteractionResult interactionResult = itemInHand.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
            if (this.isEquippableInSlot(itemInHand, EquipmentSlot.BODY) && !this.isWearingBodyArmor()) {
                this.equipBodyArmor(player, itemInHand);
                return InteractionResult.SUCCESS;
            }
        }
        this.doPlayerRide(player);
        return InteractionResult.SUCCESS;
    }
    
    private void openMouth() {
        if (!this.level().isClientSide()) {
            this.mouthCounter = 1;
            this.setFlag(64, true);
        }
    }
    
    public void setEating(final boolean eating) {
        this.setFlag(16, eating);
    }
    
    public void setStanding(final int standCounter) {
        this.setEating(false);
        this.setFlag(32, true);
        this.standCounter = standCounter;
    }
    
    public void clearStanding() {
        this.setFlag(32, false);
        this.standCounter = 0;
    }
    
    public SoundEvent getAmbientStandSound() {
        return this.getAmbientSound();
    }
    
    public void standIfPossible() {
        if (this.canPerformRearing() && (this.isEffectiveAi() || !this.level().isClientSide())) {
            this.setStanding(20);
        }
    }
    
    public void makeMad() {
        if (!this.isStanding() && !this.level().isClientSide()) {
            this.standIfPossible();
            this.makeSound(this.getAngrySound());
        }
    }
    
    public boolean tameWithName(final Player player) {
        this.setOwner(player);
        this.setTamed(true);
        if (player instanceof final ServerPlayer serverPlayer) {
            CriteriaTriggers.TAME_ANIMAL.trigger(serverPlayer, this);
        }
        this.level().broadcastEntityEvent(this, (byte)7);
        return true;
    }
    
    @Override
    protected void tickRidden(final Player player, final Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        final Vec2 riddenRotation = this.getRiddenRotation(player);
        this.setRot(riddenRotation.y, riddenRotation.x);
        final float yRot = this.getYRot();
        super.yHeadRot = yRot;
        super.yBodyRot = yRot;
        super.yRotO = yRot;
        if (this.isLocalInstanceAuthoritative()) {
            if (travelVector.z <= 0.0) {
                this.gallopSoundCounter = 0;
            }
            if (this.onGround()) {
                if (this.playerJumpPendingScale > 0.0f && !this.isJumping()) {
                    this.executeRidersJump(this.playerJumpPendingScale, travelVector);
                }
                this.playerJumpPendingScale = 0.0f;
            }
        }
    }
    
    protected Vec2 getRiddenRotation(final LivingEntity entity) {
        return new Vec2(entity.getXRot() * 0.5f, entity.getYRot());
    }
    
    @Override
    protected void addPassenger(final Entity passenger) {
        super.addPassenger(passenger);
        passenger.absSnapRotationTo(this.getViewYRot(0.0f), this.getViewXRot(0.0f));
    }
    
    @Override
    protected Vec3 getRiddenInput(final Player player, final Vec3 travelVector) {
        if (this.onGround() && this.playerJumpPendingScale == 0.0f && this.isStanding() && !this.allowStandSliding) {
            return Vec3.ZERO;
        }
        final float f = player.xxa * 0.5f;
        float f2 = player.zza;
        if (f2 <= 0.0f) {
            f2 *= 0.25f;
        }
        return new Vec3(f, 0.0, f2);
    }
    
    @Override
    protected float getRiddenSpeed(final Player player) {
        return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }
    
    protected void executeRidersJump(final float playerJumpPendingScale, final Vec3 travelVector) {
        final double d = this.getJumpPower(playerJumpPendingScale);
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(deltaMovement.x, d, deltaMovement.z);
        super.needsSync = true;
        if (travelVector.z > 0.0) {
            final float sin = Mth.sin(this.getYRot() * 0.017453292f);
            final float cos = Mth.cos(this.getYRot() * 0.017453292f);
            this.setDeltaMovement(this.getDeltaMovement().add(-0.4f * sin * playerJumpPendingScale, 0.0, 0.4f * cos * playerJumpPendingScale));
        }
    }
    
    protected void playJumpSound() {
        this.playSound(SoundEvents.HORSE_JUMP, 0.4f, 1.0f);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("EatingHaystack", this.isEating());
        output.putBoolean("Bred", this.isBred());
        output.putInt("Temper", this.getTemper());
        output.putBoolean("Tame", this.isTamed());
        EntityReference.store(this.owner, output, "Owner");
        output.putInt("Bukkit.MaxDomestication", this.maxDomestication);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setEating(input.getBooleanOr("EatingHaystack", false));
        this.setBred(input.getBooleanOr("Bred", false));
        this.setTemper(input.getIntOr("Temper", 0));
        this.setTamed(input.getBooleanOr("Tame", false));
        this.owner = EntityReference.readWithOldOwnerConversion(input, "Owner", this.level());
        this.maxDomestication = input.getIntOr("Bukkit.MaxDomestication", (this instanceof Llama) ? 30 : 100);
    }
    
    @Override
    public boolean canMate(final Animal partner) {
        return false;
    }
    
    protected boolean canParent() {
        return !this.isVehicle() && !this.isPassenger() && this.isTamed() && !this.isBaby() && this.getHealth() >= this.getMaxHealth() && this.isInLove();
    }
    
    public boolean isMobControlled() {
        return false;
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }
    
    protected void setOffspringAttributes(final AgeableMob parent, final AbstractHorse child) {
        this.setOffspringAttribute(parent, child, Attributes.MAX_HEALTH, AbstractHorse.MIN_HEALTH, AbstractHorse.MAX_HEALTH);
        this.setOffspringAttribute(parent, child, Attributes.JUMP_STRENGTH, AbstractHorse.MIN_JUMP_STRENGTH, AbstractHorse.MAX_JUMP_STRENGTH);
        this.setOffspringAttribute(parent, child, Attributes.MOVEMENT_SPEED, AbstractHorse.MIN_MOVEMENT_SPEED, AbstractHorse.MAX_MOVEMENT_SPEED);
    }
    
    private void setOffspringAttribute(final AgeableMob parent, final AbstractHorse child, final Holder<Attribute> attribute, final double min, final double max) {
        final double d = createOffspringAttribute(this.getAttributeBaseValue(attribute), parent.getAttributeBaseValue(attribute), min, max, super.random);
        child.getAttribute(attribute).setBaseValue(d);
    }
    
    static double createOffspringAttribute(double value1, double value2, final double min, final double max, final RandomSource random) {
        if (max <= min) {
            throw new IllegalArgumentException("Incorrect range for an attribute");
        }
        value1 = Mth.clamp(value1, min, max);
        value2 = Mth.clamp(value2, min, max);
        final double d = 0.15 * (max - min);
        final double d2 = Math.abs(value1 - value2) + d * 2.0;
        final double d3 = (value1 + value2) / 2.0;
        final double d4 = (random.nextDouble() + random.nextDouble() + random.nextDouble()) / 3.0 - 0.5;
        final double d5 = d3 + d2 * d4;
        if (d5 > max) {
            final double d6 = d5 - max;
            return max - d6;
        }
        if (d5 < min) {
            final double d6 = min - d5;
            return min + d6;
        }
        return d5;
    }
    
    public float getEatAnim(final float partialTick) {
        return Mth.lerp(partialTick, this.eatAnimO, this.eatAnim);
    }
    
    public float getStandAnim(final float partialTick) {
        return Mth.lerp(partialTick, this.standAnimO, this.standAnim);
    }
    
    public float getMouthAnim(final float partialTick) {
        return Mth.lerp(partialTick, this.mouthAnimO, this.mouthAnim);
    }
    
    @Override
    public void onPlayerJump(int jumpPower) {
        if (this.isSaddled()) {
            if (jumpPower < 0) {
                jumpPower = 0;
            }
            else {
                this.allowStandSliding = true;
                this.standIfPossible();
            }
            this.playerJumpPendingScale = this.getPlayerJumpPendingScale(jumpPower);
        }
    }
    
    @Override
    public boolean canJump() {
        return this.isSaddled();
    }
    
    @Override
    public void handleStartJump(final int jumpPower) {
        float power;
        if (jumpPower >= 90) {
            power = 1.0f;
        }
        else {
            power = 0.4f + 0.4f * jumpPower / 90.0f;
        }
        if (!CraftEventFactory.callHorseJumpEvent(this, power)) {
            return;
        }
        this.allowStandSliding = true;
        this.standIfPossible();
        this.playJumpSound();
    }
    
    @Override
    public void handleStopJump() {
    }
    
    protected void spawnTamingParticles(final boolean tamed) {
        final ParticleOptions particleOptions = tamed ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        for (int i = 0; i < 7; ++i) {
            final double d = super.random.nextGaussian() * 0.02;
            final double d2 = super.random.nextGaussian() * 0.02;
            final double d3 = super.random.nextGaussian() * 0.02;
            this.level().addParticle(particleOptions, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d, d2, d3);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 7) {
            this.spawnTamingParticles(true);
        }
        else if (id == 6) {
            this.spawnTamingParticles(false);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    protected void positionRider(final Entity passenger, final MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (passenger instanceof final LivingEntity livingEntity) {
            livingEntity.yBodyRot = super.yBodyRot;
        }
    }
    
    protected static float generateMaxHealth(final IntUnaryOperator operator) {
        return 15.0f + operator.applyAsInt(8) + operator.applyAsInt(9);
    }
    
    protected static double generateJumpStrength(final DoubleSupplier supplier) {
        return 0.4000000059604645 + supplier.getAsDouble() * 0.2 + supplier.getAsDouble() * 0.2 + supplier.getAsDouble() * 0.2;
    }
    
    protected static double generateSpeed(final DoubleSupplier supplier) {
        return (0.44999998807907104 + supplier.getAsDouble() * 0.3 + supplier.getAsDouble() * 0.3 + supplier.getAsDouble() * 0.3) * 0.25;
    }
    
    @Override
    public boolean onClimbable() {
        return false;
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        final int i = slot - 500;
        return (i >= 0 && i < this.inventory.getContainerSize()) ? this.inventory.getSlot(i) : super.getSlot(slot);
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled()) {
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
        return (this.isSaddled() && this.getFirstPassenger() instanceof Player) || super.hasControllingPassenger();
    }
    
    private Vec3 getDismountLocationInDirection(final Vec3 direction, final LivingEntity passenger) {
        final double d = this.getX() + direction.x;
        final double d2 = this.getBoundingBox().minY;
        final double d3 = this.getZ() + direction.z;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Pose pose : passenger.getDismountPoses()) {
            mutableBlockPos.set(d, d2, d3);
            final double d4 = this.getBoundingBox().maxY + 0.75;
            do {
                final double blockFloorHeight = this.level().getBlockFloorHeight(mutableBlockPos);
                if (mutableBlockPos.getY() + blockFloorHeight > d4) {
                    break;
                }
                if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                    final AABB localBoundsForPose = passenger.getLocalBoundsForPose(pose);
                    final Vec3 vec3 = new Vec3(d, mutableBlockPos.getY() + blockFloorHeight, d3);
                    if (DismountHelper.canDismountTo(this.level(), passenger, localBoundsForPose.move(vec3))) {
                        passenger.setPose(pose);
                        return vec3;
                    }
                }
                mutableBlockPos.move(Direction.UP);
            } while (mutableBlockPos.getY() < d4);
        }
        return null;
    }
    
    @Override
    public Vec3 getDismountLocationForPassenger(final LivingEntity livingEntity) {
        final Vec3 collisionHorizontalEscapeVector = Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), this.getYRot() + ((livingEntity.getMainArm() == HumanoidArm.RIGHT) ? 90.0f : -90.0f));
        final Vec3 dismountLocationInDirection = this.getDismountLocationInDirection(collisionHorizontalEscapeVector, livingEntity);
        if (dismountLocationInDirection != null) {
            return dismountLocationInDirection;
        }
        final Vec3 collisionHorizontalEscapeVector2 = Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), this.getYRot() + ((livingEntity.getMainArm() == HumanoidArm.LEFT) ? 90.0f : -90.0f));
        final Vec3 dismountLocationInDirection2 = this.getDismountLocationInDirection(collisionHorizontalEscapeVector2, livingEntity);
        return (dismountLocationInDirection2 != null) ? dismountLocationInDirection2 : this.position();
    }
    
    protected void randomizeAttributes(final RandomSource random) {
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        if (spawnGroupData == null) {
            spawnGroupData = new AgeableMobGroupData(0.2f);
        }
        this.randomizeAttributes(level.getRandom());
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public boolean hasInventoryChanged(final Container oldInventory) {
        return this.inventory != oldInventory;
    }
    
    public int getAmbientStandInterval() {
        return this.getAmbientSoundInterval();
    }
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(new Vec3(0.0, 0.15 * this.standAnimO * partialTick, -0.7 * this.standAnimO * partialTick).yRot(-this.getYRot() * 0.017453292f));
    }
    
    public int getInventoryColumns() {
        return 0;
    }
    
    static {
        MIN_MOVEMENT_SPEED = (float)generateSpeed(() -> 0.0);
        MAX_MOVEMENT_SPEED = (float)generateSpeed(() -> 1.0);
        MIN_JUMP_STRENGTH = (float)generateJumpStrength(() -> 0.0);
        MAX_JUMP_STRENGTH = (float)generateJumpStrength(() -> 1.0);
        MIN_HEALTH = generateMaxHealth(i -> 0);
        MAX_HEALTH = generateMaxHealth(i -> i - 1);
        PARENT_HORSE_SELECTOR = ((entity, level) -> {
            final boolean b;
            if (entity instanceof final AbstractHorse abstractHorse) {
                if (abstractHorse.isBred()) {
                    return b;
                }
            }
            return b;
        });
        MOMMY_TARGETING = TargetingConditions.forNonCombat().range(16.0).ignoreLineOfSight().selector(AbstractHorse.PARENT_HORSE_SELECTOR);
        DATA_ID_FLAGS = SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.BYTE);
    }
    
    class MountPanicGoal extends PanicGoal
    {
        public MountPanicGoal(final double speedModifier) {
            super(AbstractHorse.this, speedModifier);
        }
        
        public boolean shouldPanic() {
            return !AbstractHorse.this.isMobControlled() && super.shouldPanic();
        }
    }
}
