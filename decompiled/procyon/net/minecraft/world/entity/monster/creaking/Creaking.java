// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.creaking;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.Mob;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.LevelReader;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import java.util.Iterator;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.List;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.CreakingHeartState;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.SynchedEntityData;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.Monster;

public class Creaking extends Monster
{
    public static final EntityDataAccessor<Boolean> CAN_MOVE;
    public static final EntityDataAccessor<Boolean> IS_ACTIVE;
    public static final EntityDataAccessor<Boolean> IS_TEARING_DOWN;
    public static final EntityDataAccessor<Optional<BlockPos>> HOME_POS;
    private static final int ATTACK_ANIMATION_DURATION = 15;
    private static final int MAX_HEALTH = 1;
    private static final float ATTACK_DAMAGE = 3.0f;
    private static final float FOLLOW_RANGE = 32.0f;
    private static final float ACTIVATION_RANGE_SQ = 144.0f;
    public static final int ATTACK_INTERVAL = 40;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.4f;
    public static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.3f;
    public static final int CREAKING_ORANGE = 16545810;
    public static final int CREAKING_GRAY = 6250335;
    public static final int INVULNERABILITY_ANIMATION_DURATION = 8;
    public static final int TWITCH_DEATH_DURATION = 45;
    private static final int MAX_PLAYER_STUCK_COUNTER = 4;
    private int attackAnimationRemainingTicks;
    public final AnimationState attackAnimationState;
    public final AnimationState invulnerabilityAnimationState;
    public final AnimationState deathAnimationState;
    private int invulnerabilityAnimationRemainingTicks;
    private boolean eyesGlowing;
    private int nextFlickerTime;
    private int playerStuckCounter;
    
    public Creaking(final EntityType<? extends Creaking> type, final Level level) {
        super(type, level);
        this.attackAnimationState = new AnimationState();
        this.invulnerabilityAnimationState = new AnimationState();
        this.deathAnimationState = new AnimationState();
        super.lookControl = new CreakingLookControl(this);
        super.moveControl = new CreakingMoveControl(this);
        super.jumpControl = new CreakingJumpControl(this);
        final GroundPathNavigation groundPathNavigation = (GroundPathNavigation)this.getNavigation();
        groundPathNavigation.setCanFloat(true);
        super.xpReward = 0;
    }
    
    public void setTransient(final BlockPos homePos) {
        this.setHomePos(homePos);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, 8.0f);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 8.0f);
        this.setPathfindingMalus(PathType.LAVA, 8.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0f);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0f);
    }
    
    public boolean isHeartBound() {
        return this.getHomePos() != null;
    }
    
    @Override
    protected BodyRotationControl createBodyControl() {
        return new CreakingBodyRotationControl(this);
    }
    
    @Override
    protected Brain.Provider<Creaking> brainProvider() {
        return CreakingAi.brainProvider();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return CreakingAi.makeBrain(this, this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Creaking.CAN_MOVE, true);
        builder.define(Creaking.IS_ACTIVE, false);
        builder.define(Creaking.IS_TEARING_DOWN, false);
        builder.define(Creaking.HOME_POS, Optional.empty());
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1.0).add(Attributes.MOVEMENT_SPEED, 0.4000000059604645).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.STEP_HEIGHT, 1.0625);
    }
    
    public boolean canMove() {
        return super.entityData.get(Creaking.CAN_MOVE);
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (!(target instanceof LivingEntity)) {
            return false;
        }
        this.attackAnimationRemainingTicks = 15;
        this.level().broadcastEntityEvent(this, (byte)4);
        return super.doHurtTarget(level, target);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final BlockPos homePos = this.getHomePos();
        if (homePos == null || damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, damageSource, amount);
        }
        if (this.isInvulnerableTo(level, damageSource) || this.invulnerabilityAnimationRemainingTicks > 0 || this.isDeadOrDying()) {
            return false;
        }
        final Player player = this.blameSourceForDamage(damageSource);
        final Entity directEntity = damageSource.getDirectEntity();
        if (!(directEntity instanceof LivingEntity) && !(directEntity instanceof Projectile) && player == null) {
            return false;
        }
        this.invulnerabilityAnimationRemainingTicks = 8;
        this.level().broadcastEntityEvent(this, (byte)66);
        this.gameEvent(GameEvent.ENTITY_ACTION);
        final BlockEntity blockEntity = this.level().getBlockEntity(homePos);
        if (blockEntity instanceof final CreakingHeartBlockEntity creakingHeartBlockEntity) {
            if (creakingHeartBlockEntity.isProtector(this)) {
                if (player != null) {
                    creakingHeartBlockEntity.creakingHurt();
                }
                this.playHurtSound(damageSource);
            }
        }
        return true;
    }
    
    public Player blameSourceForDamage(final DamageSource damageSource) {
        this.resolveMobResponsibleForDamage(damageSource);
        return this.resolvePlayerResponsibleForDamage(damageSource);
    }
    
    @Override
    public boolean isPushable() {
        return super.isPushable() && this.canMove();
    }
    
    @Override
    public void push(final double x, final double y, final double z, final Entity pushingEntity) {
        if (this.canMove()) {
            super.push(x, y, z, pushingEntity);
        }
    }
    
    @Override
    public Brain<Creaking> getBrain() {
        return (Brain<Creaking>)super.getBrain();
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick((ServerLevel)this.level(), this);
        CreakingAi.updateActivity(this);
    }
    
    @Override
    public void aiStep() {
        if (this.invulnerabilityAnimationRemainingTicks > 0) {
            --this.invulnerabilityAnimationRemainingTicks;
        }
        if (this.attackAnimationRemainingTicks > 0) {
            --this.attackAnimationRemainingTicks;
        }
        if (!this.level().isClientSide()) {
            final boolean flag = super.entityData.get(Creaking.CAN_MOVE);
            final boolean flag2 = this.checkCanMove();
            if (flag2 != flag) {
                this.gameEvent(GameEvent.ENTITY_ACTION);
                if (flag2) {
                    this.makeSound(SoundEvents.CREAKING_UNFREEZE);
                }
                else {
                    this.stopInPlace();
                    this.makeSound(SoundEvents.CREAKING_FREEZE);
                }
            }
            super.entityData.set(Creaking.CAN_MOVE, flag2);
        }
        super.aiStep();
    }
    
    @Override
    public void tick() {
        if (!this.level().isClientSide()) {
            final BlockPos homePos = this.getHomePos();
            if (homePos != null) {
                final BlockEntity blockEntity = this.level().getBlockEntity(homePos);
                boolean b = false;
                Label_0056: {
                    if (blockEntity instanceof final CreakingHeartBlockEntity creakingHeartBlockEntity) {
                        if (creakingHeartBlockEntity.isProtector(this)) {
                            b = true;
                            break Label_0056;
                        }
                    }
                    b = false;
                }
                final boolean flag = b;
                if (!flag) {
                    this.setHealth(0.0f);
                }
            }
        }
        super.tick();
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
            this.checkEyeBlink();
        }
    }
    
    @Override
    protected void tickDeath() {
        if (this.isHeartBound() && this.isTearingDown()) {
            ++super.deathTime;
            if (!this.level().isClientSide() && super.deathTime > 45 && !this.isRemoved()) {
                this.tearDown();
            }
        }
        else {
            super.tickDeath();
        }
    }
    
    @Override
    protected void updateWalkAnimation(final float partialTick) {
        final float min = Math.min(partialTick * 25.0f, 3.0f);
        super.walkAnimation.update(min, 0.4f, 1.0f);
    }
    
    private void setupAnimationStates() {
        this.attackAnimationState.animateWhen(this.attackAnimationRemainingTicks > 0, super.tickCount);
        this.invulnerabilityAnimationState.animateWhen(this.invulnerabilityAnimationRemainingTicks > 0, super.tickCount);
        this.deathAnimationState.animateWhen(this.isTearingDown(), super.tickCount);
    }
    
    public void tearDown() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final AABB boundingBox = this.getBoundingBox();
            final Vec3 center = boundingBox.getCenter();
            final double d = boundingBox.getXsize() * 0.3;
            final double d2 = boundingBox.getYsize() * 0.3;
            final double d3 = boundingBox.getZsize() * 0.3;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, Blocks.PALE_OAK_WOOD.defaultBlockState()), center.x, center.y, center.z, 100, d, d2, d3, 0.0);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, ((StateHolder<O, BlockState>)Blocks.CREAKING_HEART.defaultBlockState()).setValue(CreakingHeartBlock.STATE, CreakingHeartState.AWAKE)), center.x, center.y, center.z, 10, d, d2, d3, 0.0);
        }
        this.makeSound(this.getDeathSound());
        this.remove(RemovalReason.DISCARDED, null);
    }
    
    public void creakingDeathEffects(final DamageSource damageSource) {
        this.blameSourceForDamage(damageSource);
        this.die(damageSource);
        this.makeSound(SoundEvents.CREAKING_TWITCH);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 66) {
            this.invulnerabilityAnimationRemainingTicks = 8;
            this.playHurtSound(this.damageSources().generic());
        }
        else if (id == 4) {
            this.attackAnimationRemainingTicks = 15;
            this.playAttackSound();
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public boolean fireImmune() {
        return this.isHeartBound() || super.fireImmune();
    }
    
    @Override
    public boolean canUsePortal(final boolean allowPassengers) {
        return !this.isHeartBound() && super.canUsePortal(allowPassengers);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new CreakingPathNavigation(this, level);
    }
    
    public boolean playerIsStuckInYou() {
        final List<Player> list = super.brain.getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
        if (list.isEmpty()) {
            this.playerStuckCounter = 0;
            return false;
        }
        final AABB boundingBox = this.getBoundingBox();
        for (final Player player : list) {
            if (boundingBox.contains(player.getEyePosition())) {
                ++this.playerStuckCounter;
                return this.playerStuckCounter > 4;
            }
        }
        this.playerStuckCounter = 0;
        return false;
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("home_pos", BlockPos.CODEC).ifPresent(this::setTransient);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("home_pos", BlockPos.CODEC, this.getHomePos());
    }
    
    public void setHomePos(final BlockPos homePos) {
        super.entityData.set(Creaking.HOME_POS, Optional.of(homePos));
    }
    
    public BlockPos getHomePos() {
        return super.entityData.get(Creaking.HOME_POS).orElse(null);
    }
    
    public void setTearingDown() {
        super.entityData.set(Creaking.IS_TEARING_DOWN, true);
    }
    
    public boolean isTearingDown() {
        return super.entityData.get(Creaking.IS_TEARING_DOWN);
    }
    
    public boolean hasGlowingEyes() {
        return this.eyesGlowing;
    }
    
    public void checkEyeBlink() {
        if (super.deathTime > this.nextFlickerTime) {
            this.nextFlickerTime = super.deathTime + this.getRandom().nextIntBetweenInclusive(this.eyesGlowing ? 2 : (super.deathTime / 4), this.eyesGlowing ? 8 : (super.deathTime / 2));
            this.eyesGlowing = !this.eyesGlowing;
        }
    }
    
    public void playAttackSound() {
        this.makeSound(SoundEvents.CREAKING_ATTACK);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isActive() ? null : SoundEvents.CREAKING_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isHeartBound() ? SoundEvents.CREAKING_SWAY : super.getHurtSound(damageSource);
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.CREAKING_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.CREAKING_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.getTargetFromBrain();
    }
    
    @Override
    public void knockback(final double strength, final double x, final double z, final Entity attacker, final EntityKnockbackEvent.Cause cause) {
        if (this.canMove()) {
            super.knockback(strength, x, z, attacker, cause);
        }
    }
    
    public boolean checkCanMove() {
        final List<Player> list = super.brain.getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
        final boolean isActive = this.isActive();
        if (list.isEmpty()) {
            if (isActive) {
                this.deactivate();
            }
            return true;
        }
        boolean flag = false;
        for (final Player player : list) {
            if (this.canAttack(player) && !this.isAlliedTo(player)) {
                flag = true;
                if ((isActive && !LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(player)) || !this.isLookingAtMe(player, 0.5, false, true, this.getEyeY(), this.getY() + 0.5 * this.getScale(), (this.getEyeY() + this.getY()) / 2.0)) {
                    continue;
                }
                if (isActive) {
                    return false;
                }
                if (player.distanceToSqr(this) < 144.0) {
                    this.activate(player);
                    return false;
                }
                continue;
            }
        }
        if (!flag && isActive) {
            this.deactivate();
        }
        return true;
    }
    
    public void activate(final Player player) {
        this.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, player);
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.makeSound(SoundEvents.CREAKING_ACTIVATE);
        this.setIsActive(true);
    }
    
    public void deactivate() {
        this.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.makeSound(SoundEvents.CREAKING_DEACTIVATE);
        this.setIsActive(false);
    }
    
    public void setIsActive(final boolean isActive) {
        super.entityData.set(Creaking.IS_ACTIVE, isActive);
    }
    
    public boolean isActive() {
        return super.entityData.get(Creaking.IS_ACTIVE);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    static {
        CAN_MOVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
        IS_ACTIVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
        IS_TEARING_DOWN = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
        HOME_POS = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    }
    
    class CreakingBodyRotationControl extends BodyRotationControl
    {
        public CreakingBodyRotationControl(final Creaking mob) {
            super(mob);
        }
        
        @Override
        public void clientTick() {
            if (Creaking.this.canMove()) {
                super.clientTick();
            }
        }
    }
    
    class CreakingJumpControl extends JumpControl
    {
        public CreakingJumpControl(final Creaking mob) {
            super(mob);
        }
        
        @Override
        public void tick() {
            if (Creaking.this.canMove()) {
                super.tick();
            }
            else {
                Creaking.this.setJumping(false);
            }
        }
    }
    
    class CreakingLookControl extends LookControl
    {
        public CreakingLookControl(final Creaking mob) {
            super(mob);
        }
        
        @Override
        public void tick() {
            if (Creaking.this.canMove()) {
                super.tick();
            }
        }
    }
    
    class CreakingMoveControl extends MoveControl
    {
        public CreakingMoveControl(final Creaking mob) {
            super(mob);
        }
        
        @Override
        public void tick() {
            if (Creaking.this.canMove()) {
                super.tick();
            }
        }
    }
    
    class CreakingPathNavigation extends GroundPathNavigation
    {
        CreakingPathNavigation(final Creaking mob, final Level level) {
            super(mob, level);
        }
        
        @Override
        public void tick() {
            if (Creaking.this.canMove()) {
                super.tick();
            }
        }
        
        @Override
        protected PathFinder createPathFinder(final int maxVisitedNodes) {
            (super.nodeEvaluator = new HomeNodeEvaluator()).setCanPassDoors(true);
            return new PathFinder(super.nodeEvaluator, maxVisitedNodes);
        }
    }
    
    class HomeNodeEvaluator extends WalkNodeEvaluator
    {
        private static final int MAX_DISTANCE_TO_HOME_SQ = 1024;
        
        @Override
        public PathType getPathType(final PathfindingContext context, final int x, final int y, final int z) {
            final BlockPos homePos = Creaking.this.getHomePos();
            if (homePos == null) {
                return super.getPathType(context, x, y, z);
            }
            final double d = homePos.distSqr(new Vec3i(x, y, z));
            return (d > 1024.0 && d >= homePos.distSqr(context.mobPosition())) ? PathType.BLOCKED : super.getPathType(context, x, y, z);
        }
    }
}
