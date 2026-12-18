// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.nautilus;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.Container;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.damagesource.DamageSource;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec2;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.SimpleContainer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.TamableAnimal;

public abstract class AbstractNautilus extends TamableAnimal implements HasCustomInventoryScreen, PlayerRideableJumping
{
    public static final int INVENTORY_SLOT_OFFSET = 500;
    public static final int INVENTORY_ROWS = 3;
    public static final int SMALL_RESTRICTION_RADIUS = 16;
    public static final int LARGE_RESTRICTION_RADIUS = 32;
    public static final int RESTRICTION_RADIUS_BUFFER = 8;
    private static final int EFFECT_DURATION = 60;
    private static final int EFFECT_REFRESH_RATE = 40;
    private static final double NAUTILUS_WATER_RESISTANCE = 0.9;
    private static final float IN_WATER_SPEED_MODIFIER = 0.011f;
    private static final float RIDDEN_SPEED_MODIFIER_IN_WATER = 0.0325f;
    private static final float RIDDEN_SPEED_MODIFIER_ON_LAND = 0.02f;
    private static final EntityDataAccessor<Boolean> DASH;
    private static final int DASH_COOLDOWN_TICKS = 40;
    private static final int DASH_MINIMUM_DURATION_TICKS = 5;
    private static final float DASH_MOMENTUM_IN_WATER = 1.2f;
    private static final float DASH_MOMENTUM_ON_LAND = 0.5f;
    private int dashCooldown;
    protected float playerJumpPendingScale;
    public SimpleContainer inventory;
    private static final double BUBBLE_SPREAD_FACTOR = 0.8;
    private static final double BUBBLE_DIRECTION_SCALE = 1.1;
    private static final double BUBBLE_Y_OFFSET = 0.25;
    private static final double BUBBLE_PROBABILITY_MULTIPLIER = 2.0;
    private static final float BUBBLE_PROBABILITY_MIN = 0.15f;
    private static final float BUBBLE_PROBABILITY_MAX = 1.0f;
    
    protected AbstractNautilus(final EntityType<? extends AbstractNautilus> type, final Level level) {
        super(type, level);
        this.dashCooldown = 0;
        super.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.011f, 0.0f, true);
        super.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.setPathfindingMalus(PathType.WATER, 0.0f);
        this.createInventory();
    }
    
    @Override
    public boolean isFood(final ItemStack stack) {
        return (!this.isTame() && !this.isBaby()) ? stack.is(ItemTags.NAUTILUS_TAMING_ITEMS) : stack.is(ItemTags.NAUTILUS_FOOD);
    }
    
    @Override
    protected void usePlayerItem(final Player player, final InteractionHand hand, final ItemStack stack) {
        if (stack.is(ItemTags.NAUTILUS_BUCKET_FOOD)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        }
        else {
            super.usePlayerItem(player, hand, stack);
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 15.0).add(Attributes.MOVEMENT_SPEED, 1.0).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.30000001192092896);
    }
    
    @Override
    public boolean isPushedByFluid() {
        return false;
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    public static boolean checkNautilusSpawnRules(final EntityType<? extends AbstractNautilus> type, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        int seaLevel = level.getSeaLevel();
        int i = seaLevel - 25;
        seaLevel = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.maximum.or(seaLevel - 5);
        i = level.getMinecraftWorld().paperConfig().entities.spawning.wateranimalSpawnHeight.minimum.or(i);
        return pos.getY() >= i && pos.getY() <= seaLevel && level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER);
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return (slot != EquipmentSlot.SADDLE && slot != EquipmentSlot.BODY) ? super.canUseSlot(slot) : (this.isAlive() && !this.isBaby() && this.isTame());
    }
    
    @Override
    protected boolean canDispenserEquipIntoSlot(final EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY || slot == EquipmentSlot.SADDLE || super.canDispenserEquipIntoSlot(slot);
    }
    
    @Override
    protected boolean canAddPassenger(final Entity passenger) {
        return !this.isVehicle();
    }
    
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled()) {
            final Entity firstPassenger = this.getFirstPassenger();
            if (firstPassenger instanceof Player) {
                final LivingEntity controllingPassenger;
                final Player player = (Player)(controllingPassenger = (Player)firstPassenger);
                return controllingPassenger;
            }
        }
        return super.getControllingPassenger();
    }
    
    @Override
    protected Vec3 getRiddenInput(final Player player, final Vec3 travelVector) {
        final float f = player.xxa;
        float f2 = 0.0f;
        float f3 = 0.0f;
        if (player.zza != 0.0f) {
            float cos = Mth.cos(player.getXRot() * 0.017453292f);
            float f4 = -Mth.sin(player.getXRot() * 0.017453292f);
            if (player.zza < 0.0f) {
                cos *= -0.5f;
                f4 *= -0.5f;
            }
            f3 = f4;
            f2 = cos;
        }
        return new Vec3(f, f3, f2);
    }
    
    protected Vec2 getRiddenRotation(final LivingEntity entity) {
        return new Vec2(entity.getXRot() * 0.5f, entity.getYRot());
    }
    
    @Override
    protected void tickRidden(final Player player, final Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        final Vec2 riddenRotation = this.getRiddenRotation(player);
        float yRot = this.getYRot();
        final float f = Mth.wrapDegrees(riddenRotation.y - yRot);
        final float f2 = 0.5f;
        yRot += f * 0.5f;
        this.setRot(yRot, riddenRotation.x);
        final float yRotO = yRot;
        super.yHeadRot = yRotO;
        super.yBodyRot = yRotO;
        super.yRotO = yRotO;
        if (this.isLocalInstanceAuthoritative()) {
            if (this.playerJumpPendingScale > 0.0f && !this.isJumping()) {
                this.executeRidersJump(this.playerJumpPendingScale, player);
            }
            this.playerJumpPendingScale = 0.0f;
        }
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        final float speed = this.getSpeed();
        this.moveRelative(speed, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
    }
    
    @Override
    protected float getRiddenSpeed(final Player player) {
        return this.isInWater() ? (0.0325f * (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED)) : (0.02f * (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
    }
    
    protected void doPlayerRide(final Player player) {
        if (!this.level().isClientSide()) {
            player.startRiding(this);
            if (!this.isVehicle()) {
                this.clearHome();
            }
        }
    }
    
    private int getNautilusRestrictionRadius() {
        return (!this.isBaby() && this.getItemBySlot(EquipmentSlot.SADDLE).isEmpty()) ? 32 : 16;
    }
    
    protected void checkRestriction() {
        if (!this.isLeashed() && !this.isVehicle() && this.isTame()) {
            final int nautilusRestrictionRadius = this.getNautilusRestrictionRadius();
            if (!this.hasHome() || !this.getHomePosition().closerThan(this.blockPosition(), nautilusRestrictionRadius + 8) || nautilusRestrictionRadius != this.getHomeRadius()) {
                this.setHomeTo(this.blockPosition(), nautilusRestrictionRadius);
            }
        }
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.checkRestriction();
        super.customServerAiStep(level);
    }
    
    private void applyEffects(final Level level) {
        final Entity firstPassenger = this.getFirstPassenger();
        if (firstPassenger instanceof final Player player) {
            final boolean hasEffect = player.hasEffect(MobEffects.BREATH_OF_THE_NAUTILUS);
            final boolean flag = level.getGameTime() % 40L == 0L;
            if (!hasEffect || flag) {
                player.addEffect(new MobEffectInstance(MobEffects.BREATH_OF_THE_NAUTILUS, 60, 0, true, true, true), EntityPotionEffectEvent.Cause.NAUTILUS);
            }
        }
    }
    
    private void spawnBubbles() {
        final double len = this.getDeltaMovement().length();
        final double d = Mth.clamp(len * 2.0, 0.15000000596046448, 1.0);
        if (super.random.nextFloat() < d) {
            final float yRot = this.getYRot();
            final float f = Mth.clamp(this.getXRot(), -10.0f, 10.0f);
            final Vec3 vec3 = this.calculateViewVector(f, yRot);
            final double d2 = super.random.nextDouble() * 0.8 * (1.0 + len);
            final double d3 = (super.random.nextFloat() - 0.5) * d2;
            final double d4 = (super.random.nextFloat() - 0.5) * d2;
            final double d5 = (super.random.nextFloat() - 0.5) * d2;
            this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - vec3.x * 1.1, this.getY() - vec3.y + 0.25, this.getZ() - vec3.z * 1.1, d3, d4, d5);
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.applyEffects(this.level());
        }
        if (this.isDashing() && this.dashCooldown < 35) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0) {
            --this.dashCooldown;
            if (this.dashCooldown == 0) {
                this.makeSound(this.getDashReadySound());
            }
        }
        if (this.isInWater()) {
            this.spawnBubbles();
        }
    }
    
    @Override
    public boolean canJump() {
        return this.isSaddled();
    }
    
    @Override
    public void onPlayerJump(final int jumpPower) {
        if (this.isSaddled() && this.dashCooldown <= 0) {
            this.playerJumpPendingScale = this.getPlayerJumpPendingScale(jumpPower);
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractNautilus.DASH, false);
    }
    
    public boolean isDashing() {
        return super.entityData.get(AbstractNautilus.DASH);
    }
    
    public void setDashing(final boolean dash) {
        super.entityData.set(AbstractNautilus.DASH, dash);
    }
    
    protected void executeRidersJump(final float playerJumpPendingScale, final Player player) {
        this.addDeltaMovement(player.getLookAngle().scale((this.isInWater() ? 1.2f : 0.5f) * playerJumpPendingScale * this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.getBlockSpeedFactor()));
        this.dashCooldown = 40;
        this.setDashing(true);
        super.needsSync = true;
    }
    
    @Override
    public void handleStartJump(final int jumpPower) {
        this.makeSound(this.getDashSound());
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.setDashing(true);
    }
    
    @Override
    public int getJumpCooldown() {
        return this.dashCooldown;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (!super.firstTick && AbstractNautilus.DASH.equals(key)) {
            this.dashCooldown = ((this.dashCooldown == 0) ? 40 : this.dashCooldown);
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public void handleStopJump() {
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
    }
    
    protected SoundEvent getDashSound() {
        return null;
    }
    
    protected SoundEvent getDashReadySound() {
        return null;
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        this.setPersistenceRequired();
        return super.interact(player, hand);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (this.isTame() && player.isSecondaryUseActive()) {
            this.openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }
        if (!itemInHand.isEmpty()) {
            if (!this.level().isClientSide() && !this.isTame() && this.isFood(itemInHand)) {
                this.usePlayerItem(player, hand, itemInHand);
                this.tryToTame(player);
                return InteractionResult.SUCCESS_SERVER;
            }
            if (this.isFood(itemInHand) && this.getHealth() < this.getMaxHealth()) {
                final FoodProperties foodProperties = itemInHand.get((DataComponentType<? extends FoodProperties>)DataComponents.FOOD);
                this.heal((foodProperties != null) ? ((float)(2 * foodProperties.nutrition())) : 1.0f, EntityRegainHealthEvent.RegainReason.EATING);
                this.usePlayerItem(player, hand, itemInHand);
                this.playEatingSound();
                return InteractionResult.SUCCESS;
            }
            final InteractionResult interactionResult = itemInHand.interactLivingEntity(player, this, hand);
            if (interactionResult.consumesAction()) {
                return interactionResult;
            }
        }
        if (this.isTame() && !player.isSecondaryUseActive() && !this.isFood(itemInHand)) {
            this.doPlayerRide(player);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }
    
    private void tryToTame(final Player player) {
        if (super.random.nextInt(3) == 0 && !CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) {
            this.tame(player);
            super.navigation.stop();
            this.level().broadcastEntityEvent(this, (byte)7);
        }
        else {
            this.level().broadcastEntityEvent(this, (byte)6);
        }
        this.playEatingSound();
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return true;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag) {
            final Entity entity = damageSource.getEntity();
            if (entity instanceof final LivingEntity livingEntity) {
                NautilusAi.setAngerTarget(level, this, livingEntity);
            }
        }
        return flag;
    }
    
    @Override
    public boolean canBeAffected(final MobEffectInstance effectInstance) {
        return effectInstance.getEffect() != MobEffects.POISON && super.canBeAffected(effectInstance);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        NautilusAi.initMemories(this, random);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    protected Holder<SoundEvent> getEquipSound(final EquipmentSlot slot, final ItemStack stack, final Equippable equippable) {
        if (slot == EquipmentSlot.SADDLE && this.isUnderWater()) {
            return SoundEvents.NAUTILUS_SADDLE_UNDERWATER_EQUIP;
        }
        return (slot == EquipmentSlot.SADDLE) ? SoundEvents.NAUTILUS_SADDLE_EQUIP : super.getEquipSound(slot, stack, equippable);
    }
    
    public final int getInventorySize() {
        return AbstractMountInventoryMenu.getInventorySize(this.getInventoryColumns());
    }
    
    protected void createInventory() {
        final SimpleContainer simpleContainer = this.inventory;
        this.inventory = new SimpleContainer(this.getInventorySize(), (InventoryHolder)this.getBukkitEntity());
        if (simpleContainer != null) {
            for (int min = Math.min(simpleContainer.getContainerSize(), this.inventory.getContainerSize()), i = 0; i < min; ++i) {
                final ItemStack item = simpleContainer.getItem(i);
                if (!item.isEmpty()) {
                    this.inventory.setItem(i, item.copy());
                }
            }
        }
    }
    
    @Override
    public void openCustomInventoryScreen(final Player player) {
        if (!this.level().isClientSide() && (!this.isVehicle() || this.hasPassenger(player)) && this.isTame()) {
            player.openNautilusInventory(this, this.inventory);
        }
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        final int i = slot - 500;
        return (i >= 0 && i < this.inventory.getContainerSize()) ? this.inventory.getSlot(i) : super.getSlot(slot);
    }
    
    public boolean hasInventoryChanged(final Container oldInventory) {
        return this.inventory != oldInventory;
    }
    
    public int getInventoryColumns() {
        return 0;
    }
    
    protected boolean isMobControlled() {
        return this.getFirstPassenger() instanceof Mob;
    }
    
    protected boolean isAggravated() {
        return this.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT) || this.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }
    
    static {
        DASH = SynchedEntityData.defineId(AbstractNautilus.class, EntityDataSerializers.BOOLEAN);
    }
}
