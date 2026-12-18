// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.piglin;

import net.minecraft.world.entity.ai.behavior.PositionTracker;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;

public class PiglinBrute extends AbstractPiglin
{
    private static final int MAX_HEALTH = 50;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.35f;
    private static final int ATTACK_DAMAGE = 7;
    private static final double TARGETING_RANGE = 12.0;
    protected static final ImmutableList<SensorType<? extends Sensor<? super PiglinBrute>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    
    public PiglinBrute(final EntityType<? extends PiglinBrute> type, final Level level) {
        super(type, level);
        super.xpReward = 20;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50.0).add(Attributes.MOVEMENT_SPEED, 0.3499999940395355).add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 12.0);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        PiglinBruteAi.initMemories(this);
        if (!super.disableDefaultEquipmentPopulation) {
            this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
    }
    
    @Override
    protected Brain.Provider<PiglinBrute> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)PiglinBrute.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super PiglinBrute>>>)PiglinBrute.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return PiglinBruteAi.makeBrain(this, this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<PiglinBrute> getBrain() {
        return (Brain<PiglinBrute>)super.getBrain();
    }
    
    public boolean canHunt() {
        return false;
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        return stack.is(Items.GOLDEN_AXE) && super.wantsToPickUp(level, stack);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        PiglinBruteAi.updateActivity(this);
        PiglinBruteAi.maybePlayActivitySound(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public PiglinArmPose getArmPose() {
        return (this.isAggressive() && this.isHoldingMeleeWeapon()) ? PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON : PiglinArmPose.DEFAULT;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag) {
            final Entity entity = damageSource.getEntity();
            if (entity instanceof final LivingEntity livingEntity) {
                PiglinBruteAi.wasHurtBy(level, this, livingEntity);
            }
        }
        return flag;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.PIGLIN_BRUTE_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PIGLIN_BRUTE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_BRUTE_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.PIGLIN_BRUTE_STEP, 0.15f, 1.0f);
    }
    
    protected void playAngrySound() {
        this.makeSound(SoundEvents.PIGLIN_BRUTE_ANGRY);
    }
    
    @Override
    protected void playConvertedSound() {
        this.makeSound(SoundEvents.PIGLIN_BRUTE_CONVERTED_TO_ZOMBIFIED);
    }
    
    static {
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ITEMS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.PIGLIN_BRUTE_SPECIFIC_SENSOR);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.LOOK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.DOORS_TO_CLOSE, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, (MemoryModuleType<PositionTracker>)MemoryModuleType.NEARBY_ADULT_PIGLINS, (MemoryModuleType<PositionTracker>)MemoryModuleType.HURT_BY, (MemoryModuleType<PositionTracker>)MemoryModuleType.HURT_BY_ENTITY, (MemoryModuleType<PositionTracker>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<PositionTracker>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN, MemoryModuleType.INTERACTION_TARGET, MemoryModuleType.PATH, MemoryModuleType.ANGRY_AT, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.HOME);
    }
}
