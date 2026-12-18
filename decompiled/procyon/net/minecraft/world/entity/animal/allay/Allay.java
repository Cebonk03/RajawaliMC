// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.allay;

import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Position;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Objects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.Iterator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.PathfinderMob;

public class Allay extends PathfinderMob implements InventoryCarrier, VibrationSystem
{
    private static final Vec3i ITEM_PICKUP_REACH;
    private static final int LIFTING_ITEM_ANIMATION_DURATION = 5;
    private static final float DANCING_LOOP_DURATION = 55.0f;
    private static final float SPINNING_ANIMATION_DURATION = 15.0f;
    private static final int DEFAULT_DUPLICATION_COOLDOWN = 0;
    private static final int DUPLICATION_COOLDOWN_TICKS = 6000;
    private static final int NUM_OF_DUPLICATION_HEARTS = 3;
    public static final int MAX_NOTEBLOCK_DISTANCE = 1024;
    public static final EntityDataAccessor<Boolean> DATA_DANCING;
    public static final EntityDataAccessor<Boolean> DATA_CAN_DUPLICATE;
    protected static final ImmutableList<SensorType<? extends Sensor<? super Allay>>> SENSOR_TYPES;
    protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    public static final ImmutableList<Float> THROW_SOUND_PITCHES;
    private final DynamicGameEventListener<Listener> dynamicVibrationListener;
    private Data vibrationData;
    private final User vibrationUser;
    private final DynamicGameEventListener<JukeboxListener> dynamicJukeboxListener;
    private final SimpleContainer inventory;
    public BlockPos jukeboxPos;
    public long duplicationCooldown;
    private float holdingItemAnimationTicks;
    private float holdingItemAnimationTicks0;
    private float dancingAnimationTicks;
    private float spinningAnimationTicks;
    private float spinningAnimationTicks0;
    public boolean forceDancing;
    
    public Allay(final EntityType<? extends Allay> type, final Level level) {
        super(type, level);
        this.inventory = new SimpleContainer(1);
        this.duplicationCooldown = 0L;
        this.forceDancing = false;
        super.moveControl = new FlyingMoveControl(this, 20, true);
        this.setCanPickUpLoot(this.canPickUpLoot());
        this.vibrationUser = new VibrationUser();
        this.vibrationData = new Data();
        this.dynamicVibrationListener = new DynamicGameEventListener<Listener>(new Listener(this));
        this.dynamicJukeboxListener = new DynamicGameEventListener<JukeboxListener>(new JukeboxListener(this.vibrationUser.getPositionSource(), GameEvent.JUKEBOX_PLAY.value().notificationRadius()));
    }
    
    public void setCanDuplicate(final boolean canDuplicate) {
        super.entityData.set(Allay.DATA_CAN_DUPLICATE, canDuplicate);
    }
    
    @Override
    protected Brain.Provider<Allay> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Allay.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Allay>>>)Allay.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return AllayAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Allay> getBrain() {
        return (Brain<Allay>)super.getBrain();
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.FLYING_SPEED, 0.10000000149011612).add(Attributes.MOVEMENT_SPEED, 0.10000000149011612).add(Attributes.ATTACK_DAMAGE, 2.0);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        final FlyingPathNavigation flyingPathNavigation = new FlyingPathNavigation(this, level);
        flyingPathNavigation.setCanOpenDoors(false);
        flyingPathNavigation.setCanFloat(true);
        flyingPathNavigation.setRequiredPathLength(48.0f);
        return flyingPathNavigation;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Allay.DATA_DANCING, false);
        builder.define(Allay.DATA_CAN_DUPLICATE, true);
    }
    
    @Override
    public void travel(final Vec3 travelVector) {
        this.travelFlying(travelVector, this.getSpeed());
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return !this.isLikedPlayer(damageSource.getEntity()) && super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    protected boolean considersEntityAsAlly(final Entity entity) {
        return this.isLikedPlayer(entity) || super.considersEntityAsAlly(entity);
    }
    
    private boolean isLikedPlayer(final Entity entity) {
        if (entity instanceof final Player player) {
            final Optional<UUID> memory = this.getBrain().getMemory(MemoryModuleType.LIKED_PLAYER);
            return memory.isPresent() && player.getUUID().equals(memory.get());
        }
        return false;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.hasItemInSlot(EquipmentSlot.MAINHAND) ? SoundEvents.ALLAY_AMBIENT_WITH_ITEM : SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ALLAY_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }
    
    @Override
    public float getSoundVolume() {
        return 0.4f;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        AllayAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.isAlive() && super.tickCount % 10 == 0) {
            this.heal(1.0f, EntityRegainHealthEvent.RegainReason.REGEN);
        }
        if (this.isDancing() && this.shouldStopDancing() && super.tickCount % 20 == 0) {
            this.setDancing(false);
            this.jukeboxPos = null;
        }
        this.updateDuplicationCooldown();
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.holdingItemAnimationTicks0 = this.holdingItemAnimationTicks;
            if (this.hasItemInHand()) {
                this.holdingItemAnimationTicks = Mth.clamp(this.holdingItemAnimationTicks + 1.0f, 0.0f, 5.0f);
            }
            else {
                this.holdingItemAnimationTicks = Mth.clamp(this.holdingItemAnimationTicks - 1.0f, 0.0f, 5.0f);
            }
            if (this.isDancing()) {
                ++this.dancingAnimationTicks;
                this.spinningAnimationTicks0 = this.spinningAnimationTicks;
                if (this.isSpinning()) {
                    ++this.spinningAnimationTicks;
                }
                else {
                    --this.spinningAnimationTicks;
                }
                this.spinningAnimationTicks = Mth.clamp(this.spinningAnimationTicks, 0.0f, 15.0f);
            }
            else {
                this.dancingAnimationTicks = 0.0f;
                this.spinningAnimationTicks = 0.0f;
                this.spinningAnimationTicks0 = 0.0f;
            }
        }
        else {
            Ticker.tick(this.level(), this.vibrationData, this.vibrationUser);
            if (this.isPanicking()) {
                this.setDancing(false);
            }
        }
    }
    
    @Override
    public boolean canPickUpLoot() {
        return !this.isOnPickupCooldown() && this.hasItemInHand();
    }
    
    public boolean hasItemInHand() {
        return !this.getItemInHand(InteractionHand.MAIN_HAND).isEmpty();
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return false;
    }
    
    private boolean isOnPickupCooldown() {
        return this.getBrain().checkMemory(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, MemoryStatus.VALUE_PRESENT);
    }
    
    @Override
    protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final ItemStack itemInHand2 = this.getItemInHand(InteractionHand.MAIN_HAND);
        if (this.isDancing() && itemInHand.is(ItemTags.DUPLICATES_ALLAYS) && this.canDuplicate()) {
            final Allay allay = this.duplicateAllay();
            if (allay == null) {
                return InteractionResult.SUCCESS;
            }
            this.level().broadcastEntityEvent(this, (byte)18);
            this.level().playSound(player, this, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 2.0f, 1.0f);
            this.removeInteractionItem(player, itemInHand);
            return InteractionResult.SUCCESS;
        }
        else {
            if (itemInHand2.isEmpty() && !itemInHand.isEmpty()) {
                final ItemStack itemStack = itemInHand.copyWithCount(1);
                this.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
                this.removeInteractionItem(player, itemInHand);
                this.level().playSound(player, this, SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 2.0f, 1.0f);
                this.getBrain().setMemory(MemoryModuleType.LIKED_PLAYER, player.getUUID());
                return InteractionResult.SUCCESS;
            }
            if (!itemInHand2.isEmpty() && hand == InteractionHand.MAIN_HAND && itemInHand.isEmpty()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                this.level().playSound(player, this, SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.NEUTRAL, 2.0f, 1.0f);
                this.swing(InteractionHand.MAIN_HAND);
                for (final ItemStack itemStack2 : this.getInventory().removeAllItems()) {
                    BehaviorUtils.throwItem(this, itemStack2, this.position());
                }
                this.getBrain().eraseMemory(MemoryModuleType.LIKED_PLAYER);
                player.addItem(itemInHand2);
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }
    }
    
    public void setJukeboxPlaying(final BlockPos jukeboxPos, final boolean jukeboxPlaying) {
        if (jukeboxPlaying) {
            if (!this.isDancing()) {
                this.jukeboxPos = jukeboxPos;
                this.setDancing(true);
            }
        }
        else if (jukeboxPos.equals(this.jukeboxPos) || this.jukeboxPos == null) {
            this.jukeboxPos = null;
            this.setDancing(false);
        }
    }
    
    @Override
    public SimpleContainer getInventory() {
        return this.inventory;
    }
    
    @Override
    protected Vec3i getPickupReach() {
        return Allay.ITEM_PICKUP_REACH;
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        final ItemStack itemInHand = this.getItemInHand(InteractionHand.MAIN_HAND);
        return !itemInHand.isEmpty() && level.getGameRules().get(GameRules.MOB_GRIEFING) && this.inventory.canAddItem(stack) && this.allayConsidersItemEqual(itemInHand, stack);
    }
    
    private boolean allayConsidersItemEqual(final ItemStack first, final ItemStack second) {
        return ItemStack.isSameItem(first, second) && !this.hasNonMatchingPotion(first, second);
    }
    
    private boolean hasNonMatchingPotion(final ItemStack first, final ItemStack second) {
        final PotionContents potionContents = first.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
        final PotionContents potionContents2 = second.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
        return !Objects.equals(potionContents, potionContents2);
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        InventoryCarrier.pickUpItem(level, this, this, entity);
    }
    
    public boolean isFlapping() {
        return !this.onGround();
    }
    
    @Override
    public void updateDynamicGameEventListener(final BiConsumer<DynamicGameEventListener<?>, ServerLevel> listenerConsumer) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            listenerConsumer.accept(this.dynamicVibrationListener, serverLevel);
            listenerConsumer.accept(this.dynamicJukeboxListener, serverLevel);
        }
    }
    
    public boolean isDancing() {
        return super.entityData.get(Allay.DATA_DANCING);
    }
    
    public void setDancing(final boolean dancing) {
        if (!this.level().isClientSide() && this.isEffectiveAi() && (!dancing || !this.isPanicking())) {
            super.entityData.set(Allay.DATA_DANCING, dancing);
        }
    }
    
    private boolean shouldStopDancing() {
        return !this.forceDancing && (this.jukeboxPos == null || !this.jukeboxPos.closerToCenterThan(this.position(), GameEvent.JUKEBOX_PLAY.value().notificationRadius()) || !this.level().getBlockState(this.jukeboxPos).is(Blocks.JUKEBOX));
    }
    
    public float getHoldingItemAnimationProgress(final float partialTick) {
        return Mth.lerp(partialTick, this.holdingItemAnimationTicks0, this.holdingItemAnimationTicks) / 5.0f;
    }
    
    public boolean isSpinning() {
        final float f = this.dancingAnimationTicks % 55.0f;
        return f < 15.0f;
    }
    
    public float getSpinningProgress(final float partialTick) {
        return Mth.lerp(partialTick, this.spinningAnimationTicks0, this.spinningAnimationTicks) / 15.0f;
    }
    
    @Override
    public boolean equipmentHasChanged(final ItemStack oldItem, final ItemStack newItem) {
        return !this.allayConsidersItemEqual(oldItem, newItem);
    }
    
    @Override
    protected void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        this.inventory.removeAllItems().forEach(stack -> this.spawnAtLocation(level, stack));
        final ItemStack itemBySlot = this.getItemBySlot(EquipmentSlot.MAINHAND);
        if (!itemBySlot.isEmpty() && !EnchantmentHelper.has(itemBySlot, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
            this.spawnAtLocation(level, itemBySlot);
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return false;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.writeInventoryToTag(output);
        output.store("listener", Data.CODEC, this.vibrationData);
        output.putLong("DuplicationCooldown", this.duplicationCooldown);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.readInventoryFromTag(input);
        this.vibrationData = input.read("listener", Data.CODEC).orElseGet(Data::new);
        this.setDuplicationCooldown(input.getLongOr("DuplicationCooldown", 0L));
    }
    
    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return false;
    }
    
    private void updateDuplicationCooldown() {
        if (!this.level().isClientSide() && this.duplicationCooldown > 0L) {
            this.setDuplicationCooldown(this.duplicationCooldown - 1L);
        }
    }
    
    private void setDuplicationCooldown(final long duplicationCooldown) {
        this.duplicationCooldown = duplicationCooldown;
        super.entityData.set(Allay.DATA_CAN_DUPLICATE, duplicationCooldown == 0L);
    }
    
    public Allay duplicateAllay() {
        final Allay allay = EntityType.ALLAY.create(this.level(), EntitySpawnReason.BREEDING);
        if (allay != null) {
            allay.snapTo(this.position());
            allay.setPersistenceRequired();
            allay.resetDuplicationCooldown();
            this.resetDuplicationCooldown();
            this.level().addFreshEntity(allay, CreatureSpawnEvent.SpawnReason.DUPLICATION);
        }
        return allay;
    }
    
    public void resetDuplicationCooldown() {
        this.setDuplicationCooldown(6000L);
    }
    
    public boolean canDuplicate() {
        return super.entityData.get(Allay.DATA_CAN_DUPLICATE);
    }
    
    private void removeInteractionItem(final Player player, final ItemStack stack) {
        stack.consume(1, player);
    }
    
    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, this.getEyeHeight() * 0.6, this.getBbWidth() * 0.1);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 18) {
            for (int i = 0; i < 3; ++i) {
                this.spawnHeartParticle();
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    private void spawnHeartParticle() {
        final double d = super.random.nextGaussian() * 0.02;
        final double d2 = super.random.nextGaussian() * 0.02;
        final double d3 = super.random.nextGaussian() * 0.02;
        this.level().addParticle(ParticleTypes.HEART, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d, d2, d3);
    }
    
    @Override
    public Data getVibrationData() {
        return this.vibrationData;
    }
    
    @Override
    public User getVibrationUser() {
        return this.vibrationUser;
    }
    
    static {
        ITEM_PICKUP_REACH = new Vec3i(1, 1, 1);
        DATA_DANCING = SynchedEntityData.defineId(Allay.class, EntityDataSerializers.BOOLEAN);
        DATA_CAN_DUPLICATE = SynchedEntityData.defineId(Allay.class, EntityDataSerializers.BOOLEAN);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ITEMS);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.PATH, (MemoryModuleType<Path>)MemoryModuleType.LOOK_TARGET, (MemoryModuleType<Path>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<Path>)MemoryModuleType.WALK_TARGET, (MemoryModuleType<Path>)MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, (MemoryModuleType<Path>)MemoryModuleType.HURT_BY, (MemoryModuleType<Path>)MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, (MemoryModuleType<Path>)MemoryModuleType.LIKED_PLAYER, (MemoryModuleType<Path>)MemoryModuleType.LIKED_NOTEBLOCK_POSITION, (MemoryModuleType<Path>)MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS, (MemoryModuleType<Path>)MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, (MemoryModuleType<Path>)MemoryModuleType.IS_PANICKING, (MemoryModuleType<Path>[])new MemoryModuleType[0]);
        THROW_SOUND_PITCHES = ImmutableList.of(0.5625f, 0.625f, 0.75f, 0.9375f, 1.0f, 1.0f, 1.125f, 1.25f, 1.5f, 1.875f, 2.0f, 2.25f, 2.5f, 3.0f, 3.75f, 4.0f);
    }
    
    class JukeboxListener implements GameEventListener
    {
        private final PositionSource listenerSource;
        private final int listenerRadius;
        
        public JukeboxListener(final PositionSource listenerSource, final int listenerRadius) {
            this.listenerSource = listenerSource;
            this.listenerRadius = listenerRadius;
        }
        
        @Override
        public PositionSource getListenerSource() {
            return this.listenerSource;
        }
        
        @Override
        public int getListenerRadius() {
            return this.listenerRadius;
        }
        
        @Override
        public boolean handleGameEvent(final ServerLevel level, final Holder<GameEvent> gameEvent, final GameEvent.Context context, final Vec3 pos) {
            if (gameEvent.is(GameEvent.JUKEBOX_PLAY)) {
                Allay.this.setJukeboxPlaying(BlockPos.containing(pos), true);
                return true;
            }
            if (gameEvent.is(GameEvent.JUKEBOX_STOP_PLAY)) {
                Allay.this.setJukeboxPlaying(BlockPos.containing(pos), false);
                return true;
            }
            return false;
        }
    }
    
    class VibrationUser implements User
    {
        private static final int VIBRATION_EVENT_LISTENER_RANGE = 16;
        private final PositionSource positionSource;
        
        VibrationUser() {
            this.positionSource = new EntityPositionSource(Allay.this, Allay.this.getEyeHeight());
        }
        
        @Override
        public int getListenerRadius() {
            return 16;
        }
        
        @Override
        public PositionSource getPositionSource() {
            return this.positionSource;
        }
        
        @Override
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            if (Allay.this.isNoAi()) {
                return false;
            }
            final Optional<GlobalPos> memory = Allay.this.getBrain().getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
            if (memory.isEmpty()) {
                return true;
            }
            final GlobalPos globalPos = memory.get();
            return globalPos.isCloseEnough(level.dimension(), Allay.this.blockPosition(), 1024) && globalPos.pos().equals(pos);
        }
        
        @Override
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final Entity entity, final Entity playerEntity, final float distance) {
            if (gameEvent.is(GameEvent.NOTE_BLOCK_PLAY)) {
                AllayAi.hearNoteblock(Allay.this, new BlockPos(pos));
            }
        }
        
        @Override
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.ALLAY_CAN_LISTEN;
        }
    }
}
