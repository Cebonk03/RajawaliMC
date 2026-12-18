// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.Entity;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.TraceableEntity;

public class Vex extends Monster implements TraceableEntity
{
    public static final float FLAP_DEGREES_PER_TICK = 45.836624f;
    public static final int TICKS_PER_FLAP;
    public static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    private static final int FLAG_IS_CHARGING = 1;
    public EntityReference<Mob> owner;
    private BlockPos boundOrigin;
    public boolean hasLimitedLife;
    public int limitedLifeTicks;
    
    public Vex(final EntityType<? extends Vex> type, final Level level) {
        super(type, level);
        super.moveControl = new VexMoveControl(this);
        super.xpReward = 3;
    }
    
    public boolean isFlapping() {
        return super.tickCount % Vex.TICKS_PER_FLAP == 0;
    }
    
    @Override
    public boolean isAffectedByBlocks() {
        return !this.isRemoved();
    }
    
    @Override
    public void tick() {
        super.noPhysics = !UniverseConfig.disableVexCollisions;
        super.tick();
        super.noPhysics = false;
        this.setNoGravity(true);
        if (this.hasLimitedLife && --this.limitedLifeTicks <= 0) {
            this.limitedLifeTicks = 20;
            this.hurt(this.damageSources().starve(), 1.0f);
        }
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(4, new VexChargeAttackGoal());
        super.goalSelector.addGoal(8, new VexRandomMoveGoal());
        super.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0f, 1.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Raider.class }).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new VexCopyOwnerTargetGoal(this));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ATTACK_DAMAGE, 4.0);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Vex.DATA_FLAGS_ID, (Byte)0);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.boundOrigin = input.read("bound_pos", BlockPos.CODEC).orElse(null);
        input.getInt("life_ticks").ifPresentOrElse(this::setLimitedLife, () -> this.hasLimitedLife = false);
        this.owner = EntityReference.read(input, "owner");
    }
    
    @Override
    public void restoreFrom(final Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof final Vex vex) {
            this.owner = vex.owner;
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("bound_pos", BlockPos.CODEC, this.boundOrigin);
        if (this.hasLimitedLife) {
            output.putInt("life_ticks", this.limitedLifeTicks);
        }
        EntityReference.store(this.owner, output, "owner");
    }
    
    @Override
    public Mob getOwner() {
        return EntityReference.get(this.owner, this.level(), Mob.class);
    }
    
    public BlockPos getBoundOrigin() {
        return this.boundOrigin;
    }
    
    public void setBoundOrigin(final BlockPos boundOrigin) {
        this.boundOrigin = boundOrigin;
    }
    
    private boolean getVexFlag(final int mask) {
        final int i = super.entityData.get(Vex.DATA_FLAGS_ID);
        return (i & mask) != 0x0;
    }
    
    private void setVexFlag(final int mask, final boolean value) {
        int i = super.entityData.get(Vex.DATA_FLAGS_ID);
        if (value) {
            i |= mask;
        }
        else {
            i &= ~mask;
        }
        super.entityData.set(Vex.DATA_FLAGS_ID, (byte)(i & 0xFF));
    }
    
    public boolean isCharging() {
        return this.getVexFlag(1);
    }
    
    public void setIsCharging(final boolean charging) {
        this.setVexFlag(1, charging);
    }
    
    public void setOwner(final Mob owner) {
        this.owner = EntityReference.of(owner);
    }
    
    public void setLimitedLife(final int limitedLifeTicks) {
        this.hasLimitedLife = true;
        this.limitedLifeTicks = limitedLifeTicks;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.VEX_HURT;
    }
    
    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        if (!super.disableDefaultEquipmentPopulation) {
            this.populateDefaultEquipmentSlots(random, difficulty);
            this.populateDefaultEquipmentEnchantments(level, random, difficulty);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
    }
    
    static {
        TICKS_PER_FLAP = Mth.ceil(3.9269907f);
        DATA_FLAGS_ID = SynchedEntityData.defineId(Vex.class, EntityDataSerializers.BYTE);
    }
    
    class VexChargeAttackGoal extends Goal
    {
        public VexChargeAttackGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            final LivingEntity target = Vex.this.getTarget();
            return target != null && target.isAlive() && !Vex.this.getMoveControl().hasWanted() && Vex.this.random.nextInt(Goal.reducedTickDelay(7)) == 0 && Vex.this.distanceToSqr(target) > 4.0;
        }
        
        @Override
        public boolean canContinueToUse() {
            return Vex.this.getMoveControl().hasWanted() && Vex.this.isCharging() && Vex.this.getTarget() != null && Vex.this.getTarget().isAlive();
        }
        
        @Override
        public void start() {
            final LivingEntity target = Vex.this.getTarget();
            if (target != null) {
                final Vec3 eyePosition = target.getEyePosition();
                Vex.this.moveControl.setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, 1.0);
            }
            Vex.this.setIsCharging(true);
            Vex.this.playSound(SoundEvents.VEX_CHARGE, 1.0f, 1.0f);
        }
        
        @Override
        public void stop() {
            Vex.this.setIsCharging(false);
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = Vex.this.getTarget();
            if (target != null) {
                if (Vex.this.getBoundingBox().intersects(target.getBoundingBox())) {
                    Vex.this.doHurtTarget(Goal.getServerLevel(Vex.this.level()), target);
                    Vex.this.setIsCharging(false);
                }
                else {
                    final double d = Vex.this.distanceToSqr(target);
                    if (d < 9.0) {
                        final Vec3 eyePosition = target.getEyePosition();
                        Vex.this.moveControl.setWantedPosition(eyePosition.x, eyePosition.y, eyePosition.z, 1.0);
                    }
                }
            }
        }
    }
    
    class VexCopyOwnerTargetGoal extends TargetGoal
    {
        private final TargetingConditions copyOwnerTargeting;
        
        public VexCopyOwnerTargetGoal(final PathfinderMob mob) {
            super(mob, false);
            this.copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
        }
        
        @Override
        public boolean canUse() {
            final Mob owner = Vex.this.getOwner();
            return owner != null && owner.getTarget() != null && this.canAttack(owner.getTarget(), this.copyOwnerTargeting);
        }
        
        @Override
        public void start() {
            final Mob owner = Vex.this.getOwner();
            Vex.this.setTarget((owner != null) ? owner.getTarget() : null, EntityTargetEvent.TargetReason.OWNER_ATTACKED_TARGET);
            super.start();
        }
    }
    
    class VexMoveControl extends MoveControl
    {
        public VexMoveControl(final Vex mob) {
            super(mob);
        }
        
        @Override
        public void tick() {
            if (super.operation == Operation.MOVE_TO) {
                final Vec3 vec3 = new Vec3(super.wantedX - Vex.this.getX(), super.wantedY - Vex.this.getY(), super.wantedZ - Vex.this.getZ());
                final double len = vec3.length();
                if (len < Vex.this.getBoundingBox().getSize()) {
                    super.operation = Operation.WAIT;
                    Vex.this.setDeltaMovement(Vex.this.getDeltaMovement().scale(0.5));
                }
                else {
                    Vex.this.setDeltaMovement(Vex.this.getDeltaMovement().add(vec3.scale(super.speedModifier * 0.05 / len)));
                    if (Vex.this.getTarget() == null) {
                        final Vec3 deltaMovement = Vex.this.getDeltaMovement();
                        Vex.this.setYRot(-(float)Mth.atan2(deltaMovement.x, deltaMovement.z) * 57.295776f);
                        Vex.this.yBodyRot = Vex.this.getYRot();
                    }
                    else {
                        final double d = Vex.this.getTarget().getX() - Vex.this.getX();
                        final double d2 = Vex.this.getTarget().getZ() - Vex.this.getZ();
                        Vex.this.setYRot(-(float)Mth.atan2(d, d2) * 57.295776f);
                        Vex.this.yBodyRot = Vex.this.getYRot();
                    }
                }
            }
        }
    }
    
    class VexRandomMoveGoal extends Goal
    {
        public VexRandomMoveGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            return !Vex.this.getMoveControl().hasWanted() && Vex.this.random.nextInt(Goal.reducedTickDelay(7)) == 0;
        }
        
        @Override
        public boolean canContinueToUse() {
            return false;
        }
        
        @Override
        public void tick() {
            BlockPos boundOrigin = Vex.this.getBoundOrigin();
            if (boundOrigin == null) {
                boundOrigin = Vex.this.blockPosition();
            }
            int i = 0;
            while (i < 3) {
                final BlockPos blockPos = boundOrigin.offset(Vex.this.random.nextInt(15) - 7, Vex.this.random.nextInt(11) - 5, Vex.this.random.nextInt(15) - 7);
                final BlockState blockState = Vex.this.level().getBlockStateIfLoaded(blockPos);
                if (blockState != null && blockState.isAir()) {
                    Vex.this.moveControl.setWantedPosition(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 0.25);
                    if (Vex.this.getTarget() == null) {
                        Vex.this.getLookControl().setLookAt(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 180.0f, 20.0f);
                        break;
                    }
                    break;
                }
                else {
                    ++i;
                }
            }
        }
    }
}
