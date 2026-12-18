// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ambient;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Position;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Bat extends AmbientCreature
{
    public static final float FLAP_LENGTH_SECONDS = 0.5f;
    public static final float TICKS_PER_FLAP = 10.0f;
    public static final EntityDataAccessor<Byte> DATA_ID_FLAGS;
    private static final int FLAG_RESTING = 1;
    private static final TargetingConditions BAT_RESTING_TARGETING;
    private static final byte DEFAULT_FLAGS = 0;
    public final AnimationState flyAnimationState;
    public final AnimationState restAnimationState;
    public BlockPos targetPosition;
    
    public Bat(final EntityType<? extends Bat> type, final Level level) {
        super(type, level);
        this.flyAnimationState = new AnimationState();
        this.restAnimationState = new AnimationState();
        if (!level.isClientSide()) {
            this.setResting(true);
        }
    }
    
    @Override
    public void aiStep() {
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
    }
    
    public boolean isFlapping() {
        return !this.isResting() && super.tickCount % 10.0f == 0.0f;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Bat.DATA_ID_FLAGS, (Byte)0);
    }
    
    @Override
    public float getSoundVolume() {
        return 0.1f;
    }
    
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.95f;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return (this.isResting() && super.random.nextInt(4) != 0) ? null : SoundEvents.BAT_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.BAT_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }
    
    @Override
    public boolean isCollidable(final boolean ignoreClimbing) {
        return false;
    }
    
    @Override
    protected void doPush(final Entity entity) {
    }
    
    @Override
    protected void pushEntities() {
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0);
    }
    
    public boolean isResting() {
        return (super.entityData.get(Bat.DATA_ID_FLAGS) & 0x1) != 0x0;
    }
    
    public void setResting(final boolean isResting) {
        final byte b = super.entityData.get(Bat.DATA_ID_FLAGS);
        if (isResting) {
            super.entityData.set(Bat.DATA_ID_FLAGS, (byte)(b | 0x1));
        }
        else {
            super.entityData.set(Bat.DATA_ID_FLAGS, (byte)(b & 0xFFFFFFFE));
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.isResting()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.setPosRaw(this.getX(), Mth.floor(this.getY()) + 1.0 - this.getBbHeight(), this.getZ());
        }
        else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
        }
        this.setupAnimationStates();
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        super.customServerAiStep(level);
        final BlockPos blockPos = this.blockPosition();
        final BlockPos blockPos2 = blockPos.above();
        if (this.isResting()) {
            final boolean isSilent = this.isSilent();
            if (level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos)) {
                if (super.random.nextInt(200) == 0) {
                    super.yHeadRot = (float)super.random.nextInt(360);
                }
                if (level.getNearestPlayer(Bat.BAT_RESTING_TARGETING, this) != null && CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
                    this.setResting(false);
                    if (!isSilent) {
                        level.levelEvent(null, 1025, blockPos, 0);
                    }
                }
            }
            else if (CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
                this.setResting(false);
                if (!isSilent) {
                    level.levelEvent(null, 1025, blockPos, 0);
                }
            }
        }
        else {
            if (this.targetPosition != null && (!level.isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= level.getMinY())) {
                this.targetPosition = null;
            }
            if (this.targetPosition == null || super.random.nextInt(30) == 0 || this.targetPosition.closerToCenterThan(this.position(), 2.0)) {
                this.targetPosition = BlockPos.containing(this.getX() + super.random.nextInt(7) - super.random.nextInt(7), this.getY() + super.random.nextInt(6) - 2.0, this.getZ() + super.random.nextInt(7) - super.random.nextInt(7));
            }
            final double d = this.targetPosition.getX() + 0.5 - this.getX();
            final double d2 = this.targetPosition.getY() + 0.1 - this.getY();
            final double d3 = this.targetPosition.getZ() + 0.5 - this.getZ();
            final Vec3 deltaMovement = this.getDeltaMovement();
            final Vec3 vec3 = deltaMovement.add((Math.signum(d) * 0.5 - deltaMovement.x) * 0.10000000149011612, (Math.signum(d2) * 0.699999988079071 - deltaMovement.y) * 0.10000000149011612, (Math.signum(d3) * 0.5 - deltaMovement.z) * 0.10000000149011612);
            this.setDeltaMovement(vec3);
            final float f = (float)(Mth.atan2(vec3.z, vec3.x) * 180.0 / 3.1415927410125732) - 90.0f;
            final float f2 = Mth.wrapDegrees(f - this.getYRot());
            super.zza = 0.5f;
            this.setYRot(this.getYRot() + f2);
            if (super.random.nextInt(100) == 0 && level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2) && CraftEventFactory.handleBatToggleSleepEvent(this, false)) {
                this.setResting(true);
            }
        }
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
    }
    
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        if (this.isResting() && CraftEventFactory.handleBatToggleSleepEvent(this, true)) {
            this.setResting(false);
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        super.entityData.set(Bat.DATA_ID_FLAGS, input.getByteOr("BatFlags", (byte)0));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("BatFlags", super.entityData.get(Bat.DATA_ID_FLAGS));
    }
    
    public static boolean checkBatSpawnRules(final EntityType<Bat> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource randomSource) {
        return pos.getY() < level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos).getY() && !randomSource.nextBoolean() && level.getMaxLocalRawBrightness(pos) <= randomSource.nextInt(4) && level.getBlockState(pos.below()).is(BlockTags.BATS_SPAWNABLE_ON) && Mob.checkMobSpawnRules(entityType, level, spawnReason, pos, randomSource);
    }
    
    private void setupAnimationStates() {
        if (this.isResting()) {
            this.flyAnimationState.stop();
            this.restAnimationState.startIfStopped(super.tickCount);
        }
        else {
            this.restAnimationState.stop();
            this.flyAnimationState.startIfStopped(super.tickCount);
        }
    }
    
    static {
        DATA_ID_FLAGS = SynchedEntityData.defineId(Bat.class, EntityDataSerializers.BYTE);
        BAT_RESTING_TARGETING = TargetingConditions.forNonCombat().range(4.0);
    }
}
