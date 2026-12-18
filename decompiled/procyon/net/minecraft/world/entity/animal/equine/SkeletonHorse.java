// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Objects;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;

public class SkeletonHorse extends AbstractHorse
{
    private final SkeletonTrapGoal skeletonTrapGoal;
    private static final int TRAP_MAX_LIFE = 18000;
    private static final boolean DEFAULT_IS_TRAP = false;
    private static final int DEFAULT_TRAP_TIME = 0;
    private static final EntityDimensions BABY_DIMENSIONS;
    private boolean isTrap;
    public int trapTime;
    
    public SkeletonHorse(final EntityType<? extends SkeletonHorse> type, final Level level) {
        super(type, level);
        this.skeletonTrapGoal = new SkeletonTrapGoal(this);
        this.isTrap = false;
        this.trapTime = 0;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 15.0).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224);
    }
    
    public static boolean checkSkeletonHorseSpawnRules(final EntityType<? extends Animal> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return EntitySpawnReason.isSpawner(spawnReason) ? (EntitySpawnReason.ignoresLightRequirements(spawnReason) || Animal.isBrightEnoughToSpawn(level, pos)) : Animal.checkAnimalSpawnRules(entityType, level, spawnReason, pos, random);
    }
    
    @Override
    protected void randomizeAttributes(final RandomSource random) {
        final AttributeInstance attribute = this.getAttribute(Attributes.JUMP_STRENGTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(AbstractHorse.generateJumpStrength(random::nextDouble));
    }
    
    @Override
    protected void addBehaviourGoals() {
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return super.isEyeInWater ? SoundEvents.SKELETON_HORSE_AMBIENT_WATER : SoundEvents.SKELETON_HORSE_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_HORSE_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SKELETON_HORSE_HURT;
    }
    
    @Override
    public SoundEvent getSwimSound() {
        if (this.onGround()) {
            if (!this.isVehicle()) {
                return SoundEvents.SKELETON_HORSE_STEP_WATER;
            }
            ++super.gallopSoundCounter;
            if (super.gallopSoundCounter > 5 && super.gallopSoundCounter % 3 == 0) {
                return SoundEvents.SKELETON_HORSE_GALLOP_WATER;
            }
            if (super.gallopSoundCounter <= 5) {
                return SoundEvents.SKELETON_HORSE_STEP_WATER;
            }
        }
        return SoundEvents.SKELETON_HORSE_SWIM;
    }
    
    @Override
    protected void playSwimSound(final float volume) {
        if (this.onGround()) {
            super.playSwimSound(0.3f);
        }
        else {
            super.playSwimSound(Math.min(0.1f, volume * 25.0f));
        }
    }
    
    @Override
    protected void playJumpSound() {
        if (this.isInWater()) {
            this.playSound(SoundEvents.SKELETON_HORSE_JUMP_WATER, 0.4f, 1.0f);
        }
        else {
            super.playJumpSound();
        }
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? SkeletonHorse.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isTrap() && this.trapTime++ >= 18000) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("SkeletonTrap", this.isTrap());
        output.putInt("SkeletonTrapTime", this.trapTime);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setTrap(input.getBooleanOr("SkeletonTrap", false));
        this.trapTime = input.getIntOr("SkeletonTrapTime", 0);
    }
    
    @Override
    protected float getWaterSlowDown() {
        return 0.96f;
    }
    
    public boolean isTrap() {
        return this.isTrap;
    }
    
    public void setTrap(final boolean isTrap) {
        if (isTrap != this.isTrap) {
            this.isTrap = isTrap;
            if (isTrap) {
                super.goalSelector.addGoal(1, this.skeletonTrapGoal);
            }
            else {
                super.goalSelector.removeGoal(this.skeletonTrapGoal);
            }
        }
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.SKELETON_HORSE.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return this.isTamed() ? super.mobInteract(player, hand) : InteractionResult.PASS;
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }
    
    static {
        BABY_DIMENSIONS = EntityType.SKELETON_HORSE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityType.SKELETON_HORSE.getHeight() - 0.03125f, 0.0f)).scale(0.5f);
    }
}
