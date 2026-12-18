// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.golem;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.LightningBolt;
import org.bukkit.event.entity.EntityDamageEvent;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import org.bukkit.event.player.PlayerShearEntityEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import java.util.List;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.AnimationState;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ContainerUser;

public class CopperGolem extends AbstractGolem implements ContainerUser, Shearable
{
    public static final long IGNORE_WEATHERING_TICK = -2L;
    public static final long UNSET_WEATHERING_TICK = -1L;
    private static final int WEATHERING_TICK_FROM = 504000;
    private static final int WEATHERING_TICK_TO = 552000;
    private static final int SPIN_ANIMATION_MIN_COOLDOWN = 200;
    private static final int SPIN_ANIMATION_MAX_COOLDOWN = 240;
    private static final float SPIN_SOUND_TIME_INTERVAL_OFFSET = 10.0f;
    private static final float TURN_TO_STATUE_CHANCE = 0.0058f;
    private static final int SPAWN_COOLDOWN_MIN = 60;
    private static final int SPAWN_COOLDOWN_MAX = 100;
    private static final EntityDataAccessor<WeatheringCopper.WeatherState> DATA_WEATHER_STATE;
    private static final EntityDataAccessor<CopperGolemState> COPPER_GOLEM_STATE;
    private BlockPos openedChestPos;
    private UUID lastLightningBoltUUID;
    public long nextWeatheringTick;
    private int idleAnimationStartTick;
    private final AnimationState idleAnimationState;
    private final AnimationState interactionGetItemAnimationState;
    private final AnimationState interactionGetNoItemAnimationState;
    private final AnimationState interactionDropItemAnimationState;
    private final AnimationState interactionDropNoItemAnimationState;
    public static final EquipmentSlot EQUIPMENT_SLOT_ANTENNA;
    
    public CopperGolem(final EntityType<? extends AbstractGolem> type, final Level level) {
        super(type, level);
        this.nextWeatheringTick = -1L;
        this.idleAnimationStartTick = 0;
        this.idleAnimationState = new AnimationState();
        this.interactionGetItemAnimationState = new AnimationState();
        this.interactionGetNoItemAnimationState = new AnimationState();
        this.interactionDropItemAnimationState = new AnimationState();
        this.interactionDropNoItemAnimationState = new AnimationState();
        this.getNavigation().setRequiredPathLength(48.0f);
        this.getNavigation().setCanOpenDoors(true);
        this.setPersistenceRequired();
        this.setState(CopperGolemState.IDLE);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0f);
        this.setPathfindingMalus(PathType.DANGER_OTHER, 16.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0f);
        this.getBrain().setMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, this.getRandom().nextInt(60, 100));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.20000000298023224).add(Attributes.STEP_HEIGHT, 1.0).add(Attributes.MAX_HEALTH, 12.0);
    }
    
    public CopperGolemState getState() {
        return super.entityData.get(CopperGolem.COPPER_GOLEM_STATE);
    }
    
    public void setState(final CopperGolemState state) {
        super.entityData.set(CopperGolem.COPPER_GOLEM_STATE, state);
    }
    
    public WeatheringCopper.WeatherState getWeatherState() {
        return super.entityData.get(CopperGolem.DATA_WEATHER_STATE);
    }
    
    public void setWeatherState(final WeatheringCopper.WeatherState weatherState) {
        super.entityData.set(CopperGolem.DATA_WEATHER_STATE, weatherState);
    }
    
    public void setOpenedChestPos(final BlockPos openedChestPos) {
        this.openedChestPos = openedChestPos;
    }
    
    public void clearOpenedChestPos() {
        this.openedChestPos = null;
    }
    
    public AnimationState getIdleAnimationState() {
        return this.idleAnimationState;
    }
    
    public AnimationState getInteractionGetItemAnimationState() {
        return this.interactionGetItemAnimationState;
    }
    
    public AnimationState getInteractionGetNoItemAnimationState() {
        return this.interactionGetNoItemAnimationState;
    }
    
    public AnimationState getInteractionDropItemAnimationState() {
        return this.interactionDropItemAnimationState;
    }
    
    public AnimationState getInteractionDropNoItemAnimationState() {
        return this.interactionDropNoItemAnimationState;
    }
    
    @Override
    protected Brain.Provider<CopperGolem> brainProvider() {
        return CopperGolemAi.brainProvider();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return CopperGolemAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<CopperGolem> getBrain() {
        return (Brain<CopperGolem>)super.getBrain();
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CopperGolem.DATA_WEATHER_STATE, WeatheringCopper.WeatherState.UNAFFECTED);
        builder.define(CopperGolem.COPPER_GOLEM_STATE, CopperGolemState.IDLE);
    }
    
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("next_weather_age", this.nextWeatheringTick);
        output.store("weather_state", WeatheringCopper.WeatherState.CODEC, this.getWeatherState());
    }
    
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.nextWeatheringTick = input.getLongOr("next_weather_age", -1L);
        this.setWeatherState(input.read("weather_state", WeatheringCopper.WeatherState.CODEC).orElse(WeatheringCopper.WeatherState.UNAFFECTED));
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        CopperGolemAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (!this.isNoAi()) {
                this.setupAnimationStates();
            }
        }
        else {
            this.updateWeathering((ServerLevel)this.level(), this.level().getRandom(), this.level().getGameTime());
        }
    }
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.isEmpty()) {
            final ItemStack mainHandItem = this.getMainHandItem();
            if (!mainHandItem.isEmpty()) {
                BehaviorUtils.throwItem(this, mainHandItem, player.position());
                this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                return InteractionResult.SUCCESS;
            }
        }
        final Level level = this.level();
        if (itemInHand.is(Items.SHEARS) && this.readyForShearing()) {
            if (level instanceof final ServerLevel serverLevel) {
                List<ItemStack> drops = this.generateDefaultDrops(serverLevel, itemInHand);
                final PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemInHand, hand, drops);
                if (event != null) {
                    if (event.isCancelled()) {
                        return InteractionResult.PASS;
                    }
                    drops = CraftItemStack.asNMSCopy(event.getDrops());
                }
                this.shear(serverLevel, SoundSource.PLAYERS, itemInHand, drops);
                this.gameEvent(GameEvent.SHEAR, player);
                itemInHand.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }
        if (itemInHand.is(Items.HONEYCOMB) && this.nextWeatheringTick != -2L) {
            level.levelEvent(this, 3003, this.blockPosition(), 0);
            this.nextWeatheringTick = -2L;
            this.usePlayerItem(player, hand, itemInHand);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (itemInHand.is(ItemTags.AXES) && this.nextWeatheringTick == -2L) {
            level.playSound(null, this, SoundEvents.AXE_SCRAPE, this.getSoundSource(), 1.0f, 1.0f);
            level.levelEvent(this, 3004, this.blockPosition(), 0);
            this.nextWeatheringTick = -1L;
            itemInHand.hurtAndBreak(1, player, hand.asEquipmentSlot());
            return InteractionResult.SUCCESS_SERVER;
        }
        if (itemInHand.is(ItemTags.AXES)) {
            final WeatheringCopper.WeatherState weatherState = this.getWeatherState();
            if (weatherState != WeatheringCopper.WeatherState.UNAFFECTED) {
                level.playSound(null, this, SoundEvents.AXE_SCRAPE, this.getSoundSource(), 1.0f, 1.0f);
                level.levelEvent(this, 3005, this.blockPosition(), 0);
                this.nextWeatheringTick = -1L;
                super.entityData.set(CopperGolem.DATA_WEATHER_STATE, weatherState.previous(), true);
                itemInHand.hurtAndBreak(1, player, hand.asEquipmentSlot());
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return super.mobInteract(player, hand);
    }
    
    private void updateWeathering(final ServerLevel level, final RandomSource random, final long gameTime) {
        if (this.nextWeatheringTick != -2L) {
            if (this.nextWeatheringTick == -1L) {
                this.nextWeatheringTick = gameTime + random.nextIntBetweenInclusive(504000, 552000);
            }
            else {
                final WeatheringCopper.WeatherState weatherState = super.entityData.get(CopperGolem.DATA_WEATHER_STATE);
                final boolean flag = weatherState.equals(WeatheringCopper.WeatherState.OXIDIZED);
                if (gameTime >= this.nextWeatheringTick && !flag) {
                    final WeatheringCopper.WeatherState weatherState2 = weatherState.next();
                    final boolean flag2 = weatherState2.equals(WeatheringCopper.WeatherState.OXIDIZED);
                    this.setWeatherState(weatherState2);
                    this.nextWeatheringTick = (flag2 ? 0L : (this.nextWeatheringTick + random.nextIntBetweenInclusive(504000, 552000)));
                }
                if (flag && this.canTurnToStatue(level)) {
                    this.turnToStatue(level);
                }
            }
        }
    }
    
    private boolean canTurnToStatue(final Level level) {
        return level.getBlockState(this.blockPosition()).isAir() && level.random.nextFloat() <= 0.0058f;
    }
    
    private void turnToStatue(final ServerLevel level) {
        final BlockPos blockPos = this.blockPosition();
        final BlockState newState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.OXIDIZED_COPPER_GOLEM_STATUE.defaultBlockState()).setValue(CopperGolemStatueBlock.POSE, CopperGolemStatueBlock.Pose.values()[super.random.nextInt(0, CopperGolemStatueBlock.Pose.values().length)])).setValue(CopperGolemStatueBlock.FACING, Direction.fromYRot(this.getYRot()));
        if (!CraftEventFactory.callEntityChangeBlockEvent(this, blockPos, newState)) {
            return;
        }
        level.setBlock(blockPos, newState, 3);
        final BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof final CopperGolemStatueBlockEntity copperGolemStatueBlockEntity) {
            copperGolemStatueBlockEntity.createStatue(this);
            this.dropPreservedEquipment(level);
            this.discard(null);
            this.playSound(SoundEvents.COPPER_GOLEM_BECOME_STATUE);
            if (this.isLeashed()) {
                if (level.getGameRules().get(GameRules.ENTITY_DROPS)) {
                    this.dropLeash();
                }
                else {
                    this.removeLeash();
                }
            }
        }
    }
    
    private void setupAnimationStates() {
        switch (this.getState()) {
            case IDLE: {
                this.interactionGetNoItemAnimationState.stop();
                this.interactionGetItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                if (this.idleAnimationStartTick == super.tickCount) {
                    this.idleAnimationState.start(super.tickCount);
                }
                else if (this.idleAnimationStartTick == 0) {
                    this.idleAnimationStartTick = super.tickCount + super.random.nextInt(200, 240);
                }
                if (super.tickCount == this.idleAnimationStartTick + 10.0f) {
                    this.playHeadSpinSound();
                    this.idleAnimationStartTick = 0;
                    break;
                }
                break;
            }
            case GETTING_ITEM: {
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                this.interactionGetItemAnimationState.startIfStopped(super.tickCount);
                break;
            }
            case GETTING_NO_ITEM: {
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionGetNoItemAnimationState.startIfStopped(super.tickCount);
                break;
            }
            case DROPPING_ITEM: {
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetItemAnimationState.stop();
                this.interactionGetNoItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.startIfStopped(super.tickCount);
                break;
            }
            case DROPPING_NO_ITEM: {
                this.idleAnimationState.stop();
                this.idleAnimationStartTick = 0;
                this.interactionGetItemAnimationState.stop();
                this.interactionGetNoItemAnimationState.stop();
                this.interactionDropItemAnimationState.stop();
                this.interactionDropNoItemAnimationState.startIfStopped(super.tickCount);
                break;
            }
        }
    }
    
    public void spawn(final WeatheringCopper.WeatherState weatherState) {
        this.setWeatherState(weatherState);
        this.playSpawnSound();
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.playSpawnSound();
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public void playSpawnSound() {
        this.playSound(SoundEvents.COPPER_GOLEM_SPAWN);
    }
    
    private void playHeadSpinSound() {
        if (!this.isSilent()) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), this.getSpinHeadSound(), this.getSoundSource(), 1.0f, 1.0f, false);
        }
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return CopperGolemOxidationLevels.getOxidationLevel(this.getWeatherState()).hurtSound();
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return CopperGolemOxidationLevels.getOxidationLevel(this.getWeatherState()).deathSound();
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(CopperGolemOxidationLevels.getOxidationLevel(this.getWeatherState()).stepSound(), 1.0f, 1.0f);
    }
    
    private SoundEvent getSpinHeadSound() {
        return CopperGolemOxidationLevels.getOxidationLevel(this.getWeatherState()).spinHeadSound();
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, 0.75f * this.getEyeHeight(), 0.0);
    }
    
    @Override
    public boolean hasContainerOpen(final ContainerOpenersCounter openersCounter, final BlockPos pos) {
        if (this.openedChestPos == null) {
            return false;
        }
        final BlockState blockState = this.level().getBlockState(this.openedChestPos);
        return this.openedChestPos.equals(pos) || (blockState.getBlock() instanceof ChestBlock && blockState.getValue(ChestBlock.TYPE) != ChestType.SINGLE && ChestBlock.getConnectedBlockPos(this.openedChestPos, blockState).equals(pos));
    }
    
    @Override
    public double getContainerInteractionRange() {
        return 3.0;
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears, final List<ItemStack> drops) {
        level.playSound(null, this, SoundEvents.COPPER_GOLEM_SHEAR, source, 1.0f, 1.0f);
        this.setItemSlot(CopperGolem.EQUIPMENT_SLOT_ANTENNA, ItemStack.EMPTY);
        for (final ItemStack drop : drops) {
            super.forceDrops = true;
            this.spawnAtLocation(level, drop, 1.5f);
            super.forceDrops = false;
        }
    }
    
    @Override
    public void shear(final ServerLevel level, final SoundSource source, final ItemStack shears) {
        this.shear(level, source, shears, this.generateDefaultDrops(level, shears));
    }
    
    @Override
    public List<ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
        if (!this.readyForShearing()) {
            return Collections.emptyList();
        }
        final List<ItemStack> drops = new ObjectArrayList<ItemStack>(1);
        drops.add(this.getItemBySlot(CopperGolem.EQUIPMENT_SLOT_ANTENNA).copy());
        return drops;
    }
    
    @Override
    public boolean readyForShearing() {
        return this.isAlive() && this.getItemBySlot(CopperGolem.EQUIPMENT_SLOT_ANTENNA).is(ItemTags.SHEARABLE_FROM_COPPER_GOLEM);
    }
    
    @Override
    protected void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        this.dropPreservedEquipment(level);
    }
    
    @Override
    protected boolean actuallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount, final EntityDamageEvent event) {
        final boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
        if (!damageResult) {
            return false;
        }
        this.setState(CopperGolemState.IDLE);
        return true;
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        super.thunderHit(level, lightning);
        final UUID uuid = lightning.getUUID();
        if (!uuid.equals(this.lastLightningBoltUUID)) {
            this.lastLightningBoltUUID = uuid;
            final WeatheringCopper.WeatherState weatherState = this.getWeatherState();
            if (weatherState != WeatheringCopper.WeatherState.UNAFFECTED) {
                this.nextWeatheringTick = -1L;
                super.entityData.set(CopperGolem.DATA_WEATHER_STATE, weatherState.previous(), true);
            }
        }
    }
    
    static {
        DATA_WEATHER_STATE = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.WEATHERING_COPPER_STATE);
        COPPER_GOLEM_STATE = SynchedEntityData.defineId(CopperGolem.class, EntityDataSerializers.COPPER_GOLEM_STATE);
        EQUIPMENT_SLOT_ANTENNA = EquipmentSlot.SADDLE;
    }
}
