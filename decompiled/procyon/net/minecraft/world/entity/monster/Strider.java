// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorFeatures;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.entity.Pose;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.vehicle.DismountHelper;
import com.google.common.collect.Sets;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import java.util.function.Predicate;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.animal.Animal;

public class Strider extends Animal implements ItemSteerable
{
    private static final Identifier SUFFOCATING_MODIFIER_ID;
    private static final AttributeModifier SUFFOCATING_MODIFIER;
    private static final float SUFFOCATE_STEERING_MODIFIER = 0.35f;
    private static final float STEERING_MODIFIER = 0.55f;
    public static final EntityDataAccessor<Integer> DATA_BOOST_TIME;
    public static final EntityDataAccessor<Boolean> DATA_SUFFOCATING;
    public final ItemBasedSteering steering;
    private TemptGoal temptGoal;
    
    public Strider(final EntityType<? extends Strider> type, final Level level) {
        super(type, level);
        this.steering = new ItemBasedSteering(super.entityData, Strider.DATA_BOOST_TIME);
        super.blocksBuilding = true;
        this.setPathfindingMalus(PathType.WATER, -1.0f);
        this.setPathfindingMalus(PathType.LAVA, 0.0f);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0f);
    }
    
    public static boolean checkStriderSpawnRules(final EntityType<Strider> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        do {
            mutableBlockPos.move(Direction.UP);
        } while (level.getFluidState(mutableBlockPos).is(FluidTags.LAVA));
        return level.getBlockState(mutableBlockPos).isAir();
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Strider.DATA_BOOST_TIME.equals(key) && this.level().isClientSide()) {
            this.steering.onSynced();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Strider.DATA_BOOST_TIME, 0);
        builder.define(Strider.DATA_SUFFOCATING, false);
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return (slot != EquipmentSlot.SADDLE) ? super.canUseSlot(slot) : (this.isAlive() && !this.isBaby());
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(slot);
    }
    
    @Override
    protected Holder<SoundEvent> getEquipSound(final EquipmentSlot slot, final ItemStack stack, final Equippable equippable) {
        return (slot == EquipmentSlot.SADDLE) ? SoundEvents.STRIDER_SADDLE : super.getEquipSound(slot, stack, equippable);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new PanicGoal(this, 1.65));
        super.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.temptGoal = new TemptGoal(this, 1.4, GlobalTemptationLookup.STRIDER_TEMPT_ITEMS, false);
        super.goalSelector.addGoal(3, this.temptGoal);
        super.goalSelector.addGoal(4, new StriderGoToLavaGoal(this, 1.0));
        super.goalSelector.addGoal(5, new FollowParentGoal(this, 1.0));
        super.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0, 60));
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        super.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Strider.class, 8.0f));
    }
    
    public void setSuffocating(final boolean suffocating) {
        super.entityData.set(Strider.DATA_SUFFOCATING, suffocating);
        final AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null) {
            if (suffocating) {
                attribute.addOrUpdateTransientModifier(Strider.SUFFOCATING_MODIFIER);
            }
            else {
                attribute.removeModifier(Strider.SUFFOCATING_MODIFIER_ID);
            }
        }
    }
    
    public boolean isSuffocating() {
        return super.entityData.get(Strider.DATA_SUFFOCATING);
    }
    
    @Override
    public boolean canStandOnFluid(final FluidState fluidState) {
        return fluidState.is(FluidTags.LAVA);
    }
    
    @Override
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        if (!this.level().isClientSide()) {
            return super.getPassengerAttachmentPoint(entity, dimensions, partialTick);
        }
        final float min = Math.min(0.25f, super.walkAnimation.speed());
        final float f = super.walkAnimation.position();
        final float f2 = 0.12f * Mth.cos(f * 1.5f) * 2.0f * min;
        return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0.0, f2 * partialTick, 0.0);
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled()) {
            final Entity firstPassenger = this.getFirstPassenger();
            if (firstPassenger instanceof final Player player) {
                if (player.isHolding(Items.WARPED_FUNGUS_ON_A_STICK)) {
                    return player;
                }
            }
        }
        return super.getControllingPassenger();
    }
    
    @Override
    public boolean hasControllingPassenger() {
        if (this.isSaddled()) {
            final Entity firstPassenger = this.getFirstPassenger();
            if (firstPassenger instanceof final Player player) {
                if (player.isHolding(Items.WARPED_FUNGUS_ON_A_STICK)) {
                    return true;
                }
            }
        }
        if (!super.hasControllingPassenger()) {
            return false;
        }
        return true;
    }
    
    @Override
    public Vec3 getDismountLocationForPassenger(final LivingEntity livingEntity) {
        final Vec3[] vec3s = { Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), livingEntity.getYRot()), Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), livingEntity.getYRot() - 22.5f), Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), livingEntity.getYRot() + 22.5f), Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), livingEntity.getYRot() - 45.0f), Entity.getCollisionHorizontalEscapeVector(this.getBbWidth(), livingEntity.getBbWidth(), livingEntity.getYRot() + 45.0f) };
        final Set<BlockPos> set = (Set<BlockPos>)Sets.newLinkedHashSet();
        final double d = this.getBoundingBox().maxY;
        final double d2 = this.getBoundingBox().minY - 0.5;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Vec3 vec3 : vec3s) {
            mutableBlockPos.set(this.getX() + vec3.x, d, this.getZ() + vec3.z);
            for (double d3 = d; d3 > d2; --d3) {
                set.add(mutableBlockPos.immutable());
                mutableBlockPos.move(Direction.DOWN);
            }
        }
        for (final BlockPos blockPos : set) {
            if (!this.level().getFluidState(blockPos).is(FluidTags.LAVA)) {
                final double blockFloorHeight = this.level().getBlockFloorHeight(blockPos);
                if (!DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                    continue;
                }
                final Vec3 vec4 = Vec3.upFromBottomCenterOf(blockPos, blockFloorHeight);
                for (final Pose pose : livingEntity.getDismountPoses()) {
                    final AABB localBoundsForPose = livingEntity.getLocalBoundsForPose(pose);
                    if (DismountHelper.canDismountTo(this.level(), livingEntity, localBoundsForPose.move(vec4))) {
                        livingEntity.setPose(pose);
                        return vec4;
                    }
                }
            }
        }
        return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
    }
    
    @Override
    protected void tickRidden(final Player player, final Vec3 travelVector) {
        this.setRot(player.getYRot(), player.getXRot() * 0.5f);
        final float yRot = this.getYRot();
        super.yHeadRot = yRot;
        super.yBodyRot = yRot;
        super.yRotO = yRot;
        this.steering.tickBoost();
        super.tickRidden(player, travelVector);
    }
    
    @Override
    protected Vec3 getRiddenInput(final Player player, final Vec3 travelVector) {
        return new Vec3(0.0, 0.0, 1.0);
    }
    
    @Override
    protected float getRiddenSpeed(final Player player) {
        return (float)(this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (this.isSuffocating() ? 0.35f : 0.55f) * this.steering.boostFactor());
    }
    
    @Override
    protected float nextStep() {
        return super.moveDist + 0.6f;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(this.isInLava() ? SoundEvents.STRIDER_STEP_LAVA : SoundEvents.STRIDER_STEP, 1.0f, 1.0f);
    }
    
    @Override
    public boolean boost() {
        return this.steering.boost(this.getRandom());
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
        if (this.isInLava()) {
            this.resetFallDistance();
        }
        else {
            super.checkFallDamage(y, onGround, state, pos);
        }
    }
    
    @Override
    public void tick() {
        if (this.isBeingTempted() && super.random.nextInt(140) == 0) {
            this.makeSound(SoundEvents.STRIDER_HAPPY);
        }
        else if (this.isPanicking() && super.random.nextInt(60) == 0) {
            this.makeSound(SoundEvents.STRIDER_RETREAT);
        }
        if (!this.isNoAi()) {
            final BlockState blockState = this.level().getBlockState(this.blockPosition());
            final BlockState blockStateOnLegacy = this.getBlockStateOnLegacy();
            final boolean flag = blockState.is(BlockTags.STRIDER_WARM_BLOCKS) || blockStateOnLegacy.is(BlockTags.STRIDER_WARM_BLOCKS) || this.getFluidHeight(FluidTags.LAVA) > 0.0;
            final Entity vehicle = this.getVehicle();
            boolean b = false;
            Label_0156: {
                if (vehicle instanceof final Strider strider) {
                    if (strider.isSuffocating()) {
                        b = true;
                        break Label_0156;
                    }
                }
                b = false;
            }
            final boolean flag2 = b;
            final boolean suffocating = !flag || flag2;
            if ((suffocating ^ this.isSuffocating()) && CraftEventFactory.callStriderTemperatureChangeEvent(this, suffocating)) {
                this.setSuffocating(suffocating);
            }
        }
        super.tick();
        this.floatStrider();
    }
    
    private boolean isBeingTempted() {
        return this.temptGoal != null && this.temptGoal.isRunning();
    }
    
    @Override
    protected boolean shouldPassengersInheritMalus() {
        return true;
    }
    
    private void floatStrider() {
        if (this.isInLava()) {
            final CollisionContext collisionContext = CollisionContext.of(this);
            if (collisionContext.isAbove(LiquidBlock.SHAPE_STABLE, this.blockPosition(), true) && !this.level().getFluidState(this.blockPosition().above()).is(FluidTags.LAVA)) {
                this.setOnGround(true);
            }
            else {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.05, 0.0));
            }
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.17499999701976776);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return (!this.isPanicking() && !this.isBeingTempted()) ? SoundEvents.STRIDER_AMBIENT : null;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.STRIDER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.STRIDER_DEATH;
    }
    
    @Override
    protected boolean canAddPassenger(final Entity passenger) {
        return !this.isVehicle() && !super.isEyeInLava;
    }
    
    @Override
    public boolean isSensitiveToWater() {
        return true;
    }
    
    @Override
    public boolean isOnFire() {
        return false;
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new StriderPathNavigation(this, level);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (level.getBlockState(pos).getFluidState().is(FluidTags.LAVA)) {
            return 10.0f;
        }
        return this.isInLava() ? Float.NEGATIVE_INFINITY : 0.0f;
    }
    
    @Override
    public Strider getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.STRIDER.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.STRIDER_FOOD);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final boolean isFood = this.isFood(player.getItemInHand(hand));
        if (!isFood && this.isSaddled() && !this.isVehicle() && !player.isSecondaryUseActive()) {
            if (!this.level().isClientSide()) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }
        final InteractionResult interactionResult = super.mobInteract(player, hand);
        if (!interactionResult.consumesAction()) {
            final ItemStack itemInHand = player.getItemInHand(hand);
            return this.isEquippableInSlot(itemInHand, EquipmentSlot.SADDLE) ? itemInHand.interactLivingEntity(player, this, hand) : InteractionResult.PASS;
        }
        if (isFood && !this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STRIDER_EAT, this.getSoundSource(), 1.0f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
        }
        return interactionResult;
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.6f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        if (this.isBaby()) {
            return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        }
        final RandomSource random = level.getRandom();
        if (random.nextInt(30) == 0) {
            final Mob mob = EntityType.ZOMBIFIED_PIGLIN.create(level.getLevel(), EntitySpawnReason.JOCKEY);
            if (mob != null) {
                spawnGroupData = this.spawnJockey(level, difficulty, mob, new Zombie.ZombieGroupData(Zombie.getSpawnAsBabyOdds(random), false));
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WARPED_FUNGUS_ON_A_STICK));
                this.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
                this.setGuaranteedDrop(EquipmentSlot.SADDLE);
            }
        }
        else if (random.nextInt(10) == 0) {
            final AgeableMob ageableMob = EntityType.STRIDER.create(level.getLevel(), EntitySpawnReason.JOCKEY);
            if (ageableMob != null) {
                ageableMob.setAge(-24000);
                spawnGroupData = this.spawnJockey(level, difficulty, ageableMob, null);
            }
        }
        else {
            spawnGroupData = new AgeableMobGroupData(0.5f);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    private SpawnGroupData spawnJockey(final ServerLevelAccessor level, final DifficultyInstance difficulty, final Mob jockey, final SpawnGroupData spawnData) {
        jockey.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
        jockey.finalizeSpawn(level, difficulty, EntitySpawnReason.JOCKEY, spawnData);
        jockey.startRiding(this, true, false);
        return new AgeableMobGroupData(0.0f);
    }
    
    static {
        SUFFOCATING_MODIFIER_ID = Identifier.withDefaultNamespace("suffocating");
        SUFFOCATING_MODIFIER = new AttributeModifier(Strider.SUFFOCATING_MODIFIER_ID, -0.3400000035762787, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        DATA_BOOST_TIME = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.INT);
        DATA_SUFFOCATING = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.BOOLEAN);
    }
    
    static class StriderGoToLavaGoal extends MoveToBlockGoal
    {
        private final Strider strider;
        
        StriderGoToLavaGoal(final Strider strider, final double speedModifier) {
            super(strider, speedModifier, 8, 2);
            this.strider = strider;
        }
        
        public BlockPos getMoveToTarget() {
            return super.blockPos;
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.strider.isInLava() && this.isValidTarget(this.strider.level(), super.blockPos);
        }
        
        @Override
        public boolean canUse() {
            return !this.strider.isInLava() && super.canUse();
        }
        
        @Override
        public boolean shouldRecalculatePath() {
            return super.tryTicks % 20 == 0;
        }
        
        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk != null && chunk.getBlockState(pos).is(Blocks.LAVA) && chunk.getBlockState(pos.above()).isPathfindable(PathComputationType.LAND);
        }
    }
    
    static class StriderPathNavigation extends GroundPathNavigation
    {
        private static final NodeEvaluatorGenerator nodeEvaluatorGenerator;
        
        StriderPathNavigation(final Strider strider, final Level level) {
            super(strider, level);
        }
        
        @Override
        protected PathFinder createPathFinder(final int maxVisitedNodes) {
            super.nodeEvaluator = new WalkNodeEvaluator();
            return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(super.nodeEvaluator, maxVisitedNodes, StriderPathNavigation.nodeEvaluatorGenerator) : new PathFinder(super.nodeEvaluator, maxVisitedNodes);
        }
        
        @Override
        protected boolean hasValidPathType(final PathType pathType) {
            return pathType == PathType.LAVA || pathType == PathType.DAMAGE_FIRE || pathType == PathType.DANGER_FIRE || super.hasValidPathType(pathType);
        }
        
        @Override
        public boolean isStableDestination(final BlockPos pos) {
            return super.level.getBlockState(pos).is(Blocks.LAVA) || super.isStableDestination(pos);
        }
        
        static {
            nodeEvaluatorGenerator = (nodeEvaluatorFeatures -> {
                final WalkNodeEvaluator nodeEvaluator = new WalkNodeEvaluator();
                nodeEvaluator.setCanPassDoors(nodeEvaluatorFeatures.canPassDoors());
                nodeEvaluator.setCanFloat(nodeEvaluatorFeatures.canFloat());
                nodeEvaluator.setCanWalkOverFences(nodeEvaluatorFeatures.canWalkOverFences());
                nodeEvaluator.setCanOpenDoors(nodeEvaluatorFeatures.canOpenDoors());
                return nodeEvaluator;
            });
        }
    }
}
