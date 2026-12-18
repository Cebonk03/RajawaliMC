// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.parrot;

import com.mojang.serialization.codecs.PrimitiveCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import java.util.Iterator;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import com.google.common.collect.Maps;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import java.util.HashMap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import com.google.common.collect.Lists;
import net.minecraft.world.Difficulty;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.util.Util;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import java.util.Map;
import net.minecraft.world.entity.Mob;
import java.util.function.Predicate;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.FlyingAnimal;

public class Parrot extends ShoulderRidingEntity implements FlyingAnimal
{
    public static final EntityDataAccessor<Integer> DATA_VARIANT_ID;
    private static final Predicate<Mob> NOT_PARROT_PREDICATE;
    static final Map<EntityType<?>, SoundEvent> MOB_SOUND_MAP;
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    private float flapping;
    private float nextFlap;
    private boolean partyParrot;
    private BlockPos jukebox;
    
    public Parrot(final EntityType<? extends Parrot> type, final Level level) {
        super(type, level);
        this.flapping = 1.0f;
        this.nextFlap = 1.0f;
        super.moveControl = new FlyingMoveControl(this, 10, false);
        this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0f);
        this.setPathfindingMalus(PathType.COCOA, -1.0f);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        this.setVariant(Util.getRandom(Variant.values(), level.getRandom()));
        if (spawnGroupData == null) {
            spawnGroupData = new AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public boolean isBaby() {
        return false;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new TamableAnimalPanicGoal(1.25));
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        super.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0, 5.0f, 1.0f));
        super.goalSelector.addGoal(2, new ParrotWanderGoal(this, 1.0));
        super.goalSelector.addGoal(3, new LandOnOwnersShoulderGoal(this));
        super.goalSelector.addGoal(3, new FollowMobGoal(this, 1.0, 3.0f, 7.0f));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.FLYING_SPEED, 0.4000000059604645).add(Attributes.MOVEMENT_SPEED, 0.20000000298023224).add(Attributes.ATTACK_DAMAGE, 3.0);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        final FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        return flyingPathNavigation;
    }
    
    @Override
    public void aiStep() {
        if (this.jukebox == null || !this.jukebox.closerToCenterThan(this.position(), 3.46) || !this.level().getBlockState(this.jukebox).is(Blocks.JUKEBOX)) {
            this.partyParrot = false;
            this.jukebox = null;
        }
        if (this.level().random.nextInt(400) == 0) {
            imitateNearbyMobs(this.level(), this);
        }
        super.aiStep();
        this.calculateFlapping();
    }
    
    @Override
    public void setRecordPlayingNearby(final BlockPos pos, final boolean isPartying) {
        this.jukebox = pos;
        this.partyParrot = isPartying;
    }
    
    public boolean isPartyParrot() {
        return this.partyParrot;
    }
    
    private void calculateFlapping() {
        this.oFlap = this.flap;
        this.oFlapSpeed = this.flapSpeed;
        this.flapSpeed += ((!this.onGround() && !this.isPassenger()) ? 4 : -1) * 0.3f;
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
    }
    
    public static boolean imitateNearbyMobs(final Level level, final Entity parrot) {
        if (parrot.isAlive() && !parrot.isSilent() && level.random.nextInt(2) == 0) {
            final List<Mob> entitiesOfClass = level.getEntitiesOfClass(Mob.class, parrot.getBoundingBox().inflate(20.0), (Predicate<? super Mob>)Parrot.NOT_PARROT_PREDICATE);
            if (!entitiesOfClass.isEmpty()) {
                final Mob mob = entitiesOfClass.get(level.random.nextInt(entitiesOfClass.size()));
                if (!mob.isSilent()) {
                    final SoundEvent imitatedSound = getImitatedSound(mob.getType());
                    level.playSound(null, parrot.getX(), parrot.getY(), parrot.getZ(), imitatedSound, parrot.getSoundSource(), 0.7f, getPitch(level.random));
                    return true;
                }
            }
            return false;
        }
        return false;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (!this.isTame() && itemInHand.is(ItemTags.PARROT_FOOD)) {
            this.usePlayerItem(player, hand, itemInHand);
            if (!this.isSilent()) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PARROT_EAT, this.getSoundSource(), 1.0f, 1.0f + (super.random.nextFloat() - super.random.nextFloat()) * 0.2f);
            }
            if (!this.level().isClientSide()) {
                if (super.random.nextInt(10) == 0 && !CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) {
                    this.tame(player);
                    this.level().broadcastEntityEvent(this, (byte)7);
                }
                else {
                    this.level().broadcastEntityEvent(this, (byte)6);
                }
            }
            return InteractionResult.SUCCESS;
        }
        if (itemInHand.is(ItemTags.PARROT_POISONOUS_FOOD)) {
            this.usePlayerItem(player, hand, itemInHand);
            this.addEffect(new MobEffectInstance(MobEffects.POISON, 900), EntityPotionEffectEvent.Cause.FOOD);
            if (player.isCreative() || !this.isInvulnerable()) {
                this.hurt(this.damageSources().playerAttack(player), Float.MAX_VALUE);
            }
            return InteractionResult.SUCCESS;
        }
        if (!this.isFlying() && this.isTame() && this.isOwnedBy(player)) {
            if (!this.level().isClientSide()) {
                this.setOrderedToSit(!this.isOrderedToSit());
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return false;
    }
    
    public static boolean checkParrotSpawnRules(final EntityType<Parrot> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.PARROTS_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
    }
    
    @Override
    public boolean canMate(final Animal otherAnimal) {
        return false;
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return getAmbient(this.level(), this.level().random);
    }
    
    public static SoundEvent getAmbient(final Level level, final RandomSource random) {
        if (level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(1000) == 0) {
            final List<EntityType<?>> list = (List<EntityType<?>>)Lists.newArrayList((Iterable<?>)Parrot.MOB_SOUND_MAP.keySet());
            return getImitatedSound(list.get(random.nextInt(list.size())));
        }
        return SoundEvents.PARROT_AMBIENT;
    }
    
    private static SoundEvent getImitatedSound(final EntityType<?> type) {
        return Parrot.MOB_SOUND_MAP.getOrDefault(type, SoundEvents.PARROT_AMBIENT);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.PARROT_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.PARROT_STEP, 0.15f, 1.0f);
    }
    
    @Override
    protected boolean isFlapping() {
        return super.flyDist > this.nextFlap;
    }
    
    @Override
    protected void onFlap() {
        this.playSound(SoundEvents.PARROT_FLY, 0.15f, 1.0f);
        this.nextFlap = super.flyDist + this.flapSpeed / 2.0f;
    }
    
    @Override
    public float getVoicePitch() {
        return getPitch(super.random);
    }
    
    public static float getPitch(final RandomSource random) {
        return (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }
    
    @Override
    public boolean isCollidable(final boolean ignoreClimbing) {
        return super.isCollidable(ignoreClimbing);
    }
    
    @Override
    protected void doPush(final Entity entity) {
        if (!(entity instanceof Player)) {
            super.doPush(entity);
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        if (!super.hurtServer(level, damageSource, amount)) {
            return false;
        }
        this.setOrderedToSit(false);
        return true;
    }
    
    public Variant getVariant() {
        return Variant.byId(super.entityData.get(Parrot.DATA_VARIANT_ID));
    }
    
    public void setVariant(final Variant variant) {
        super.entityData.set(Parrot.DATA_VARIANT_ID, variant.id);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.PARROT_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.PARROT_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.PARROT_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.PARROT_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Parrot.DATA_VARIANT_ID, Variant.DEFAULT.id);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Variant", Variant.LEGACY_CODEC, this.getVariant());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.read("Variant", Variant.LEGACY_CODEC).orElse(Variant.DEFAULT));
    }
    
    @Override
    public boolean isFlying() {
        return !this.onGround();
    }
    
    @Override
    protected boolean canFlyToOwner() {
        return true;
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.5f * this.getEyeHeight(), this.getBbWidth() * 0.4f);
    }
    
    static {
        DATA_VARIANT_ID = SynchedEntityData.defineId(Parrot.class, EntityDataSerializers.INT);
        NOT_PARROT_PREDICATE = new Predicate<Mob>() {
            @Override
            public boolean test(final Mob mob) {
                return mob != null && Parrot.MOB_SOUND_MAP.containsKey(mob.getType());
            }
        };
        MOB_SOUND_MAP = Util.make((Map<EntityType<?>, SoundEvent>)Maps.newHashMap(), map -> {
            map.put(EntityType.BLAZE, SoundEvents.PARROT_IMITATE_BLAZE);
            map.put(EntityType.BOGGED, SoundEvents.PARROT_IMITATE_BOGGED);
            map.put(EntityType.BREEZE, SoundEvents.PARROT_IMITATE_BREEZE);
            map.put(EntityType.CAMEL_HUSK, SoundEvents.PARROT_IMITATE_CAMEL_HUSK);
            map.put(EntityType.CAVE_SPIDER, SoundEvents.PARROT_IMITATE_SPIDER);
            map.put(EntityType.CREAKING, SoundEvents.PARROT_IMITATE_CREAKING);
            map.put(EntityType.CREEPER, SoundEvents.PARROT_IMITATE_CREEPER);
            map.put(EntityType.DROWNED, SoundEvents.PARROT_IMITATE_DROWNED);
            map.put(EntityType.ELDER_GUARDIAN, SoundEvents.PARROT_IMITATE_ELDER_GUARDIAN);
            map.put(EntityType.ENDER_DRAGON, SoundEvents.PARROT_IMITATE_ENDER_DRAGON);
            map.put(EntityType.ENDERMITE, SoundEvents.PARROT_IMITATE_ENDERMITE);
            map.put(EntityType.EVOKER, SoundEvents.PARROT_IMITATE_EVOKER);
            map.put(EntityType.GHAST, SoundEvents.PARROT_IMITATE_GHAST);
            map.put(EntityType.HAPPY_GHAST, SoundEvents.EMPTY);
            map.put(EntityType.GUARDIAN, SoundEvents.PARROT_IMITATE_GUARDIAN);
            map.put(EntityType.HOGLIN, SoundEvents.PARROT_IMITATE_HOGLIN);
            map.put(EntityType.HUSK, SoundEvents.PARROT_IMITATE_HUSK);
            map.put(EntityType.ILLUSIONER, SoundEvents.PARROT_IMITATE_ILLUSIONER);
            map.put(EntityType.MAGMA_CUBE, SoundEvents.PARROT_IMITATE_MAGMA_CUBE);
            map.put(EntityType.PARCHED, SoundEvents.PARROT_IMITATE_PARCHED);
            map.put(EntityType.PHANTOM, SoundEvents.PARROT_IMITATE_PHANTOM);
            map.put(EntityType.PIGLIN, SoundEvents.PARROT_IMITATE_PIGLIN);
            map.put(EntityType.PIGLIN_BRUTE, SoundEvents.PARROT_IMITATE_PIGLIN_BRUTE);
            map.put(EntityType.PILLAGER, SoundEvents.PARROT_IMITATE_PILLAGER);
            map.put(EntityType.RAVAGER, SoundEvents.PARROT_IMITATE_RAVAGER);
            map.put(EntityType.SHULKER, SoundEvents.PARROT_IMITATE_SHULKER);
            map.put(EntityType.SILVERFISH, SoundEvents.PARROT_IMITATE_SILVERFISH);
            map.put(EntityType.SKELETON, SoundEvents.PARROT_IMITATE_SKELETON);
            map.put(EntityType.SLIME, SoundEvents.PARROT_IMITATE_SLIME);
            map.put(EntityType.SPIDER, SoundEvents.PARROT_IMITATE_SPIDER);
            map.put(EntityType.STRAY, SoundEvents.PARROT_IMITATE_STRAY);
            map.put(EntityType.VEX, SoundEvents.PARROT_IMITATE_VEX);
            map.put(EntityType.VINDICATOR, SoundEvents.PARROT_IMITATE_VINDICATOR);
            map.put(EntityType.WARDEN, SoundEvents.PARROT_IMITATE_WARDEN);
            map.put(EntityType.WITCH, SoundEvents.PARROT_IMITATE_WITCH);
            map.put(EntityType.WITHER, SoundEvents.PARROT_IMITATE_WITHER);
            map.put(EntityType.WITHER_SKELETON, SoundEvents.PARROT_IMITATE_WITHER_SKELETON);
            map.put(EntityType.ZOGLIN, SoundEvents.PARROT_IMITATE_ZOGLIN);
            map.put(EntityType.ZOMBIE, SoundEvents.PARROT_IMITATE_ZOMBIE);
            map.put(EntityType.ZOMBIE_HORSE, SoundEvents.PARROT_IMITATE_ZOMBIE_HORSE);
            map.put(EntityType.ZOMBIE_NAUTILUS, SoundEvents.PARROT_IMITATE_ZOMBIE_NAUTILUS);
            map.put(EntityType.ZOMBIE_VILLAGER, SoundEvents.PARROT_IMITATE_ZOMBIE_VILLAGER);
        });
    }
    
    static class ParrotWanderGoal extends WaterAvoidingRandomFlyingGoal
    {
        public ParrotWanderGoal(final PathfinderMob mob, final double speedModifier) {
            super(mob, speedModifier);
        }
        
        @Override
        protected Vec3 getPosition() {
            Vec3 vec3 = null;
            if (super.mob.isInWater()) {
                vec3 = LandRandomPos.getPos(super.mob, 15, 15);
            }
            if (super.mob.getRandom().nextFloat() >= super.probability) {
                vec3 = this.getTreePos();
            }
            return (vec3 == null) ? super.getPosition() : vec3;
        }
        
        private Vec3 getTreePos() {
            final BlockPos blockPos = super.mob.blockPosition();
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
            for (final BlockPos blockPos2 : BlockPos.betweenClosed(Mth.floor(super.mob.getX() - 3.0), Mth.floor(super.mob.getY() - 6.0), Mth.floor(super.mob.getZ() - 3.0), Mth.floor(super.mob.getX() + 3.0), Mth.floor(super.mob.getY() + 6.0), Mth.floor(super.mob.getZ() + 3.0))) {
                if (!blockPos.equals(blockPos2)) {
                    final BlockState blockState = super.mob.level().getBlockState(mutableBlockPos2.setWithOffset(blockPos2, Direction.DOWN));
                    final boolean flag = blockState.getBlock() instanceof LeavesBlock || blockState.is(BlockTags.LOGS);
                    if (flag && super.mob.level().isEmptyBlock(blockPos2) && super.mob.level().isEmptyBlock(mutableBlockPos.setWithOffset(blockPos2, Direction.UP))) {
                        return Vec3.atBottomCenterOf(blockPos2);
                    }
                    continue;
                }
            }
            return null;
        }
    }
    
    public enum Variant implements StringRepresentable
    {
        RED_BLUE(0, "red_blue"), 
        BLUE(1, "blue"), 
        GREEN(2, "green"), 
        YELLOW_BLUE(3, "yellow_blue"), 
        GRAY(4, "gray");
        
        public static final Variant DEFAULT;
        private static final IntFunction<Variant> BY_ID;
        public static final Codec<Variant> CODEC;
        @Deprecated
        public static final Codec<Variant> LEGACY_CODEC;
        public static final StreamCodec<ByteBuf, Variant> STREAM_CODEC;
        final int id;
        private final String name;
        
        private Variant(final int id, final String name) {
            this.id = id;
            this.name = name;
        }
        
        public int getId() {
            return this.id;
        }
        
        public static Variant byId(final int id) {
            return Variant.BY_ID.apply(id);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            DEFAULT = Variant.RED_BLUE;
            BY_ID = ByIdMap.continuous(Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.CLAMP);
            CODEC = StringRepresentable.fromEnum(Variant::values);
            final PrimitiveCodec<Integer> int1 = Codec.INT;
            final IntFunction<Variant> by_ID = Variant.BY_ID;
            Objects.requireNonNull(by_ID);
            LEGACY_CODEC = int1.xmap((Function<? super Object, ?>)by_ID::apply, (Function<? super Object, ?>)Variant::getId);
            STREAM_CODEC = ByteBufCodecs.idMapper(Variant.BY_ID, Variant::getId);
        }
    }
}
