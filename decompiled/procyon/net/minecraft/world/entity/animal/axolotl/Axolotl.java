// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.axolotl;

import com.mojang.serialization.codecs.PrimitiveCodec;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Util;
import java.util.Arrays;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import java.util.Optional;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.util.EasingType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.BinaryAnimator;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.Animal;

public class Axolotl extends Animal implements Bucketable
{
    public static final int TOTAL_PLAYDEAD_TIME = 200;
    private static final int POSE_ANIMATION_TICKS = 10;
    protected static final ImmutableList<? extends SensorType<? extends Sensor<? super Axolotl>>> SENSOR_TYPES;
    protected static final ImmutableList<? extends MemoryModuleType<?>> MEMORY_TYPES;
    public static final EntityDataAccessor<Integer> DATA_VARIANT;
    public static final EntityDataAccessor<Boolean> DATA_PLAYING_DEAD;
    public static final EntityDataAccessor<Boolean> FROM_BUCKET;
    public static final double PLAYER_REGEN_DETECTION_RANGE = 20.0;
    public static final int RARE_VARIANT_CHANCE = 1200;
    private static final int AXOLOTL_TOTAL_AIR_SUPPLY = 6000;
    public static final String VARIANT_TAG = "Variant";
    private static final int REHYDRATE_AIR_SUPPLY = 1800;
    private static final int REGEN_BUFF_MAX_DURATION = 2400;
    private static final boolean DEFAULT_FROM_BUCKET = false;
    public final BinaryAnimator playingDeadAnimator;
    public final BinaryAnimator inWaterAnimator;
    public final BinaryAnimator onGroundAnimator;
    public final BinaryAnimator movingAnimator;
    private static final int REGEN_BUFF_BASE_DURATION = 100;
    
    public Axolotl(final EntityType<? extends Axolotl> type, final Level level) {
        super(type, level);
        this.playingDeadAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.inWaterAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.onGroundAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.movingAnimator = new BinaryAnimator(10, EasingType.IN_OUT_SINE);
        this.setPathfindingMalus(PathType.WATER, 0.0f);
        super.moveControl = new AxolotlMoveControl(this);
        super.lookControl = new AxolotlLookControl(this, 20);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Axolotl.DATA_VARIANT, 0);
        builder.define(Axolotl.DATA_PLAYING_DEAD, false);
        builder.define(Axolotl.FROM_BUCKET, false);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Variant", Variant.LEGACY_CODEC, this.getVariant());
        output.putBoolean("FromBucket", this.fromBucket());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("Variant", Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
        this.setFromBucket(input.getBooleanOr("FromBucket", false));
    }
    
    @Override
    public void playAmbientSound() {
        if (!this.isPlayingDead()) {
            super.playAmbientSound();
        }
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        boolean flag = false;
        if (spawnReason == EntitySpawnReason.BUCKET) {
            return spawnGroupData;
        }
        final RandomSource random = level.getRandom();
        if (spawnGroupData instanceof final AxolotlGroupData axolotlGroupData) {
            if (axolotlGroupData.getGroupSize() >= 2) {
                flag = true;
            }
        }
        else {
            spawnGroupData = new AxolotlGroupData(new Variant[] { Variant.getCommonSpawnVariant(random), Variant.getCommonSpawnVariant(random) });
        }
        this.setVariant(((AxolotlGroupData)spawnGroupData).getVariant(random));
        if (flag) {
            this.setAge(-24000);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public void baseTick() {
        final int airSupply = this.getAirSupply();
        super.baseTick();
        if (!this.isNoAi()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                this.handleAirSupply(serverLevel, airSupply);
            }
        }
        if (this.level().isClientSide()) {
            this.tickAnimations();
        }
    }
    
    private void tickAnimations() {
        AnimationState animationState;
        if (this.isPlayingDead()) {
            animationState = AnimationState.PLAYING_DEAD;
        }
        else if (this.isInWater()) {
            animationState = AnimationState.IN_WATER;
        }
        else if (this.onGround()) {
            animationState = AnimationState.ON_GROUND;
        }
        else {
            animationState = AnimationState.IN_AIR;
        }
        this.playingDeadAnimator.tick(animationState == AnimationState.PLAYING_DEAD);
        this.inWaterAnimator.tick(animationState == AnimationState.IN_WATER);
        this.onGroundAnimator.tick(animationState == AnimationState.ON_GROUND);
        final boolean flag = super.walkAnimation.isMoving() || this.getXRot() != super.xRotO || this.getYRot() != super.yRotO;
        this.movingAnimator.tick(flag);
    }
    
    protected void handleAirSupply(final ServerLevel level, final int airSupply) {
        if (this.isAlive() && !this.isInWaterOrRain()) {
            this.setAirSupply(airSupply - 1);
            if (this.shouldTakeDrowningDamage()) {
                this.setAirSupply(0);
                this.hurtServer(level, this.damageSources().dryOut(), 2.0f);
            }
        }
        else {
            this.setAirSupply(this.getMaxAirSupply());
        }
    }
    
    public void rehydrate() {
        final int i = this.getAirSupply() + 1800;
        this.setAirSupply(Math.min(i, this.getMaxAirSupply()));
    }
    
    @Override
    public int getMaxAirSupply() {
        return super.maxAirTicks;
    }
    
    public Variant getVariant() {
        return Variant.byId(super.entityData.get(Axolotl.DATA_VARIANT));
    }
    
    public void setVariant(final Variant variant) {
        super.entityData.set(Axolotl.DATA_VARIANT, variant.getId());
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.AXOLOTL_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.AXOLOTL_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.AXOLOTL_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.AXOLOTL_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    private static boolean useRareVariant(final RandomSource random) {
        return random.nextInt(1200) == 0;
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }
    
    @Override
    public boolean isPushedByFluid() {
        return false;
    }
    
    public void setPlayingDead(final boolean playingDead) {
        super.entityData.set(Axolotl.DATA_PLAYING_DEAD, playingDead);
    }
    
    public boolean isPlayingDead() {
        return super.entityData.get(Axolotl.DATA_PLAYING_DEAD);
    }
    
    @Override
    public boolean fromBucket() {
        return super.entityData.get(Axolotl.FROM_BUCKET);
    }
    
    @Override
    public void setFromBucket(final boolean fromBucket) {
        super.entityData.set(Axolotl.FROM_BUCKET, fromBucket);
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Axolotl axolotl = EntityType.AXOLOTL.create(level, EntitySpawnReason.BREEDING);
        if (axolotl != null) {
            Variant rareSpawnVariant;
            if (useRareVariant(super.random)) {
                rareSpawnVariant = Variant.getRareSpawnVariant(super.random);
            }
            else {
                rareSpawnVariant = (super.random.nextBoolean() ? this.getVariant() : ((Axolotl)partner).getVariant());
            }
            axolotl.setVariant(rareSpawnVariant);
            axolotl.setPersistenceRequired();
        }
        return axolotl;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.AXOLOTL_FOOD);
    }
    
    @Override
    public boolean canBeLeashed() {
        return true;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        AxolotlAi.updateActivity(this);
        if (!this.isNoAi()) {
            final Optional<Integer> memory = this.getBrain().getMemory(MemoryModuleType.PLAY_DEAD_TICKS);
            this.setPlayingDead(memory.isPresent() && memory.get() > 0);
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.MOVEMENT_SPEED, 1.0).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.STEP_HEIGHT, 1.0);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new AmphibiousPathNavigation(this, level);
    }
    
    public void playAttackSound() {
        this.playSound(SoundEvents.AXOLOTL_ATTACK, 1.0f, 1.0f);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final float health = this.getHealth();
        if (!this.isNoAi() && this.level().random.nextInt(3) == 0 && (this.level().random.nextInt(3) < amount || health / this.getMaxHealth() < 0.5f) && amount < health && this.isInWater() && (damageSource.getEntity() != null || damageSource.getDirectEntity() != null) && !this.isPlayingDead()) {
            super.brain.setMemory(MemoryModuleType.PLAY_DEAD_TICKS, 200);
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public int getMaxHeadXRot() {
        return 1;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 1;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }
    
    @Override
    public void saveToBucketTag(final ItemStack stack) {
        Bucketable.saveDefaultDataToBucketTag(this, stack);
        stack.copyFrom(DataComponents.AXOLOTL_VARIANT, this);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, tag -> {
            tag.putInt("Age", this.getAge());
            final Brain<Axolotl> brain = this.getBrain();
            if (brain.hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)) {
                tag.putLong("HuntingCooldown", brain.getTimeUntilExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN));
            }
        });
    }
    
    @Override
    public void loadFromBucketTag(final CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        this.setAge(tag.getIntOr("Age", 0));
        tag.getLong("HuntingCooldown").ifPresentOrElse(_long -> this.getBrain().setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, tag.getLongOr("HuntingCooldown", 0L)), () -> this.getBrain().setMemory(MemoryModuleType.HAS_HUNTING_COOLDOWN, Optional.empty()));
    }
    
    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.AXOLOTL_BUCKET);
    }
    
    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_AXOLOTL;
    }
    
    @Override
    public boolean canBeSeenAsEnemy() {
        return !this.isPlayingDead() && super.canBeSeenAsEnemy();
    }
    
    public static void onStopAttacking(final ServerLevel level, final Axolotl axolotl, final LivingEntity target) {
        if (target.isDeadOrDying()) {
            final DamageSource lastDamageSource = target.getLastDamageSource();
            if (lastDamageSource != null) {
                final Entity entity = lastDamageSource.getEntity();
                if (entity != null && entity.getType() == EntityType.PLAYER) {
                    final Player player = (Player)entity;
                    final List<Player> entitiesOfClass = level.getEntitiesOfClass(Player.class, axolotl.getBoundingBox().inflate(20.0));
                    if (entitiesOfClass.contains(player)) {
                        axolotl.applySupportingEffects(player);
                    }
                }
            }
        }
    }
    
    public void applySupportingEffects(final Player player) {
        final MobEffectInstance effect = player.getEffect(MobEffects.REGENERATION);
        if (effect == null || effect.endsWithin(2399)) {
            final int i = (effect != null) ? effect.getDuration() : 0;
            final int min = Math.min(2400, 100 + i);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, min, 0), this, EntityPotionEffectEvent.Cause.AXOLOTL);
        }
        player.removeEffect(MobEffects.MINING_FATIGUE, EntityPotionEffectEvent.Cause.AXOLOTL);
    }
    
    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.fromBucket();
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.AXOLOTL_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.AXOLOTL_DEATH;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.AXOLOTL_IDLE_WATER : SoundEvents.AXOLOTL_IDLE_AIR;
    }
    
    @Override
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.AXOLOTL_SPLASH;
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.AXOLOTL_SWIM;
    }
    
    @Override
    protected Brain.Provider<Axolotl> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Axolotl.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Axolotl>>>)Axolotl.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return AxolotlAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Axolotl> getBrain() {
        return (Brain<Axolotl>)super.getBrain();
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        this.moveRelative(this.getSpeed(), travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }
    
    @Override
    protected void usePlayerItem(final Player player, final InteractionHand hand, final ItemStack stack) {
        if (stack.is(Items.TROPICAL_FISH_BUCKET)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        }
        else {
            super.usePlayerItem(player, hand, stack);
        }
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return !this.fromBucket() && !this.hasCustomName();
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.getTargetFromBrain();
    }
    
    public static boolean checkAxolotlSpawnRules(final EntityType<? extends LivingEntity> entityType, final ServerLevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.AXOLOTLS_SPAWNABLE_ON);
    }
    
    @Override
    public int getDefaultMaxAirSupply() {
        return 6000;
    }
    
    static {
        SENSOR_TYPES = ImmutableList.of((SensorType<? extends Sensor<? super Axolotl>>)SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_ADULT, SensorType.HURT_BY, SensorType.AXOLOTL_ATTACKABLES, SensorType.AXOLOTL_TEMPTATIONS);
        MEMORY_TYPES = ImmutableList.of((MemoryModuleType<?>)MemoryModuleType.BREED_TARGET, MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN, MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryModuleType.HURT_BY_ENTITY, MemoryModuleType.PLAY_DEAD_TICKS, MemoryModuleType.NEAREST_ATTACKABLE, MemoryModuleType.TEMPTING_PLAYER, MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryModuleType.IS_TEMPTED, MemoryModuleType.HAS_HUNTING_COOLDOWN, MemoryModuleType.IS_PANICKING);
        DATA_VARIANT = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.INT);
        DATA_PLAYING_DEAD = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.BOOLEAN);
        FROM_BUCKET = SynchedEntityData.defineId(Axolotl.class, EntityDataSerializers.BOOLEAN);
    }
    
    public enum AnimationState
    {
        PLAYING_DEAD, 
        IN_WATER, 
        ON_GROUND, 
        IN_AIR;
    }
    
    public static class AxolotlGroupData extends AgeableMobGroupData
    {
        public final Variant[] types;
        
        public AxolotlGroupData(final Variant... types) {
            super(false);
            this.types = types;
        }
        
        public Variant getVariant(final RandomSource random) {
            return this.types[random.nextInt(this.types.length)];
        }
    }
    
    class AxolotlLookControl extends SmoothSwimmingLookControl
    {
        public AxolotlLookControl(final Axolotl mob, final int maxYRotFromCenter) {
            super(mob, maxYRotFromCenter);
        }
        
        @Override
        public void tick() {
            if (!Axolotl.this.isPlayingDead()) {
                super.tick();
            }
        }
    }
    
    static class AxolotlMoveControl extends SmoothSwimmingMoveControl
    {
        private final Axolotl axolotl;
        
        public AxolotlMoveControl(final Axolotl axolotl) {
            super(axolotl, 85, 10, 0.1f, 0.5f, false);
            this.axolotl = axolotl;
        }
        
        @Override
        public void tick() {
            if (!this.axolotl.isPlayingDead()) {
                super.tick();
            }
        }
    }
    
    public enum Variant implements StringRepresentable
    {
        LUCY(0, "lucy", true), 
        WILD(1, "wild", true), 
        GOLD(2, "gold", true), 
        CYAN(3, "cyan", true), 
        BLUE(4, "blue", false);
        
        public static final Variant DEFAULT;
        private static final IntFunction<Variant> BY_ID;
        public static final StreamCodec<ByteBuf, Variant> STREAM_CODEC;
        public static final Codec<Variant> CODEC;
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC;
        private final int id;
        private final String name;
        private final boolean common;
        
        private Variant(final int id, final String name, final boolean common) {
            this.id = id;
            this.name = name;
            this.common = common;
        }
        
        public int getId() {
            return this.id;
        }
        
        public String getName() {
            return this.name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public static Variant byId(final int id) {
            return Variant.BY_ID.apply(id);
        }
        
        public static Variant getCommonSpawnVariant(final RandomSource random) {
            return getSpawnVariant(random, true);
        }
        
        public static Variant getRareSpawnVariant(final RandomSource random) {
            return getSpawnVariant(random, false);
        }
        
        private static Variant getSpawnVariant(final RandomSource random, final boolean common) {
            final Variant[] variants = Arrays.stream(values()).filter(variant -> variant.common == common).toArray(Variant[]::new);
            return Util.getRandom(variants, random);
        }
        
        static {
            DEFAULT = Variant.LUCY;
            BY_ID = ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(Variant.BY_ID, Variant::getId);
            CODEC = StringRepresentable.fromEnum(Variant::values);
            final PrimitiveCodec<Integer> int1 = Codec.INT;
            final IntFunction<Variant> by_ID = Variant.BY_ID;
            Objects.requireNonNull(by_ID);
            LEGACY_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, (Function<? super Object, ?>)Variant::getId);
        }
    }
}
