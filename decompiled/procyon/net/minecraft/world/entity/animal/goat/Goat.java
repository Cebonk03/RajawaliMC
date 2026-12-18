// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.goat;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import org.bukkit.event.player.PlayerBucketFillEvent;
import net.minecraft.world.item.ItemUtils;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Instrument;
import net.minecraft.core.Holder;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Items;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.animal.Animal;

public class Goat extends Animal
{
    public static final EntityDimensions LONG_JUMPING_DIMENSIONS;
    private static final int ADULT_ATTACK_DAMAGE = 2;
    private static final int BABY_ATTACK_DAMAGE = 1;
    protected static final ImmutableList<SensorType<? extends Sensor<? super Goat>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    public static final int GOAT_FALL_DAMAGE_REDUCTION = 10;
    public static final double GOAT_SCREAMING_CHANCE = 0.02;
    public static final double UNIHORN_CHANCE = 0.10000000149011612;
    public static final EntityDataAccessor<Boolean> DATA_IS_SCREAMING_GOAT;
    public static final EntityDataAccessor<Boolean> DATA_HAS_LEFT_HORN;
    public static final EntityDataAccessor<Boolean> DATA_HAS_RIGHT_HORN;
    private static final boolean DEFAULT_IS_SCREAMING = false;
    private static final boolean DEFAULT_HAS_LEFT_HORN = true;
    private static final boolean DEFAULT_HAS_RIGHT_HORN = true;
    private boolean isLoweringHead;
    private int lowerHeadTick;
    
    public Goat(final EntityType<? extends Goat> type, final Level level) {
        super(type, level);
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(PathType.POWDER_SNOW, -1.0f);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0f);
    }
    
    public ItemStack createHorn() {
        final RandomSource randomSource = RandomSource.create(this.getUUID().hashCode());
        final TagKey<Instrument> tagKey = this.isScreamingGoat() ? InstrumentTags.SCREAMING_GOAT_HORNS : InstrumentTags.REGULAR_GOAT_HORNS;
        return this.level().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.INSTRUMENT).getRandomElementOf(tagKey, randomSource).map(holder -> InstrumentItem.create(Items.GOAT_HORN, holder)).orElseGet(() -> new ItemStack(Items.GOAT_HORN));
    }
    
    @Override
    protected Brain.Provider<Goat> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Goat.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Goat>>>)Goat.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return GoatAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224).add(Attributes.ATTACK_DAMAGE, 2.0);
    }
    
    @Override
    protected void ageBoundaryReached() {
        if (this.isBaby()) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0);
            this.removeHorns();
        }
        else {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0);
            this.addHorns();
        }
    }
    
    @Override
    protected int calculateFallDamage(final double fallDistance, final float damageMultiplier) {
        return super.calculateFallDamage(fallDistance, damageMultiplier) - 10;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_AMBIENT : SoundEvents.GOAT_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_HURT : SoundEvents.GOAT_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_DEATH : SoundEvents.GOAT_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.GOAT_STEP, 0.15f, 1.0f);
    }
    
    protected SoundEvent getMilkingSound() {
        return this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_MILK : SoundEvents.GOAT_MILK;
    }
    
    @Override
    public Goat getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Goat goat = EntityType.GOAT.create(level, EntitySpawnReason.BREEDING);
        if (goat != null) {
            GoatAi.initMemories(goat, level.getRandom());
            final AgeableMob ageableMob = level.getRandom().nextBoolean() ? this : partner;
            boolean b = false;
            Label_0089: {
                Label_0084: {
                    if (ageableMob instanceof final Goat goat2) {
                        if (goat2.isScreamingGoat()) {
                            break Label_0084;
                        }
                    }
                    if (level.getRandom().nextDouble() >= 0.02) {
                        b = false;
                        break Label_0089;
                    }
                }
                b = true;
            }
            final boolean flag = b;
            goat.setScreamingGoat(flag);
        }
        return goat;
    }
    
    @Override
    public Brain<Goat> getBrain() {
        return (Brain<Goat>)super.getBrain();
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        GoatAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 15;
    }
    
    @Override
    public void setYHeadRot(final float rotation) {
        final int maxHeadYRot = this.getMaxHeadYRot();
        final float f = Mth.degreesDifference(super.yBodyRot, rotation);
        final float f2 = Mth.clamp(f, (float)(-maxHeadYRot), (float)maxHeadYRot);
        super.setYHeadRot(super.yBodyRot + f2);
    }
    
    @Override
    protected void playEatingSound() {
        this.level().playSound(null, this, this.isScreamingGoat() ? SoundEvents.GOAT_SCREAMING_EAT : SoundEvents.GOAT_EAT, SoundSource.NEUTRAL, 1.0f, Mth.randomBetween(this.level().random, 0.8f, 1.2f));
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.GOAT_FOOD);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.is(Items.BUCKET) || this.isBaby()) {
            final boolean isFood = this.isFood(itemInHand);
            final InteractionResult interactionResult = super.mobInteract(player, hand);
            if (interactionResult.consumesAction() && isFood) {
                this.playEatingSound();
            }
            return interactionResult;
        }
        final PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent(player.level(), player, this.blockPosition(), this.blockPosition(), null, itemInHand, Items.MILK_BUCKET, hand);
        if (event.isCancelled()) {
            player.containerMenu.sendAllDataToRemote();
            return InteractionResult.PASS;
        }
        player.playSound(this.getMilkingSound(), 1.0f, 1.0f);
        final ItemStack itemStack = ItemUtils.createFilledResult(itemInHand, player, CraftItemStack.asNMSCopy(event.getItemStack()));
        player.setItemInHand(hand, itemStack);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        GoatAi.initMemories(this, random);
        this.setScreamingGoat(random.nextDouble() < 0.02);
        this.ageBoundaryReached();
        if (!this.isBaby() && random.nextFloat() < 0.1f) {
            final EntityDataAccessor<Boolean> entityDataAccessor = random.nextBoolean() ? Goat.DATA_HAS_LEFT_HORN : Goat.DATA_HAS_RIGHT_HORN;
            super.entityData.set(entityDataAccessor, false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return (pose == Pose.LONG_JUMPING) ? Goat.LONG_JUMPING_DIMENSIONS.scale(this.getAgeScale()) : super.getDefaultDimensions(pose);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsScreamingGoat", this.isScreamingGoat());
        output.putBoolean("HasLeftHorn", this.hasLeftHorn());
        output.putBoolean("HasRightHorn", this.hasRightHorn());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setScreamingGoat(input.getBooleanOr("IsScreamingGoat", false));
        super.entityData.set(Goat.DATA_HAS_LEFT_HORN, input.getBooleanOr("HasLeftHorn", true));
        super.entityData.set(Goat.DATA_HAS_RIGHT_HORN, input.getBooleanOr("HasRightHorn", true));
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 58) {
            this.isLoweringHead = true;
        }
        else if (id == 59) {
            this.isLoweringHead = false;
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public void aiStep() {
        if (this.isLoweringHead) {
            ++this.lowerHeadTick;
        }
        else {
            this.lowerHeadTick -= 2;
        }
        this.lowerHeadTick = Mth.clamp(this.lowerHeadTick, 0, 20);
        super.aiStep();
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Goat.DATA_IS_SCREAMING_GOAT, false);
        builder.define(Goat.DATA_HAS_LEFT_HORN, true);
        builder.define(Goat.DATA_HAS_RIGHT_HORN, true);
    }
    
    public boolean hasLeftHorn() {
        return super.entityData.get(Goat.DATA_HAS_LEFT_HORN);
    }
    
    public boolean hasRightHorn() {
        return super.entityData.get(Goat.DATA_HAS_RIGHT_HORN);
    }
    
    public boolean dropHorn() {
        final boolean hasLeftHorn = this.hasLeftHorn();
        final boolean hasRightHorn = this.hasRightHorn();
        if (!hasLeftHorn && !hasRightHorn) {
            return false;
        }
        EntityDataAccessor<Boolean> entityDataAccessor;
        if (!hasLeftHorn) {
            entityDataAccessor = Goat.DATA_HAS_RIGHT_HORN;
        }
        else if (!hasRightHorn) {
            entityDataAccessor = Goat.DATA_HAS_LEFT_HORN;
        }
        else {
            entityDataAccessor = (super.random.nextBoolean() ? Goat.DATA_HAS_LEFT_HORN : Goat.DATA_HAS_RIGHT_HORN);
        }
        super.entityData.set(entityDataAccessor, false);
        final Vec3 vec3 = this.position();
        final ItemStack itemStack = this.createHorn();
        final double d = Mth.randomBetween(super.random, -0.2f, 0.2f);
        final double d2 = Mth.randomBetween(super.random, 0.3f, 0.7f);
        final double d3 = Mth.randomBetween(super.random, -0.2f, 0.2f);
        final ItemEntity itemEntity = new ItemEntity(this.level(), vec3.x(), vec3.y(), vec3.z(), itemStack, d, d2, d3);
        return this.spawnAtLocation((ServerLevel)this.level(), itemEntity) != null;
    }
    
    public void addHorns() {
        super.entityData.set(Goat.DATA_HAS_LEFT_HORN, true);
        super.entityData.set(Goat.DATA_HAS_RIGHT_HORN, true);
    }
    
    public void removeHorns() {
        super.entityData.set(Goat.DATA_HAS_LEFT_HORN, false);
        super.entityData.set(Goat.DATA_HAS_RIGHT_HORN, false);
    }
    
    public boolean isScreamingGoat() {
        return super.entityData.get(Goat.DATA_IS_SCREAMING_GOAT);
    }
    
    public void setScreamingGoat(final boolean isScreamingGoat) {
        super.entityData.set(Goat.DATA_IS_SCREAMING_GOAT, isScreamingGoat);
    }
    
    public float getRammingXHeadRot() {
        return this.lowerHeadTick / 20.0f * 30.0f * 0.017453292f;
    }
    
    public static boolean checkGoatSpawnRules(final EntityType<? extends Animal> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.GOATS_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    public void ram(final LivingEntity entity) {
        final Brain<Goat> brain = this.getBrain();
        brain.setMemory(MemoryModuleType.RAM_TARGET, entity.position());
        brain.eraseMemory(MemoryModuleType.RAM_COOLDOWN_TICKS);
        brain.eraseMemory(MemoryModuleType.BREED_TARGET);
        brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
        brain.setActiveActivityIfPossible(Activity.RAM);
    }
    
    static {
        LONG_JUMPING_DIMENSIONS = EntityDimensions.scalable(0.9f, 1.3f).scale(0.7f);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ITEMS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ADULT, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.GOAT_TEMPTATIONS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.PATH, (MemoryModuleType<PositionTracker>)MemoryModuleType.ATE_RECENTLY, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREED_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_MID_JUMP, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ADULT, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED, MemoryModuleType.RAM_COOLDOWN_TICKS, MemoryModuleType.RAM_TARGET, MemoryModuleType.IS_PANICKING);
        DATA_IS_SCREAMING_GOAT = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
        DATA_HAS_LEFT_HORN = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
        DATA_HAS_RIGHT_HORN = SynchedEntityData.defineId(Goat.class, EntityDataSerializers.BOOLEAN);
    }
}
