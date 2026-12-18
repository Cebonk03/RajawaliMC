// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.frog;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.pathfinder.PathFinder;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.AmphibiousNodeEvaluator;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import io.papermc.paper.event.entity.EntityFertilizeEggEvent;
import net.minecraft.util.Unit;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.Entity;
import java.util.Optional;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.resources.ResourceKey;
import java.util.OptionalInt;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.animal.Animal;

public class Frog extends Animal
{
    protected static final ImmutableList<SensorType<? extends Sensor<? super Frog>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    public static final EntityDataAccessor<Holder<FrogVariant>> DATA_VARIANT_ID;
    public static final EntityDataAccessor<OptionalInt> DATA_TONGUE_TARGET_ID;
    private static final int FROG_FALL_DAMAGE_REDUCTION = 5;
    private static final ResourceKey<FrogVariant> DEFAULT_VARIANT;
    public final AnimationState jumpAnimationState;
    public final AnimationState croakAnimationState;
    public final AnimationState tongueAnimationState;
    public final AnimationState swimIdleAnimationState;
    
    public Frog(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.jumpAnimationState = new AnimationState();
        this.croakAnimationState = new AnimationState();
        this.tongueAnimationState = new AnimationState();
        this.swimIdleAnimationState = new AnimationState();
        super.lookControl = new FrogLookControl(this);
        this.setPathfindingMalus(PathType.WATER, 4.0f);
        this.setPathfindingMalus(PathType.TRAPDOOR, -1.0f);
        super.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, true);
    }
    
    @Override
    protected Brain.Provider<Frog> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Frog.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Frog>>>)Frog.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return FrogAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Frog> getBrain() {
        return (Brain<Frog>)super.getBrain();
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        final Registry<FrogVariant> registry = this.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends FrogVariant>>)Registries.FROG_VARIANT);
        builder.define(Frog.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), Frog.DEFAULT_VARIANT));
        builder.define(Frog.DATA_TONGUE_TARGET_ID, OptionalInt.empty());
    }
    
    public void eraseTongueTarget() {
        super.entityData.set(Frog.DATA_TONGUE_TARGET_ID, OptionalInt.empty());
    }
    
    public Optional<Entity> getTongueTarget() {
        final OptionalInt targetIdOptional = super.entityData.get(Frog.DATA_TONGUE_TARGET_ID);
        if (targetIdOptional.isEmpty()) {
            return Optional.empty();
        }
        final Entity entity = this.level().getEntity(targetIdOptional.getAsInt());
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(entity);
    }
    
    public void setTongueTarget(final Entity tongueTarget) {
        super.entityData.set(Frog.DATA_TONGUE_TARGET_ID, OptionalInt.of(tongueTarget.getId()));
    }
    
    @Override
    public int getHeadRotSpeed() {
        return 35;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 5;
    }
    
    public Holder<FrogVariant> getVariant() {
        return super.entityData.get(Frog.DATA_VARIANT_ID);
    }
    
    public void setVariant(final Holder<FrogVariant> variant) {
        super.entityData.set(Frog.DATA_VARIANT_ID, variant);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.FROG_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.FROG_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.FROG_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.FROG_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.FROG_VARIANT).ifPresent(this::setVariant);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        FrogAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public void tick() {
        if (this.level().isClientSide()) {
            this.swimIdleAnimationState.animateWhen(this.isInWater() && !super.walkAnimation.isMoving(), super.tickCount);
        }
        super.tick();
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Entity.DATA_POSE.equals(key)) {
            final Pose pose = this.getPose();
            if (pose == Pose.LONG_JUMPING) {
                this.jumpAnimationState.start(super.tickCount);
            }
            else {
                this.jumpAnimationState.stop();
            }
            if (pose == Pose.CROAKING) {
                this.croakAnimationState.start(super.tickCount);
            }
            else {
                this.croakAnimationState.stop();
            }
            if (pose == Pose.USING_TONGUE) {
                this.tongueAnimationState.start(super.tickCount);
            }
            else {
                this.tongueAnimationState.stop();
            }
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    protected void updateWalkAnimation(final float partialTick) {
        float f;
        if (this.jumpAnimationState.isStarted()) {
            f = 0.0f;
        }
        else {
            f = Math.min(partialTick * 25.0f, 1.0f);
        }
        super.walkAnimation.update(f, 0.4f, this.isBaby() ? 3.0f : 1.0f);
    }
    
    public void playEatingSound() {
        this.level().playSound(null, this, SoundEvents.FROG_EAT, SoundSource.NEUTRAL, 2.0f, 1.0f);
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Frog frog = EntityType.FROG.create(level, EntitySpawnReason.BREEDING);
        if (frog != null) {
            FrogAi.initMemories(frog, level.getRandom());
        }
        return frog;
    }
    
    @Override
    public boolean isBaby() {
        return false;
    }
    
    @Override
    public void setBaby(final boolean baby) {
    }
    
    @Override
    public void spawnChildFromBreeding(final ServerLevel level, final Animal partner) {
        final EntityFertilizeEggEvent result = CraftEventFactory.callEntityFertilizeEggEvent(this, partner);
        if (result.isCancelled()) {
            return;
        }
        this.finalizeSpawnChildFromBreeding(level, partner, null, result.getExperience());
        this.getBrain().setMemory(MemoryModuleType.IS_PREGNANT, Unit.INSTANCE);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.FROG_VARIANT).ifPresent(this::setVariant);
        FrogAi.initMemories(this, level.getRandom());
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 1.0).add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.FROG_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.FROG_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.FROG_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public boolean isPushedByFluid() {
        return false;
    }
    
    @Override
    protected int calculateFallDamage(final double fallDistance, final float damageMultiplier) {
        return super.calculateFallDamage(fallDistance, damageMultiplier) - 5;
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        this.moveRelative(this.getSpeed(), travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }
    
    public static boolean canEat(final LivingEntity entity) {
        if (entity instanceof final Slime slime) {
            if (slime.getSize() != 1) {
                return false;
            }
        }
        if (entity.getType().is(EntityTypeTags.FROG_FOOD)) {
            return true;
        }
        return false;
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new FrogPathNavigation(this, level);
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.getTargetFromBrain();
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.FROG_FOOD);
    }
    
    public static boolean checkFrogSpawnRules(final EntityType<? extends Animal> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.FROGS_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    static {
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.FROG_ATTACKABLES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.FROG_TEMPTATIONS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.IS_IN_WATER);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.PATH, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREED_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_COOLDOWN_TICKS, (MemoryModuleType<PositionTracker>)MemoryModuleType.LONG_JUMP_MID_JUMP, (MemoryModuleType<PositionTracker>)MemoryModuleType.ATTACK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED, MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY, MemoryModuleType.NEAREST_ATTACKABLE, MemoryModuleType.IS_IN_WATER, MemoryModuleType.IS_PREGNANT, MemoryModuleType.IS_PANICKING, MemoryModuleType.UNREACHABLE_TONGUE_TARGETS);
        DATA_VARIANT_ID = SynchedEntityData.defineId(Frog.class, EntityDataSerializers.FROG_VARIANT);
        DATA_TONGUE_TARGET_ID = SynchedEntityData.defineId(Frog.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
        DEFAULT_VARIANT = FrogVariants.TEMPERATE;
    }
    
    class FrogLookControl extends LookControl
    {
        FrogLookControl(final Mob mob) {
            super(mob);
        }
        
        @Override
        protected boolean resetXRotOnTick() {
            return Frog.this.getTongueTarget().isEmpty();
        }
    }
    
    static class FrogNodeEvaluator extends AmphibiousNodeEvaluator
    {
        private final BlockPos.MutableBlockPos belowPos;
        
        public FrogNodeEvaluator(final boolean prefersShallowSwimming) {
            super(prefersShallowSwimming);
            this.belowPos = new BlockPos.MutableBlockPos();
        }
        
        @Override
        public Node getStart() {
            return super.mob.isInWater() ? this.getStartNode(new BlockPos(Mth.floor(super.mob.getBoundingBox().minX), Mth.floor(super.mob.getBoundingBox().minY), Mth.floor(super.mob.getBoundingBox().minZ))) : super.getStart();
        }
        
        @Override
        public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
            this.belowPos.set(x, y - 1, z);
            final BlockState blockState = context.getBlockState(this.belowPos);
            return blockState.is(BlockTags.FROG_PREFER_JUMP_TO) ? PathType.OPEN : super.getPathType(context, x, y, z);
        }
    }
    
    static class FrogPathNavigation extends AmphibiousPathNavigation
    {
        private static final NodeEvaluatorGenerator nodeEvaluatorGenerator;
        
        FrogPathNavigation(final Frog mob, final Level level) {
            super(mob, level);
        }
        
        @Override
        public boolean canCutCorner(final PathType pathType) {
            return pathType != PathType.WATER_BORDER && super.canCutCorner(pathType);
        }
        
        @Override
        protected PathFinder createPathFinder(final int maxVisitedNodes) {
            super.nodeEvaluator = new FrogNodeEvaluator(true);
            return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, FrogPathNavigation.nodeEvaluatorGenerator) : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
        }
        
        static {
            nodeEvaluatorGenerator = (nodeEvaluatorFeatures -> {
                final FrogNodeEvaluator nodeEvaluator = new FrogNodeEvaluator(true);
                nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
                nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
                nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
                nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
                return nodeEvaluator;
            });
        }
    }
}
