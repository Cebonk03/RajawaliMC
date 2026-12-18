// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.zombie;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import java.util.EnumSet;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.Difficulty;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class Drowned extends Zombie implements RangedAttackMob
{
    public static final float NAUTILUS_SHELL_CHANCE = 0.03f;
    private static final float ZOMBIE_NAUTILUS_JOCKEY_CHANCE = 0.5f;
    boolean searchingForLand;
    
    public Drowned(final EntityType<? extends Drowned> type, final Level level) {
        super(type, level);
        super.moveControl = new DrownedMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0f);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new AmphibiousPathNavigation(this, level);
    }
    
    @Override
    protected void addBehaviourGoals() {
        super.goalSelector.addGoal(1, new DrownedGoToWaterGoal(this, 1.0));
        super.goalSelector.addGoal(2, new DrownedTridentAttackGoal(this, 1.0, 40, 10.0f));
        super.goalSelector.addGoal(2, new DrownedAttackGoal(this, 1.0, false));
        super.goalSelector.addGoal(5, new DrownedGoToBeachGoal(this, 1.0));
        super.goalSelector.addGoal(6, new DrownedSwimUpGoal(this, 1.0, this.level().getSeaLevel()));
        super.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Drowned.class }).setAlertOthers(ZombifiedPiglin.class));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, 10, true, false, (entity, level) -> this.okTarget(entity)));
        if (this.level().spigotConfig.zombieAggressiveTowardsVillager) {
            super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, AbstractVillager.class, false));
        }
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, true));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, Axolotl.class, true, false));
        super.targetSelector.addGoal(5, new NearestAttackableTargetGoal<Object>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }
    
    @Override
    public boolean isSwimming() {
        return this.getSharedFlag(4);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        spawnGroupData = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        if (this.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty() && level.getRandom().nextFloat() < 0.03f) {
            this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.NAUTILUS_SHELL));
            this.setGuaranteedDrop(EquipmentSlot.OFFHAND);
        }
        if ((spawnReason == EntitySpawnReason.NATURAL || spawnReason == EntitySpawnReason.STRUCTURE) && this.getMainHandItem().is(Items.TRIDENT) && level.getRandom().nextFloat() < 0.5f && !this.isBaby() && !level.getBiome(this.blockPosition()).is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS)) {
            final ZombieNautilus zombieNautilus = EntityType.ZOMBIE_NAUTILUS.create(this.level(), EntitySpawnReason.JOCKEY);
            if (zombieNautilus != null) {
                if (spawnReason == EntitySpawnReason.STRUCTURE) {
                    zombieNautilus.setPersistenceRequired();
                }
                zombieNautilus.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
                zombieNautilus.finalizeSpawn(level, difficulty, spawnReason, null);
                this.startRiding(zombieNautilus, false, false);
                level.addFreshEntity(zombieNautilus);
            }
        }
        return spawnGroupData;
    }
    
    public static boolean checkDrownedSpawnRules(final EntityType<Drowned> entityType, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (!level.getFluidState(pos.below()).is(FluidTags.WATER) && !EntitySpawnReason.isSpawner(spawnReason)) {
            return false;
        }
        final Holder<Biome> biome = level.getBiome(pos);
        final boolean flag = level.getDifficulty() != Difficulty.PEACEFUL && (EntitySpawnReason.ignoresLightRequirements(spawnReason) || Monster.isDarkEnoughToSpawn(level, pos, random)) && (EntitySpawnReason.isSpawner(spawnReason) || level.getFluidState(pos).is(FluidTags.WATER));
        return (flag && (EntitySpawnReason.isSpawner(spawnReason) || spawnReason == EntitySpawnReason.REINFORCEMENT)) || (biome.is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS) ? (random.nextInt(15) == 0 && flag) : (random.nextInt(40) == 0 && isDeepEnoughToSpawn(level, pos) && flag));
    }
    
    private static boolean isDeepEnoughToSpawn(final LevelAccessor level, final BlockPos pos) {
        return pos.getY() < level.getSeaLevel() - 5;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.DROWNED_AMBIENT_WATER : SoundEvents.DROWNED_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isInWater() ? SoundEvents.DROWNED_HURT_WATER : SoundEvents.DROWNED_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.DROWNED_DEATH_WATER : SoundEvents.DROWNED_DEATH;
    }
    
    @Override
    protected SoundEvent getStepSound() {
        return SoundEvents.DROWNED_STEP;
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.DROWNED_SWIM;
    }
    
    @Override
    protected boolean canSpawnInLiquids() {
        return true;
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        if (random.nextFloat() > 0.9) {
            final int randomInt = random.nextInt(16);
            if (randomInt < 10) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
            }
            else {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FISHING_ROD));
            }
        }
    }
    
    @Override
    protected boolean canReplaceCurrentItem(final ItemStack newItem, final ItemStack currentItem, final EquipmentSlot slot) {
        return !currentItem.is(Items.NAUTILUS_SHELL) && super.canReplaceCurrentItem(newItem, currentItem, slot);
    }
    
    @Override
    protected boolean convertsInWater() {
        return false;
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }
    
    public boolean okTarget(final LivingEntity target) {
        return target != null && (!this.level().isBrightOutside() || target.isInWater());
    }
    
    @Override
    public boolean isPushedByFluid() {
        return !this.isSwimming();
    }
    
    boolean wantsToSwim() {
        if (this.searchingForLand) {
            return true;
        }
        final LivingEntity target = this.getTarget();
        return target != null && target.isInWater();
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        if (this.isUnderWater() && this.wantsToSwim()) {
            this.moveRelative(0.01f, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        }
        else {
            super.travelInWater(travelVector, gravity, isFalling, previousY);
        }
    }
    
    @Override
    public void updateSwimming() {
        if (!this.level().isClientSide()) {
            this.setSwimming(this.isEffectiveAi() && this.isUnderWater() && this.wantsToSwim());
        }
    }
    
    @Override
    public boolean isVisuallySwimming() {
        return this.isSwimming() && !this.isPassenger();
    }
    
    protected boolean closeToNextPos() {
        final Path path = this.getNavigation().getPath();
        if (path != null && path.isProcessed()) {
            final BlockPos target = path.getTarget();
            if (target != null) {
                final double d = this.distanceToSqr(target.getX(), target.getY(), target.getZ());
                if (d < 4.0) {
                    return true;
                }
            }
        }
        return false;
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        final ItemStack mainHandItem = this.getMainHandItem();
        final ItemStack itemStack = mainHandItem.is(Items.TRIDENT) ? mainHandItem : new ItemStack(Items.TRIDENT);
        final ThrownTrident thrownTrident = new ThrownTrident(this.level(), this, itemStack);
        final double d = target.getX() - this.getX();
        final double d2 = target.getY(0.3333333333333333) - thrownTrident.getY();
        final double d3 = target.getZ() - this.getZ();
        final double squareRoot = Math.sqrt(d * d + d3 * d3);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            Projectile.spawnProjectileUsingShoot(thrownTrident, serverLevel, itemStack, d, d2 + squareRoot * 0.20000000298023224, d3, 1.6f, (float)(14 - this.level().getDifficulty().getId() * 4));
        }
        this.playSound(SoundEvents.DROWNED_SHOOT, 1.0f, 1.0f / (this.getRandom().nextFloat() * 0.4f + 0.8f));
    }
    
    @Override
    public TagKey<Item> getPreferredWeaponType() {
        return ItemTags.DROWNED_PREFERRED_WEAPONS;
    }
    
    public void setSearchingForLand(final boolean searchingForLand) {
        this.searchingForLand = searchingForLand;
    }
    
    @Override
    public void rideTick() {
        super.rideTick();
        final Entity controlledVehicle = this.getControlledVehicle();
        if (controlledVehicle instanceof final PathfinderMob pathfinderMob) {
            super.yBodyRot = pathfinderMob.yBodyRot;
        }
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        return !stack.is(ItemTags.SPEARS) && super.wantsToPickUp(level, stack);
    }
    
    static class DrownedAttackGoal extends ZombieAttackGoal
    {
        private final Drowned drowned;
        
        public DrownedAttackGoal(final Drowned drowned, final double speedModifier, final boolean followingTargetEvenIfNotSeen) {
            super(drowned, speedModifier, followingTargetEvenIfNotSeen);
            this.drowned = drowned;
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && this.drowned.okTarget(this.drowned.getTarget());
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && this.drowned.okTarget(this.drowned.getTarget());
        }
    }
    
    static class DrownedGoToBeachGoal extends MoveToBlockGoal
    {
        private final Drowned drowned;
        
        public DrownedGoToBeachGoal(final Drowned drowned, final double speedModifier) {
            super(drowned, speedModifier, 8, 2);
            this.drowned = drowned;
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && !this.drowned.level().isBrightOutside() && this.drowned.isInWater() && this.drowned.getY() >= this.drowned.level().getSeaLevel() - 3;
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse();
        }
        
        @Override
        protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
            final ChunkAccess chunk = level.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) {
                return false;
            }
            final BlockPos blockPos = pos.above();
            return chunk.getBlockState(blockPos).isAir() && chunk.getBlockState(blockPos.above()).isAir() && chunk.getBlockState(pos).entityCanStandOn(level, pos, this.drowned);
        }
        
        @Override
        public void start() {
            this.drowned.setSearchingForLand(false);
            super.start();
        }
        
        @Override
        public void stop() {
            super.stop();
        }
    }
    
    static class DrownedGoToWaterGoal extends Goal
    {
        private final PathfinderMob mob;
        private double wantedX;
        private double wantedY;
        private double wantedZ;
        private final double speedModifier;
        private final Level level;
        
        public DrownedGoToWaterGoal(final PathfinderMob mob, final double speedModifier) {
            this.mob = mob;
            this.speedModifier = speedModifier;
            this.level = mob.level();
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            if (!this.level.isBrightOutside()) {
                return false;
            }
            if (this.mob.isInWater()) {
                return false;
            }
            final Vec3 waterPos = this.getWaterPos();
            if (waterPos == null) {
                return false;
            }
            this.wantedX = waterPos.x;
            this.wantedY = waterPos.y;
            this.wantedZ = waterPos.z;
            return true;
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.mob.getNavigation().isDone();
        }
        
        @Override
        public void start() {
            this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
        }
        
        private Vec3 getWaterPos() {
            final RandomSource random = this.mob.getRandom();
            final BlockPos blockPos = this.mob.blockPosition();
            for (int i = 0; i < 10; ++i) {
                final BlockPos blockPos2 = blockPos.offset(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);
                if (this.level.getBlockState(blockPos2).is(Blocks.WATER)) {
                    return Vec3.atBottomCenterOf(blockPos2);
                }
            }
            return null;
        }
    }
    
    static class DrownedMoveControl extends MoveControl
    {
        private final Drowned drowned;
        
        public DrownedMoveControl(final Drowned mob) {
            super(mob);
            this.drowned = mob;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = this.drowned.getTarget();
            if (this.drowned.wantsToSwim() && this.drowned.isInWater()) {
                if ((target != null && target.getY() > this.drowned.getY()) || this.drowned.searchingForLand) {
                    this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(0.0, 0.002, 0.0));
                }
                if (super.operation != Operation.MOVE_TO || this.drowned.getNavigation().isDone()) {
                    this.drowned.setSpeed(0.0f);
                    return;
                }
                final double d = super.wantedX - this.drowned.getX();
                double d2 = super.wantedY - this.drowned.getY();
                final double d3 = super.wantedZ - this.drowned.getZ();
                final double squareRoot = Math.sqrt(d * d + d2 * d2 + d3 * d3);
                d2 /= squareRoot;
                final float f = (float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f;
                this.drowned.setYRot(this.rotlerp(this.drowned.getYRot(), f, 90.0f));
                this.drowned.yBodyRot = this.drowned.getYRot();
                final float f2 = (float)(super.speedModifier * this.drowned.getAttributeValue(Attributes.MOVEMENT_SPEED));
                final float f3 = Mth.lerp(0.125f, this.drowned.getSpeed(), f2);
                this.drowned.setSpeed(f3);
                this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(f3 * d * 0.005, f3 * d2 * 0.1, f3 * d3 * 0.005));
            }
            else {
                if (!this.drowned.onGround()) {
                    this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(0.0, -0.008, 0.0));
                }
                super.tick();
            }
        }
    }
    
    static class DrownedSwimUpGoal extends Goal
    {
        private final Drowned drowned;
        private final double speedModifier;
        private final int seaLevel;
        private boolean stuck;
        
        public DrownedSwimUpGoal(final Drowned drowned, final double speedModifier, final int seaLevel) {
            this.drowned = drowned;
            this.speedModifier = speedModifier;
            this.seaLevel = seaLevel;
        }
        
        @Override
        public boolean canUse() {
            return !this.drowned.level().isBrightOutside() && this.drowned.isInWater() && this.drowned.getY() < this.seaLevel - 2;
        }
        
        @Override
        public boolean canContinueToUse() {
            return this.canUse() && !this.stuck;
        }
        
        @Override
        public void tick() {
            if (this.drowned.getY() < this.seaLevel - 1 && (this.drowned.getNavigation().isDone() || this.drowned.closeToNextPos())) {
                final Vec3 posTowards = DefaultRandomPos.getPosTowards(this.drowned, 4, 8, new Vec3(this.drowned.getX(), this.seaLevel - 1, this.drowned.getZ()), 1.5707963705062866);
                if (posTowards == null) {
                    this.stuck = true;
                    return;
                }
                this.drowned.getNavigation().moveTo(posTowards.x, posTowards.y, posTowards.z, this.speedModifier);
            }
        }
        
        @Override
        public void start() {
            this.drowned.setSearchingForLand(true);
            this.stuck = false;
        }
        
        @Override
        public void stop() {
            this.drowned.setSearchingForLand(false);
        }
    }
    
    static class DrownedTridentAttackGoal extends RangedAttackGoal
    {
        private final Drowned drowned;
        
        public DrownedTridentAttackGoal(final RangedAttackMob rangedAttackMob, final double speedModifier, final int attackInterval, final float attackRadius) {
            super(rangedAttackMob, speedModifier, attackInterval, attackRadius);
            this.drowned = (Drowned)rangedAttackMob;
        }
        
        @Override
        public boolean canUse() {
            return super.canUse() && this.drowned.getMainHandItem().is(Items.TRIDENT);
        }
        
        @Override
        public void start() {
            super.start();
            this.drowned.setAggressive(true);
            this.drowned.startUsingItem(InteractionHand.MAIN_HAND);
        }
        
        @Override
        public void stop() {
            super.stop();
            this.drowned.stopUsingItem();
            this.drowned.setAggressive(false);
        }
    }
}
