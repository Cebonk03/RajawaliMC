// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.armadillo;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.TimeUtil;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public class Armadillo extends Animal
{
    public static final float BABY_SCALE = 0.6f;
    public static final float MAX_HEAD_ROTATION_EXTENT = 32.5f;
    public static final int SCARE_CHECK_INTERVAL = 80;
    private static final double SCARE_DISTANCE_HORIZONTAL = 7.0;
    private static final double SCARE_DISTANCE_VERTICAL = 2.0;
    public static final EntityDataAccessor<ArmadilloState> ARMADILLO_STATE;
    private long inStateTicks;
    public final AnimationState rollOutAnimationState;
    public final AnimationState rollUpAnimationState;
    public final AnimationState peekAnimationState;
    private int scuteTime;
    private boolean peekReceivedClient;
    
    public Armadillo(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.inStateTicks = 0L;
        this.rollOutAnimationState = new AnimationState();
        this.rollUpAnimationState = new AnimationState();
        this.peekAnimationState = new AnimationState();
        this.peekReceivedClient = false;
        this.getNavigation().setCanFloat(true);
        this.scuteTime = this.pickNextScuteDropTime();
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.ARMADILLO.create(level, EntitySpawnReason.BREEDING);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.14);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Armadillo.ARMADILLO_STATE, ArmadilloState.IDLE);
    }
    
    public boolean isScared() {
        return super.entityData.get(Armadillo.ARMADILLO_STATE) != ArmadilloState.IDLE;
    }
    
    public boolean shouldHideInShell() {
        return this.getState().shouldHideInShell(this.inStateTicks);
    }
    
    public boolean shouldSwitchToScaredState() {
        return this.getState() == ArmadilloState.ROLLING && this.inStateTicks > ArmadilloState.ROLLING.animationDuration();
    }
    
    public ArmadilloState getState() {
        return super.entityData.get(Armadillo.ARMADILLO_STATE);
    }
    
    public void switchToState(final ArmadilloState state) {
        super.entityData.set(Armadillo.ARMADILLO_STATE, state);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Armadillo.ARMADILLO_STATE.equals(key)) {
            this.inStateTicks = 0L;
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    protected Brain.Provider<Armadillo> brainProvider() {
        return ArmadilloAi.brainProvider();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return ArmadilloAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        super.brain.tick(level, (Object)this);
        ArmadilloAi.updateActivity(this);
        if (this.isAlive() && --this.scuteTime <= 0 && this.shouldDropLoot(level)) {
            super.forceDrops = true;
            if (this.dropFromGiftLootTable(level, BuiltInLootTables.ARMADILLO_SHED, this::spawnAtLocation)) {
                this.playSound(SoundEvents.ARMADILLO_SCUTE_DROP, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
                this.gameEvent(GameEvent.ENTITY_PLACE);
            }
            super.forceDrops = false;
            this.scuteTime = this.pickNextScuteDropTime();
        }
        super.customServerAiStep(level);
    }
    
    private int pickNextScuteDropTime() {
        return super.random.nextInt(20 * TimeUtil.SECONDS_PER_MINUTE * 5) + 20 * TimeUtil.SECONDS_PER_MINUTE * 5;
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
        }
        if (this.isScared()) {
            this.clampHeadRotationToBody();
        }
        ++this.inStateTicks;
    }
    
    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.6f : 1.0f;
    }
    
    private void setupAnimationStates() {
        switch (this.getState().ordinal()) {
            case 0: {
                this.rollOutAnimationState.stop();
                this.rollUpAnimationState.stop();
                this.peekAnimationState.stop();
                break;
            }
            case 1: {
                this.rollOutAnimationState.stop();
                this.rollUpAnimationState.startIfStopped(super.tickCount);
                this.peekAnimationState.stop();
                break;
            }
            case 2: {
                this.rollOutAnimationState.stop();
                this.rollUpAnimationState.stop();
                if (this.peekReceivedClient) {
                    this.peekAnimationState.stop();
                    this.peekReceivedClient = false;
                }
                if (this.inStateTicks == 0L) {
                    this.peekAnimationState.start(super.tickCount);
                    this.peekAnimationState.fastForward(ArmadilloState.SCARED.animationDuration(), 1.0f);
                    break;
                }
                this.peekAnimationState.startIfStopped(super.tickCount);
                break;
            }
            case 3: {
                this.rollOutAnimationState.startIfStopped(super.tickCount);
                this.rollUpAnimationState.stop();
                this.peekAnimationState.stop();
                break;
            }
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 64 && this.level().isClientSide()) {
            this.peekReceivedClient = true;
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ARMADILLO_PEEK, this.getSoundSource(), 1.0f, 1.0f, false);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return stack.is(ItemTags.ARMADILLO_FOOD);
    }
    
    public static boolean checkArmadilloSpawnRules(final EntityType<Armadillo> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.ARMADILLO_SPAWNABLE_ON) && Animal.isBrightEnoughToSpawn(level, pos);
    }
    
    public boolean isScaredBy(final LivingEntity entity) {
        if (this.getBoundingBox().inflate(7.0, 2.0, 7.0).intersects(entity.getBoundingBox())) {
            if (!entity.getType().is(EntityTypeTags.UNDEAD) && this.getLastHurtByMob() != entity) {
                if (!(entity instanceof Player)) {
                    return false;
                }
                final Player player = (Player)entity;
                if (player.isSpectator() || (!player.isSprinting() && !player.isPassenger())) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("state", ArmadilloState.CODEC, this.getState());
        output.putInt("scute_time", this.scuteTime);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.switchToState(input.read("state", ArmadilloState.CODEC).orElse(ArmadilloState.IDLE));
        input.getInt("scute_time").ifPresent(integer -> this.scuteTime = integer);
    }
    
    public void rollUp() {
        if (!this.isScared()) {
            this.stopInPlace();
            this.resetLove();
            this.gameEvent(GameEvent.ENTITY_ACTION);
            this.makeSound(SoundEvents.ARMADILLO_ROLL);
            this.switchToState(ArmadilloState.ROLLING);
        }
    }
    
    public void rollOut() {
        if (this.isScared()) {
            this.gameEvent(GameEvent.ENTITY_ACTION);
            this.makeSound(SoundEvents.ARMADILLO_UNROLL_FINISH);
            this.switchToState(ArmadilloState.IDLE);
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, float amount) {
        if (this.isScared()) {
            amount = (amount - 1.0f) / 2.0f;
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public boolean actuallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount, final EntityDamageEvent event) {
        final boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
        if (!damageResult) {
            return false;
        }
        if (!this.isNoAi() && !this.isDeadOrDying()) {
            if (damageSource.getEntity() instanceof LivingEntity) {
                this.getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 80L);
                if (this.canStayRolledUp()) {
                    this.rollUp();
                }
            }
            else if (damageSource.is(DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES)) {
                this.rollOut();
            }
        }
        return true;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.BRUSH) && this.brushOffScute(player, itemInHand)) {
            itemInHand.hurtAndBreak(16, player, hand.asEquipmentSlot());
            return InteractionResult.SUCCESS;
        }
        return this.isScared() ? InteractionResult.FAIL : super.mobInteract(player, hand);
    }
    
    public boolean brushOffScute(final Entity entity, final ItemStack stack) {
        if (this.isBaby()) {
            return false;
        }
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            super.forceDrops = true;
            this.dropFromEntityInteractLootTable(serverLevel, BuiltInLootTables.ARMADILLO_BRUSH, entity, stack, this::spawnAtLocation);
            super.forceDrops = false;
            this.playSound(SoundEvents.ARMADILLO_BRUSH);
            this.gameEvent(GameEvent.ENTITY_INTERACT);
        }
        return true;
    }
    
    public boolean canStayRolledUp() {
        return !this.isPanicking() && !this.isInLiquid() && !this.isLeashed() && !this.isPassenger() && !this.isVehicle();
    }
    
    @Override
    public boolean canFallInLove() {
        return super.canFallInLove() && !this.isScared();
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isScared() ? null : SoundEvents.ARMADILLO_AMBIENT;
    }
    
    @Override
    protected void playEatingSound() {
        this.makeSound(SoundEvents.ARMADILLO_EAT);
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ARMADILLO_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isScared() ? SoundEvents.ARMADILLO_HURT_REDUCED : SoundEvents.ARMADILLO_HURT;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.ARMADILLO_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public int getMaxHeadYRot() {
        return this.isScared() ? 0 : 32;
    }
    
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (!Armadillo.this.isScared()) {
                    super.clientTick();
                }
            }
        };
    }
    
    static {
        ARMADILLO_STATE = SynchedEntityData.defineId(Armadillo.class, EntityDataSerializers.ARMADILLO_STATE);
    }
    
    public enum ArmadilloState implements StringRepresentable permits Armadillo$ArmadilloState$1, Armadillo$ArmadilloState$2, Armadillo$ArmadilloState$3, Armadillo$ArmadilloState$4
    {
        IDLE("idle", false, 0, 0) {
            @Override
            public boolean shouldHideInShell(final long inStateTicks) {
                return false;
            }
        }, 
        ROLLING("rolling", true, 10, 1) {
            @Override
            public boolean shouldHideInShell(final long inStateTicks) {
                return inStateTicks > 5L;
            }
        }, 
        SCARED("scared", true, 50, 2) {
            @Override
            public boolean shouldHideInShell(final long inStateTicks) {
                return true;
            }
        }, 
        UNROLLING("unrolling", true, 30, 3) {
            @Override
            public boolean shouldHideInShell(final long inStateTicks) {
                return inStateTicks < 26L;
            }
        };
        
        static final Codec<ArmadilloState> CODEC;
        private static final IntFunction<ArmadilloState> BY_ID;
        public static final StreamCodec<ByteBuf, ArmadilloState> STREAM_CODEC;
        private final String name;
        private final boolean isThreatened;
        private final int animationDuration;
        private final int id;
        
        private ArmadilloState(final String name, final boolean isThreatened, final int animationDuration, final int id) {
            this.name = name;
            this.isThreatened = isThreatened;
            this.animationDuration = animationDuration;
            this.id = id;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        private int id() {
            return this.id;
        }
        
        public abstract boolean shouldHideInShell(final long p0);
        
        public boolean isThreatened() {
            return this.isThreatened;
        }
        
        public int animationDuration() {
            return this.animationDuration;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(ArmadilloState::values);
            BY_ID = ByIdMap.continuous(ArmadilloState::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(ArmadilloState.BY_ID, ArmadilloState::id);
        }
    }
}
