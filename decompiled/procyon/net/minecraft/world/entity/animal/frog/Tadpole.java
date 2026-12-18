// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.frog;

import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.animal.fish.AbstractFish;

public class Tadpole extends AbstractFish
{
    private static final int DEFAULT_AGE = 0;
    @VisibleForTesting
    public static int ticksToBeFrog;
    public static final float HITBOX_WIDTH = 0.4f;
    public static final float HITBOX_HEIGHT = 0.3f;
    public int age;
    protected static final ImmutableList<SensorType<? extends Sensor<? super Tadpole>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    public boolean ageLocked;
    
    public Tadpole(final EntityType<? extends AbstractFish> type, final Level level) {
        super(type, level);
        this.age = 0;
        super.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, true);
        super.lookControl = new SmoothSwimmingLookControl(this, 10);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }
    
    @Override
    protected Brain.Provider<Tadpole> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Tadpole.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Tadpole>>>)Tadpole.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return TadpoleAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Tadpole> getBrain() {
        return (Brain<Tadpole>)super.getBrain();
    }
    
    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.TADPOLE_FLOP;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        TadpoleAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 1.0).add(Attributes.MAX_HEALTH, 6.0);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && !this.ageLocked) {
            this.setAge(this.age + 1);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Age", this.age);
        output.putBoolean("AgeLocked", this.ageLocked);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setAge(input.getIntOr("Age", 0));
        this.ageLocked = input.getBooleanOr("AgeLocked", false);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return null;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.TADPOLE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.TADPOLE_DEATH;
    }
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (this.isFood(itemInHand)) {
            this.feed(player, itemInHand);
            return InteractionResult.SUCCESS;
        }
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }
    
    @Override
    public boolean fromBucket() {
        return true;
    }
    
    @Override
    public void setFromBucket(final boolean fromBucket) {
    }
    
    @Override
    public void saveToBucketTag(final ItemStack stack) {
        Bucketable.saveDefaultDataToBucketTag(this, stack);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, compoundTag -> {
            compoundTag.putInt("Age", this.getAge());
            compoundTag.putBoolean("AgeLocked", this.ageLocked);
        });
    }
    
    @Override
    public void loadFromBucketTag(final CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        tag.getInt("Age").ifPresent(this::setAge);
        this.ageLocked = tag.getBooleanOr("AgeLocked", false);
    }
    
    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.TADPOLE_BUCKET);
    }
    
    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_TADPOLE;
    }
    
    private boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.FROG_FOOD);
    }
    
    private void feed(final Player player, final ItemStack stack) {
        this.usePlayerItem(player, stack);
        this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(this.getTicksLeftUntilAdult()));
        this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
    }
    
    private void usePlayerItem(final Player player, final ItemStack stack) {
        stack.consume(1, player);
    }
    
    private int getAge() {
        return this.age;
    }
    
    private void ageUp(final int offset) {
        if (this.ageLocked) {
            return;
        }
        this.setAge(this.age + offset * 20);
    }
    
    private void setAge(final int age) {
        this.age = age;
        if (this.age >= Tadpole.ticksToBeFrog) {
            this.ageUp();
        }
    }
    
    private void ageUp() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Frog converted = this.convertTo(EntityType.FROG, ConversionParams.single(this, false, false), mob -> {
                mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.CONVERSION, null);
                mob.setPersistenceRequired();
                mob.fudgePositionAfterSizeChange(this.getDimensions(this.getPose()));
                this.playSound(SoundEvents.TADPOLE_GROW_UP, 0.15f, 1.0f);
                return;
            }, EntityTransformEvent.TransformReason.METAMORPHOSIS, CreatureSpawnEvent.SpawnReason.METAMORPHOSIS);
            if (converted == null) {
                this.setAge(0);
            }
        }
    }
    
    private int getTicksLeftUntilAdult() {
        return Math.max(0, Tadpole.ticksToBeFrog - this.age);
    }
    
    @Override
    public boolean shouldDropExperience() {
        return false;
    }
    
    static {
        Tadpole.ticksToBeFrog = Math.abs(-24000);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.FROG_TEMPTATIONS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<PositionTracker>)MemoryModuleType.PATH, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ADULT, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_TEMPTED, (MemoryModuleType<PositionTracker>)MemoryModuleType.TEMPTING_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.BREED_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.IS_PANICKING);
    }
}
