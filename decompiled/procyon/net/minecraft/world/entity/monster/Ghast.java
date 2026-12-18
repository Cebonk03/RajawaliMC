// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Position;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Vec3i;
import java.util.Iterator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.ai.control.MoveControl;
import java.util.EnumSet;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Difficulty;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Mob;

public class Ghast extends Mob implements Enemy
{
    public static final EntityDataAccessor<Boolean> DATA_IS_CHARGING;
    private static final byte DEFAULT_EXPLOSION_POWER = 1;
    private int explosionPower;
    
    public Ghast(final EntityType<? extends Ghast> type, final Level level) {
        super(type, level);
        this.explosionPower = 1;
        super.xpReward = 5;
        super.moveControl = new GhastMoveControl(this, false, () -> false);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(5, new RandomFloatAroundGoal(this));
        super.goalSelector.addGoal(7, new GhastLookGoal(this));
        super.goalSelector.addGoal(7, new GhastShootFireballGoal(this));
        super.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Object>(this, Player.class, 10, true, false, (entity, level) -> Math.abs(entity.getY() - this.getY()) <= 4.0));
    }
    
    public boolean isCharging() {
        return super.entityData.get(Ghast.DATA_IS_CHARGING);
    }
    
    public void setCharging(final boolean charging) {
        super.entityData.set(Ghast.DATA_IS_CHARGING, charging);
    }
    
    public int getExplosionPower() {
        return this.explosionPower;
    }
    
    public void setExplosionPower(final int explosionPower) {
        this.explosionPower = explosionPower;
    }
    
    private static boolean isReflectedFireball(final DamageSource damageSource) {
        return damageSource.getDirectEntity() instanceof LargeFireball && damageSource.getEntity() instanceof Player;
    }
    
    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource damageSource) {
        return (this.isInvulnerable() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) || (!isReflectedFireball(damageSource) && super.isInvulnerableTo(level, damageSource));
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
        this.travelFlying(travelVector, 0.02f);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (isReflectedFireball(damageSource)) {
            super.hurtServer(level, damageSource, 1000.0f);
            return true;
        }
        return !this.isInvulnerableTo(level, damageSource) && super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Ghast.DATA_IS_CHARGING, false);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.FOLLOW_RANGE, 100.0).add(Attributes.CAMERA_DISTANCE, 8.0).add(Attributes.FLYING_SPEED, 0.06);
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.GHAST_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.GHAST_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.GHAST_DEATH;
    }
    
    @Override
    public float getSoundVolume() {
        return 5.0f;
    }
    
    public static boolean checkGhastSpawnRules(final EntityType<Ghast> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(20) == 0 && Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, random);
    }
    
    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("ExplosionPower", (byte)this.explosionPower);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.explosionPower = input.getByteOr("ExplosionPower", (byte)1);
    }
    
    @Override
    public boolean supportQuadLeashAsHolder() {
        return true;
    }
    
    @Override
    public double leashElasticDistance() {
        return 10.0;
    }
    
    @Override
    public double leashSnapDistance() {
        return 16.0;
    }
    
    public static void faceMovementDirection(final Mob mob) {
        if (mob.getTarget() == null) {
            final Vec3 deltaMovement = mob.getDeltaMovement();
            mob.setYRot(-(float)Mth.atan2(deltaMovement.x, deltaMovement.z) * 57.295776f);
            mob.yBodyRot = mob.getYRot();
        }
        else {
            final LivingEntity target = mob.getTarget();
            final double d = 64.0;
            if (target.distanceToSqr(mob) < 4096.0) {
                final double d2 = target.getX() - mob.getX();
                final double d3 = target.getZ() - mob.getZ();
                mob.setYRot(-(float)Mth.atan2(d2, d3) * 57.295776f);
                mob.yBodyRot = mob.getYRot();
            }
        }
    }
    
    static {
        DATA_IS_CHARGING = SynchedEntityData.defineId(Ghast.class, EntityDataSerializers.BOOLEAN);
    }
    
    public static class GhastLookGoal extends Goal
    {
        private final Mob ghast;
        
        public GhastLookGoal(final Mob ghast) {
            this.ghast = ghast;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            return true;
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            Ghast.faceMovementDirection(this.ghast);
        }
    }
    
    public static class GhastMoveControl extends MoveControl
    {
        private final Mob ghast;
        private int floatDuration;
        private final boolean careful;
        private final BooleanSupplier shouldBeStopped;
        
        public GhastMoveControl(final Mob mob, final boolean careful, final BooleanSupplier shouldBeStopped) {
            super(mob);
            this.ghast = mob;
            this.careful = careful;
            this.shouldBeStopped = shouldBeStopped;
        }
        
        @Override
        public void tick() {
            if (this.shouldBeStopped.getAsBoolean()) {
                super.operation = Operation.WAIT;
                this.ghast.stopInPlace();
            }
            if (super.operation == Operation.MOVE_TO && this.floatDuration-- <= 0) {
                this.floatDuration = this.floatDuration + this.ghast.getRandom().nextInt(5) + 2;
                final Vec3 vec3 = new Vec3(super.wantedX - this.ghast.getX(), super.wantedY - this.ghast.getY(), super.wantedZ - this.ghast.getZ());
                if (this.canReach(vec3)) {
                    this.ghast.setDeltaMovement(this.ghast.getDeltaMovement().add(vec3.normalize().scale(this.ghast.getAttributeValue(Attributes.FLYING_SPEED) * 5.0 / 3.0)));
                }
                else {
                    super.operation = Operation.WAIT;
                }
            }
        }
        
        private boolean canReach(final Vec3 delta) {
            final AABB boundingBox = this.ghast.getBoundingBox();
            final AABB aabb = boundingBox.move(delta);
            if (this.careful) {
                for (final BlockPos blockPos : BlockPos.betweenClosed(aabb.inflate(1.0))) {
                    if (!this.blockTraversalPossible(this.ghast.level(), null, null, blockPos, false, false)) {
                        return false;
                    }
                }
            }
            final boolean isInWater = this.ghast.isInWater();
            final boolean isInLava = this.ghast.isInLava();
            final Vec3 vec3 = this.ghast.position();
            final Vec3 vec4 = vec3.add(delta);
            return BlockGetter.forEachBlockIntersectedBetween(vec3, vec4, aabb, (pos, index) -> boundingBox.intersects(pos) || this.blockTraversalPossible(this.ghast.level(), vec3, vec31, pos, isInWater, isInLava));
        }
        
        private boolean blockTraversalPossible(final BlockGetter level, final Vec3 from, final Vec3 to, final BlockPos pos, final boolean isInLava, final boolean isInWater) {
            final BlockState blockState = level.getBlockState(pos);
            if (blockState.isAir()) {
                return true;
            }
            final boolean flag = from != null && to != null;
            final boolean flag2 = flag ? (!this.ghast.collidedWithShapeMovingFrom(from, to, blockState.getCollisionShape(level, pos).move(new Vec3(pos)))) : blockState.getCollisionShape(level, pos).isEmpty();
            if (!this.careful) {
                return flag2;
            }
            if (blockState.is(BlockTags.HAPPY_GHAST_AVOIDS)) {
                return false;
            }
            final FluidState fluidState = level.getFluidState(pos);
            if (!fluidState.isEmpty() && (!flag || this.ghast.collidedWithFluid(fluidState, pos, from, to))) {
                if (fluidState.is(FluidTags.WATER)) {
                    return isInLava;
                }
                if (fluidState.is(FluidTags.LAVA)) {
                    return isInWater;
                }
            }
            return flag2;
        }
    }
    
    static class GhastShootFireballGoal extends Goal
    {
        private final Ghast ghast;
        public int chargeTime;
        
        public GhastShootFireballGoal(final Ghast ghast) {
            this.ghast = ghast;
        }
        
        @Override
        public boolean canUse() {
            return this.ghast.getTarget() != null;
        }
        
        @Override
        public void start() {
            this.chargeTime = 0;
        }
        
        @Override
        public void stop() {
            this.ghast.setCharging(false);
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = this.ghast.getTarget();
            if (target != null) {
                final double d = 64.0;
                if (target.distanceToSqr(this.ghast) < 4096.0 && this.ghast.hasLineOfSight(target)) {
                    final Level level = this.ghast.level();
                    ++this.chargeTime;
                    if (this.chargeTime == 10 && !this.ghast.isSilent()) {
                        level.levelEvent(null, 1015, this.ghast.blockPosition(), 0);
                    }
                    if (this.chargeTime == 20) {
                        final double d2 = 4.0;
                        final Vec3 viewVector = this.ghast.getViewVector(1.0f);
                        final double d3 = target.getX() - (this.ghast.getX() + viewVector.x * 4.0);
                        final double d4 = target.getY(0.5) - (0.5 + this.ghast.getY(0.5));
                        final double d5 = target.getZ() - (this.ghast.getZ() + viewVector.z * 4.0);
                        final Vec3 vec3 = new Vec3(d3, d4, d5);
                        if (!this.ghast.isSilent()) {
                            level.levelEvent(null, 1016, this.ghast.blockPosition(), 0);
                        }
                        final LargeFireball largeFireball3;
                        final LargeFireball largeFireball2;
                        final LargeFireball largeFireball = largeFireball2 = (largeFireball3 = new LargeFireball(level, this.ghast, vec3.normalize(), this.ghast.getExplosionPower()));
                        final int explosionPower = this.ghast.getExplosionPower();
                        largeFireball2.explosionPower = explosionPower;
                        largeFireball3.bukkitYield = (float)explosionPower;
                        largeFireball.setPos(this.ghast.getX() + viewVector.x * 4.0, this.ghast.getY(0.5) + 0.5, largeFireball.getZ() + viewVector.z * 4.0);
                        level.addFreshEntity(largeFireball);
                        this.chargeTime = -40;
                    }
                }
                else if (this.chargeTime > 0) {
                    --this.chargeTime;
                }
                this.ghast.setCharging(this.chargeTime > 10);
            }
        }
    }
    
    public static class RandomFloatAroundGoal extends Goal
    {
        private static final int MAX_ATTEMPTS = 64;
        private final Mob ghast;
        private final int distanceToBlocks;
        
        public RandomFloatAroundGoal(final Mob ghast) {
            this(ghast, 0);
        }
        
        public RandomFloatAroundGoal(final Mob ghast, final int distanceToBlocks) {
            this.ghast = ghast;
            this.distanceToBlocks = distanceToBlocks;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            final MoveControl moveControl = this.ghast.getMoveControl();
            if (!moveControl.hasWanted()) {
                return true;
            }
            final double d = moveControl.getWantedX() - this.ghast.getX();
            final double d2 = moveControl.getWantedY() - this.ghast.getY();
            final double d3 = moveControl.getWantedZ() - this.ghast.getZ();
            final double d4 = d * d + d2 * d2 + d3 * d3;
            return d4 < 1.0 || d4 > 3600.0;
        }
        
        @Override
        public boolean canContinueToUse() {
            return false;
        }
        
        @Override
        public void start() {
            final Vec3 suitableFlyToPosition = getSuitableFlyToPosition(this.ghast, this.distanceToBlocks);
            this.ghast.getMoveControl().setWantedPosition(suitableFlyToPosition.x(), suitableFlyToPosition.y(), suitableFlyToPosition.z(), 1.0);
        }
        
        public static Vec3 getSuitableFlyToPosition(final Mob mob, final int distanceToBlocks) {
            final Level level = mob.level();
            final RandomSource random = mob.getRandom();
            final Vec3 vec3 = mob.position();
            Vec3 vec4 = null;
            for (int i = 0; i < 64; ++i) {
                vec4 = chooseRandomPositionWithRestriction(mob, vec3, random);
                if (vec4 != null && isGoodTarget(level, vec4, distanceToBlocks)) {
                    return vec4;
                }
            }
            if (vec4 == null) {
                vec4 = chooseRandomPosition(vec3, random);
            }
            final BlockPos blockPos = BlockPos.containing(vec4);
            final int height = level.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPos.getX(), blockPos.getZ());
            if (height < blockPos.getY() && height > level.getMinY()) {
                vec4 = new Vec3(vec4.x(), mob.getY() - Math.abs(mob.getY() - vec4.y()), vec4.z());
            }
            return vec4;
        }
        
        private static boolean isGoodTarget(final Level level, final Vec3 pos, final int distanceToBlocks) {
            if (distanceToBlocks <= 0) {
                return true;
            }
            final BlockPos blockPos = BlockPos.containing(pos);
            if (!level.getBlockState(blockPos).isAir()) {
                return false;
            }
            for (final Direction direction : Direction.VALUES) {
                for (int i = 1; i < distanceToBlocks; ++i) {
                    final BlockPos blockPos2 = blockPos.relative(direction, i);
                    if (!level.getBlockState(blockPos2).isAir()) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        private static Vec3 chooseRandomPosition(final Vec3 pos, final RandomSource random) {
            final double d = pos.x() + (random.nextFloat() * 2.0f - 1.0f) * 16.0f;
            final double d2 = pos.y() + (random.nextFloat() * 2.0f - 1.0f) * 16.0f;
            final double d3 = pos.z() + (random.nextFloat() * 2.0f - 1.0f) * 16.0f;
            return new Vec3(d, d2, d3);
        }
        
        private static Vec3 chooseRandomPositionWithRestriction(final Mob mob, final Vec3 pos, final RandomSource random) {
            final Vec3 vec3 = chooseRandomPosition(pos, random);
            return (mob.hasHome() && !mob.isWithinHome(vec3)) ? null : vec3;
        }
    }
}
