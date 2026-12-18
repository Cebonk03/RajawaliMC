// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.sniffer;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.Brain;
import com.mojang.serialization.Dynamic;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.Set;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import io.papermc.paper.event.entity.EntityFertilizeEggEvent;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import java.util.Collection;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.RenderShape;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.entity.Item;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Function;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.core.GlobalPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.Position;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import java.util.Optional;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Pose;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.animal.Animal;

public class Sniffer extends Animal
{
    private static final int DIGGING_PARTICLES_DELAY_TICKS = 1700;
    private static final int DIGGING_PARTICLES_DURATION_TICKS = 6000;
    private static final int DIGGING_PARTICLES_AMOUNT = 30;
    private static final int DIGGING_DROP_SEED_OFFSET_TICKS = 120;
    private static final int SNIFFER_BABY_AGE_TICKS = 48000;
    private static final float DIGGING_BB_HEIGHT_OFFSET = 0.4f;
    private static final EntityDimensions DIGGING_DIMENSIONS;
    public static final EntityDataAccessor<State> DATA_STATE;
    public static final EntityDataAccessor<Integer> DATA_DROP_SEED_AT_TICK;
    public final AnimationState feelingHappyAnimationState;
    public final AnimationState scentingAnimationState;
    public final AnimationState sniffingAnimationState;
    public final AnimationState diggingAnimationState;
    public final AnimationState risingAnimationState;
    public boolean forceDig;
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.10000000149011612).add(Attributes.MAX_HEALTH, 14.0);
    }
    
    public Sniffer(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.feelingHappyAnimationState = new AnimationState();
        this.scentingAnimationState = new AnimationState();
        this.sniffingAnimationState = new AnimationState();
        this.diggingAnimationState = new AnimationState();
        this.risingAnimationState = new AnimationState();
        this.forceDig = false;
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(PathType.WATER, -1.0f);
        this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0f);
        this.setPathfindingMalus(PathType.DAMAGE_CAUTIOUS, -1.0f);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Sniffer.DATA_STATE, State.IDLING);
        builder.define(Sniffer.DATA_DROP_SEED_AT_TICK, 0);
    }
    
    @Override
    public void onPathfindingStart() {
        super.onPathfindingStart();
        if (this.isOnFire() || this.isInWater()) {
            this.setPathfindingMalus(PathType.WATER, 0.0f);
        }
    }
    
    @Override
    public void onPathfindingDone() {
        this.setPathfindingMalus(PathType.WATER, -1.0f);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return (this.getState() == State.DIGGING) ? Sniffer.DIGGING_DIMENSIONS.scale(this.getAgeScale()) : super.getDefaultDimensions(pose);
    }
    
    public boolean isSearching() {
        return this.getState() == State.SEARCHING;
    }
    
    public boolean isTempted() {
        return super.brain.getMemory(MemoryModuleType.IS_TEMPTED).orElse(false);
    }
    
    public boolean canSniff() {
        return !this.isTempted() && !this.isPanicking() && !this.isInWater() && !this.isInLove() && this.onGround() && !this.isPassenger() && !this.isLeashed();
    }
    
    public boolean canPlayDiggingSound() {
        return this.getState() == State.DIGGING || this.getState() == State.SEARCHING;
    }
    
    private BlockPos getHeadBlock() {
        final Vec3 headPosition = this.getHeadPosition();
        return BlockPos.containing(headPosition.x(), this.getY() + 0.20000000298023224, headPosition.z());
    }
    
    private Vec3 getHeadPosition() {
        return this.position().add(this.getForward().scale(2.25));
    }
    
    @Override
    public boolean supportQuadLeash() {
        return true;
    }
    
    @Override
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, -0.01, 0.63, 0.38, 1.15);
    }
    
    public State getState() {
        return super.entityData.get(Sniffer.DATA_STATE);
    }
    
    private Sniffer setState(final State state) {
        super.entityData.set(Sniffer.DATA_STATE, state);
        return this;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Sniffer.DATA_STATE.equals(key)) {
            final State state = this.getState();
            this.resetAnimations();
            switch (state.ordinal()) {
                case 1: {
                    this.feelingHappyAnimationState.startIfStopped(super.tickCount);
                    break;
                }
                case 2: {
                    this.scentingAnimationState.startIfStopped(super.tickCount);
                    break;
                }
                case 3: {
                    this.sniffingAnimationState.startIfStopped(super.tickCount);
                    break;
                }
                case 5: {
                    this.diggingAnimationState.startIfStopped(super.tickCount);
                    break;
                }
                case 6: {
                    this.risingAnimationState.startIfStopped(super.tickCount);
                    break;
                }
            }
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }
    
    private void resetAnimations() {
        this.diggingAnimationState.stop();
        this.sniffingAnimationState.stop();
        this.risingAnimationState.stop();
        this.feelingHappyAnimationState.stop();
        this.scentingAnimationState.stop();
    }
    
    public Sniffer transitionTo(final State state) {
        if (this.forceDig) {
            return this;
        }
        switch (state.ordinal()) {
            case 0: {
                this.setState(State.IDLING);
                break;
            }
            case 1: {
                this.playSound(SoundEvents.SNIFFER_HAPPY, 1.0f, 1.0f);
                this.setState(State.FEELING_HAPPY);
                break;
            }
            case 2: {
                this.setState(State.SCENTING).onScentingStart();
                break;
            }
            case 3: {
                this.playSound(SoundEvents.SNIFFER_SNIFFING, 1.0f, 1.0f);
                this.setState(State.SNIFFING);
                break;
            }
            case 4: {
                this.setState(State.SEARCHING);
                break;
            }
            case 5: {
                this.setState(State.DIGGING).onDiggingStart();
                break;
            }
            case 6: {
                this.playSound(SoundEvents.SNIFFER_DIGGING_STOP, 1.0f, 1.0f);
                this.setState(State.RISING);
                break;
            }
        }
        return this;
    }
    
    private Sniffer onScentingStart() {
        this.playSound(SoundEvents.SNIFFER_SCENTING, 1.0f, this.isBaby() ? 1.3f : 1.0f);
        return this;
    }
    
    private Sniffer onDiggingStart() {
        super.entityData.set(Sniffer.DATA_DROP_SEED_AT_TICK, super.tickCount + 120);
        this.level().broadcastEntityEvent(this, (byte)63);
        return this;
    }
    
    public Sniffer onDiggingComplete(final boolean storeExploredPosition) {
        if (storeExploredPosition) {
            this.storeExploredPosition(this.getOnPos());
        }
        return this;
    }
    
    public Optional<BlockPos> calculateDigPosition() {
        for (int i = 0; i < 5; ++i) {
            final Vec3 pos = LandRandomPos.getPos(this, 10 + 2 * i, 3);
            if (pos != null) {
                final BlockPos containingPos = BlockPos.containing(pos);
                if (this.level().getWorldBorder().isWithinBounds(containingPos)) {
                    final BlockPos belowPos = containingPos.below();
                    if (this.canDig(belowPos)) {
                        return Optional.of(belowPos);
                    }
                }
            }
        }
        return Optional.empty();
    }
    
    public boolean canDig() {
        return this.forceDig || (!this.isPanicking() && !this.isTempted() && !this.isBaby() && !this.isInWater() && this.onGround() && !this.isPassenger() && this.canDig(this.getHeadBlock().below()));
    }
    
    private boolean canDig(final BlockPos pos) {
        return (this.forceDig || this.level().getBlockState(pos).is(BlockTags.SNIFFER_DIGGABLE_BLOCK)) && this.getExploredPositions().noneMatch(globalPos -> GlobalPos.of(this.level().dimension(), pos).equals(globalPos)) && Optional.ofNullable(this.getNavigation().createPath(pos, 1)).map((Function<? super Path, ? extends Boolean>)Path::canReach).orElse(false);
    }
    
    private void dropSeed() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (super.entityData.get(Sniffer.DATA_DROP_SEED_AT_TICK) == super.tickCount) {
                final BlockPos headBlock = this.getHeadBlock();
                this.dropFromGiftLootTable(serverLevel, BuiltInLootTables.SNIFFER_DIGGING, (serverLevel1, itemStack) -> {
                    final ItemEntity itemEntity = new ItemEntity(this.level(), headBlock.getX(), headBlock.getY(), headBlock.getZ(), itemStack);
                    itemEntity.setDefaultPickUpDelay();
                    final EntityDropItemEvent event = new EntityDropItemEvent(this.getBukkitEntity(), (Item)itemEntity.getBukkitEntity());
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    else {
                        serverLevel1.addFreshEntity(itemEntity);
                        return;
                    }
                });
                this.playSound(SoundEvents.SNIFFER_DROP_SEED, 1.0f, 1.0f);
            }
        }
    }
    
    private Sniffer emitDiggingParticles(final AnimationState animationState) {
        if (this.forceDig) {
            return this;
        }
        final boolean flag = animationState.getTimeInMillis((float)super.tickCount) > 1700L && animationState.getTimeInMillis((float)super.tickCount) < 6000L;
        if (flag) {
            final BlockPos headBlock = this.getHeadBlock();
            final BlockState blockState = this.level().getBlockState(headBlock.below());
            if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                for (int i = 0; i < 30; ++i) {
                    final Vec3 vec3 = Vec3.atCenterOf(headBlock).add(0.0, -0.6499999761581421, 0.0);
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), vec3.x, vec3.y, vec3.z, 0.0, 0.0, 0.0);
                }
                if (super.tickCount % 10 == 0) {
                    this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), blockState.getSoundType().getHitSound(), this.getSoundSource(), 0.5f, 0.5f, false);
                }
            }
        }
        if (super.tickCount % 10 == 0) {
            this.level().gameEvent(GameEvent.ENTITY_ACTION, this.getHeadBlock(), GameEvent.Context.of(this));
        }
        return this;
    }
    
    public Sniffer storeExploredPosition(final BlockPos pos) {
        final List<GlobalPos> list = this.getExploredPositions().limit(20L).collect((Collector<? super GlobalPos, ?, List<GlobalPos>>)Collectors.toList());
        list.add(0, GlobalPos.of(this.level().dimension(), pos));
        this.getBrain().setMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, list);
        return this;
    }
    
    public Stream<GlobalPos> getExploredPositions() {
        return this.getBrain().getMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS).stream().flatMap((Function<? super List<GlobalPos>, ? extends Stream<? extends GlobalPos>>)Collection::stream);
    }
    
    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        final double speedModifier = super.moveControl.getSpeedModifier();
        if (speedModifier > 0.0) {
            final double d = this.getDeltaMovement().horizontalDistanceSqr();
            if (d < 0.01) {
                this.moveRelative(0.1f, new Vec3(0.0, 0.0, 1.0));
            }
        }
    }
    
    @Override
    public void spawnChildFromBreeding(final ServerLevel level, final Animal partner) {
        final EntityFertilizeEggEvent result = CraftEventFactory.callEntityFertilizeEggEvent(this, partner);
        if (result.isCancelled()) {
            return;
        }
        final ItemStack itemStack = new ItemStack(Items.SNIFFER_EGG);
        final ItemEntity itemEntity = new ItemEntity(level, this.position().x(), this.position().y(), this.position().z(), itemStack);
        itemEntity.setDefaultPickUpDelay();
        this.finalizeSpawnChildFromBreeding(level, partner, null, result.getExperience());
        if (this.spawnAtLocation(level, itemEntity) != null) {
            this.playSound(SoundEvents.SNIFFER_EGG_PLOP, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 0.5f);
        }
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        this.transitionTo(State.IDLING);
        super.die(damageSource);
    }
    
    @Override
    public void tick() {
        switch (this.getState().ordinal()) {
            case 4: {
                this.playSearchingSound();
                break;
            }
            case 5: {
                this.emitDiggingParticles(this.diggingAnimationState).dropSeed();
                break;
            }
        }
        super.tick();
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final boolean isFood = this.isFood(itemInHand);
        final InteractionResult interactionResult = super.mobInteract(player, hand);
        if (interactionResult.consumesAction() && isFood) {
            this.playEatingSound();
        }
        return interactionResult;
    }
    
    @Override
    protected void playEatingSound() {
        this.level().playSound(null, this, SoundEvents.SNIFFER_EAT, SoundSource.NEUTRAL, 1.0f, Mth.randomBetween(this.level().random, 0.8f, 1.2f));
    }
    
    private void playSearchingSound() {
        if (this.level().isClientSide() && super.tickCount % 20 == 0) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SNIFFER_SEARCHING, this.getSoundSource(), 1.0f, 1.0f, false);
        }
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.SNIFFER_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return Set.of(State.DIGGING, State.SEARCHING).contains(this.getState()) ? null : SoundEvents.SNIFFER_IDLE;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SNIFFER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SNIFFER_DEATH;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 50;
    }
    
    @Override
    public void setBaby(final boolean baby) {
        this.setAge(baby ? -48000 : 0);
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.SNIFFER.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    public boolean canMate(final Animal otherAnimal) {
        if (otherAnimal instanceof final Sniffer sniffer) {
            final Set<State> set = Set.of(State.IDLING, State.SCENTING, State.FEELING_HAPPY);
            return set.contains(this.getState()) && set.contains(sniffer.getState()) && super.canMate(otherAnimal);
        }
        return false;
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.SNIFFER_FOOD);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return SnifferAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Sniffer> getBrain() {
        return (Brain<Sniffer>)super.getBrain();
    }
    
    @Override
    protected Brain.Provider<Sniffer> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)SnifferAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Sniffer>>>)SnifferAi.SENSOR_TYPES);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        SnifferAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    public void forceDig(final boolean forceDig) {
        if (forceDig) {
            this.getBrain().setMemory(MemoryModuleType.SNIFFER_SNIFFING_TARGET, this.getHeadBlock().below());
            this.getBrain().setMemory(MemoryModuleType.SNIFFER_DIGGING, true);
            this.transitionTo(State.DIGGING);
        }
        this.forceDig = forceDig;
    }
    
    static {
        DIGGING_DIMENSIONS = EntityDimensions.scalable(EntityType.SNIFFER.getWidth(), EntityType.SNIFFER.getHeight() - 0.4f).withEyeHeight(0.81f);
        DATA_STATE = SynchedEntityData.defineId(Sniffer.class, EntityDataSerializers.SNIFFER_STATE);
        DATA_DROP_SEED_AT_TICK = SynchedEntityData.defineId(Sniffer.class, EntityDataSerializers.INT);
    }
    
    public enum State
    {
        IDLING(0), 
        FEELING_HAPPY(1), 
        SCENTING(2), 
        SNIFFING(3), 
        SEARCHING(4), 
        DIGGING(5), 
        RISING(6);
        
        public static final IntFunction<State> BY_ID;
        public static final StreamCodec<ByteBuf, State> STREAM_CODEC;
        private final int id;
        
        private State(final int id) {
            this.id = id;
        }
        
        public int id() {
            return this.id;
        }
        
        static {
            BY_ID = ByIdMap.continuous(State::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(State.BY_ID, State::id);
        }
    }
}
