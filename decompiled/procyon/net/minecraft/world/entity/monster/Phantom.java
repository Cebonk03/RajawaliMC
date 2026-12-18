// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import java.util.function.Predicate;
import net.minecraft.world.entity.animal.feline.Cat;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.Iterator;
import java.util.List;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import java.util.function.Function;
import java.util.Comparator;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Mob;

public class Phantom extends Mob implements Enemy
{
    public static final float FLAP_DEGREES_PER_TICK = 7.448451f;
    public static final int TICKS_PER_FLAP;
    public static final EntityDataAccessor<Integer> ID_SIZE;
    Vec3 moveTargetPoint;
    public BlockPos anchorPoint;
    AttackPhase attackPhase;
    public UUID spawningEntity;
    public boolean shouldBurnInDay;
    
    public Phantom(final EntityType<? extends Phantom> type, final Level level) {
        super(type, level);
        this.moveTargetPoint = Vec3.ZERO;
        this.attackPhase = AttackPhase.CIRCLE;
        this.shouldBurnInDay = true;
        super.xpReward = 5;
        super.moveControl = new PhantomMoveControl(this);
        super.lookControl = new PhantomLookControl(this);
    }
    
    public boolean isFlapping() {
        return (this.getUniqueFlapTickOffset() + super.tickCount) % Phantom.TICKS_PER_FLAP == 0;
    }
    
    @Override
    protected BodyRotationControl createBodyControl() {
        return new PhantomBodyRotationControl(this);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(1, new PhantomAttackStrategyGoal());
        super.goalSelector.addGoal(2, new PhantomSweepAttackGoal());
        super.goalSelector.addGoal(3, new PhantomCircleAroundAnchorGoal());
        super.targetSelector.addGoal(1, new PhantomAttackPlayerTargetGoal());
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Phantom.ID_SIZE, 0);
    }
    
    public void setPhantomSize(final int phantomSize) {
        super.entityData.set(Phantom.ID_SIZE, Mth.clamp(phantomSize, 0, 64));
    }
    
    private void updatePhantomSizeInfo() {
        this.refreshDimensions();
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6 + this.getPhantomSize());
    }
    
    public int getPhantomSize() {
        return super.entityData.get(Phantom.ID_SIZE);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Phantom.ID_SIZE.equals(key)) {
            this.updatePhantomSizeInfo();
        }
        super.onSyncedDataUpdated(key);
    }
    
    public int getUniqueFlapTickOffset() {
        return this.getId() * 3;
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            final float cos = Mth.cos((this.getUniqueFlapTickOffset() + super.tickCount) * 7.448451f * 0.017453292f + 3.1415927f);
            final float cos2 = Mth.cos((this.getUniqueFlapTickOffset() + super.tickCount + 1) * 7.448451f * 0.017453292f + 3.1415927f);
            if (cos > 0.0f && cos2 <= 0.0f) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PHANTOM_FLAP, this.getSoundSource(), 0.95f + super.random.nextFloat() * 0.05f, 0.95f + super.random.nextFloat() * 0.05f, false);
            }
            final float f = this.getBbWidth() * 1.48f;
            final float f2 = Mth.cos(this.getYRot() * 0.017453292f) * f;
            final float f3 = Mth.sin(this.getYRot() * 0.017453292f) * f;
            final float f4 = (0.3f + cos * 0.45f) * this.getBbHeight() * 2.5f;
            this.level().addParticle(ParticleTypes.MYCELIUM, this.getX() + f2, this.getY() + f4, this.getZ() + f3, 0.0, 0.0, 0.0);
            this.level().addParticle(ParticleTypes.MYCELIUM, this.getX() - f2, this.getY() + f4, this.getZ() - f3, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    public boolean isSunBurnTick() {
        return this.shouldBurnInDay && super.isSunBurnTick();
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
        this.travelFlying(travelVector, 0.2f);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.anchorPoint = this.blockPosition().above(5);
        this.setPhantomSize(0);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.anchorPoint = input.read("anchor_pos", BlockPos.CODEC).orElse(null);
        this.setPhantomSize(input.getIntOr("size", 0));
        this.spawningEntity = input.read("Paper.SpawningEntity", UUIDUtil.CODEC).orElse(null);
        this.shouldBurnInDay = input.getBooleanOr("Paper.ShouldBurnInDay", true);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("anchor_pos", BlockPos.CODEC, this.anchorPoint);
        output.putInt("size", this.getPhantomSize());
        output.storeNullable("Paper.SpawningEntity", UUIDUtil.CODEC, this.spawningEntity);
        output.putBoolean("Paper.ShouldBurnInDay", this.shouldBurnInDay);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return true;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PHANTOM_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }
    
    @Override
    public float getSoundVolume() {
        return 1.0f;
    }
    
    @Override
    public boolean canAttackType(final EntityType<?> type) {
        return true;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        final int phantomSize = this.getPhantomSize();
        final EntityDimensions entityDimensions = super.getDefaultDimensions(pose);
        return entityDimensions.scale(1.0f + 0.15f * phantomSize);
    }
    
    boolean canAttack(final ServerLevel level, final LivingEntity entity, final TargetingConditions targetingConditions) {
        return targetingConditions.test(level, this, entity);
    }
    
    static {
        TICKS_PER_FLAP = Mth.ceil(24.166098f);
        ID_SIZE = SynchedEntityData.defineId(Phantom.class, EntityDataSerializers.INT);
    }
    
    enum AttackPhase
    {
        CIRCLE, 
        SWOOP;
    }
    
    class PhantomAttackPlayerTargetGoal extends Goal
    {
        private final TargetingConditions attackTargeting;
        private int nextScanTick;
        
        PhantomAttackPlayerTargetGoal() {
            this.attackTargeting = TargetingConditions.forCombat().range(64.0);
            this.nextScanTick = Goal.reducedTickDelay(20);
        }
        
        @Override
        public boolean canUse() {
            if (this.nextScanTick > 0) {
                --this.nextScanTick;
                return false;
            }
            this.nextScanTick = Goal.reducedTickDelay(60);
            final ServerLevel serverLevel = Goal.getServerLevel(Phantom.this.level());
            final List<Player> nearbyPlayers = serverLevel.getNearbyPlayers(this.attackTargeting, Phantom.this, Phantom.this.getBoundingBox().inflate(16.0, 64.0, 16.0));
            if (!nearbyPlayers.isEmpty()) {
                nearbyPlayers.sort(Comparator.comparing((Function<? super Object, ? extends Comparable>)Entity::getY).reversed());
                for (final Player player : nearbyPlayers) {
                    if (Phantom.this.canAttack(serverLevel, player, TargetingConditions.DEFAULT) && (!Phantom.this.level().paperConfig().entities.behavior.phantomsOnlyAttackInsomniacs || EntitySelector.IS_INSOMNIAC.test(player))) {
                        Phantom.this.setTarget(player, EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
                        return true;
                    }
                }
            }
            return false;
        }
        
        @Override
        public boolean canContinueToUse() {
            final LivingEntity target = Phantom.this.getTarget();
            return target != null && Phantom.this.canAttack(Goal.getServerLevel(Phantom.this.level()), target, TargetingConditions.DEFAULT);
        }
    }
    
    class PhantomAttackStrategyGoal extends Goal
    {
        private int nextSweepTick;
        
        @Override
        public boolean canUse() {
            final LivingEntity target = Phantom.this.getTarget();
            return target != null && Phantom.this.canAttack(Goal.getServerLevel(Phantom.this.level()), target, TargetingConditions.DEFAULT);
        }
        
        @Override
        public void start() {
            this.nextSweepTick = this.adjustedTickDelay(10);
            Phantom.this.attackPhase = AttackPhase.CIRCLE;
            this.setAnchorAboveTarget();
        }
        
        @Override
        public void stop() {
            if (Phantom.this.anchorPoint != null) {
                Phantom.this.anchorPoint = Phantom.this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, Phantom.this.anchorPoint).above(10 + Phantom.this.random.nextInt(20));
            }
        }
        
        @Override
        public void tick() {
            if (Phantom.this.attackPhase == AttackPhase.CIRCLE) {
                --this.nextSweepTick;
                if (this.nextSweepTick <= 0) {
                    Phantom.this.attackPhase = AttackPhase.SWOOP;
                    this.setAnchorAboveTarget();
                    this.nextSweepTick = this.adjustedTickDelay((8 + Phantom.this.random.nextInt(4)) * 20);
                    Phantom.this.playSound(SoundEvents.PHANTOM_SWOOP, 10.0f, 0.95f + Phantom.this.random.nextFloat() * 0.1f);
                }
            }
        }
        
        private void setAnchorAboveTarget() {
            if (Phantom.this.anchorPoint != null) {
                Phantom.this.anchorPoint = Phantom.this.getTarget().blockPosition().above(20 + Phantom.this.random.nextInt(20));
                if (Phantom.this.anchorPoint.getY() < Phantom.this.level().getSeaLevel()) {
                    Phantom.this.anchorPoint = new BlockPos(Phantom.this.anchorPoint.getX(), Phantom.this.level().getSeaLevel() + 1, Phantom.this.anchorPoint.getZ());
                }
            }
        }
    }
    
    class PhantomBodyRotationControl extends BodyRotationControl
    {
        public PhantomBodyRotationControl(final Mob mob) {
            super(mob);
        }
        
        @Override
        public void clientTick() {
            Phantom.this.yHeadRot = Phantom.this.yBodyRot;
            Phantom.this.yBodyRot = Phantom.this.getYRot();
        }
    }
    
    class PhantomCircleAroundAnchorGoal extends PhantomMoveTargetGoal
    {
        private float angle;
        private float distance;
        private float height;
        private float clockwise;
        
        @Override
        public boolean canUse() {
            return Phantom.this.getTarget() == null || Phantom.this.attackPhase == AttackPhase.CIRCLE;
        }
        
        @Override
        public void start() {
            this.distance = 5.0f + Phantom.this.random.nextFloat() * 10.0f;
            this.height = -4.0f + Phantom.this.random.nextFloat() * 9.0f;
            this.clockwise = (Phantom.this.random.nextBoolean() ? 1.0f : -1.0f);
            this.selectNext();
        }
        
        @Override
        public void tick() {
            if (Phantom.this.random.nextInt(this.adjustedTickDelay(350)) == 0) {
                this.height = -4.0f + Phantom.this.random.nextFloat() * 9.0f;
            }
            if (Phantom.this.random.nextInt(this.adjustedTickDelay(250)) == 0) {
                ++this.distance;
                if (this.distance > 15.0f) {
                    this.distance = 5.0f;
                    this.clockwise = -this.clockwise;
                }
            }
            if (Phantom.this.random.nextInt(this.adjustedTickDelay(450)) == 0) {
                this.angle = Phantom.this.random.nextFloat() * 2.0f * 3.1415927f;
                this.selectNext();
            }
            if (this.touchingTarget()) {
                this.selectNext();
            }
            if (Phantom.this.moveTargetPoint.y < Phantom.this.getY() && !Phantom.this.level().isEmptyBlock(Phantom.this.blockPosition().below(1))) {
                this.height = Math.max(1.0f, this.height);
                this.selectNext();
            }
            if (Phantom.this.moveTargetPoint.y > Phantom.this.getY() && !Phantom.this.level().isEmptyBlock(Phantom.this.blockPosition().above(1))) {
                this.height = Math.min(-1.0f, this.height);
                this.selectNext();
            }
        }
        
        private void selectNext() {
            if (Phantom.this.anchorPoint == null) {
                Phantom.this.anchorPoint = Phantom.this.blockPosition();
            }
            this.angle += this.clockwise * 15.0f * 0.017453292f;
            Phantom.this.moveTargetPoint = Vec3.atLowerCornerOf(Phantom.this.anchorPoint).add(this.distance * Mth.cos(this.angle), -4.0f + this.height, this.distance * Mth.sin(this.angle));
        }
    }
    
    static class PhantomLookControl extends LookControl
    {
        public PhantomLookControl(final Mob mob) {
            super(mob);
        }
        
        @Override
        public void tick() {
        }
    }
    
    class PhantomMoveControl extends MoveControl
    {
        private float speed;
        
        public PhantomMoveControl(final Mob mob) {
            super(mob);
            this.speed = 0.1f;
        }
        
        @Override
        public void tick() {
            if (Phantom.this.horizontalCollision) {
                Phantom.this.setYRot(Phantom.this.getYRot() + 180.0f);
                this.speed = 0.1f;
            }
            double d = Phantom.this.moveTargetPoint.x - Phantom.this.getX();
            final double d2 = Phantom.this.moveTargetPoint.y - Phantom.this.getY();
            double d3 = Phantom.this.moveTargetPoint.z - Phantom.this.getZ();
            double squareRoot = Math.sqrt(d * d + d3 * d3);
            if (Math.abs(squareRoot) > 9.999999747378752E-6) {
                final double d4 = 1.0 - Math.abs(d2 * 0.699999988079071) / squareRoot;
                d *= d4;
                d3 *= d4;
                squareRoot = Math.sqrt(d * d + d3 * d3);
                final double squareRoot2 = Math.sqrt(d * d + d3 * d3 + d2 * d2);
                final float yRot = Phantom.this.getYRot();
                final float f = (float)Mth.atan2(d3, d);
                final float f2 = Mth.wrapDegrees(Phantom.this.getYRot() + 90.0f);
                final float f3 = Mth.wrapDegrees(f * 57.295776f);
                Phantom.this.setYRot(Mth.approachDegrees(f2, f3, 4.0f) - 90.0f);
                Phantom.this.yBodyRot = Phantom.this.getYRot();
                if (Mth.degreesDifferenceAbs(yRot, Phantom.this.getYRot()) < 3.0f) {
                    this.speed = Mth.approach(this.speed, 1.8f, 0.005f * (1.8f / this.speed));
                }
                else {
                    this.speed = Mth.approach(this.speed, 0.2f, 0.025f);
                }
                final float f4 = (float)(-(Mth.atan2(-d2, squareRoot) * 180.0 / 3.1415927410125732));
                Phantom.this.setXRot(f4);
                final float f5 = Phantom.this.getYRot() + 90.0f;
                final double d5 = this.speed * Mth.cos(f5 * 0.017453292f) * Math.abs(d / squareRoot2);
                final double d6 = this.speed * Mth.sin(f5 * 0.017453292f) * Math.abs(d3 / squareRoot2);
                final double d7 = this.speed * Mth.sin(f4 * 0.017453292f) * Math.abs(d2 / squareRoot2);
                final Vec3 deltaMovement = Phantom.this.getDeltaMovement();
                Phantom.this.setDeltaMovement(deltaMovement.add(new Vec3(d5, d7, d6).subtract(deltaMovement).scale(0.2)));
            }
        }
    }
    
    abstract class PhantomMoveTargetGoal extends Goal
    {
        public PhantomMoveTargetGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        protected boolean touchingTarget() {
            return Phantom.this.moveTargetPoint.distanceToSqr(Phantom.this.getX(), Phantom.this.getY(), Phantom.this.getZ()) < 4.0;
        }
    }
    
    class PhantomSweepAttackGoal extends PhantomMoveTargetGoal
    {
        private static final int CAT_SEARCH_TICK_DELAY = 20;
        private boolean isScaredOfCat;
        private int catSearchTick;
        
        @Override
        public boolean canUse() {
            return Phantom.this.getTarget() != null && Phantom.this.attackPhase == AttackPhase.SWOOP;
        }
        
        @Override
        public boolean canContinueToUse() {
            final LivingEntity target = Phantom.this.getTarget();
            if (target == null) {
                return false;
            }
            if (!target.isAlive()) {
                return false;
            }
            if (target instanceof final Player player) {
                if (target.isSpectator() || player.isCreative()) {
                    return false;
                }
            }
            if (!this.canUse()) {
                return false;
            }
            if (Phantom.this.tickCount > this.catSearchTick) {
                this.catSearchTick = Phantom.this.tickCount + 20;
                final List<Cat> entitiesOfClass = Phantom.this.level().getEntitiesOfClass(Cat.class, Phantom.this.getBoundingBox().inflate(16.0), (Predicate<? super Cat>)EntitySelector.ENTITY_STILL_ALIVE);
                for (final Cat cat : entitiesOfClass) {
                    cat.hiss();
                }
                this.isScaredOfCat = !entitiesOfClass.isEmpty();
            }
            return !this.isScaredOfCat;
        }
        
        @Override
        public void start() {
        }
        
        @Override
        public void stop() {
            Phantom.this.setTarget(null);
            Phantom.this.attackPhase = AttackPhase.CIRCLE;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = Phantom.this.getTarget();
            if (target != null) {
                Phantom.this.moveTargetPoint = new Vec3(target.getX(), target.getY(0.5), target.getZ());
                if (Phantom.this.getBoundingBox().inflate(0.20000000298023224).intersects(target.getBoundingBox())) {
                    Phantom.this.doHurtTarget(Goal.getServerLevel(Phantom.this.level()), target);
                    Phantom.this.attackPhase = AttackPhase.CIRCLE;
                    if (!Phantom.this.isSilent()) {
                        Phantom.this.level().levelEvent(1039, Phantom.this.blockPosition(), 0);
                    }
                }
                else if (Phantom.this.horizontalCollision || Phantom.this.hurtTime > 0) {
                    Phantom.this.attackPhase = AttackPhase.CIRCLE;
                }
            }
        }
    }
}
