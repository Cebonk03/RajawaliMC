// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.fox;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.tags.BiomeTags;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.JumpGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import org.bukkit.event.entity.EntityBreedEvent;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import java.util.EnumSet;
import java.util.Iterator;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.entity.EntityDeathEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.util.Mth;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import io.papermc.paper.event.entity.EntityToggleSitEvent;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.List;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public class Fox extends Animal
{
    public static final EntityDataAccessor<Integer> DATA_TYPE_ID;
    public static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    private static final int FLAG_SITTING = 1;
    public static final int FLAG_CROUCHING = 4;
    public static final int FLAG_INTERESTED = 8;
    public static final int FLAG_POUNCING = 16;
    private static final int FLAG_SLEEPING = 32;
    private static final int FLAG_FACEPLANTED = 64;
    private static final int FLAG_DEFENDING = 128;
    public static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_TRUSTED_ID_0;
    public static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_TRUSTED_ID_1;
    static final Predicate<ItemEntity> ALLOWED_ITEMS;
    private static final Predicate<Entity> TRUSTED_TARGET_SELECTOR;
    static final Predicate<Entity> STALKABLE_PREY;
    private static final Predicate<Entity> AVOID_PLAYERS;
    private static final int MIN_TICKS_BEFORE_EAT = 600;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final Codec<List<EntityReference<LivingEntity>>> TRUSTED_LIST_CODEC;
    private static final boolean DEFAULT_SLEEPING = false;
    private static final boolean DEFAULT_SITTING = false;
    private static final boolean DEFAULT_CROUCHING = false;
    private Goal landTargetGoal;
    private Goal turtleEggTargetGoal;
    private Goal fishTargetGoal;
    private float interestedAngle;
    private float interestedAngleO;
    float crouchAmount;
    float crouchAmountO;
    private int ticksSinceEaten;
    
    public Fox(final EntityType<? extends Fox> type, final Level level) {
        super(type, level);
        super.lookControl = new FoxLookControl();
        super.moveControl = new FoxMoveControl();
        this.setPathfindingMalus(PathType.DANGER_OTHER, 0.0f);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, 0.0f);
        this.setCanPickUpLoot(true);
        this.getNavigation().setRequiredPathLength(32.0f);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Fox.DATA_TRUSTED_ID_0, Optional.empty());
        builder.define(Fox.DATA_TRUSTED_ID_1, Optional.empty());
        builder.define(Fox.DATA_TYPE_ID, Variant.DEFAULT.getId());
        builder.define(Fox.DATA_FLAGS_ID, (Byte)0);
    }
    
    @Override
    protected void registerGoals() {
        this.landTargetGoal = new NearestAttackableTargetGoal<Object>(this, Animal.class, 10, false, false, (entity, level) -> entity instanceof Chicken || entity instanceof Rabbit);
        this.turtleEggTargetGoal = new NearestAttackableTargetGoal<Object>(this, Turtle.class, 10, false, false, Turtle.BABY_ON_LAND_SELECTOR);
        this.fishTargetGoal = new NearestAttackableTargetGoal<Object>(this, AbstractFish.class, 20, false, false, (entity, level) -> entity instanceof AbstractSchoolingFish);
        super.goalSelector.addGoal(0, new FoxFloatGoal());
        super.goalSelector.addGoal(0, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
        super.goalSelector.addGoal(1, new FaceplantGoal());
        super.goalSelector.addGoal(2, new FoxPanicGoal(2.2));
        super.goalSelector.addGoal(3, new FoxBreedGoal(1.0));
        super.goalSelector.addGoal(4, new AvoidEntityGoal<Object>(this, Player.class, 16.0f, 1.6, 1.4, entity -> Fox.AVOID_PLAYERS.test(entity) && !this.trusts(entity) && !this.isDefending()));
        super.goalSelector.addGoal(4, new AvoidEntityGoal<Object>(this, Wolf.class, 8.0f, 1.6, 1.4, livingEntity -> !((Wolf)livingEntity).isTame() && !this.isDefending()));
        super.goalSelector.addGoal(4, new AvoidEntityGoal<Object>(this, PolarBear.class, 8.0f, 1.6, 1.4, livingEntity -> !this.isDefending()));
        super.goalSelector.addGoal(5, new StalkPreyGoal());
        super.goalSelector.addGoal(6, new FoxPounceGoal());
        super.goalSelector.addGoal(6, new SeekShelterGoal(1.25));
        super.goalSelector.addGoal(7, new FoxMeleeAttackGoal(1.2000000476837158, true));
        super.goalSelector.addGoal(7, new SleepGoal());
        super.goalSelector.addGoal(8, new FoxFollowParentGoal(this, 1.25));
        super.goalSelector.addGoal(9, new FoxStrollThroughVillageGoal(32, 200));
        super.goalSelector.addGoal(10, new FoxEatBerriesGoal(1.2000000476837158, 12, 1));
        super.goalSelector.addGoal(10, new LeapAtTargetGoal(this, 0.4f));
        super.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(11, new FoxSearchForItemsGoal());
        super.goalSelector.addGoal(12, new FoxLookAtPlayerGoal(this, Player.class, 24.0f));
        super.goalSelector.addGoal(13, new PerchAndSearchGoal());
        super.targetSelector.addGoal(3, new DefendTrustedTargetGoal(LivingEntity.class, false, false, (entity, level) -> Fox.TRUSTED_TARGET_SELECTOR.test(entity) && !this.trusts(entity)));
    }
    
    @Override
    public void aiStep() {
        if (!this.level().isClientSide() && this.isAlive() && this.isEffectiveAi()) {
            ++this.ticksSinceEaten;
            final ItemStack itemBySlot = this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (this.canEat(itemBySlot)) {
                if (this.ticksSinceEaten > 600) {
                    final ItemStack itemStack = itemBySlot.finishUsingItem(this.level(), this);
                    if (!itemStack.isEmpty()) {
                        this.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
                    }
                    this.ticksSinceEaten = 0;
                }
                else if (this.ticksSinceEaten > 560 && super.random.nextFloat() < 0.1f) {
                    this.playEatingSound();
                    this.level().broadcastEntityEvent(this, (byte)45);
                }
            }
            final LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive()) {
                this.setIsCrouching(false);
                this.setIsInterested(false);
            }
        }
        if (this.isSleeping() || this.isImmobile()) {
            super.jumping = false;
            super.xxa = 0.0f;
            super.zza = 0.0f;
        }
        super.aiStep();
        if (this.isDefending() && super.random.nextFloat() < 0.05f) {
            this.playSound(SoundEvents.FOX_AGGRO, 1.0f, 1.0f);
        }
    }
    
    @Override
    protected boolean isImmobile() {
        return this.isDeadOrDying();
    }
    
    private boolean canEat(final ItemStack stack) {
        return this.isConsumableFood(stack) && this.getTarget() == null && this.onGround() && !this.isSleeping();
    }
    
    private boolean isConsumableFood(final ItemStack stack) {
        return stack.has(DataComponents.FOOD) && stack.has(DataComponents.CONSUMABLE);
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (random.nextFloat() < 0.2f) {
            final float randomFloat = random.nextFloat();
            ItemStack itemStack;
            if (randomFloat < 0.05f) {
                itemStack = new ItemStack(Items.EMERALD);
            }
            else if (randomFloat < 0.2f) {
                itemStack = new ItemStack(Items.EGG);
            }
            else if (randomFloat < 0.4f) {
                itemStack = (random.nextBoolean() ? new ItemStack(Items.RABBIT_FOOT) : new ItemStack(Items.RABBIT_HIDE));
            }
            else if (randomFloat < 0.6f) {
                itemStack = new ItemStack(Items.WHEAT);
            }
            else if (randomFloat < 0.8f) {
                itemStack = new ItemStack(Items.LEATHER);
            }
            else {
                itemStack = new ItemStack(Items.FEATHER);
            }
            this.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 45) {
            final ItemStack itemBySlot = this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!itemBySlot.isEmpty()) {
                for (int i = 0; i < 8; ++i) {
                    final Vec3 vec3 = new Vec3((super.random.nextFloat() - 0.5) * 0.1, super.random.nextFloat() * 0.1 + 0.1, 0.0).xRot(-this.getXRot() * 0.017453292f).yRot(-this.getYRot() * 0.017453292f);
                    this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, itemBySlot), this.getX() + this.getLookAngle().x / 2.0, this.getY(), this.getZ() + this.getLookAngle().z / 2.0, vec3.x, vec3.y + 0.05, vec3.z);
                }
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.SAFE_FALL_DISTANCE, 5.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }
    
    @Override
    public Fox getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Fox fox = EntityType.FOX.create(level, EntitySpawnReason.BREEDING);
        if (fox != null) {
            fox.setVariant(super.random.nextBoolean() ? this.getVariant() : ((Fox)partner).getVariant());
        }
        return fox;
    }
    
    public static boolean checkFoxSpawnRules(final EntityType<Fox> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.FOXES_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        final Holder<Biome> biome = level.getBiome(this.blockPosition());
        Variant variant = Variant.byBiome(biome);
        boolean flag = false;
        if (spawnGroupData instanceof final FoxGroupData foxGroupData) {
            variant = foxGroupData.variant;
            if (foxGroupData.getGroupSize() >= 2) {
                flag = true;
            }
        }
        else {
            spawnGroupData = new FoxGroupData(variant);
        }
        this.setVariant(variant);
        if (flag) {
            this.setAge(-24000);
        }
        if (level instanceof ServerLevel) {
            this.setTargetGoals();
        }
        if (!super.disableDefaultEquipmentPopulation) {
            this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    private void setTargetGoals() {
        if (this.getVariant() == Variant.RED) {
            super.targetSelector.addGoal(4, this.landTargetGoal);
            super.targetSelector.addGoal(4, this.turtleEggTargetGoal);
            super.targetSelector.addGoal(6, this.fishTargetGoal);
        }
        else {
            super.targetSelector.addGoal(4, this.fishTargetGoal);
            super.targetSelector.addGoal(6, this.landTargetGoal);
            super.targetSelector.addGoal(6, this.turtleEggTargetGoal);
        }
    }
    
    @Override
    protected void playEatingSound() {
        this.playSound(SoundEvents.FOX_EAT, 1.0f, 1.0f);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Fox.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    public Variant getVariant() {
        return Variant.byId(super.entityData.get(Fox.DATA_TYPE_ID));
    }
    
    public void setVariant(final Variant variant) {
        super.entityData.set(Fox.DATA_TYPE_ID, variant.getId());
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.FOX_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.FOX_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.FOX_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.FOX_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    public List<EntityReference<LivingEntity>> getTrustedEntities() {
        final Optional<EntityReference<LivingEntity>> e0 = super.entityData.get(Fox.DATA_TRUSTED_ID_0);
        final Optional<EntityReference<LivingEntity>> e2 = super.entityData.get(Fox.DATA_TRUSTED_ID_1);
        final boolean e0Present = e0.isPresent();
        final boolean e1Present = e2.isPresent();
        if (e0Present && e1Present) {
            return (List<EntityReference<LivingEntity>>)List.of(e0.get(), e2.get());
        }
        if (e0Present) {
            return (List<EntityReference<LivingEntity>>)List.of(e0.get());
        }
        if (e1Present) {
            return (List<EntityReference<LivingEntity>>)List.of(e2.get());
        }
        return List.of();
    }
    
    void addTrustedEntity(final LivingEntity entity) {
        this.addTrustedEntity(EntityReference.of(entity));
    }
    
    private void addTrustedEntity(final EntityReference<LivingEntity> entityReference) {
        if (super.entityData.get(Fox.DATA_TRUSTED_ID_0).isPresent()) {
            super.entityData.set(Fox.DATA_TRUSTED_ID_1, Optional.of(entityReference));
        }
        else {
            super.entityData.set(Fox.DATA_TRUSTED_ID_0, Optional.of(entityReference));
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Trusted", Fox.TRUSTED_LIST_CODEC, this.getTrustedEntities());
        output.putBoolean("Sleeping", this.isSleeping());
        output.store("Type", Variant.CODEC, this.getVariant());
        output.putBoolean("Sitting", this.isSitting());
        output.putBoolean("Crouching", this.isCrouching());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.clearTrusted();
        input.read("Trusted", Fox.TRUSTED_LIST_CODEC).orElse(List.of()).forEach(this::addTrustedEntity);
        this.setSleeping(input.getBooleanOr("Sleeping", false));
        this.setVariant(input.read("Type", Variant.CODEC).orElse(Variant.DEFAULT));
        this.setSitting(input.getBooleanOr("Sitting", false), false);
        this.setIsCrouching(input.getBooleanOr("Crouching", false));
        if (this.level() instanceof ServerLevel) {
            this.setTargetGoals();
        }
    }
    
    private void clearTrusted() {
        super.entityData.set(Fox.DATA_TRUSTED_ID_0, Optional.empty());
        super.entityData.set(Fox.DATA_TRUSTED_ID_1, Optional.empty());
    }
    
    public boolean isSitting() {
        return this.getFlag(1);
    }
    
    public void setSitting(final boolean sitting) {
        this.setSitting(sitting, true);
    }
    
    public void setSitting(final boolean sitting, final boolean fireEvent) {
        if (fireEvent && !new EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) {
            return;
        }
        this.setFlag(1, sitting);
    }
    
    public boolean isFaceplanted() {
        return this.getFlag(64);
    }
    
    public void setFaceplanted(final boolean faceplanted) {
        this.setFlag(64, faceplanted);
    }
    
    public boolean isDefending() {
        return this.getFlag(128);
    }
    
    public void setDefending(final boolean defending) {
        this.setFlag(128, defending);
    }
    
    @Override
    public boolean isSleeping() {
        return this.getFlag(32);
    }
    
    public void setSleeping(final boolean sleeping) {
        this.setFlag(32, sleeping);
    }
    
    private void setFlag(final int flagId, final boolean value) {
        if (value) {
            super.entityData.set(Fox.DATA_FLAGS_ID, (byte)(super.entityData.get(Fox.DATA_FLAGS_ID) | flagId));
        }
        else {
            super.entityData.set(Fox.DATA_FLAGS_ID, (byte)(super.entityData.get(Fox.DATA_FLAGS_ID) & ~flagId));
        }
    }
    
    private boolean getFlag(final int flagId) {
        return (super.entityData.get(Fox.DATA_FLAGS_ID) & flagId) != 0x0;
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && this.canPickUpLoot();
    }
    
    @Override
    public boolean canHoldItem(final ItemStack stack) {
        final ItemStack itemBySlot = this.getItemBySlot(EquipmentSlot.MAINHAND);
        return itemBySlot.isEmpty() || (this.ticksSinceEaten > 0 && this.isConsumableFood(stack) && !this.isConsumableFood(itemBySlot));
    }
    
    private void spitOutItem(final ItemStack stack) {
        if (!stack.isEmpty() && !this.level().isClientSide()) {
            final ItemEntity itemEntity = new ItemEntity(this.level(), this.getX() + this.getLookAngle().x, this.getY() + 1.0, this.getZ() + this.getLookAngle().z, stack);
            itemEntity.setPickUpDelay(40);
            itemEntity.setThrower(this);
            this.playSound(SoundEvents.FOX_SPIT, 1.0f, 1.0f);
            this.spawnAtLocation((ServerLevel)this.level(), itemEntity);
        }
    }
    
    private void dropItemStack(final ItemStack stack) {
        final ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
        this.spawnAtLocation((ServerLevel)this.level(), itemEntity);
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        ItemStack item = entity.getItem();
        if (!CraftEventFactory.callEntityPickupItemEvent(this, entity, item.getCount() - 1, !this.canHoldItem(item)).isCancelled()) {
            item = entity.getItem();
            final int count = item.getCount();
            if (count > 1) {
                this.dropItemStack(item.split(count - 1));
            }
            this.spitOutItem(this.getItemBySlot(EquipmentSlot.MAINHAND));
            this.onItemPickup(entity);
            this.setItemSlot(EquipmentSlot.MAINHAND, item.split(1));
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.take(entity, item.getCount());
            entity.discard(EntityRemoveEvent.Cause.PICKUP);
            this.ticksSinceEaten = 0;
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.isEffectiveAi()) {
            final boolean isInWater = this.isInWater();
            if (isInWater || this.getTarget() != null || this.level().isThundering()) {
                this.wakeUp();
            }
            if (isInWater || this.isSleeping()) {
                this.setSitting(false);
            }
            if (this.isFaceplanted() && this.level().random.nextFloat() < 0.2f) {
                final BlockPos blockPos = this.blockPosition();
                final BlockState blockState = this.level().getBlockState(blockPos);
                this.level().levelEvent(2001, blockPos, Block.getId(blockState));
            }
        }
        this.interestedAngleO = this.interestedAngle;
        if (this.isInterested()) {
            this.interestedAngle += (1.0f - this.interestedAngle) * 0.4f;
        }
        else {
            this.interestedAngle += (0.0f - this.interestedAngle) * 0.4f;
        }
        this.crouchAmountO = this.crouchAmount;
        if (this.isCrouching()) {
            this.crouchAmount += 0.2f;
            if (this.crouchAmount > 3.0f) {
                this.crouchAmount = 3.0f;
            }
        }
        else {
            this.crouchAmount = 0.0f;
        }
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.FOX_FOOD);
    }
    
    @Override
    protected void onOffspringSpawnedFromEgg(final Player player, final Mob child) {
        ((Fox)child).addTrustedEntity(player);
    }
    
    public boolean isPouncing() {
        return this.getFlag(16);
    }
    
    public void setIsPouncing(final boolean isPouncing) {
        this.setFlag(16, isPouncing);
    }
    
    public boolean isFullyCrouched() {
        return this.crouchAmount == 3.0f;
    }
    
    public void setIsCrouching(final boolean isCrouching) {
        this.setFlag(4, isCrouching);
    }
    
    @Override
    public boolean isCrouching() {
        return this.getFlag(4);
    }
    
    public void setIsInterested(final boolean isInterested) {
        this.setFlag(8, isInterested);
    }
    
    public boolean isInterested() {
        return this.getFlag(8);
    }
    
    public float getHeadRollAngle(final float partialTick) {
        return Mth.lerp(partialTick, this.interestedAngleO, this.interestedAngle) * 0.11f * 3.1415927f;
    }
    
    public float getCrouchAmount(final float partialTick) {
        return Mth.lerp(partialTick, this.crouchAmountO, this.crouchAmount);
    }
    
    @Override
    public boolean setTarget(final LivingEntity target, final EntityTargetEvent.TargetReason reason) {
        if (this.isDefending() && target == null) {
            this.setDefending(false);
        }
        return super.setTarget(target, reason);
    }
    
    void wakeUp() {
        this.setSleeping(false);
    }
    
    void clearStates() {
        this.setIsInterested(false);
        this.setIsCrouching(false);
        this.setSitting(false);
        this.setSleeping(false);
        this.setDefending(false);
        this.setFaceplanted(false);
    }
    
    boolean canMove() {
        return !this.isSleeping() && !this.isSitting() && !this.isFaceplanted();
    }
    
    @Override
    public void playAmbientSound() {
        final SoundEvent ambientSound = this.getAmbientSound();
        if (ambientSound == SoundEvents.FOX_SCREECH) {
            this.playSound(ambientSound, 2.0f, this.getVoicePitch());
        }
        else {
            super.playAmbientSound();
        }
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return SoundEvents.FOX_SLEEP;
        }
        if (!this.level().isBrightOutside() && super.random.nextFloat() < 0.1f) {
            final List<Player> entitiesOfClass = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0, 16.0, 16.0), (Predicate<? super Player>)EntitySelector.NO_SPECTATORS);
            if (entitiesOfClass.isEmpty()) {
                return SoundEvents.FOX_SCREECH;
            }
        }
        return SoundEvents.FOX_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.FOX_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
    
    boolean trusts(final LivingEntity entity) {
        final Optional<EntityReference<LivingEntity>> e0 = super.entityData.get(Fox.DATA_TRUSTED_ID_0);
        if (e0.isPresent() && e0.get().matches(entity)) {
            return true;
        }
        final Optional<EntityReference<LivingEntity>> e2 = super.entityData.get(Fox.DATA_TRUSTED_ID_1);
        return e2.isPresent() && e2.get().matches(entity);
    }
    
    @Override
    protected boolean shouldSkipLoot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND;
    }
    
    @Override
    protected EntityDeathEvent dropAllDeathLoot(final ServerLevel level, final DamageSource damageSource) {
        final ItemStack itemBySlot = this.getItemBySlot(EquipmentSlot.MAINHAND);
        boolean releaseMouth = false;
        if (!itemBySlot.isEmpty() && level.getGameRules().get(GameRules.MOB_DROPS)) {
            this.spawnAtLocation(level, itemBySlot);
            releaseMouth = true;
        }
        final EntityDeathEvent deathEvent = super.dropAllDeathLoot(level, damageSource);
        if (deathEvent == null || deathEvent.isCancelled()) {
            return deathEvent;
        }
        if (releaseMouth) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        return deathEvent;
    }
    
    public static boolean isPathClear(final Fox fox, final LivingEntity livingEntity) {
        final double d = livingEntity.getZ() - fox.getZ();
        final double d2 = livingEntity.getX() - fox.getX();
        final double d3 = d / d2;
        final int i = 6;
        for (int i2 = 0; i2 < 6; ++i2) {
            final double d4 = (d3 == 0.0) ? 0.0 : (d * (i2 / 6.0f));
            final double d5 = (d3 == 0.0) ? (d2 * (i2 / 6.0f)) : (d4 / d3);
            for (int i3 = 1; i3 < 4; ++i3) {
                if (!fox.level().getBlockState(BlockPos.containing(fox.getX() + d5, fox.getY() + i3, fox.getZ() + d4)).canBeReplaced()) {
                    return false;
                }
            }
        }
        return true;
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.55f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    static {
        DATA_TYPE_ID = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.INT);
        DATA_FLAGS_ID = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.BYTE);
        DATA_TRUSTED_ID_0 = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
        DATA_TRUSTED_ID_1 = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
        ALLOWED_ITEMS = (item -> !item.hasPickUpDelay() && item.isAlive());
        TRUSTED_TARGET_SELECTOR = (entity -> {
            final boolean b;
            if (entity instanceof final LivingEntity livingEntity) {
                if (livingEntity.getLastHurtMob() != null && livingEntity.getLastHurtMobTimestamp() < livingEntity.tickCount + 600) {
                    return b;
                }
            }
            return b;
        });
        STALKABLE_PREY = (entity -> entity instanceof Chicken || entity instanceof Rabbit);
        AVOID_PLAYERS = (entity -> !entity.isDiscrete() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity));
        BABY_DIMENSIONS = EntityType.FOX.getDimensions().scale(0.5f).withEyeHeight(0.2975f);
        TRUSTED_LIST_CODEC = EntityReference.codec().listOf();
    }
    
    class DefendTrustedTargetGoal extends NearestAttackableTargetGoal<LivingEntity>
    {
        private LivingEntity trustedLastHurtBy;
        private LivingEntity trustedLastHurt;
        private int timestamp;
        
        public DefendTrustedTargetGoal(final Class<LivingEntity> targetType, final boolean mustSee, final boolean mustReach, final TargetingConditions.Selector selector) {
            super(Fox.this, targetType, 10, mustSee, mustReach, selector);
        }
        
        @Override
        public boolean canUse() {
            if (super.randomInterval > 0 && super.mob.getRandom().nextInt(super.randomInterval) != 0) {
                return false;
            }
            final ServerLevel serverLevel = Goal.getServerLevel(Fox.this.level());
            for (final EntityReference<LivingEntity> entityReference : Fox.this.getTrustedEntities()) {
                final LivingEntity livingEntity = entityReference.getEntity(serverLevel, LivingEntity.class);
                if (livingEntity != null) {
                    this.trustedLastHurt = livingEntity;
                    this.trustedLastHurtBy = livingEntity.getLastHurtByMob();
                    final int lastHurtByMobTimestamp = livingEntity.getLastHurtByMobTimestamp();
                    return lastHurtByMobTimestamp != this.timestamp && this.canAttack(this.trustedLastHurtBy, super.targetConditions);
                }
            }
            return false;
        }
        
        @Override
        public void start() {
            this.setTarget(this.trustedLastHurtBy);
            super.target = this.trustedLastHurtBy;
            if (this.trustedLastHurt != null) {
                this.timestamp = this.trustedLastHurt.getLastHurtByMobTimestamp();
            }
            Fox.this.playSound(SoundEvents.FOX_AGGRO, 1.0f, 1.0f);
            Fox.this.setDefending(true);
            Fox.this.wakeUp();
            super.start();
        }
    }
    
    class FaceplantGoal extends Goal
    {
        int countdown;
        
        public FaceplantGoal() {
            this.setFlags(EnumSet.of(Flag.LOOK, Flag.JUMP, Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            return Fox.this.isFaceplanted();
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.canUse() && this.countdown > 0;
        }
        
        @Override
        public void start() {
            this.countdown = this.adjustedTickDelay(40);
        }
        
        @Override
        public void stop() {
            Fox.this.setFaceplanted(false);
        }
        
        @Override
        public void tick() {
            --this.countdown;
        }
    }
    
    public class FoxAlertableEntitiesSelector implements TargetingConditions.Selector
    {
        @Override
        public boolean test(final LivingEntity entity, final ServerLevel level) {
            if (entity instanceof Fox) {
                return false;
            }
            if (entity instanceof Chicken || entity instanceof Rabbit || entity instanceof Monster) {
                return true;
            }
            boolean b;
            if (entity instanceof final TamableAnimal tamableAnimal) {
                b = !tamableAnimal.isTame();
            }
            else {
                Label_0112: {
                    if (entity instanceof final Player player) {
                        if (player.isSpectator() || player.isCreative()) {
                            break Label_0112;
                        }
                    }
                    if (!Fox.this.trusts(entity) && !entity.isSleeping() && !entity.isDiscrete()) {
                        b = true;
                        return b;
                    }
                }
                b = false;
            }
            return b;
        }
    }
    
    abstract class FoxBehaviorGoal extends Goal
    {
        private final TargetingConditions alertableTargeting;
        
        FoxBehaviorGoal() {
            this.alertableTargeting = TargetingConditions.forCombat().range(12.0).ignoreLineOfSight().selector(new FoxAlertableEntitiesSelector());
        }
        
        protected boolean hasShelter() {
            final BlockPos blockPos = BlockPos.containing(Fox.this.getX(), Fox.this.getBoundingBox().maxY, Fox.this.getZ());
            return !Fox.this.level().canSeeSky(blockPos) && Fox.this.getWalkTargetValue(blockPos) >= 0.0f;
        }
        
        protected boolean alertable() {
            return !Goal.getServerLevel(Fox.this.level()).getNearbyEntities(LivingEntity.class, this.alertableTargeting, Fox.this, Fox.this.getBoundingBox().inflate(12.0, 6.0, 12.0)).isEmpty();
        }
    }
    
    class FoxBreedGoal extends BreedGoal
    {
        public FoxBreedGoal(final Fox this$0, final double speedModifier) {
            super(this$0, speedModifier);
        }
        
        @Override
        public void start() {
            ((Fox)super.animal).clearStates();
            ((Fox)super.partner).clearStates();
            super.start();
        }
        
        @Override
        protected void breed() {
            final Fox fox = (Fox)super.animal.getBreedOffspring(super.level, super.partner);
            if (fox != null) {
                final ServerPlayer loveCause = super.animal.getLoveCause();
                final ServerPlayer loveCause2 = super.partner.getLoveCause();
                ServerPlayer serverPlayer;
                if ((serverPlayer = loveCause) != null) {
                    fox.addTrustedEntity(loveCause);
                }
                else {
                    serverPlayer = loveCause2;
                }
                if (loveCause2 != null && loveCause != loveCause2) {
                    fox.addTrustedEntity(loveCause2);
                }
                fox.setAge(-24000);
                fox.snapTo(super.animal.getX(), super.animal.getY(), super.animal.getZ(), 0.0f, 0.0f);
                int experience = super.animal.getRandom().nextInt(7) + 1;
                final EntityBreedEvent entityBreedEvent = CraftEventFactory.callEntityBreedEvent(fox, super.animal, super.partner, loveCause, super.animal.breedItem, experience);
                if (entityBreedEvent.isCancelled()) {
                    super.animal.resetLove();
                    super.partner.resetLove();
                    return;
                }
                experience = entityBreedEvent.getExperience();
                if (serverPlayer != null) {
                    serverPlayer.awardStat(Stats.ANIMALS_BRED);
                    CriteriaTriggers.BRED_ANIMALS.trigger(serverPlayer, super.animal, super.partner, fox);
                }
                super.animal.setAge(6000);
                super.partner.setAge(6000);
                super.animal.resetLove();
                super.partner.resetLove();
                super.level.addFreshEntityWithPassengers(fox, CreatureSpawnEvent.SpawnReason.BREEDING);
                super.level.broadcastEntityEvent(super.animal, (byte)18);
                if (experience > 0 && super.level.getGameRules().get(GameRules.MOB_DROPS)) {
                    super.level.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(super.level, super.animal.position(), Vec3.ZERO, experience, ExperienceOrb.SpawnReason.BREED, loveCause, fox));
                }
            }
        }
    }
    
    public class FoxEatBerriesGoal extends MoveToBlockGoal
    {
        private static final int WAIT_TICKS = 40;
        protected int ticksWaited;
        
        public FoxEatBerriesGoal(final double speedModifier, final int searchRange, final int verticalSearchRange) {
            super(Fox.this, speedModifier, searchRange, verticalSearchRange);
        }
        
        @Override
        public double acceptedDistance() {
            return 2.0;
        }
        
        @Override
        public boolean shouldRecalculatePath() {
            return super.tryTicks % 100 == 0;
        }
        
        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) {
                return false;
            }
            final BlockState blockState = chunk.getBlockState(pos);
            return (blockState.is(Blocks.SWEET_BERRY_BUSH) && blockState.getValue((Property<Integer>)SweetBerryBushBlock.AGE) >= 2) || CaveVines.hasGlowBerries(blockState);
        }
        
        @Override
        public void tick() {
            if (this.isReachedTarget()) {
                if (this.ticksWaited >= 40) {
                    this.onReachedTarget();
                }
                else {
                    ++this.ticksWaited;
                }
            }
            else if (!this.isReachedTarget() && Fox.this.random.nextFloat() < 0.05f) {
                Fox.this.playSound(SoundEvents.FOX_SNIFF, 1.0f, 1.0f);
            }
            super.tick();
        }
        
        protected void onReachedTarget() {
            if (Goal.getServerLevel(Fox.this.level()).getGameRules().get(GameRules.MOB_GRIEFING)) {
                final BlockState blockState = Fox.this.level().getBlockState(super.blockPos);
                if (blockState.is(Blocks.SWEET_BERRY_BUSH)) {
                    this.pickSweetBerries(blockState);
                }
                else if (CaveVines.hasGlowBerries(blockState)) {
                    this.pickGlowBerry(blockState);
                }
            }
        }
        
        private void pickGlowBerry(final BlockState state) {
            CaveVines.use(Fox.this, state, Fox.this.level(), super.blockPos);
        }
        
        private void pickSweetBerries(final BlockState state) {
            final int ageValue = state.getValue((Property<Integer>)SweetBerryBushBlock.AGE);
            ((StateHolder<Object, Object>)state).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, 1);
            if (!CraftEventFactory.callEntityChangeBlockEvent(Fox.this, super.blockPos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, 1))) {
                return;
            }
            int i = 1 + Fox.this.level().random.nextInt(2) + ((ageValue == 3) ? 1 : 0);
            final ItemStack itemBySlot = Fox.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemBySlot.isEmpty()) {
                Fox.this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SWEET_BERRIES));
                --i;
            }
            if (i > 0) {
                Block.popResource(Fox.this.level(), super.blockPos, new ItemStack(Items.SWEET_BERRIES, i));
            }
            Fox.this.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1.0f, 1.0f);
            Fox.this.level().setBlock(super.blockPos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, 1), 2);
            Fox.this.level().gameEvent(GameEvent.BLOCK_CHANGE, super.blockPos, GameEvent.Context.of(Fox.this));
        }
        
        @Override
        public boolean canUse() {
            return !Fox.this.isSleeping() && super.canUse();
        }
        
        @Override
        public void start() {
            this.ticksWaited = 0;
            Fox.this.setSitting(false);
            super.start();
        }
    }
    
    class FoxFloatGoal extends FloatGoal
    {
        public FoxFloatGoal() {
            super(Fox.this);
        }
        
        @Override
        public void start() {
            super.start();
            Fox.this.clearStates();
        }
        
        @Override
        public boolean canUse() {
            return (Fox.this.isInWater() && Fox.this.getFluidHeight(FluidTags.WATER) > 0.25) || Fox.this.isInLava();
        }
    }
    
    static class FoxFollowParentGoal extends FollowParentGoal
    {
        private final Fox fox;
        
        public FoxFollowParentGoal(final Fox fox, final double speedModifier) {
            super(fox, speedModifier);
            this.fox = fox;
        }
        
        @Override
        public boolean canUse() {
            return !this.fox.isDefending() && super.canUse();
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.fox.isDefending() && super.canContinueToUse();
        }
        
        @Override
        public void start() {
            this.fox.clearStates();
            super.start();
        }
    }
    
    public static class FoxGroupData extends AgeableMobGroupData
    {
        public final Variant variant;
        
        public FoxGroupData(final Variant variant) {
            super(false);
            this.variant = variant;
        }
    }
    
    class FoxLookAtPlayerGoal extends LookAtPlayerGoal
    {
        public FoxLookAtPlayerGoal(final Mob mob, final Class<? extends LivingEntity> lookAtType, final float lookDistance) {
            super(mob, lookAtType, lookDistance);
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && !Fox.this.isFaceplanted() && !Fox.this.isInterested();
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && !Fox.this.isFaceplanted() && !Fox.this.isInterested();
        }
    }
    
    public class FoxLookControl extends LookControl
    {
        public FoxLookControl() {
            super(Fox.this);
        }
        
        @Override
        public void tick() {
            if (!Fox.this.isSleeping()) {
                super.tick();
            }
        }
        
        @Override
        protected boolean resetXRotOnTick() {
            return !Fox.this.isPouncing() && !Fox.this.isCrouching() && !Fox.this.isInterested() && !Fox.this.isFaceplanted();
        }
    }
    
    class FoxMeleeAttackGoal extends MeleeAttackGoal
    {
        public FoxMeleeAttackGoal(final double speedModifier, final boolean followingTargetEvenIfNotSeen) {
            super(Fox.this, speedModifier, followingTargetEvenIfNotSeen);
        }
        
        @Override
        protected void checkAndPerformAttack(final LivingEntity target) {
            if (this.canPerformAttack(target)) {
                this.resetAttackCooldown();
                super.mob.doHurtTarget(Goal.getServerLevel(super.mob), target);
                Fox.this.playSound(SoundEvents.FOX_BITE, 1.0f, 1.0f);
            }
        }
        
        @Override
        public void start() {
            Fox.this.setIsInterested(false);
            super.start();
        }
        
        @Override
        public boolean canUse() {
            return !Fox.this.isSitting() && !Fox.this.isSleeping() && !Fox.this.isCrouching() && !Fox.this.isFaceplanted() && super.canUse();
        }
    }
    
    class FoxMoveControl extends MoveControl
    {
        public FoxMoveControl() {
            super(Fox.this);
        }
        
        @Override
        public void tick() {
            if (Fox.this.canMove()) {
                super.tick();
            }
        }
    }
    
    class FoxPanicGoal extends PanicGoal
    {
        public FoxPanicGoal(final double speedModifier) {
            super(Fox.this, speedModifier);
        }
        
        public boolean shouldPanic() {
            return !Fox.this.isDefending() && super.shouldPanic();
        }
    }
    
    public class FoxPounceGoal extends JumpGoal
    {
        @Override
        public boolean canUse() {
            if (!Fox.this.isFullyCrouched()) {
                return false;
            }
            final LivingEntity target = Fox.this.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (target.getMotionDirection() != target.getDirection()) {
                return false;
            }
            final boolean isPathClear = Fox.isPathClear(Fox.this, target);
            if (!isPathClear) {
                Fox.this.getNavigation().createPath(target, 0);
                Fox.this.setIsCrouching(false);
                Fox.this.setIsInterested(false);
            }
            return isPathClear;
        }
        
        @Override
        public boolean canContinueToUse() {
            final LivingEntity target = Fox.this.getTarget();
            if (target != null && target.isAlive()) {
                final double d = Fox.this.getDeltaMovement().y;
                return (d * d >= 0.05000000074505806 || Math.abs(Fox.this.getXRot()) >= 15.0f || !Fox.this.onGround()) && !Fox.this.isFaceplanted();
            }
            return false;
        }
        
        @Override
        public boolean isInterruptable() {
            return false;
        }
        
        @Override
        public void start() {
            Fox.this.setJumping(true);
            Fox.this.setIsPouncing(true);
            Fox.this.setIsInterested(false);
            final LivingEntity target = Fox.this.getTarget();
            if (target != null) {
                Fox.this.getLookControl().setLookAt(target, 60.0f, 30.0f);
                final Vec3 vec3 = new Vec3(target.getX() - Fox.this.getX(), target.getY() - Fox.this.getY(), target.getZ() - Fox.this.getZ()).normalize();
                Fox.this.setDeltaMovement(Fox.this.getDeltaMovement().add(vec3.x * 0.8, 0.9, vec3.z * 0.8));
            }
            Fox.this.getNavigation().stop();
        }
        
        @Override
        public void stop() {
            Fox.this.setIsCrouching(false);
            Fox.this.crouchAmount = 0.0f;
            Fox.this.crouchAmountO = 0.0f;
            Fox.this.setIsInterested(false);
            Fox.this.setIsPouncing(false);
        }
        
        @Override
        public void tick() {
            final LivingEntity target = Fox.this.getTarget();
            if (target != null) {
                Fox.this.getLookControl().setLookAt(target, 60.0f, 30.0f);
            }
            if (!Fox.this.isFaceplanted()) {
                final Vec3 deltaMovement = Fox.this.getDeltaMovement();
                if (deltaMovement.y * deltaMovement.y < 0.029999999329447746 && Fox.this.getXRot() != 0.0f) {
                    Fox.this.setXRot(Mth.rotLerp(0.2f, Fox.this.getXRot(), 0.0f));
                }
                else {
                    final double d = deltaMovement.horizontalDistance();
                    final double d2 = Math.signum(-deltaMovement.y) * Math.acos(d / deltaMovement.length()) * 180.0 / 3.1415927410125732;
                    Fox.this.setXRot((float)d2);
                }
            }
            if (target != null && Fox.this.distanceTo(target) <= 2.0f) {
                Fox.this.doHurtTarget(Goal.getServerLevel(Fox.this.level()), target);
            }
            else if (Fox.this.getXRot() > 0.0f && Fox.this.onGround() && (float)Fox.this.getDeltaMovement().y != 0.0f && Fox.this.level().getBlockState(Fox.this.blockPosition()).is(Blocks.SNOW)) {
                Fox.this.setXRot(60.0f);
                Fox.this.setTarget(null);
                Fox.this.setFaceplanted(true);
            }
        }
    }
    
    class FoxSearchForItemsGoal extends Goal
    {
        public FoxSearchForItemsGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            if (!Fox.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
                return false;
            }
            if (Fox.this.getTarget() != null || Fox.this.getLastHurtByMob() != null) {
                return false;
            }
            if (!Fox.this.canMove()) {
                return false;
            }
            if (Fox.this.getRandom().nextInt(Goal.reducedTickDelay(10)) != 0) {
                return false;
            }
            final List<ItemEntity> entitiesOfClass = Fox.this.level().getEntitiesOfClass(ItemEntity.class, Fox.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Fox.ALLOWED_ITEMS);
            return !entitiesOfClass.isEmpty() && Fox.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
        }
        
        @Override
        public void tick() {
            final List<ItemEntity> entitiesOfClass = Fox.this.level().getEntitiesOfClass(ItemEntity.class, Fox.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Fox.ALLOWED_ITEMS);
            final ItemStack itemBySlot = Fox.this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemBySlot.isEmpty() && !entitiesOfClass.isEmpty()) {
                Fox.this.getNavigation().moveTo(entitiesOfClass.get(0), 1.2000000476837158);
            }
        }
        
        @Override
        public void start() {
            final List<ItemEntity> entitiesOfClass = Fox.this.level().getEntitiesOfClass(ItemEntity.class, Fox.this.getBoundingBox().inflate(8.0, 8.0, 8.0), (Predicate<? super ItemEntity>)Fox.ALLOWED_ITEMS);
            if (!entitiesOfClass.isEmpty()) {
                Fox.this.getNavigation().moveTo(entitiesOfClass.get(0), 1.2000000476837158);
            }
        }
    }
    
    class FoxStrollThroughVillageGoal extends StrollThroughVillageGoal
    {
        public FoxStrollThroughVillageGoal(final int i, final int interval) {
            super(Fox.this, interval);
        }
        
        @Override
        public void start() {
            Fox.this.clearStates();
            super.start();
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && this.canFoxMove();
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.canFoxMove();
        }
        
        private boolean canFoxMove() {
            return !Fox.this.isSleeping() && !Fox.this.isSitting() && !Fox.this.isDefending() && Fox.this.getTarget() == null;
        }
    }
    
    class PerchAndSearchGoal extends FoxBehaviorGoal
    {
        private double relX;
        private double relZ;
        private int lookTime;
        private int looksRemaining;
        
        public PerchAndSearchGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            return Fox.this.getLastHurtByMob() == null && Fox.this.getRandom().nextFloat() < 0.02f && !Fox.this.isSleeping() && Fox.this.getTarget() == null && Fox.this.getNavigation().isDone() && !this.alertable() && !Fox.this.isPouncing() && !Fox.this.isCrouching();
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.looksRemaining > 0;
        }
        
        @Override
        public void start() {
            this.resetLook();
            this.looksRemaining = 2 + Fox.this.getRandom().nextInt(3);
            Fox.this.setSitting(true);
            Fox.this.getNavigation().stop();
        }
        
        @Override
        public void stop() {
            Fox.this.setSitting(false);
        }
        
        @Override
        public void tick() {
            --this.lookTime;
            if (this.lookTime <= 0) {
                --this.looksRemaining;
                this.resetLook();
            }
            Fox.this.getLookControl().setLookAt(Fox.this.getX() + this.relX, Fox.this.getEyeY(), Fox.this.getZ() + this.relZ, (float)Fox.this.getMaxHeadYRot(), (float)Fox.this.getMaxHeadXRot());
        }
        
        private void resetLook() {
            final double d = 6.283185307179586 * Fox.this.getRandom().nextDouble();
            this.relX = Math.cos(d);
            this.relZ = Math.sin(d);
            this.lookTime = this.adjustedTickDelay(80 + Fox.this.getRandom().nextInt(20));
        }
    }
    
    class SeekShelterGoal extends FleeSunGoal
    {
        private int interval;
        
        public SeekShelterGoal(final double speedModifier) {
            super(Fox.this, speedModifier);
            this.interval = Goal.reducedTickDelay(100);
        }
        
        @Override
        public boolean canUse() {
            if (Fox.this.isSleeping() || super.mob.getTarget() != null) {
                return false;
            }
            if (Fox.this.level().isThundering() && Fox.this.level().canSeeSky(super.mob.blockPosition())) {
                return this.setWantedPos();
            }
            if (this.interval > 0) {
                --this.interval;
                return false;
            }
            this.interval = 100;
            final BlockPos blockPos = super.mob.blockPosition();
            return Fox.this.level().isBrightOutside() && Fox.this.level().canSeeSky(blockPos) && !((ServerLevel)Fox.this.level()).isVillage(blockPos) && this.setWantedPos();
        }
        
        @Override
        public void start() {
            Fox.this.clearStates();
            super.start();
        }
    }
    
    class SleepGoal extends FoxBehaviorGoal
    {
        private static final int WAIT_TIME_BEFORE_SLEEP;
        private int countdown;
        
        public SleepGoal() {
            this.countdown = Fox.this.random.nextInt(SleepGoal.WAIT_TIME_BEFORE_SLEEP);
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }
        
        @Override
        public boolean canUse() {
            return Fox.this.xxa == 0.0f && Fox.this.yya == 0.0f && Fox.this.zza == 0.0f && (this.canSleep() || Fox.this.isSleeping());
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.canSleep();
        }
        
        private boolean canSleep() {
            if (this.countdown > 0) {
                --this.countdown;
                return false;
            }
            return Fox.this.level().isBrightOutside() && this.hasShelter() && !this.alertable() && !Fox.this.isInPowderSnow;
        }
        
        @Override
        public void stop() {
            this.countdown = Fox.this.random.nextInt(SleepGoal.WAIT_TIME_BEFORE_SLEEP);
            Fox.this.clearStates();
        }
        
        @Override
        public void start() {
            Fox.this.setSitting(false);
            Fox.this.setIsCrouching(false);
            Fox.this.setIsInterested(false);
            Fox.this.setJumping(false);
            Fox.this.setSleeping(true);
            Fox.this.getNavigation().stop();
            Fox.this.getMoveControl().setWantedPosition(Fox.this.getX(), Fox.this.getY(), Fox.this.getZ(), 0.0);
        }
        
        static {
            WAIT_TIME_BEFORE_SLEEP = Goal.reducedTickDelay(140);
        }
    }
    
    class StalkPreyGoal extends Goal
    {
        public StalkPreyGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            if (Fox.this.isSleeping()) {
                return false;
            }
            final LivingEntity target = Fox.this.getTarget();
            return target != null && target.isAlive() && Fox.STALKABLE_PREY.test(target) && Fox.this.distanceToSqr(target) > 36.0 && !Fox.this.isCrouching() && !Fox.this.isInterested() && !Fox.this.jumping;
        }
        
        @Override
        public void start() {
            Fox.this.setSitting(false);
            Fox.this.setFaceplanted(false);
        }
        
        @Override
        public void stop() {
            final LivingEntity target = Fox.this.getTarget();
            if (target != null && Fox.isPathClear(Fox.this, target)) {
                Fox.this.setIsInterested(true);
                Fox.this.setIsCrouching(true);
                Fox.this.getNavigation().stop();
                Fox.this.getLookControl().setLookAt(target, (float)Fox.this.getMaxHeadYRot(), (float)Fox.this.getMaxHeadXRot());
            }
            else {
                Fox.this.setIsInterested(false);
                Fox.this.setIsCrouching(false);
            }
        }
        
        @Override
        public void tick() {
            final LivingEntity target = Fox.this.getTarget();
            if (target != null) {
                Fox.this.getLookControl().setLookAt(target, (float)Fox.this.getMaxHeadYRot(), (float)Fox.this.getMaxHeadXRot());
                if (Fox.this.distanceToSqr(target) <= 36.0) {
                    Fox.this.setIsInterested(true);
                    Fox.this.setIsCrouching(true);
                    Fox.this.getNavigation().stop();
                }
                else {
                    Fox.this.getNavigation().moveTo(target, 1.5);
                }
            }
        }
    }
    
    public enum Variant implements StringRepresentable
    {
        RED(0, "red"), 
        SNOW(1, "snow");
        
        public static final Variant DEFAULT;
        public static final EnumCodec<Variant> CODEC;
        private static final IntFunction<Variant> BY_ID;
        public static final StreamCodec<ByteBuf, Variant> STREAM_CODEC;
        private final int id;
        private final String name;
        
        private Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public int getId() {
            return this.id;
        }
        
        public static Variant byId(final int id) {
            return Variant.BY_ID.apply(id);
        }
        
        public static Variant byBiome(final Holder<Biome> biome) {
            return biome.is(BiomeTags.SPAWNS_SNOW_FOXES) ? Variant.SNOW : Variant.RED;
        }
        
        static {
            DEFAULT = Variant.RED;
            CODEC = StringRepresentable.fromEnum(Variant::values);
            BY_ID = ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(Variant.BY_ID, Variant::getId);
        }
    }
}
