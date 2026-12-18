// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.turtle;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.Property;
import com.destroystokyo.paper.event.entity.TurtleLayEggEvent;
import com.destroystokyo.paper.event.entity.TurtleStartDiggingEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.core.Vec3i;
import com.destroystokyo.paper.event.entity.TurtleGoHomeEvent;
import io.papermc.paper.event.entity.EntityFertilizeEggEvent;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stats;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.core.Position;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public class Turtle extends Animal
{
    public static final EntityDataAccessor<Boolean> HAS_EGG;
    public static final EntityDataAccessor<Boolean> LAYING_EGG;
    private static final float BABY_SCALE = 0.3f;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final boolean DEFAULT_HAS_EGG = false;
    int layEggCounter;
    public static final TargetingConditions.Selector BABY_ON_LAND_SELECTOR;
    public BlockPos homePos;
    BlockPos travelPos;
    public boolean goingHome;
    
    public Turtle(final EntityType<? extends Turtle> type, final Level level) {
        super(type, level);
        this.homePos = BlockPos.ZERO;
        this.setPathfindingMalus(PathType.WATER, 0.0f);
        this.setPathfindingMalus(PathType.DOOR_IRON_CLOSED, -1.0f);
        this.setPathfindingMalus(PathType.DOOR_WOOD_CLOSED, -1.0f);
        this.setPathfindingMalus(PathType.DOOR_OPEN, -1.0f);
        super.moveControl = new TurtleMoveControl(this);
    }
    
    public void setHomePos(final BlockPos homePos) {
        this.homePos = homePos;
    }
    
    public boolean hasEgg() {
        return super.entityData.get(Turtle.HAS_EGG);
    }
    
    public void setHasEgg(final boolean hasEgg) {
        super.entityData.set(Turtle.HAS_EGG, hasEgg);
    }
    
    public boolean isLayingEgg() {
        return super.entityData.get(Turtle.LAYING_EGG);
    }
    
    void setLayingEgg(final boolean isLayingEgg) {
        this.layEggCounter = (isLayingEgg ? 1 : 0);
        super.entityData.set(Turtle.LAYING_EGG, isLayingEgg);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Turtle.HAS_EGG, false);
        builder.define(Turtle.LAYING_EGG, false);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("home_pos", BlockPos.CODEC, this.homePos);
        output.putBoolean("has_egg", this.hasEgg());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setHomePos(input.read("home_pos", BlockPos.CODEC).orElse(this.blockPosition()));
        super.readAdditionalSaveData(input);
        this.setHasEgg(input.getBooleanOr("has_egg", false));
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.setHomePos(this.blockPosition());
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public static boolean checkTurtleSpawnRules(final EntityType<Turtle> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return pos.getY() < level.getSeaLevel() + 4 && TurtleEggBlock.onSand(level, pos) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new TurtlePanicGoal(this, 1.2));
        super.goalSelector.addGoal(1, new TurtleBreedGoal(this, 1.0));
        super.goalSelector.addGoal(1, new TurtleLayEggGoal(this, 1.0));
        super.goalSelector.addGoal(2, new TemptGoal(this, 1.1, GlobalTemptationLookup.TURTLE_FOOD, false));
        super.goalSelector.addGoal(3, new TurtleGoToWaterGoal(this, 1.0));
        super.goalSelector.addGoal(4, new TurtleGoHomeGoal(this, 1.0));
        super.goalSelector.addGoal(7, new TurtleTravelGoal(this, 1.0));
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(9, new TurtleRandomStrollGoal(this, 1.0, 100));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    @Override
    public boolean isPushedByFluid() {
        return false;
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return (!this.isInWater() && this.onGround() && !this.isBaby()) ? SoundEvents.TURTLE_AMBIENT_LAND : super.getAmbientSound();
    }
    
    @Override
    protected void playSwimSound(final float volume) {
        super.playSwimSound(volume * 1.5f);
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.TURTLE_SWIM;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isBaby() ? SoundEvents.TURTLE_HURT_BABY : SoundEvents.TURTLE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isBaby() ? SoundEvents.TURTLE_DEATH_BABY : SoundEvents.TURTLE_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        final SoundEvent soundEvent = this.isBaby() ? SoundEvents.TURTLE_SHAMBLE_BABY : SoundEvents.TURTLE_SHAMBLE;
        this.playSound(soundEvent, 0.15f, 1.0f);
    }
    
    @Override
    public boolean canFallInLove() {
        return super.canFallInLove() && !this.hasEgg();
    }
    
    @Override
    protected float nextStep() {
        return super.moveDist + 0.15f;
    }
    
    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.3f : 1.0f;
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new TurtlePathNavigation(this, level);
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.TURTLE.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.TURTLE_FOOD);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        if (!this.goingHome && level.getFluidState(pos).is(FluidTags.WATER)) {
            return 10.0f;
        }
        return TurtleEggBlock.onSand(level, pos) ? 10.0f : level.getPathfindingCostFromLightLevels(pos);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isAlive() && this.isLayingEgg() && this.layEggCounter >= 1 && this.layEggCounter % 5 == 0) {
            final BlockPos blockPos = this.blockPosition();
            if (TurtleEggBlock.onSand(this.level(), blockPos)) {
                this.level().levelEvent(2001, blockPos, Block.getId(this.level().getBlockState(blockPos.below())));
                this.gameEvent(GameEvent.ENTITY_ACTION);
            }
        }
    }
    
    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!this.isBaby()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (serverLevel.getGameRules().get(GameRules.MOB_DROPS)) {
                    super.forceDrops = true;
                    this.dropFromGiftLootTable(serverLevel, BuiltInLootTables.TURTLE_GROW, this::spawnAtLocation);
                    super.forceDrops = false;
                }
            }
        }
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        this.moveRelative(0.1f, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        if (this.getTarget() == null && (!this.goingHome || !this.homePos.closerToCenterThan(this.position(), 20.0))) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
        }
    }
    
    @Override
    public boolean canBeLeashed() {
        return false;
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        this.hurtServer(level, this.damageSources().lightningBolt().eventEntityDamager(lightning), Float.MAX_VALUE);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Turtle.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    static {
        HAS_EGG = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
        LAYING_EGG = SynchedEntityData.defineId(Turtle.class, EntityDataSerializers.BOOLEAN);
        BABY_DIMENSIONS = EntityType.TURTLE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityType.TURTLE.getHeight(), -0.25f)).scale(0.3f);
        BABY_ON_LAND_SELECTOR = ((entity, level) -> entity.isBaby() && !entity.isInWater());
    }
    
    static class TurtleBreedGoal extends BreedGoal
    {
        private final Turtle turtle;
        
        TurtleBreedGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, speedModifier);
            this.turtle = turtle;
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && !this.turtle.hasEgg();
        }
        
        @Override
        protected void breed() {
            ServerPlayer loveCause = super.animal.getLoveCause();
            if (loveCause == null && super.partner.getLoveCause() != null) {
                loveCause = super.partner.getLoveCause();
            }
            final EntityFertilizeEggEvent event = CraftEventFactory.callEntityFertilizeEggEvent(super.animal, super.partner);
            if (event.isCancelled()) {
                return;
            }
            if (loveCause != null) {
                loveCause.awardStat(Stats.ANIMALS_BRED);
                CriteriaTriggers.BRED_ANIMALS.trigger(loveCause, super.animal, super.partner, null);
            }
            this.turtle.setHasEgg(true);
            super.animal.setAge(6000);
            super.partner.setAge(6000);
            super.animal.resetLove();
            super.partner.resetLove();
            final RandomSource random = super.animal.getRandom();
            if (Goal.getServerLevel(super.level).getGameRules().get(GameRules.MOB_DROPS) && event.getExperience() > 0) {
                super.level.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(super.level, super.animal.position(), Vec3.ZERO, event.getExperience(), ExperienceOrb.SpawnReason.BREED, loveCause, this.turtle));
            }
        }
    }
    
    static class TurtleGoHomeGoal extends Goal
    {
        private final Turtle turtle;
        private final double speedModifier;
        private boolean stuck;
        private int closeToHomeTryTicks;
        private static final int GIVE_UP_TICKS = 600;
        
        TurtleGoHomeGoal(final Turtle turtle, final double speedModifier) {
            this.turtle = turtle;
            this.speedModifier = speedModifier;
        }
        
        @Override
        public boolean canUse() {
            return !this.turtle.isBaby() && (this.turtle.hasEgg() || (this.turtle.getRandom().nextInt(Goal.reducedTickDelay(700)) == 0 && !this.turtle.homePos.closerToCenterThan(this.turtle.position(), 64.0))) && new TurtleGoHomeEvent((org.bukkit.entity.Turtle)this.turtle.getBukkitEntity()).callEvent();
        }
        
        @Override
        public void start() {
            this.turtle.goingHome = true;
            this.stuck = false;
            this.closeToHomeTryTicks = 0;
        }
        
        @Override
        public void stop() {
            this.turtle.goingHome = false;
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.turtle.homePos.closerToCenterThan(this.turtle.position(), 7.0) && !this.stuck && this.closeToHomeTryTicks <= this.adjustedTickDelay(600);
        }
        
        @Override
        public void tick() {
            final BlockPos blockPos = this.turtle.homePos;
            final boolean flag = blockPos.closerToCenterThan(this.turtle.position(), 16.0);
            if (flag) {
                ++this.closeToHomeTryTicks;
            }
            if (this.turtle.getNavigation().isDone()) {
                final Vec3 vec3 = Vec3.atBottomCenterOf(blockPos);
                Vec3 posTowards = DefaultRandomPos.getPosTowards(this.turtle, 16, 3, vec3, 0.3141592741012573);
                if (posTowards == null) {
                    posTowards = DefaultRandomPos.getPosTowards(this.turtle, 8, 7, vec3, 1.5707963705062866);
                }
                if (posTowards != null && !flag && !this.turtle.level().getBlockState(BlockPos.containing(posTowards)).is(Blocks.WATER)) {
                    posTowards = DefaultRandomPos.getPosTowards(this.turtle, 16, 5, vec3, 1.5707963705062866);
                }
                if (posTowards == null) {
                    this.stuck = true;
                    return;
                }
                this.turtle.getNavigation().moveTo(posTowards.x, posTowards.y, posTowards.z, this.speedModifier);
            }
        }
    }
    
    static class TurtleGoToWaterGoal extends MoveToBlockGoal
    {
        private static final int GIVE_UP_TICKS = 1200;
        private final Turtle turtle;
        
        TurtleGoToWaterGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, turtle.isBaby() ? 2.0 : speedModifier, 24);
            this.turtle = turtle;
            super.verticalSearchStart = -1;
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.turtle.isInWater() && super.tryTicks <= 1200 && this.isValidTarget(this.turtle.level(), super.blockPos);
        }
        
        @Override
        public boolean canUse() {
            return (this.turtle.isBaby() && !this.turtle.isInWater()) ? super.canUse() : (!this.turtle.goingHome && !this.turtle.isInWater() && !this.turtle.hasEgg() && super.canUse());
        }
        
        @Override
        public boolean shouldRecalculatePath() {
            return super.tryTicks % 160 == 0;
        }
        
        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk != null && chunk.getBlockState(pos).is(Blocks.WATER);
        }
    }
    
    static class TurtleLayEggGoal extends MoveToBlockGoal
    {
        private final Turtle turtle;
        
        TurtleLayEggGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, speedModifier, 16);
            this.turtle = turtle;
        }
        
        @Override
        public boolean canUse() {
            return this.turtle.hasEgg() && this.turtle.homePos.closerToCenterThan(this.turtle.position(), 9.0) && super.canUse();
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.turtle.hasEgg() && this.turtle.homePos.closerToCenterThan(this.turtle.position(), 9.0);
        }
        
        @Override
        public void tick() {
            super.tick();
            final BlockPos blockPos = this.turtle.blockPosition();
            if (!this.turtle.isInWater() && this.isReachedTarget()) {
                if (this.turtle.layEggCounter < 1) {
                    this.turtle.setLayingEgg(new TurtleStartDiggingEvent((org.bukkit.entity.Turtle)this.turtle.getBukkitEntity(), CraftLocation.toBukkit(super.blockPos, this.turtle.level())).callEvent());
                }
                else if (this.turtle.layEggCounter > this.adjustedTickDelay(200)) {
                    final int eggCount = this.turtle.random.nextInt(4) + 1;
                    final TurtleLayEggEvent layEggEvent = new TurtleLayEggEvent((org.bukkit.entity.Turtle)this.turtle.getBukkitEntity(), CraftLocation.toBukkit(super.blockPos.above(), this.turtle.level()), eggCount);
                    if (layEggEvent.callEvent() && CraftEventFactory.callEntityChangeBlockEvent(this.turtle, super.blockPos.above(), ((StateHolder<O, BlockState>)Blocks.TURTLE_EGG.defaultBlockState()).setValue((Property<Comparable>)TurtleEggBlock.EGGS, layEggEvent.getEggCount()))) {
                        final Level level = this.turtle.level();
                        level.playSound(null, blockPos, SoundEvents.TURTLE_LAY_EGG, SoundSource.BLOCKS, 0.3f, 0.9f + level.random.nextFloat() * 0.2f);
                        final BlockPos blockPos2 = super.blockPos.above();
                        final BlockState blockState = ((StateHolder<O, BlockState>)Blocks.TURTLE_EGG.defaultBlockState()).setValue((Property<Comparable>)TurtleEggBlock.EGGS, layEggEvent.getEggCount());
                        level.setBlock(blockPos2, blockState, 3);
                        level.gameEvent(GameEvent.BLOCK_PLACE, blockPos2, GameEvent.Context.of(this.turtle, blockState));
                    }
                    this.turtle.setHasEgg(false);
                    this.turtle.setLayingEgg(false);
                    this.turtle.setInLoveTime(600);
                }
                if (this.turtle.isLayingEgg()) {
                    final Turtle turtle = this.turtle;
                    ++turtle.layEggCounter;
                }
            }
        }
        
        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk != null && chunk.getBlockState(pos.above()).isAir() && TurtleEggBlock.isSand(level, pos);
        }
    }
    
    static class TurtleMoveControl extends MoveControl
    {
        private final Turtle turtle;
        
        TurtleMoveControl(final Turtle mob) {
            super(mob);
            this.turtle = mob;
        }
        
        private void updateSpeed() {
            if (this.turtle.isInWater()) {
                this.turtle.setDeltaMovement(this.turtle.getDeltaMovement().add(0.0, 0.005, 0.0));
                if (!this.turtle.homePos.closerToCenterThan(this.turtle.position(), 16.0)) {
                    this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 2.0f, 0.08f));
                }
                if (this.turtle.isBaby()) {
                    this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 3.0f, 0.06f));
                }
            }
            else if (this.turtle.onGround()) {
                this.turtle.setSpeed(Math.max(this.turtle.getSpeed() / 2.0f, 0.06f));
            }
        }
        
        @Override
        public void tick() {
            this.updateSpeed();
            if (super.operation == Operation.MOVE_TO && !this.turtle.getNavigation().isDone()) {
                final double d = super.wantedX - this.turtle.getX();
                double d2 = super.wantedY - this.turtle.getY();
                final double d3 = super.wantedZ - this.turtle.getZ();
                final double squareRoot = Math.sqrt(d * d + d2 * d2 + d3 * d3);
                if (squareRoot < 9.999999747378752E-6) {
                    super.mob.setSpeed(0.0f);
                }
                else {
                    d2 /= squareRoot;
                    final float f = (float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f;
                    this.turtle.setYRot(this.rotlerp(this.turtle.getYRot(), f, 90.0f));
                    this.turtle.yBodyRot = this.turtle.getYRot();
                    final float f2 = (float)(super.speedModifier * this.turtle.getAttributeValue(Attributes.MOVEMENT_SPEED));
                    this.turtle.setSpeed(Mth.lerp(0.125f, this.turtle.getSpeed(), f2));
                    this.turtle.setDeltaMovement(this.turtle.getDeltaMovement().add(0.0, this.turtle.getSpeed() * d2 * 0.1, 0.0));
                }
            }
            else {
                this.turtle.setSpeed(0.0f);
            }
        }
    }
    
    static class TurtlePanicGoal extends PanicGoal
    {
        TurtlePanicGoal(final Turtle turtle, final double speedModifier) {
            super(turtle, speedModifier);
        }
        
        @Override
        public boolean canUse() {
            if (!this.shouldPanic()) {
                return false;
            }
            final BlockPos blockPos = this.lookForWater(super.mob.level(), super.mob, 7);
            if (blockPos != null) {
                super.posX = blockPos.getX();
                super.posY = blockPos.getY();
                super.posZ = blockPos.getZ();
                return true;
            }
            return this.findRandomPosition();
        }
    }
    
    static class TurtlePathNavigation extends AmphibiousPathNavigation
    {
        TurtlePathNavigation(final Turtle turtle, final Level level) {
            super(turtle, level);
        }
        
        @Override
        public boolean isStableDestination(final BlockPos pos) {
            final Mob mob = super.mob;
            if (mob instanceof final Turtle turtle) {
                if (turtle.travelPos != null) {
                    return super.level.getBlockState(pos).is(Blocks.WATER);
                }
            }
            return !super.level.getBlockState(pos.below()).isAir();
        }
    }
    
    static class TurtleRandomStrollGoal extends RandomStrollGoal
    {
        private final Turtle turtle;
        
        TurtleRandomStrollGoal(final Turtle turtle, final double speedModifier, final int interval) {
            super(turtle, speedModifier, interval);
            this.turtle = turtle;
        }
        
        @Override
        public boolean canUse() {
            return !super.mob.isInWater() && !this.turtle.goingHome && !this.turtle.hasEgg() && super.canUse();
        }
    }
    
    static class TurtleTravelGoal extends Goal
    {
        private final Turtle turtle;
        private final double speedModifier;
        private boolean stuck;
        
        TurtleTravelGoal(final Turtle turtle, final double speedModifier) {
            this.turtle = turtle;
            this.speedModifier = speedModifier;
        }
        
        @Override
        public boolean canUse() {
            return !this.turtle.goingHome && !this.turtle.hasEgg() && this.turtle.isInWater();
        }
        
        @Override
        public void start() {
            final int i = 512;
            final int i2 = 4;
            final RandomSource randomSource = this.turtle.random;
            final int i3 = randomSource.nextInt(1025) - 512;
            int i4 = randomSource.nextInt(9) - 4;
            final int i5 = randomSource.nextInt(1025) - 512;
            if (i4 + this.turtle.getY() > this.turtle.level().getSeaLevel() - 1) {
                i4 = 0;
            }
            this.turtle.travelPos = BlockPos.containing(i3 + this.turtle.getX(), i4 + this.turtle.getY(), i5 + this.turtle.getZ());
            this.stuck = false;
        }
        
        @Override
        public void tick() {
            if (this.turtle.travelPos == null) {
                this.stuck = true;
            }
            else if (this.turtle.getNavigation().isDone()) {
                final Vec3 vec3 = Vec3.atBottomCenterOf(this.turtle.travelPos);
                Vec3 posTowards = DefaultRandomPos.getPosTowards(this.turtle, 16, 3, vec3, 0.3141592741012573);
                if (posTowards == null) {
                    posTowards = DefaultRandomPos.getPosTowards(this.turtle, 8, 7, vec3, 1.5707963705062866);
                }
                if (posTowards != null) {
                    final int floor = Mth.floor(posTowards.x);
                    final int floor2 = Mth.floor(posTowards.z);
                    final int i = 34;
                    if (!this.turtle.level().hasChunksAt(floor - 34, floor2 - 34, floor + 34, floor2 + 34)) {
                        posTowards = null;
                    }
                }
                if (posTowards == null) {
                    this.stuck = true;
                    return;
                }
                this.turtle.getNavigation().moveTo(posTowards.x, posTowards.y, posTowards.z, this.speedModifier);
            }
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.turtle.getNavigation().isDone() && !this.stuck && !this.turtle.goingHome && !this.turtle.isInLove() && !this.turtle.hasEgg();
        }
        
        @Override
        public void stop() {
            this.turtle.travelPos = null;
            super.stop();
        }
    }
}
