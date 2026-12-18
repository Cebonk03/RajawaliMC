// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.chicken;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.ItemTags;
import java.util.function.Consumer;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import com.universeprojects.ticklimiter.manager.TLManager;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.animal.Animal;

public class Chicken extends Animal
{
    private static final EntityDimensions BABY_DIMENSIONS;
    public static final EntityDataAccessor<Holder<ChickenVariant>> DATA_VARIANT_ID;
    private static final boolean DEFAULT_CHICKEN_JOCKEY = false;
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    public float flapping;
    private float nextFlap;
    public int eggTime;
    public boolean isChickenJockey;
    
    public Chicken(final EntityType<? extends Chicken> type, final Level level) {
        super(type, level);
        this.flapping = 1.0f;
        this.nextFlap = 1.0f;
        this.isChickenJockey = false;
        this.eggTime = super.random.nextInt(6000) + 6000;
        this.setPathfindingMalus(PathType.WATER, 0.0f);
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        super.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        super.goalSelector.addGoal(3, new TemptGoal(this, 1.0, GlobalTemptationLookup.CHICKEN_FOOD, false));
        super.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        super.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
        super.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Chicken.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }
    
    @Override
    public void aiStep() {
        if (TLManager.getTickLimiter().doTick(super.tickCount, super.ticksToSkip)) {
            super.aiStep();
        }
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;
        this.flapSpeed += (this.onGround() ? -1.0f : 4.0f) * 0.3f;
        this.flapSpeed = Mth.clamp(this.flapSpeed, 0.0f, 1.0f);
        if (!this.onGround() && this.flapping < 1.0f) {
            this.flapping = 1.0f;
        }
        this.flapping *= 0.9f;
        final Vec3 deltaMovement = this.getDeltaMovement();
        if (!this.onGround() && deltaMovement.y < 0.0) {
            this.setDeltaMovement(deltaMovement.multiply(1.0, 0.6, 1.0));
        }
        this.flap += this.flapping * 2.0f;
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.isAlive() && !this.isBaby() && !this.isChickenJockey() && --this.eggTime <= 0) {
                super.forceDrops = true;
                if (this.dropFromGiftLootTable(serverLevel, BuiltInLootTables.CHICKEN_LAY, this::spawnAtLocation)) {
                    this.playSound(SoundEvents.CHICKEN_EGG, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
                    this.gameEvent(GameEvent.ENTITY_PLACE);
                }
                super.forceDrops = false;
                this.eggTime = super.random.nextInt(6000) + 6000;
            }
        }
    }
    
    @Override
    protected boolean isFlapping() {
        return super.flyDist > this.nextFlap;
    }
    
    @Override
    protected void onFlap() {
        this.nextFlap = super.flyDist + this.flapSpeed / 2.0f;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.CHICKEN_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.CHICKEN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.CHICKEN_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public Chicken getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Chicken chicken = EntityType.CHICKEN.create(level, EntitySpawnReason.BREEDING);
        if (chicken != null && partner instanceof Chicken) {
            final Chicken chicken2 = (Chicken)partner;
            chicken.setVariant(super.random.nextBoolean() ? this.getVariant() : chicken2.getVariant());
        }
        return chicken;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.CHICKEN_VARIANT).ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.CHICKEN_FOOD);
    }
    
    @Override
    protected int getBaseExperienceReward(final ServerLevel level) {
        return this.isChickenJockey() ? 10 : super.getBaseExperienceReward(level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Chicken.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), ChickenVariants.TEMPERATE));
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.isChickenJockey = input.getBooleanOr("IsChickenJockey", false);
        input.getInt("EggLayTime").ifPresent(integer -> this.eggTime = integer);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.CHICKEN_VARIANT).ifPresent(this::setVariant);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsChickenJockey", this.isChickenJockey);
        output.putInt("EggLayTime", this.eggTime);
        VariantUtils.writeVariant(output, this.getVariant());
    }
    
    public void setVariant(final Holder<ChickenVariant> variant) {
        super.entityData.set(Chicken.DATA_VARIANT_ID, variant);
    }
    
    public Holder<ChickenVariant> getVariant() {
        return super.entityData.get(Chicken.DATA_VARIANT_ID);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.CHICKEN_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, new EitherHolder((Holder<Object>)this.getVariant())) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.CHICKEN_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component != DataComponents.CHICKEN_VARIANT) {
            return super.applyImplicitComponent(component, value);
        }
        final Optional<Holder<ChickenVariant>> optional = Entity.castComponentValue(DataComponents.CHICKEN_VARIANT, value).unwrap(this.registryAccess());
        if (optional.isPresent()) {
            this.setVariant(optional.get());
            return true;
        }
        return false;
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return this.isChickenJockey();
    }
    
    @Override
    protected void positionRider(final Entity passenger, final MoveFunction callback) {
        super.positionRider(passenger, callback);
        if (passenger instanceof final LivingEntity livingEntity) {
            livingEntity.yBodyRot = super.yBodyRot;
        }
    }
    
    public boolean isChickenJockey() {
        return this.isChickenJockey;
    }
    
    public void setChickenJockey(final boolean isChickenJockey) {
        this.isChickenJockey = isChickenJockey;
    }
    
    static {
        BABY_DIMENSIONS = EntityType.CHICKEN.getDimensions().scale(0.5f).withEyeHeight(0.2975f);
        DATA_VARIANT_ID = SynchedEntityData.defineId(Chicken.class, EntityDataSerializers.CHICKEN_VARIANT);
    }
}
