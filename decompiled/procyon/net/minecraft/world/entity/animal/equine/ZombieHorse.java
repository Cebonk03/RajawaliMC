// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import java.util.function.DoubleSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Objects;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;

public class ZombieHorse extends AbstractHorse
{
    private static final float SPEED_FACTOR = 42.16f;
    private static final double BASE_JUMP_STRENGTH = 0.5;
    private static final double PER_RANDOM_JUMP_STRENGTH = 0.06666666666666667;
    private static final double BASE_SPEED = 9.0;
    private static final double PER_RANDOM_SPEED = 1.0;
    private static final EntityDimensions BABY_DIMENSIONS;
    
    public ZombieHorse(final EntityType<? extends ZombieHorse> type, final Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.DANGER_OTHER, -1.0f);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, -1.0f);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 25.0);
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        this.setPersistenceRequired();
        return super.interact(player, hand);
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return true;
    }
    
    @Override
    public boolean isMobControlled() {
        return this.getFirstPassenger() instanceof Mob;
    }
    
    @Override
    protected void randomizeAttributes(final RandomSource random) {
        final AttributeInstance attribute = this.getAttribute(Attributes.JUMP_STRENGTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(generateZombieHorseJumpStrength(random::nextDouble));
        final AttributeInstance attribute2 = this.getAttribute(Attributes.MOVEMENT_SPEED);
        Objects.requireNonNull(random);
        attribute2.setBaseValue(generateZombieHorseSpeed(random::nextDouble));
    }
    
    private static double generateZombieHorseJumpStrength(final DoubleSupplier random) {
        return 0.5 + random.getAsDouble() * 0.06666666666666667 + random.getAsDouble() * 0.06666666666666667 + random.getAsDouble() * 0.06666666666666667;
    }
    
    private static double generateZombieHorseSpeed(final DoubleSupplier random) {
        return (9.0 + random.getAsDouble() * 1.0 + random.getAsDouble() * 1.0 + random.getAsDouble() * 1.0) / 42.15999984741211;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_HORSE_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_HORSE_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HORSE_HURT;
    }
    
    @Override
    protected SoundEvent getAngrySound() {
        return SoundEvents.ZOMBIE_HORSE_ANGRY;
    }
    
    @Override
    protected SoundEvent getEatingSound() {
        return SoundEvents.ZOMBIE_HORSE_EAT;
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }
    
    @Override
    public boolean canFallInLove() {
        return false;
    }
    
    @Override
    protected void addBehaviourGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(3, new TemptGoal(this, 1.25, GlobalTemptationLookup.ZOMBIE_HORSE_FOOD, false));
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        if (spawnReason == EntitySpawnReason.NATURAL) {
            final Zombie zombie = EntityType.ZOMBIE.create(this.level(), EntitySpawnReason.JOCKEY);
            if (zombie != null) {
                zombie.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
                zombie.finalizeSpawn(level, difficulty, spawnReason, null);
                zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SPEAR));
                zombie.startRiding(this, false, false);
            }
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final boolean flag = !this.isBaby() && this.isTamed() && player.isSecondaryUseActive();
        if (!this.isVehicle() && !flag) {
            final ItemStack itemInHand = player.getItemInHand(hand);
            if (!itemInHand.isEmpty()) {
                if (this.isFood(itemInHand)) {
                    return this.fedFood(player, itemInHand);
                }
                if (!this.isTamed()) {
                    this.makeMad();
                    return InteractionResult.SUCCESS;
                }
            }
            return super.mobInteract(player, hand);
        }
        return super.mobInteract(player, hand);
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }
    
    @Override
    public boolean canBeLeashed() {
        return this.isTamed() || !this.isMobControlled();
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.ZOMBIE_HORSE_FOOD);
    }
    
    @Override
    protected EquipmentSlot sunProtectionSlot() {
        return EquipmentSlot.BODY;
    }
    
    @Override
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.04, 0.41, 0.18, 0.73);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? ZombieHorse.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    @Override
    public float chargeSpeedModifier() {
        return 1.4f;
    }
    
    static {
        BABY_DIMENSIONS = EntityType.ZOMBIE_HORSE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityType.ZOMBIE_HORSE.getHeight() - 0.03125f, 0.0f)).scale(0.5f);
    }
}
