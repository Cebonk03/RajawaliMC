// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.phys.AABB;
import com.destroystokyo.paper.event.entity.EntityJumpEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.world.entity.raid.Raider;

public class Ravager extends Raider
{
    private static final Predicate<Entity> ROAR_TARGET_WITH_GRIEFING;
    private static final Predicate<Entity> ROAR_TARGET_WITHOUT_GRIEFING;
    private static final Predicate<LivingEntity> ROAR_TARGET_ON_CLIENT;
    private static final double BASE_MOVEMENT_SPEED = 0.3;
    private static final double ATTACK_MOVEMENT_SPEED = 0.35;
    private static final int STUNNED_COLOR = 8356754;
    private static final float STUNNED_COLOR_BLUE = 0.57254905f;
    private static final float STUNNED_COLOR_GREEN = 0.5137255f;
    private static final float STUNNED_COLOR_RED = 0.49803922f;
    public static final int ATTACK_DURATION = 10;
    public static final int STUN_DURATION = 40;
    private static final int DEFAULT_ATTACK_TICK = 0;
    private static final int DEFAULT_STUN_TICK = 0;
    private static final int DEFAULT_ROAR_TICK = 0;
    public int attackTick;
    public int stunnedTick;
    public int roarTick;
    
    public Ravager(final EntityType<? extends Ravager> type, final Level level) {
        super(type, level);
        this.attackTick = 0;
        this.stunnedTick = 0;
        this.roarTick = 0;
        super.xpReward = 20;
        this.setPathfindingMalus(PathType.LEAVES, 0.0f);
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
        super.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.4));
        super.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        super.targetSelector.addGoal(2, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Raider.class }).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
        super.targetSelector.addGoal(4, new NearestAttackableTargetGoal<Object>(this, AbstractVillager.class, true, (entity, level) -> !entity.isBaby()));
        super.targetSelector.addGoal(4, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, true));
    }
    
    @Override
    protected void updateControlFlags() {
        final boolean flag = !(this.getControllingPassenger() instanceof Mob) || this.getControllingPassenger().getType().is(EntityTypeTags.RAIDERS);
        final boolean flag2 = !(this.getVehicle() instanceof AbstractBoat);
        super.goalSelector.setControlFlag(Goal.Flag.MOVE, flag);
        super.goalSelector.setControlFlag(Goal.Flag.JUMP, flag && flag2);
        super.goalSelector.setControlFlag(Goal.Flag.LOOK, flag);
        super.goalSelector.setControlFlag(Goal.Flag.TARGET, flag);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.KNOCKBACK_RESISTANCE, 0.75).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.ATTACK_KNOCKBACK, 1.5).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("AttackTick", this.attackTick);
        output.putInt("StunTick", this.stunnedTick);
        output.putInt("RoarTick", this.roarTick);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.attackTick = input.getIntOr("AttackTick", 0);
        this.stunnedTick = input.getIntOr("StunTick", 0);
        this.roarTick = input.getIntOr("RoarTick", 0);
    }
    
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.RAVAGER_CELEBRATE;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 45;
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isAlive()) {
            if (this.isImmobile()) {
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
            }
            else {
                final double d = (this.getTarget() != null) ? 0.35 : 0.3;
                final double baseValue = this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue();
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(Mth.lerp(0.1, baseValue, d));
            }
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (super.horizontalCollision && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                    boolean flag = false;
                    final AABB aabb = this.getBoundingBox().inflate(0.2);
                    for (final BlockPos blockPos : BlockPos.betweenClosed(Mth.floor(aabb.minX), Mth.floor(aabb.minY), Mth.floor(aabb.minZ), Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ))) {
                        final BlockState blockState = serverLevel.getBlockState(blockPos);
                        final Block block = blockState.getBlock();
                        if (block instanceof LeavesBlock) {
                            if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, blockState.getFluidState().createLegacyBlock())) {
                                continue;
                            }
                            flag = (serverLevel.destroyBlock(blockPos, true, this) || flag);
                        }
                    }
                    if (!flag && this.onGround()) {
                        if (new EntityJumpEvent(this.getBukkitLivingEntity()).callEvent()) {
                            this.jumpFromGround();
                        }
                        else {
                            this.setJumping(false);
                        }
                    }
                }
            }
            if (this.roarTick > 0) {
                --this.roarTick;
                if (this.roarTick == 10) {
                    this.roar();
                }
            }
            if (this.attackTick > 0) {
                --this.attackTick;
            }
            if (this.stunnedTick > 0) {
                --this.stunnedTick;
                this.stunEffect();
                if (this.stunnedTick == 0) {
                    this.playSound(SoundEvents.RAVAGER_ROAR, 1.0f, 1.0f);
                    this.roarTick = 20;
                }
            }
        }
    }
    
    private void stunEffect() {
        if (super.random.nextInt(6) == 0) {
            final double d = this.getX() - this.getBbWidth() * Math.sin(super.yBodyRot * 0.017453292f) + (super.random.nextDouble() * 0.6 - 0.3);
            final double d2 = this.getY() + this.getBbHeight() - 0.3;
            final double d3 = this.getZ() + this.getBbWidth() * Math.cos(super.yBodyRot * 0.017453292f) + (super.random.nextDouble() * 0.6 - 0.3);
            this.level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.49803922f, 0.5137255f, 0.57254905f), d, d2, d3, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.attackTick > 0 || this.stunnedTick > 0 || this.roarTick > 0;
    }
    
    @Override
    public boolean hasLineOfSight(final Entity entity) {
        return this.stunnedTick <= 0 && this.roarTick <= 0 && super.hasLineOfSight(entity);
    }
    
    @Override
    protected void blockedByItem(final LivingEntity entity) {
        if (this.roarTick == 0) {
            if (super.random.nextDouble() < 0.5) {
                this.stunnedTick = 40;
                this.playSound(SoundEvents.RAVAGER_STUNNED, 1.0f, 1.0f);
                this.level().broadcastEntityEvent(this, (byte)39);
                entity.push(this);
            }
            else {
                this.strongKnockback(entity);
            }
            entity.hurtMarked = true;
        }
    }
    
    private void roar() {
        if (this.isAlive()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                final Predicate<Entity> predicate = serverLevel.getGameRules().get(GameRules.MOB_GRIEFING) ? Ravager.ROAR_TARGET_WITH_GRIEFING : Ravager.ROAR_TARGET_WITHOUT_GRIEFING;
                for (final LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0), (Predicate<? super LivingEntity>)predicate)) {
                    if (!(livingEntity instanceof AbstractIllager)) {
                        livingEntity.hurtServer(serverLevel, this.damageSources().mobAttack(this), 6.0f);
                    }
                    if (!(livingEntity instanceof Player)) {
                        this.strongKnockback(livingEntity);
                    }
                }
                this.gameEvent(GameEvent.ENTITY_ACTION);
                serverLevel.broadcastEntityEvent(this, (byte)69);
            }
        }
    }
    
    private void applyRoarKnockbackClient() {
        for (final LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0), (Predicate<? super LivingEntity>)Ravager.ROAR_TARGET_ON_CLIENT)) {
            this.strongKnockback(livingEntity);
        }
    }
    
    private void strongKnockback(final Entity entity) {
        final double d = entity.getX() - this.getX();
        final double d2 = entity.getZ() - this.getZ();
        final double max = Math.max(d * d + d2 * d2, 0.001);
        entity.push(d / max * 4.0, 0.2, d2 / max * 4.0, this);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.attackTick = 10;
            this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0f, 1.0f);
        }
        else if (id == 39) {
            this.stunnedTick = 40;
        }
        else if (id == 69) {
            this.addRoarParticleEffects();
            this.applyRoarKnockbackClient();
        }
        super.handleEntityEvent(id);
    }
    
    private void addRoarParticleEffects() {
        final Vec3 center = this.getBoundingBox().getCenter();
        for (int i = 0; i < 40; ++i) {
            final double d = super.random.nextGaussian() * 0.2;
            final double d2 = super.random.nextGaussian() * 0.2;
            final double d3 = super.random.nextGaussian() * 0.2;
            this.level().addParticle(ParticleTypes.POOF, center.x, center.y, center.z, d, d2, d3);
        }
    }
    
    public int getAttackTick() {
        return this.attackTick;
    }
    
    public int getStunnedTick() {
        return this.stunnedTick;
    }
    
    public int getRoarTick() {
        return this.roarTick;
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        this.attackTick = 10;
        level.broadcastEntityEvent(this, (byte)4);
        this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0f, 1.0f);
        return super.doHurtTarget(level, target);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.RAVAGER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.RAVAGER_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return !level.containsAnyLiquid(this.getBoundingBox());
    }
    
    @Override
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean flag) {
    }
    
    @Override
    public boolean canBeLeader() {
        return false;
    }
    
    @Override
    protected AABB getAttackBoundingBox(final double horizontalExpansion) {
        final AABB aabb = super.getAttackBoundingBox(horizontalExpansion);
        return aabb.deflate(0.05, 0.0, 0.05);
    }
    
    static {
        ROAR_TARGET_WITH_GRIEFING = (entity -> !(entity instanceof Ravager) && entity.isAlive());
        ROAR_TARGET_WITHOUT_GRIEFING = (entity -> Ravager.ROAR_TARGET_WITH_GRIEFING.test(entity) && !entity.getType().equals(EntityType.ARMOR_STAND));
        ROAR_TARGET_ON_CLIENT = (livingEntity -> !(livingEntity instanceof Ravager) && livingEntity.isAlive() && livingEntity.isLocalInstanceAuthoritative());
    }
}
