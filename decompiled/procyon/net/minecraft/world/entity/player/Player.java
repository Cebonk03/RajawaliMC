// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.chat.Style;
import org.bukkit.craftbukkit.entity.CraftEntity;
import com.google.common.base.MoreObjects;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.entity.HumanoidArm;
import java.util.function.Predicate;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ProjectileWeaponItem;
import com.destroystokyo.paper.event.player.PlayerReadyArrowEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.apache.commons.lang3.mutable.MutableBoolean;
import com.google.common.collect.ImmutableList;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import com.google.common.math.IntMath;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.Direction;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Collection;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.server.players.NameAndId;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.bukkit.util.Vector;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.craftbukkit.util.CraftVector;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.tags.EntityTypeTags;
import java.util.function.BooleanSupplier;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.util.CombatUtils;
import gg.hoplite.silvera.event.player.AttackCooldownUpdateEvent;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.core.Holder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scoreboard.Team;
import org.bukkit.OfflinePlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.Difficulty;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Util;
import com.google.common.collect.Lists;
import net.minecraft.server.MinecraftServer;
import org.bukkit.event.inventory.InventoryCloseEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Pose;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.BedRule;
import io.papermc.paper.event.player.PlayerDeepSleepEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.GameType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.kyori.adventure.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.core.GlobalPos;
import java.util.Optional;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import java.util.OptionalInt;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.Avatar;

public abstract class Player extends Avatar implements ContainerUser
{
    public static final int MAX_HEALTH = 20;
    public static final int SLEEP_DURATION = 100;
    public static final int WAKE_UP_DURATION = 10;
    public static final int ENDER_SLOT_OFFSET = 200;
    public static final int HELD_ITEM_SLOT = 499;
    public static final int CRAFTING_SLOT_OFFSET = 500;
    public static final float DEFAULT_BLOCK_INTERACTION_RANGE = 4.5f;
    public static final float DEFAULT_ENTITY_INTERACTION_RANGE = 3.0f;
    private static final int CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME_TICKS = 40;
    public static final EntityDataAccessor<Float> DATA_PLAYER_ABSORPTION_ID;
    public static final EntityDataAccessor<Integer> DATA_SCORE_ID;
    public static final EntityDataAccessor<OptionalInt> DATA_SHOULDER_PARROT_LEFT;
    public static final EntityDataAccessor<OptionalInt> DATA_SHOULDER_PARROT_RIGHT;
    private static final short DEFAULT_SLEEP_TIMER = 0;
    private static final float DEFAULT_EXPERIENCE_PROGRESS = 0.0f;
    private static final int DEFAULT_EXPERIENCE_LEVEL = 0;
    private static final int DEFAULT_TOTAL_EXPERIENCE = 0;
    private static final int NO_ENCHANTMENT_SEED = 0;
    private static final int DEFAULT_SELECTED_SLOT = 0;
    private static final int DEFAULT_SCORE = 0;
    private static final boolean DEFAULT_IGNORE_FALL_DAMAGE_FROM_CURRENT_IMPULSE = false;
    private static final int DEFAULT_CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME = 0;
    public static final float CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER_VALUE = 2.0f;
    public boolean canWalkOnSnow;
    public boolean isAHopliteBot;
    final Inventory inventory;
    protected PlayerEnderChestContainer enderChestInventory;
    public final InventoryMenu inventoryMenu;
    public AbstractContainerMenu containerMenu;
    protected FoodData foodData;
    protected int jumpTriggerTime;
    public int takeXpDelay;
    public int sleepCounter;
    protected boolean wasUnderwater;
    private final Abilities abilities;
    public int experienceLevel;
    public int totalExperience;
    public float experienceProgress;
    public int enchantmentSeed;
    protected final float defaultFlySpeed = 0.02f;
    private int lastLevelUpTime;
    public GameProfile gameProfile;
    private boolean reducedDebugInfo;
    private ItemStack lastItemInMainHand;
    private final ItemCooldowns cooldowns;
    private Optional<GlobalPos> lastDeathLocation;
    public FishingHook fishing;
    public float hurtDir;
    public Vec3 currentImpulseImpactPos;
    public Entity currentExplosionCause;
    private boolean ignoreFallDamageFromCurrentImpulse;
    private int currentImpulseContextResetGraceTime;
    public boolean affectsSpawning;
    public TriState flyingFallDamage;
    public int sixRowEnderchestSlotCount;
    public boolean fauxSleeping;
    public int oldLevel;
    
    @Override
    public CraftHumanEntity getBukkitEntity() {
        return (CraftHumanEntity)super.getBukkitEntity();
    }
    
    public Player(final Level level, final GameProfile gameProfile) {
        super(EntityType.PLAYER, level);
        this.canWalkOnSnow = false;
        this.isAHopliteBot = false;
        this.enderChestInventory = new PlayerEnderChestContainer(this);
        this.foodData = new FoodData();
        this.sleepCounter = 0;
        this.abilities = new Abilities();
        this.experienceLevel = 0;
        this.totalExperience = 0;
        this.experienceProgress = 0.0f;
        this.enchantmentSeed = 0;
        this.lastItemInMainHand = ItemStack.EMPTY;
        this.cooldowns = this.createItemCooldowns();
        this.lastDeathLocation = Optional.empty();
        this.ignoreFallDamageFromCurrentImpulse = false;
        this.currentImpulseContextResetGraceTime = 0;
        this.affectsSpawning = true;
        this.flyingFallDamage = TriState.NOT_SET;
        this.sixRowEnderchestSlotCount = -1;
        this.oldLevel = -1;
        this.setUUID(gameProfile.id());
        this.gameProfile = gameProfile;
        this.inventory = new Inventory(this, super.equipment);
        this.inventoryMenu = new InventoryMenu(this.inventory, !level.isClientSide(), this);
        this.containerMenu = this.inventoryMenu;
    }
    
    @Override
    protected EntityEquipment createEquipment() {
        return new PlayerEquipment(this);
    }
    
    public boolean blockActionRestricted(final Level level, final BlockPos pos, final GameType gameMode) {
        if (!gameMode.isBlockPlacingRestricted()) {
            return false;
        }
        if (gameMode == GameType.SPECTATOR) {
            return true;
        }
        if (this.mayBuild()) {
            return false;
        }
        final ItemStack mainHandItem = this.getMainHandItem();
        return mainHandItem.isEmpty() || !mainHandItem.canBreakBlockInAdventureMode(new BlockInWorld(level, pos, false));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.ATTACK_DAMAGE, 1.0).add(Attributes.MOVEMENT_SPEED, 0.10000000149011612).add(Attributes.ATTACK_SPEED).add(Attributes.LUCK).add(Attributes.BLOCK_INTERACTION_RANGE, 4.5).add(Attributes.ENTITY_INTERACTION_RANGE, 3.0).add(Attributes.BLOCK_BREAK_SPEED).add(Attributes.SUBMERGED_MINING_SPEED).add(Attributes.SNEAKING_SPEED).add(Attributes.MINING_EFFICIENCY).add(Attributes.SWEEPING_DAMAGE_RATIO).add(Attributes.WAYPOINT_TRANSMIT_RANGE, 6.0E7).add(Attributes.WAYPOINT_RECEIVE_RANGE, 6.0E7);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Player.DATA_PLAYER_ABSORPTION_ID, 0.0f);
        builder.define(Player.DATA_SCORE_ID, 0);
        builder.define(Player.DATA_SHOULDER_PARROT_LEFT, OptionalInt.empty());
        builder.define(Player.DATA_SHOULDER_PARROT_RIGHT, OptionalInt.empty());
    }
    
    @Override
    public void tick() {
        super.noPhysics = this.isSpectator();
        if (this.isSpectator() || this.isPassenger()) {
            this.setOnGround(false);
        }
        if (this.takeXpDelay > 0) {
            --this.takeXpDelay;
        }
        if (this.isSleeping()) {
            ++this.sleepCounter;
            if (this.sleepCounter == 100 && !new PlayerDeepSleepEvent((org.bukkit.entity.Player)this.getBukkitEntity()).callEvent()) {
                this.sleepCounter = Integer.MIN_VALUE;
            }
            if (this.sleepCounter > 100) {
                this.sleepCounter = 100;
            }
            if (!this.level().environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, this.position()).canSleep(this.level())) {
                this.stopSleepInBed(false, true);
            }
        }
        else if (this.sleepCounter > 0) {
            ++this.sleepCounter;
            if (this.sleepCounter >= 110) {
                this.sleepCounter = 0;
            }
        }
        this.updateIsUnderwater();
        super.tick();
        final int i = 29999999;
        final double d = Mth.clamp(this.getX(), -2.9999999E7, 2.9999999E7);
        final double d2 = Mth.clamp(this.getZ(), -2.9999999E7, 2.9999999E7);
        if (d != this.getX() || d2 != this.getZ()) {
            this.setPos(d, this.getY(), d2);
        }
        if (!UniverseConfig.disableHitDelay) {
            ++super.attackStrengthTicker;
        }
        ++super.itemSwapTicker;
        final ItemStack mainHandItem = this.getMainHandItem();
        if (this.lastItemInMainHand != mainHandItem && !ItemStack.matches(this.lastItemInMainHand, mainHandItem)) {
            if (!ItemStack.isSameItem(this.lastItemInMainHand, mainHandItem)) {
                this.resetAttackStrengthTicker();
            }
            this.lastItemInMainHand = mainHandItem;
        }
        if (!UniverseConfig.disableTurtleHelmetTicking && !super.isEyeInWater && this.isEquipped(Items.TURTLE_HELMET)) {
            this.turtleHelmetTick();
        }
        this.cooldowns.tick();
        this.updatePlayerPose();
        if (this.currentImpulseContextResetGraceTime > 0) {
            --this.currentImpulseContextResetGraceTime;
        }
    }
    
    @Override
    protected float getMaxHeadRotationRelativeToBody() {
        return this.isBlocking() ? 15.0f : super.getMaxHeadRotationRelativeToBody();
    }
    
    public boolean isSecondaryUseActive() {
        return this.isShiftKeyDown();
    }
    
    protected boolean wantsToStopRiding() {
        return this.isShiftKeyDown();
    }
    
    protected boolean isStayingOnGroundSurface() {
        return this.isShiftKeyDown();
    }
    
    protected boolean updateIsUnderwater() {
        return this.wasUnderwater = super.isEyeInWater;
    }
    
    @Override
    public void onAboveBubbleColumn(final boolean downwards, final BlockPos pos) {
        if (!this.getAbilities().flying) {
            super.onAboveBubbleColumn(downwards, pos);
        }
    }
    
    @Override
    public void onInsideBubbleColumn(final boolean downwards) {
        if (!this.getAbilities().flying) {
            super.onInsideBubbleColumn(downwards);
        }
    }
    
    private void turtleHelmetTick() {
        this.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true), EntityPotionEffectEvent.Cause.TURTLE_HELMET);
    }
    
    @Override
    public ItemStack getMainHandItem() {
        return this.inventory.getSelectedItem();
    }
    
    @Override
    public ItemStack getOffhandItem() {
        return super.equipment.items[EquipmentSlot.OFFHAND.ordinal()];
    }
    
    private boolean isEquipped(final Item item) {
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            final ItemStack itemBySlot = this.getItemBySlot(equipmentSlot);
            final Equippable equippable = itemBySlot.get((DataComponentType<? extends Equippable>)DataComponents.EQUIPPABLE);
            if (itemBySlot.is(item) && equippable != null && equippable.slot() == equipmentSlot) {
                return true;
            }
        }
        return false;
    }
    
    protected ItemCooldowns createItemCooldowns() {
        return new ItemCooldowns();
    }
    
    protected void updatePlayerPose() {
        if (UniverseConfig.disablePlayerPoseCollisionCheck) {
            this.setPose(this.getDesiredPose());
            return;
        }
        if (this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.SWIMMING)) {
            final Pose desiredPose = this.getDesiredPose();
            Pose pose;
            if (this.isSpectator() || this.isPassenger() || this.canPlayerFitWithinBlocksAndEntitiesWhen(desiredPose)) {
                pose = desiredPose;
            }
            else if (this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING)) {
                pose = Pose.CROUCHING;
            }
            else {
                pose = (UniverseConfig.disableSwimmingPose ? desiredPose : Pose.SWIMMING);
            }
            this.setPose(pose);
        }
    }
    
    private Pose getDesiredPose() {
        if (this.isSleeping()) {
            return Pose.SLEEPING;
        }
        if (!UniverseConfig.disableSwimmingPose && this.isSwimming()) {
            return Pose.SWIMMING;
        }
        if (this.isFallFlying()) {
            return Pose.FALL_FLYING;
        }
        if (this.isAutoSpinAttack()) {
            return Pose.SPIN_ATTACK;
        }
        return (this.isShiftKeyDown() && !this.abilities.flying) ? Pose.CROUCHING : Pose.STANDING;
    }
    
    protected boolean canPlayerFitWithinBlocksAndEntitiesWhen(final Pose pose) {
        return this.level().noCollision(this, this.getDimensions(pose).makeBoundingBox(this.position()).deflate(1.0E-7));
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.PLAYER_SWIM;
    }
    
    @Override
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.PLAYER_SPLASH;
    }
    
    @Override
    public SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
    }
    
    @Override
    public int getDimensionChangingDelay() {
        return 10;
    }
    
    @Override
    public void playSound(final SoundEvent sound, final float volume, final float pitch) {
        this.level().playSound(this, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), volume, pitch);
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.PLAYERS;
    }
    
    @Override
    public int getFireImmuneTicks() {
        return 20;
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 9) {
            this.completeUsingItem();
        }
        else if (id == 23) {
            this.setReducedDebugInfo(false);
        }
        else if (id == 22) {
            this.setReducedDebugInfo(true);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public void closeContainer(final InventoryCloseEvent.Reason reason) {
        this.closeContainer();
        this.containerMenu = this.inventoryMenu;
    }
    
    public void closeUnloadedInventory(final InventoryCloseEvent.Reason reason) {
        this.containerMenu = this.inventoryMenu;
    }
    
    public void closeContainer() {
        this.containerMenu = this.inventoryMenu;
    }
    
    protected void doCloseContainer() {
    }
    
    @Override
    public void rideTick() {
        if (this.wantsToStopRiding() && this.isPassenger()) {
            this.stopRiding();
            if (!this.isPassenger()) {
                this.setShiftKeyDown(false);
                return;
            }
        }
        super.rideTick();
    }
    
    @Override
    public void aiStep() {
        if (this.jumpTriggerTime > 0) {
            --this.jumpTriggerTime;
        }
        this.tickRegeneration();
        this.getMainHandItem().inventoryTick(this.level(), this, EquipmentSlot.MAINHAND);
        this.getOffhandItem().inventoryTick(this.level(), this, EquipmentSlot.OFFHAND);
        if (this.abilities.flying && !this.isPassenger()) {
            this.resetFallDistance();
        }
        super.aiStep();
        this.updateSwingTime();
        super.yHeadRot = this.getYRot();
        this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if ((!UniverseConfig.optimisePlayerPickup || this.movedHorizontally() || MinecraftServer.currentTick % 10 == 0) && !this.isSpectator() && this.getHealth() > 0.0f) {
            AABB aabb;
            if (this.isPassenger() && !this.getVehicle().isRemoved()) {
                aabb = this.getBoundingBox().minmax(this.getVehicle().getBoundingBox()).inflate(1.0, 0.0, 1.0);
            }
            else {
                aabb = this.getBoundingBox().inflate(1.0, 0.5, 1.0);
            }
            final List<Entity> entities = this.level().getEntities(this, aabb);
            final List<Entity> list = (List<Entity>)Lists.newArrayList();
            for (final Entity entity : entities) {
                if (entity.getType() == EntityType.EXPERIENCE_ORB) {
                    list.add(entity);
                }
                else {
                    if (entity.isRemoved()) {
                        continue;
                    }
                    this.touch(entity);
                }
            }
            if (!list.isEmpty()) {
                this.touch(Util.getRandom(list, super.random));
            }
        }
        this.handleShoulderEntities();
    }
    
    protected void tickRegeneration() {
    }
    
    public void handleShoulderEntities() {
    }
    
    public void removeEntitiesOnShoulder() {
    }
    
    private void touch(final Entity entity) {
        entity.playerTouch(this);
    }
    
    public int getScore() {
        return super.entityData.get(Player.DATA_SCORE_ID);
    }
    
    public void setScore(final int score) {
        super.entityData.set(Player.DATA_SCORE_ID, score);
    }
    
    public void increaseScore(final int score) {
        final int score2 = this.getScore();
        super.entityData.set(Player.DATA_SCORE_ID, score2 + score);
    }
    
    public void startAutoSpinAttack(final int ticks, final float damageAmount, final ItemStack stack) {
        super.autoSpinAttackTicks = ticks;
        super.autoSpinAttackDmg = damageAmount;
        super.autoSpinAttackItemStack = stack;
        this.removeEntitiesOnShoulder();
        this.setLivingEntityFlag(4, true);
    }
    
    @Override
    public ItemStack getWeaponItem() {
        return (this.isAutoSpinAttack() && super.autoSpinAttackItemStack != null) ? super.autoSpinAttackItemStack : super.getWeaponItem();
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        super.die(damageSource);
        this.reapplyPosition();
        if (!this.isSpectator()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                this.dropAllDeathLoot(serverLevel, damageSource);
            }
        }
        if (damageSource != null) {
            this.setDeltaMovement(-Mth.cos((this.getHurtDir() + this.getYRot()) * 0.017453292f) * 0.1f, 0.10000000149011612, -Mth.sin((this.getHurtDir() + this.getYRot()) * 0.017453292f) * 0.1f);
        }
        else {
            this.setDeltaMovement(0.0, 0.1, 0.0);
        }
        this.awardStat(Stats.DEATHS);
        this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        this.clearFire();
        this.setSharedFlagOnFire(false);
        this.setLastDeathLocation(Optional.of(GlobalPos.of(this.level().dimension(), this.blockPosition())));
    }
    
    @Override
    protected void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        if (!level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
            this.destroyVanishingCursedItems();
            this.inventory.dropAll();
        }
    }
    
    protected void destroyVanishingCursedItems() {
        for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
            final ItemStack item = this.inventory.getItem(i);
            if (!item.isEmpty() && EnchantmentHelper.has(item, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                this.inventory.removeItemNoUpdate(i);
            }
        }
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return damageSource.type().effects().sound();
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
    
    public void handleCreativeModeItemDrop(final ItemStack stack) {
    }
    
    public ItemEntity drop(final ItemStack stack, final boolean includeThrowerName) {
        return this.drop(stack, false, includeThrowerName);
    }
    
    public float getDestroySpeed(final BlockState state) {
        float destroySpeed = this.inventory.getSelectedItem().getDestroySpeed(state);
        if (destroySpeed > 1.0f) {
            destroySpeed += (float)this.getAttributeValue(Attributes.MINING_EFFICIENCY);
        }
        if (MobEffectUtil.hasDigSpeed(this)) {
            destroySpeed *= 1.0f + (MobEffectUtil.getDigSpeedAmplification(this) + 1) * 0.2f;
        }
        if (this.hasEffect(MobEffects.MINING_FATIGUE)) {
            final float f = switch (this.getEffect(MobEffects.MINING_FATIGUE).getAmplifier()) {
                case 0 -> 0.3f;
                case 1 -> 0.09f;
                case 2 -> 0.0027f;
                default -> 8.1E-4f;
            };
            destroySpeed *= f;
        }
        destroySpeed *= (float)this.getAttributeValue(Attributes.BLOCK_BREAK_SPEED);
        if (super.isEyeInWater) {
            destroySpeed *= (float)this.getAttribute(Attributes.SUBMERGED_MINING_SPEED).getValue();
        }
        if (!this.onGround()) {
            destroySpeed /= 5.0f;
        }
        return destroySpeed;
    }
    
    public boolean hasCorrectToolForDrops(final BlockState state) {
        return !state.requiresCorrectToolForDrops() || this.inventory.getSelectedItem().isCorrectToolForDrops(state);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setUUID(this.gameProfile.id());
        this.inventory.load(input.listOrEmpty("Inventory", ItemStackWithSlot.CODEC));
        this.inventory.setSelectedSlot(input.getIntOr("SelectedItemSlot", 0));
        this.sleepCounter = input.getShortOr("SleepTimer", (short)0);
        this.experienceProgress = input.getFloatOr("XpP", 0.0f);
        this.experienceLevel = input.getIntOr("XpLevel", 0);
        this.totalExperience = input.getIntOr("XpTotal", 0);
        this.enchantmentSeed = input.getIntOr("XpSeed", 0);
        if (this.enchantmentSeed == 0) {
            this.enchantmentSeed = super.random.nextInt();
        }
        this.setScore(input.getIntOr("Score", 0));
        this.foodData.readAdditionalSaveData(input);
        final Optional<Abilities.Packed> read = input.read("abilities", Abilities.Packed.CODEC);
        final Abilities abilities = this.abilities;
        Objects.requireNonNull(abilities);
        read.ifPresent(abilities::apply);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.abilities.getWalkingSpeed());
        this.enderChestInventory.fromSlots(input.listOrEmpty("EnderItems", ItemStackWithSlot.CODEC));
        this.setLastDeathLocation(input.read("LastDeathLocation", GlobalPos.CODEC));
        this.currentImpulseImpactPos = input.read("current_explosion_impact_pos", Vec3.CODEC).orElse(null);
        this.ignoreFallDamageFromCurrentImpulse = input.getBooleanOr("ignore_fall_damage_from_current_explosion", false);
        this.currentImpulseContextResetGraceTime = input.getIntOr("current_impulse_context_reset_grace_time", 0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        NbtUtils.addCurrentDataVersion(output);
        this.inventory.save(output.list("Inventory", ItemStackWithSlot.CODEC));
        output.putInt("SelectedItemSlot", this.inventory.getSelectedSlot());
        output.putShort("SleepTimer", (short)this.sleepCounter);
        output.putFloat("XpP", this.experienceProgress);
        output.putInt("XpLevel", this.experienceLevel);
        output.putInt("XpTotal", this.totalExperience);
        output.putInt("XpSeed", this.enchantmentSeed);
        output.putInt("Score", this.getScore());
        this.foodData.addAdditionalSaveData(output);
        output.store("abilities", Abilities.Packed.CODEC, this.abilities.pack());
        this.enderChestInventory.storeAsSlots(output.list("EnderItems", ItemStackWithSlot.CODEC));
        this.lastDeathLocation.ifPresent(globalPos -> output.store("LastDeathLocation", GlobalPos.CODEC, globalPos));
        output.storeNullable("current_explosion_impact_pos", Vec3.CODEC, this.currentImpulseImpactPos);
        output.putBoolean("ignore_fall_damage_from_current_explosion", this.ignoreFallDamageFromCurrentImpulse);
        output.putInt("current_impulse_context_reset_grace_time", this.currentImpulseContextResetGraceTime);
    }
    
    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource damageSource) {
        if (super.isInvulnerableTo(level, damageSource)) {
            return true;
        }
        if (damageSource.is(DamageTypeTags.IS_DROWNING)) {
            return !level.getGameRules().get(GameRules.DROWNING_DAMAGE);
        }
        if (damageSource.is(DamageTypeTags.IS_FALL)) {
            return !level.getGameRules().get(GameRules.FALL_DAMAGE);
        }
        return damageSource.is(DamageTypeTags.IS_FIRE) ? (!level.getGameRules().get(GameRules.FIRE_DAMAGE)) : (damageSource.is(DamageTypeTags.IS_FREEZING) && !level.getGameRules().get(GameRules.FREEZE_DAMAGE));
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        if (this.abilities.invulnerable && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        super.noActionTime = 0;
        if (this.isDeadOrDying()) {
            return false;
        }
        if (damageSource.scalesWithDifficulty()) {
            if (level.getDifficulty() == Difficulty.PEACEFUL) {
                return false;
            }
            if (level.getDifficulty() == Difficulty.EASY) {
                amount = Math.min(amount / 2.0f + 1.0f, amount);
            }
            if (level.getDifficulty() == Difficulty.HARD) {
                amount = amount * 3.0f / 2.0f;
            }
        }
        final boolean damaged = super.hurtServer(level, damageSource, amount);
        if (damaged) {
            this.removeEntitiesOnShoulder();
        }
        return damaged;
    }
    
    @Override
    protected void blockUsingItem(final ServerLevel level, final LivingEntity entity) {
        super.blockUsingItem(level, entity);
        final ItemStack itemBlockingWith = this.getItemBlockingWith();
        final BlocksAttacks blocksAttacks = (itemBlockingWith != null) ? itemBlockingWith.get((DataComponentType<? extends BlocksAttacks>)DataComponents.BLOCKS_ATTACKS) : null;
        final float secondsToDisableBlocking = entity.getSecondsToDisableBlocking();
        if (secondsToDisableBlocking > 0.0f && blocksAttacks != null) {
            blocksAttacks.disable(level, this, secondsToDisableBlocking, itemBlockingWith, entity);
        }
    }
    
    @Override
    public boolean canBeSeenAsEnemy() {
        return !this.getAbilities().invulnerable && super.canBeSeenAsEnemy();
    }
    
    public boolean canHarmPlayer(final Player other) {
        Team team;
        if (other instanceof final ServerPlayer thatPlayer) {
            team = thatPlayer.getBukkitEntity().getScoreboard().getPlayerTeam(thatPlayer.getBukkitEntity());
            if (team == null || team.allowFriendlyFire()) {
                return true;
            }
        }
        else {
            final OfflinePlayer thisPlayer = other.level().getCraftServer().getOfflinePlayer(other.getScoreboardName());
            team = other.level().getCraftServer().getScoreboardManager().getMainScoreboard().getPlayerTeam(thisPlayer);
            if (team == null || team.allowFriendlyFire()) {
                return true;
            }
        }
        if (this instanceof final ServerPlayer serverPlayer) {
            return !team.hasPlayer(serverPlayer.getBukkitEntity());
        }
        return !team.hasPlayer(this.level().getCraftServer().getOfflinePlayer(this.getScoreboardName()));
    }
    
    @Override
    protected void hurtArmor(final DamageSource damageSource, final float damageAmount) {
        this.doHurtEquipment(damageSource, damageAmount, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    }
    
    @Override
    protected void hurtHelmet(final DamageSource damageSource, final float damageAmount) {
        this.doHurtEquipment(damageSource, damageAmount, EquipmentSlot.HEAD);
    }
    
    @Override
    protected boolean actuallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount, final EntityDamageEvent event) {
        return super.actuallyHurt(level, damageSource, amount, event);
    }
    
    public boolean isTextFilteringEnabled() {
        return false;
    }
    
    public void openTextEdit(final SignBlockEntity signEntity, final boolean isFrontText) {
    }
    
    public void openMinecartCommandBlock(final MinecartCommandBlock minecart) {
    }
    
    public void openCommandBlock(final CommandBlockEntity commandBlockEntity) {
    }
    
    public void openStructureBlock(final StructureBlockEntity structureEntity) {
    }
    
    public void openTestBlock(final TestBlockEntity testBlockEntity) {
    }
    
    public void openTestInstanceBlock(final TestInstanceBlockEntity testInstanceBlockEntity) {
    }
    
    public void openJigsawBlock(final JigsawBlockEntity jigsawBlockEntity) {
    }
    
    public void openHorseInventory(final AbstractHorse horse, final Container inventory) {
    }
    
    public void openNautilusInventory(final AbstractNautilus nautilus, final Container inventory) {
    }
    
    public OptionalInt openMenu(final MenuProvider menu) {
        return OptionalInt.empty();
    }
    
    public void openDialog(final Holder<Dialog> dialog) {
    }
    
    public void sendMerchantOffers(final int containerId, final MerchantOffers offers, final int villagerLevel, final int villagerXp, final boolean showProgress, final boolean canRestock) {
    }
    
    public void openItemGui(final ItemStack stack, final InteractionHand hand) {
    }
    
    public InteractionResult interactOn(final Entity entityToInteractOn, final InteractionHand hand) {
        if (this.isSpectator()) {
            if (entityToInteractOn instanceof final MenuProvider menuProvider) {
                this.openMenu(menuProvider);
            }
            return InteractionResult.PASS;
        }
        ItemStack itemInHand = this.getItemInHand(hand);
        final ItemStack itemStack = itemInHand.copy();
        final InteractionResult interactionResult = entityToInteractOn.interact(this, hand);
        if (interactionResult.consumesAction()) {
            if (this.hasInfiniteMaterials() && itemInHand == this.getItemInHand(hand) && itemInHand.getCount() < itemStack.getCount()) {
                itemInHand.setCount(itemStack.getCount());
            }
            return interactionResult;
        }
        if (!itemInHand.isEmpty() && entityToInteractOn instanceof LivingEntity) {
            if (this.hasInfiniteMaterials()) {
                itemInHand = itemStack;
            }
            final InteractionResult interactionResult2 = itemInHand.interactLivingEntity(this, (LivingEntity)entityToInteractOn, hand);
            if (interactionResult2.consumesAction()) {
                this.level().gameEvent(GameEvent.ENTITY_INTERACT, entityToInteractOn.position(), GameEvent.Context.of(this));
                if (itemInHand.isEmpty() && !this.hasInfiniteMaterials()) {
                    this.setItemInHand(hand, ItemStack.EMPTY);
                }
                return interactionResult2;
            }
        }
        return InteractionResult.PASS;
    }
    
    @Override
    public void removeVehicle(final boolean suppressCancellation) {
        super.removeVehicle(suppressCancellation);
        super.boardingCooldown = 0;
    }
    
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.isSleeping() || this.isRemoved() || !super.valid;
    }
    
    @Override
    public boolean isAffectedByFluids() {
        return !this.abilities.flying;
    }
    
    @Override
    protected Vec3 maybeBackOffFromEdge(final Vec3 movement, final MoverType type) {
        final float f;
        if (!this.abilities.flying && movement.y <= 0.0 && (type == MoverType.SELF || type == MoverType.PLAYER) && this.isStayingOnGroundSurface() && this.isAboveGround(f = this.maxUpStep())) {
            double d = movement.x;
            double d2 = movement.z;
            final double d3 = 0.05;
            final double d4 = Math.signum(d) * 0.05;
            final double d5 = Math.signum(d2) * 0.05;
            while (d != 0.0 && this.canFallAtLeast(d, 0.0, f)) {
                if (Math.abs(d) <= 0.05) {
                    d = 0.0;
                    break;
                }
                d -= d4;
            }
            while (d2 != 0.0 && this.canFallAtLeast(0.0, d2, f)) {
                if (Math.abs(d2) <= 0.05) {
                    d2 = 0.0;
                    break;
                }
                d2 -= d5;
            }
            while (d != 0.0 && d2 != 0.0 && this.canFallAtLeast(d, d2, f)) {
                if (Math.abs(d) <= 0.05) {
                    d = 0.0;
                }
                else {
                    d -= d4;
                }
                if (Math.abs(d2) <= 0.05) {
                    d2 = 0.0;
                }
                else {
                    d2 -= d5;
                }
            }
            return new Vec3(d, movement.y, d2);
        }
        return movement;
    }
    
    private boolean isAboveGround(final float maxUpStep) {
        return this.onGround() || (super.fallDistance < maxUpStep && !this.canFallAtLeast(0.0, 0.0, maxUpStep - super.fallDistance));
    }
    
    private boolean canFallAtLeast(final double x, final double z, final double distance) {
        final AABB boundingBox = this.getBoundingBox();
        return this.level().noCollision(this, new AABB(boundingBox.minX + 1.0E-7 + x, boundingBox.minY - distance - 1.0E-7, boundingBox.minZ + 1.0E-7 + z, boundingBox.maxX - 1.0E-7 + x, boundingBox.minY, boundingBox.maxZ - 1.0E-7 + z));
    }
    
    public void attack(final Entity target) {
        final boolean willAttack = !this.cannotAttack(target);
        final PrePlayerAttackEntityEvent playerAttackEntityEvent = new PrePlayerAttackEntityEvent((org.bukkit.entity.Player)this.getBukkitEntity(), target.getBukkitEntity(), willAttack);
        if (playerAttackEntityEvent.callEvent() && willAttack) {
            if (AttackCooldownUpdateEvent.getHandlerList().getRegisteredListeners().length > 0) {
                final AttackCooldownUpdateEvent attackCooldownUpdateEvent = new AttackCooldownUpdateEvent(((ServerPlayer)this).getBukkitEntity());
                if (attackCooldownUpdateEvent.callEvent()) {
                    this.detectEquipmentUpdates();
                }
            }
            float f = this.isAutoSpinAttack() ? super.autoSpinAttackDmg : this.getAttackDamageFromAttributes();
            final ItemStack weaponItem = this.getWeaponItem();
            final DamageSource dmgSourceFinal;
            DamageSource damageSource = dmgSourceFinal = this.createAttackSource(weaponItem);
            final float attackStrengthScale = this.getAttackStrengthScale(0.5f);
            float f2 = attackStrengthScale * (this.getEnchantedDamage(target, f, damageSource) - f);
            if (!UniverseConfig.oldSharpnessDamageBuff) {
                f *= this.baseDamageScaleFactor();
            }
            else {
                f2 += CombatUtils.calculateLegacySharpnessDamage(this, weaponItem, damageSource);
            }
            this.onAttack();
            final float dmgFinal = f2;
            if (!this.deflectProjectile(target, () -> !CraftEventFactory.handleNonLivingEntityDamageEvent(target, dmgSourceFinal, dmgFinal, false))) {
                if (f > 0.0f || f2 > 0.0f) {
                    final boolean flag = attackStrengthScale > 0.9f;
                    boolean flag2;
                    if (this.isSprinting() && flag) {
                        if (!UniverseConfig.disableNewCombatSounds) {
                            this.playServerSideSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                        }
                        flag2 = true;
                    }
                    else {
                        flag2 = false;
                    }
                    f += weaponItem.getItem().getAttackDamageBonus(target, f, damageSource);
                    boolean flag3 = flag && this.canCriticalAttack(target);
                    flag3 = (flag3 && !this.level().paperConfig().entities.behavior.disablePlayerCrits);
                    if (flag3) {
                        damageSource = damageSource.critical();
                        f *= (float)UniverseConfig.criticalModifier;
                    }
                    final float f3 = f + f2;
                    final boolean isSweepAttack = !UniverseConfig.disableSweepingEdge && this.isSweepAttack(flag, flag3, flag2);
                    float f4 = 0.0f;
                    if (target instanceof final LivingEntity livingEntity) {
                        f4 = livingEntity.getHealth();
                    }
                    final Vec3 deltaMovement = target.getDeltaMovement();
                    final boolean flag4 = target.hurtOrSimulate(damageSource, f3);
                    if (flag4) {
                        this.causeExtraKnockback(target, this.getKnockback(target, damageSource) + (flag2 ? 0.5f : 0.0f), deltaMovement);
                        if (isSweepAttack) {
                            this.doSweepAttack(target, f, damageSource, attackStrengthScale);
                        }
                        if (!UniverseConfig.disableNewCombatParticles) {
                            this.attackVisualEffects(target, flag3, isSweepAttack, flag, false, f2);
                        }
                        this.setLastHurtMob(target);
                        this.itemAttackInteraction(target, weaponItem, damageSource, true);
                        this.damageStatsAndHearts(target, f4);
                        this.causeFoodExhaustion(this.level().spigotConfig.combatExhaustion, EntityExhaustionEvent.ExhaustionReason.ATTACK);
                    }
                    else if (!UniverseConfig.disableNewCombatSounds) {
                        this.playServerSideSound(SoundEvents.PLAYER_ATTACK_NODAMAGE);
                    }
                }
                this.lungeForwardMaybe();
            }
        }
    }
    
    private void playServerSideSound(final SoundEvent sound) {
        sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), 1.0f, 1.0f);
    }
    
    private DamageSource createAttackSource(final ItemStack stack) {
        return stack.getDamageSource(this, () -> this.damageSources().playerAttack(this));
    }
    
    private boolean cannotAttack(final Entity target) {
        return !target.isAttackable() || target.skipAttackInteraction(this);
    }
    
    private boolean deflectProjectile(final Entity target, final BooleanSupplier callEvent) {
        if (target.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE) && target instanceof Projectile) {
            final Projectile projectile = (Projectile)target;
            if (callEvent.getAsBoolean() && projectile.deflect(ProjectileDeflection.AIM_DEFLECT, this, (EntityReference<Entity>)EntityReference.of(this), true)) {
                this.makeSound(SoundEvents.PLAYER_ATTACK_NODAMAGE);
                return true;
            }
        }
        return false;
    }
    
    private boolean canCriticalAttack(final Entity target) {
        return super.fallDistance > 0.0 && !this.onGround() && !this.onClimbable() && !this.isInWater() && !this.isMobilityRestricted() && !this.isPassenger() && target instanceof LivingEntity && (!UniverseConfig.preventCriticalsIfSprinting || !this.isSprinting());
    }
    
    private boolean isSweepAttack(final boolean isStrong, final boolean isCritical, final boolean extraKnockback) {
        if (isStrong && !isCritical && !extraKnockback && this.onGround()) {
            final double d = this.getKnownMovement().horizontalDistanceSqr();
            final double d2 = this.getSpeed() * 2.5;
            if (d < Mth.square(d2)) {
                return this.getItemInHand(InteractionHand.MAIN_HAND).is(ItemTags.SWORDS);
            }
        }
        return false;
    }
    
    private void attackVisualEffects(final Entity target, final boolean isCritical, final boolean isSweep, final boolean isStrong, final boolean isStab, final float damageAmount) {
        if (isCritical) {
            this.playServerSideSound(SoundEvents.PLAYER_ATTACK_CRIT);
            this.crit(target);
        }
        if (!isCritical && !isSweep && !isStab) {
            this.playServerSideSound(isStrong ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK);
        }
        if (damageAmount > 0.0f) {
            this.magicCrit(target);
        }
    }
    
    private void damageStatsAndHearts(final Entity target, final float previousHealth) {
        if (target instanceof final LivingEntity livingEntity) {
            final float f = previousHealth - livingEntity.getHealth();
            this.awardStat(Stats.DAMAGE_DEALT, Math.round(f * 10.0f));
            if (this.level() instanceof ServerLevel && f > 2.0f) {
                final int i = (int)(f * 0.5);
                ((ServerLevel)this.level()).sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), i, 0.1, 0.0, 0.1, 0.2);
            }
        }
    }
    
    private void itemAttackInteraction(final Entity target, final ItemStack stack, final DamageSource damageSource, final boolean postAttackEffects) {
        Entity entity = target;
        if (target instanceof final EnderDragonPart enderDragonPart) {
            entity = enderDragonPart.parentMob;
        }
        boolean flag = false;
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (entity instanceof final LivingEntity livingEntity) {
                flag = stack.hurtEnemy(livingEntity, this);
            }
            if (postAttackEffects) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, target, damageSource, stack);
            }
        }
        if (!stack.isEmpty() && entity instanceof LivingEntity) {
            if (flag) {
                stack.postHurtEnemy((LivingEntity)entity, this);
            }
            if (stack.isEmpty()) {
                if (stack == this.getMainHandItem()) {
                    this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }
                else {
                    this.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                }
            }
        }
    }
    
    @Override
    public void causeExtraKnockback(final Entity target, final float strength, final Vec3 currentMovement) {
        if (strength > 0.0f) {
            if (target instanceof final LivingEntity livingEntity) {
                livingEntity.knockback(strength, Mth.sin(this.getYRot() * 0.017453292f), -Mth.cos(this.getYRot() * 0.017453292f), this, EntityKnockbackEvent.Cause.ENTITY_ATTACK);
            }
            else {
                target.push(-Mth.sin(this.getYRot() * 0.017453292f) * strength, 0.1, Mth.cos(this.getYRot() * 0.017453292f) * strength, this);
            }
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
            if (!this.level().paperConfig().misc.disableSprintInterruptionOnAttack) {
                this.setSprinting(false);
            }
        }
        if (target instanceof ServerPlayer && target.hurtMarked) {
            boolean cancelled = false;
            final org.bukkit.entity.Player player = (org.bukkit.entity.Player)target.getBukkitEntity();
            final Vector velocity = CraftVector.toBukkit(currentMovement);
            final PlayerVelocityEvent event = new PlayerVelocityEvent(player, velocity.clone());
            this.level().getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                cancelled = true;
            }
            else if (!velocity.equals(event.getVelocity())) {
                player.setVelocity(event.getVelocity());
            }
            if (!cancelled) {
                ((ServerPlayer)target).connection.send(new ClientboundSetEntityMotionPacket(target));
                target.hurtMarked = false;
                target.setDeltaMovement(currentMovement);
            }
        }
    }
    
    @Override
    public float getVoicePitch() {
        return 1.0f;
    }
    
    private void doSweepAttack(final Entity entity, final float damageAmount, final DamageSource damageSource, final float strengthScale) {
        this.playServerSideSound(SoundEvents.PLAYER_ATTACK_SWEEP);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final float var12 = 1.0f + (float)this.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * damageAmount;
            for (final LivingEntity livingEntity : this.level().getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(1.0, 0.25, 1.0))) {
                if (livingEntity != this && livingEntity != entity && !this.isAlliedTo(livingEntity)) {
                    if (livingEntity instanceof final ArmorStand armorStand) {
                        if (armorStand.isMarker()) {
                            continue;
                        }
                    }
                    if (this.distanceToSqr(livingEntity) >= 9.0) {
                        continue;
                    }
                    final float f1 = this.getEnchantedDamage(livingEntity, var12, damageSource) * strengthScale;
                    livingEntity.lastDamageCancelled = false;
                    if (!livingEntity.hurtServer(serverLevel, damageSource.knownCause(EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK), f1) || livingEntity.lastDamageCancelled) {
                        continue;
                    }
                    livingEntity.knockback(0.4000000059604645, Mth.sin(this.getYRot() * 0.017453292f), -Mth.cos(this.getYRot() * 0.017453292f), this, EntityKnockbackEvent.Cause.SWEEP_ATTACK);
                    EnchantmentHelper.doPostAttackEffects(serverLevel, livingEntity, damageSource);
                }
            }
            final double d = -Mth.sin(this.getYRot() * 0.017453292f);
            final double d2 = Mth.cos(this.getYRot() * 0.017453292f);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + d, this.getY(0.5), this.getZ() + d2, 0, d, 0.0, d2, 0.0);
        }
    }
    
    protected float getEnchantedDamage(final Entity entity, final float damage, final DamageSource damageSource) {
        return damage;
    }
    
    @Override
    protected void doAutoAttackOnTouch(final LivingEntity target) {
        this.attack(target);
    }
    
    public void crit(final Entity target) {
    }
    
    private float baseDamageScaleFactor() {
        final float attackStrengthScale = this.getAttackStrengthScale(0.5f);
        return 0.2f + attackStrengthScale * attackStrengthScale * 0.8f;
    }
    
    @Override
    public boolean stabAttack(final EquipmentSlot slot, final Entity target, float damageAmount, final boolean damage, final boolean knockback, final boolean dismount) {
        final boolean cannotAttack = this.cannotAttack(target);
        final PrePlayerAttackEntityEvent playerAttackEntityEvent = new PrePlayerAttackEntityEvent((org.bukkit.entity.Player)this.getBukkitEntity(), target.getBukkitEntity(), !cannotAttack);
        if (!playerAttackEntityEvent.callEvent() || cannotAttack) {
            return false;
        }
        final ItemStack itemBySlot = this.getItemBySlot(slot);
        final DamageSource damageSource = this.createAttackSource(itemBySlot);
        float f = this.getEnchantedDamage(target, damageAmount, damageSource) - damageAmount;
        if (!this.isUsingItem() || this.getUsedItemHand().asEquipmentSlot() != slot) {
            f *= this.getAttackStrengthScale(0.5f);
            damageAmount *= this.baseDamageScaleFactor();
        }
        final float dmgFinal = f;
        if (knockback && this.deflectProjectile(target, () -> !CraftEventFactory.handleNonLivingEntityDamageEvent(target, damageSource, dmgFinal, false))) {
            return true;
        }
        final float f2 = damage ? (damageAmount + f) : 0.0f;
        float f3 = 0.0f;
        if (target instanceof final LivingEntity livingEntity) {
            f3 = livingEntity.getHealth();
        }
        final Vec3 deltaMovement = target.getDeltaMovement();
        final boolean flag = damage && target.hurtOrSimulate(damageSource, f2);
        if (knockback) {
            this.causeExtraKnockback(target, 0.4f + this.getKnockback(target, damageSource), deltaMovement);
        }
        boolean flag2 = false;
        if (dismount && target.isPassenger()) {
            flag2 = true;
            target.stopRiding();
        }
        if (!flag && !knockback && !flag2) {
            return false;
        }
        if (!UniverseConfig.disableNewCombatParticles) {
            this.attackVisualEffects(target, false, false, damage, true, f);
        }
        this.setLastHurtMob(target);
        this.itemAttackInteraction(target, itemBySlot, damageSource, flag);
        this.damageStatsAndHearts(target, f3);
        this.causeFoodExhaustion(this.level().spigotConfig.combatExhaustion, EntityExhaustionEvent.ExhaustionReason.ATTACK);
        return true;
    }
    
    public void magicCrit(final Entity target) {
    }
    
    @Override
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause eventCause) {
        super.remove(reason, eventCause);
        this.inventoryMenu.removed(this);
        if (this.hasContainerOpen()) {
            this.doCloseContainer();
        }
    }
    
    @Override
    public boolean isClientAuthoritative() {
        return true;
    }
    
    @Override
    protected boolean isLocalClientAuthoritative() {
        return this.isLocalPlayer();
    }
    
    public boolean isLocalPlayer() {
        return false;
    }
    
    @Override
    public boolean canSimulateMovement() {
        return true;
    }
    
    @Override
    public boolean isEffectiveAi() {
        return true;
    }
    
    public GameProfile getGameProfile() {
        return this.gameProfile;
    }
    
    public NameAndId nameAndId() {
        return new NameAndId(this.gameProfile);
    }
    
    public Inventory getInventory() {
        return this.inventory;
    }
    
    public Abilities getAbilities() {
        return this.abilities;
    }
    
    @Override
    public boolean hasInfiniteMaterials() {
        return this.abilities.instabuild;
    }
    
    public boolean preventsBlockDrops() {
        return this.abilities.instabuild;
    }
    
    public void updateTutorialInventoryAction(final ItemStack carried, final ItemStack clicked, final ClickAction action) {
    }
    
    public boolean hasContainerOpen() {
        return this.containerMenu != this.inventoryMenu;
    }
    
    public boolean canDropItems() {
        return true;
    }
    
    public Either<BedSleepingProblem, Unit> startSleepInBed(final BlockPos bedPos) {
        return this.startSleepInBed(bedPos, false);
    }
    
    public Either<BedSleepingProblem, Unit> startSleepInBed(final BlockPos bedPos, final boolean force) {
        this.startSleeping(bedPos);
        this.sleepCounter = 0;
        return Either.right(Unit.INSTANCE);
    }
    
    public void stopSleepInBed(final boolean wakeImmediately, final boolean updateLevelForSleepingPlayers) {
        super.stopSleeping();
        if (this.level() instanceof ServerLevel && updateLevelForSleepingPlayers) {
            ((ServerLevel)this.level()).updateSleepingPlayerList();
        }
        this.sleepCounter = (wakeImmediately ? 0 : 100);
    }
    
    @Override
    public void stopSleeping() {
        this.stopSleepInBed(true, true);
    }
    
    public boolean isSleepingLongEnough() {
        return this.isSleeping() && this.sleepCounter >= 100;
    }
    
    public int getSleepTimer() {
        return this.sleepCounter;
    }
    
    public void displayClientMessage(final Component message, final boolean overlay) {
    }
    
    public void awardStat(final Identifier statKey) {
        this.awardStat(Stats.CUSTOM.get(statKey));
    }
    
    public void awardStat(final Identifier stat, final int increment) {
        this.awardStat(Stats.CUSTOM.get(stat), increment);
    }
    
    public void awardStat(final Stat<?> stat) {
        this.awardStat(stat, 1);
    }
    
    public void awardStat(final Stat<?> stat, final int increment) {
    }
    
    public void resetStat(final Stat<?> stat) {
    }
    
    public int awardRecipes(final Collection<RecipeHolder<?>> recipes) {
        return 0;
    }
    
    public void triggerRecipeCrafted(final RecipeHolder<?> recipe, final List<ItemStack> items) {
    }
    
    public void awardRecipesByKey(final List<ResourceKey<Recipe<?>>> recipes) {
    }
    
    public int resetRecipes(final Collection<RecipeHolder<?>> recipes) {
        return 0;
    }
    
    @Override
    public void travel(final Vec3 travelVector) {
        if (this.isPassenger()) {
            super.travel(travelVector);
        }
        else {
            if (this.isSwimming()) {
                final double d = this.getLookAngle().y;
                final double d2 = (d < -0.2) ? 0.085 : 0.06;
                if (d <= 0.0 || super.jumping || !this.level().getFluidState(BlockPos.containing(this.getX(), this.getY() + 1.0 - 0.1, this.getZ())).isEmpty()) {
                    final Vec3 deltaMovement = this.getDeltaMovement();
                    this.setDeltaMovement(deltaMovement.add(0.0, (d - deltaMovement.y) * d2, 0.0));
                }
            }
            if (this.getAbilities().flying) {
                final double d = this.getDeltaMovement().y;
                super.travel(travelVector);
                this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, d * 0.6));
            }
            else {
                super.travel(travelVector);
            }
        }
    }
    
    @Override
    protected boolean canGlide() {
        return !this.abilities.flying && super.canGlide();
    }
    
    @Override
    public void updateSwimming() {
        if (this.abilities.flying) {
            this.setSwimming(false);
        }
        else if (this.isSwimming()) {
            this.setSwimming(this.isSprinting() && this.isInWater() && !this.isPassenger());
        }
        else {
            this.setSwimming(this.isSprinting() && this.isUnderWater() && !this.isPassenger() && this.level().getFluidState(super.blockPosition).is(FluidTags.WATER));
        }
    }
    
    protected boolean freeAt(final BlockPos pos) {
        return !this.level().getBlockState(pos).isSuffocating(this.level(), pos);
    }
    
    @Override
    public float getSpeed() {
        return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (this.abilities.mayfly && !this.flyingFallDamage.toBooleanOrElse(false)) {
            return false;
        }
        if (fallDistance >= 2.0) {
            this.awardStat(Stats.FALL_ONE_CM, (int)Math.round(fallDistance * 100.0));
        }
        final boolean flag = this.currentImpulseImpactPos != null && this.ignoreFallDamageFromCurrentImpulse;
        double min;
        if (flag) {
            min = Math.min(fallDistance, this.currentImpulseImpactPos.y - this.getY());
            final boolean flag2 = min <= 0.0;
            if (flag2) {
                this.resetCurrentImpulseContext();
            }
            else {
                this.tryResetCurrentImpulseContext();
            }
        }
        else {
            min = fallDistance;
        }
        if (min > 0.0 && super.causeFallDamage(min, damageMultiplier, damageSource)) {
            this.resetCurrentImpulseContext();
            return true;
        }
        this.propagateFallToPassengers(fallDistance, damageMultiplier, damageSource);
        return false;
    }
    
    public boolean tryToStartFallFlying() {
        if (!this.isFallFlying() && this.canGlide() && !this.isInWater()) {
            this.startFallFlying();
            return true;
        }
        return false;
    }
    
    public void startFallFlying() {
        if (!CraftEventFactory.callToggleGlideEvent(this, true).isCancelled()) {
            this.setSharedFlag(7, true);
        }
        else {
            this.setSharedFlag(7, true);
            this.setSharedFlag(7, false);
        }
    }
    
    @Override
    protected void doWaterSplashEffect() {
        if (!this.isSpectator()) {
            super.doWaterSplashEffect();
        }
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        if (this.isInWater()) {
            this.waterSwimSound();
            this.playMuffledStepSound(state);
        }
        else {
            final BlockPos primaryStepSoundBlockPos = this.getPrimaryStepSoundBlockPos(pos);
            if (!pos.equals(primaryStepSoundBlockPos)) {
                final BlockState blockState = this.level().getBlockState(primaryStepSoundBlockPos);
                if (blockState.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
                    this.playCombinationStepSounds(blockState, state);
                }
                else {
                    super.playStepSound(primaryStepSoundBlockPos, blockState);
                }
            }
            else {
                super.playStepSound(pos, state);
            }
        }
    }
    
    @Override
    public Fallsounds getFallSounds() {
        return new Fallsounds(SoundEvents.PLAYER_SMALL_FALL, SoundEvents.PLAYER_BIG_FALL);
    }
    
    @Override
    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource) {
        this.awardStat(Stats.ENTITY_KILLED.get(entity.getType()));
        return true;
    }
    
    @Override
    public void makeStuckInBlock(final BlockState state, final Vec3 motionMultiplier) {
        if (!this.abilities.flying) {
            super.makeStuckInBlock(state, motionMultiplier);
        }
        this.tryResetCurrentImpulseContext();
    }
    
    public void giveExperiencePoints(final int xpPoints) {
        this.increaseScore(xpPoints);
        this.experienceProgress += xpPoints / (float)this.getXpNeededForNextLevel();
        this.totalExperience = Mth.clamp(this.totalExperience + xpPoints, 0, Integer.MAX_VALUE);
        while (this.experienceProgress < 0.0f) {
            final float f = this.experienceProgress * this.getXpNeededForNextLevel();
            if (this.experienceLevel > 0) {
                this.giveExperienceLevels(-1);
                this.experienceProgress = 1.0f + f / this.getXpNeededForNextLevel();
            }
            else {
                this.giveExperienceLevels(-1);
                this.experienceProgress = 0.0f;
            }
        }
        while (this.experienceProgress >= 1.0f) {
            this.experienceProgress = (this.experienceProgress - 1.0f) * this.getXpNeededForNextLevel();
            this.giveExperienceLevels(1);
            this.experienceProgress /= this.getXpNeededForNextLevel();
        }
    }
    
    public int getEnchantmentSeed() {
        return this.enchantmentSeed;
    }
    
    public void onEnchantmentPerformed(final ItemStack enchantedItem, final int levelCost) {
        this.experienceLevel -= levelCost;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0f;
            this.totalExperience = 0;
        }
        this.enchantmentSeed = super.random.nextInt();
    }
    
    public void giveExperienceLevels(final int levels) {
        this.experienceLevel = IntMath.saturatedAdd(this.experienceLevel, levels);
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0f;
            this.totalExperience = 0;
        }
        if (levels > 0 && this.experienceLevel % 5 == 0 && this.lastLevelUpTime < super.tickCount - 100.0f) {
            final float f = (this.experienceLevel > 30) ? 1.0f : (this.experienceLevel / 30.0f);
            sendSoundEffect(this, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_LEVELUP, this.getSoundSource(), f * 0.75f, 1.0f);
            this.lastLevelUpTime = super.tickCount;
        }
    }
    
    public int getXpNeededForNextLevel() {
        if (this.experienceLevel >= 30) {
            return 112 + (this.experienceLevel - 30) * 9;
        }
        return (this.experienceLevel >= 15) ? (37 + (this.experienceLevel - 15) * 5) : (7 + this.experienceLevel * 2);
    }
    
    private static void sendSoundEffect(final Player fromEntity, final double x, final double y, final double z, final SoundEvent soundEffect, final SoundSource soundCategory, final float volume, final float pitch) {
        fromEntity.level().playSound(fromEntity, x, y, z, soundEffect, soundCategory, volume, pitch);
        if (fromEntity instanceof final ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEffect), soundCategory, x, y, z, volume, pitch, fromEntity.random.nextLong()));
        }
    }
    
    public void causeFoodExhaustion(final float exhaustion) {
        this.causeFoodExhaustion(exhaustion, EntityExhaustionEvent.ExhaustionReason.UNKNOWN);
    }
    
    public void causeFoodExhaustion(final float exhaustion, final EntityExhaustionEvent.ExhaustionReason reason) {
        if (!this.abilities.invulnerable && !this.level().isClientSide()) {
            final EntityExhaustionEvent event = CraftEventFactory.callPlayerExhaustionEvent(this, reason, exhaustion);
            if (!event.isCancelled()) {
                this.foodData.addExhaustion(event.getExhaustion());
            }
        }
    }
    
    @Override
    public void lungeForwardMaybe() {
        if (this.hasEnoughFoodToDoExhaustiveManoeuvres()) {
            super.lungeForwardMaybe();
        }
    }
    
    protected boolean hasEnoughFoodToDoExhaustiveManoeuvres() {
        return this.getFoodData().hasEnoughFood() || this.getAbilities().mayfly;
    }
    
    public Optional<WardenSpawnTracker> getWardenSpawnTracker() {
        return Optional.empty();
    }
    
    public FoodData getFoodData() {
        return this.foodData;
    }
    
    public boolean canEat(final boolean canAlwaysEat) {
        return this.abilities.invulnerable || canAlwaysEat || this.foodData.needsFood();
    }
    
    public boolean isHurt() {
        return this.getHealth() > 0.0f && this.getHealth() < this.getMaxHealth();
    }
    
    public boolean mayBuild() {
        return this.abilities.mayBuild;
    }
    
    public boolean mayUseItemAt(final BlockPos pos, final Direction facing, final ItemStack stack) {
        if (this.abilities.mayBuild) {
            return true;
        }
        final BlockPos blockPos = pos.relative(facing.getOpposite());
        final BlockInWorld blockInWorld = new BlockInWorld(this.level(), blockPos, false);
        return stack.canPlaceOnBlockInAdventureMode(blockInWorld);
    }
    
    @Override
    protected int getBaseExperienceReward(final ServerLevel level) {
        return (!level.getGameRules().get(GameRules.KEEP_INVENTORY) && !this.isSpectator()) ? Math.min(this.experienceLevel * 7, 100) : 0;
    }
    
    @Override
    protected boolean isAlwaysExperienceDropper() {
        return true;
    }
    
    @Override
    public boolean shouldShowName() {
        return true;
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return (this.abilities.flying || (this.onGround() && this.isDiscrete())) ? MovementEmission.NONE : MovementEmission.ALL;
    }
    
    public void onUpdateAbilities() {
    }
    
    @Override
    public Component getName() {
        return Component.literal(this.gameProfile.name());
    }
    
    @Override
    public String getPlainTextName() {
        return this.gameProfile.name();
    }
    
    public PlayerEnderChestContainer getEnderChestInventory() {
        return this.enderChestInventory;
    }
    
    @Override
    protected boolean doesEmitEquipEvent(final EquipmentSlot slot) {
        return slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }
    
    public boolean addItem(final ItemStack stack) {
        return this.inventory.add(stack);
    }
    
    public abstract GameType gameMode();
    
    @Override
    public boolean isSpectator() {
        return this.gameMode() == GameType.SPECTATOR;
    }
    
    @Override
    public boolean canBeHitByProjectile() {
        return !this.isSpectator() && super.canBeHitByProjectile();
    }
    
    @Override
    public boolean isSwimming() {
        return !this.abilities.flying && !this.isSpectator() && this.getSharedFlag(4);
    }
    
    @Override
    public boolean isSprinting() {
        return this.getSharedFlag(3);
    }
    
    @Override
    public boolean isSleeping() {
        return this.getSleepingPos().isPresent();
    }
    
    @Override
    public Optional<BlockPos> getSleepingPos() {
        return super.entityData.get(LivingEntity.SLEEPING_POS_ID);
    }
    
    @Override
    public boolean checkBedExists() {
        return this.getSleepingPos().map(pos -> this.level().getBlockState(pos).getBlock() instanceof BedBlock).orElse(false);
    }
    
    @Override
    public PlayerTeam getTeam() {
        final Scoreboard scoreboard = super.level.getScoreboard();
        if (scoreboard.playerTeamSnapshotVersion == super.playerTeamSnapshotVersion) {
            return super.playerTeam;
        }
        super.playerTeamSnapshotVersion = scoreboard.playerTeamSnapshotVersion;
        return super.playerTeam = scoreboard.getPlayersTeam(this.getScoreboardName());
    }
    
    public boolean isCreative() {
        return this.gameMode() == GameType.CREATIVE;
    }
    
    @Override
    public boolean isPushedByFluid() {
        return !this.abilities.flying;
    }
    
    @Override
    public Component getDisplayName() {
        final MutableComponent mutableComponent = PlayerTeam.formatNameForTeam(this.getTeam(), this.getName());
        return this.decorateDisplayNameComponent(mutableComponent);
    }
    
    private MutableComponent decorateDisplayNameComponent(final MutableComponent displayName) {
        final String string = this.getGameProfile().name();
        return displayName.withStyle(style -> style.withClickEvent(new ClickEvent.SuggestCommand("/tell " + string)).withHoverEvent(this.createHoverEvent()).withInsertion(string));
    }
    
    @Override
    public String getScoreboardName() {
        return this.getGameProfile().name();
    }
    
    @Override
    protected void internalSetAbsorptionAmount(final float absorptionAmount) {
        this.getEntityData().set(Player.DATA_PLAYER_ABSORPTION_ID, absorptionAmount);
    }
    
    @Override
    public float getAbsorptionAmount() {
        return this.getEntityData().get(Player.DATA_PLAYER_ABSORPTION_ID);
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        if (slot == 499) {
            return new SlotAccess() {
                @Override
                public ItemStack get() {
                    return Player.this.containerMenu.getCarried();
                }
                
                @Override
                public boolean set(final ItemStack carried) {
                    Player.this.containerMenu.setCarried(carried);
                    return true;
                }
            };
        }
        final int i = slot - 500;
        if (i >= 0 && i < 4) {
            return new SlotAccess() {
                @Override
                public ItemStack get() {
                    return Player.this.inventoryMenu.getCraftSlots().getItem(i);
                }
                
                @Override
                public boolean set(final ItemStack carried) {
                    Player.this.inventoryMenu.getCraftSlots().setItem(i, carried);
                    Player.this.inventoryMenu.slotsChanged(Player.this.inventory);
                    return true;
                }
            };
        }
        if (slot >= 0 && slot < this.inventory.getNonEquipmentItems().size()) {
            return this.inventory.getSlot(slot);
        }
        final int i2 = slot - 200;
        return (i2 >= 0 && i2 < this.enderChestInventory.getContainerSize()) ? this.enderChestInventory.getSlot(i2) : super.getSlot(slot);
    }
    
    public boolean isReducedDebugInfo() {
        return this.reducedDebugInfo;
    }
    
    public void setReducedDebugInfo(final boolean reducedDebugInfo) {
        this.reducedDebugInfo = reducedDebugInfo;
    }
    
    @Override
    public void setRemainingFireTicks(final int ticks) {
        super.setRemainingFireTicks(this.abilities.invulnerable ? Math.min(ticks, 1) : ticks);
    }
    
    protected static Optional<Parrot.Variant> extractParrotVariant(final CompoundTag tag) {
        if (!tag.isEmpty()) {
            final EntityType<?> entityType = tag.read("id", EntityType.CODEC).orElse(null);
            if (entityType == EntityType.PARROT) {
                return tag.read("Variant", Parrot.Variant.LEGACY_CODEC);
            }
        }
        return Optional.empty();
    }
    
    protected static OptionalInt convertParrotVariant(final Optional<Parrot.Variant> variant) {
        return variant.map(variant1 -> OptionalInt.of(variant1.getId())).orElse(OptionalInt.empty());
    }
    
    private static Optional<Parrot.Variant> convertParrotVariant(final OptionalInt variantId) {
        return variantId.isPresent() ? Optional.of(Parrot.Variant.byId(variantId.getAsInt())) : Optional.empty();
    }
    
    public void setShoulderParrotLeft(final Optional<Parrot.Variant> variant) {
        super.entityData.set(Player.DATA_SHOULDER_PARROT_LEFT, convertParrotVariant(variant));
    }
    
    public Optional<Parrot.Variant> getShoulderParrotLeft() {
        return convertParrotVariant(super.entityData.get(Player.DATA_SHOULDER_PARROT_LEFT));
    }
    
    public void setShoulderParrotRight(final Optional<Parrot.Variant> variant) {
        super.entityData.set(Player.DATA_SHOULDER_PARROT_RIGHT, convertParrotVariant(variant));
    }
    
    public Optional<Parrot.Variant> getShoulderParrotRight() {
        return convertParrotVariant(super.entityData.get(Player.DATA_SHOULDER_PARROT_RIGHT));
    }
    
    public float getCurrentItemAttackStrengthDelay() {
        return UniverseConfig.disableHitDelay ? 0.0f : ((float)(1.0 / this.getAttributeValue(Attributes.ATTACK_SPEED) * 20.0));
    }
    
    public boolean cannotAttackWithItem(final ItemStack stack, final int adjustTicks) {
        final float orDefault = stack.getOrDefault(DataComponents.MINIMUM_ATTACK_CHARGE, 0.0f);
        final float f = (super.attackStrengthTicker + adjustTicks) / this.getCurrentItemAttackStrengthDelay();
        return orDefault > 0.0f && f < orDefault;
    }
    
    public float getAttackStrengthScale(final float adjustTicks) {
        return UniverseConfig.disableHitDelay ? 1.0f : Mth.clamp((super.attackStrengthTicker + adjustTicks) / this.getCurrentItemAttackStrengthDelay(), 0.0f, 1.0f);
    }
    
    public float getItemSwapScale(final float adjustTicks) {
        return Mth.clamp((super.itemSwapTicker + adjustTicks) / this.getCurrentItemAttackStrengthDelay(), 0.0f, 1.0f);
    }
    
    public void resetAttackStrengthTicker() {
        super.attackStrengthTicker = 0;
        super.itemSwapTicker = 0;
    }
    
    @Override
    public void onAttack() {
        super.onAttack();
    }
    
    public void resetOnlyAttackStrengthTicker() {
        super.attackStrengthTicker = 0;
    }
    
    public ItemCooldowns getCooldowns() {
        return this.cooldowns;
    }
    
    @Override
    protected float getBlockSpeedFactor() {
        return (!this.abilities.flying && !this.isFallFlying()) ? super.getBlockSpeedFactor() : 1.0f;
    }
    
    @Override
    public float getLuck() {
        return (float)this.getAttributeValue(Attributes.LUCK);
    }
    
    public boolean canUseGameMasterBlocks() {
        return this.abilities.instabuild && this.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }
    
    public PermissionSet permissions() {
        return PermissionSet.NO_PERMISSIONS;
    }
    
    @Override
    public ImmutableList<Pose> getDismountPoses() {
        return ImmutableList.of(Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING);
    }
    
    protected boolean tryReadyArrow(final ItemStack bow, final ItemStack itemstack, final MutableBoolean cancelled) {
        if (this instanceof final ServerPlayer serverPlayer) {
            final boolean notCancelled = new PlayerReadyArrowEvent(serverPlayer.getBukkitEntity(), CraftItemStack.asCraftMirror(bow), CraftItemStack.asCraftMirror(itemstack)).callEvent();
            if (!notCancelled) {
                cancelled.setValue(true);
            }
            return notCancelled;
        }
        return true;
    }
    
    @Override
    public ItemStack getProjectile(final ItemStack shootable) {
        if (!(shootable.getItem() instanceof ProjectileWeaponItem)) {
            return ItemStack.EMPTY;
        }
        final MutableBoolean anyEventCancelled = new MutableBoolean();
        ItemStack item = null;
        Predicate<ItemStack> supportedHeldProjectiles = ((ProjectileWeaponItem)shootable.getItem()).getSupportedHeldProjectiles().and(item -> this.tryReadyArrow(shootable, item, anyEventCancelled));
        final ItemStack heldProjectile = ProjectileWeaponItem.getHeldProjectile(this, supportedHeldProjectiles);
        if (!heldProjectile.isEmpty()) {
            return heldProjectile;
        }
        supportedHeldProjectiles = ((ProjectileWeaponItem)shootable.getItem()).getAllSupportedProjectiles().and(item -> this.tryReadyArrow(shootable, item, anyEventCancelled));
        for (int i = 0; i < this.inventory.getContainerSize(); ++i) {
            item = this.inventory.getItem(i);
            if (supportedHeldProjectiles.test(item)) {
                return item;
            }
        }
        if (anyEventCancelled.booleanValue() && !this.abilities.instabuild && this instanceof ServerPlayer) {
            final ServerPlayer player = (ServerPlayer)this;
            this.resyncUsingItem(player);
        }
        return this.hasInfiniteMaterials() ? new ItemStack(Items.ARROW) : ItemStack.EMPTY;
    }
    
    @Override
    public Vec3 getRopeHoldPosition(final float partialTick) {
        final double d = 0.22 * ((this.getMainArm() == HumanoidArm.RIGHT) ? -1.0 : 1.0);
        final float f = Mth.lerp(partialTick * 0.5f, this.getXRot(), super.xRotO) * 0.017453292f;
        final float f2 = Mth.lerp(partialTick, super.yBodyRotO, super.yBodyRot) * 0.017453292f;
        if (this.isFallFlying() || this.isAutoSpinAttack()) {
            final Vec3 viewVector = this.getViewVector(partialTick);
            final Vec3 deltaMovement = this.getDeltaMovement();
            final double d2 = deltaMovement.horizontalDistanceSqr();
            final double d3 = viewVector.horizontalDistanceSqr();
            float f3;
            if (d2 > 0.0 && d3 > 0.0) {
                final double d4 = (deltaMovement.x * viewVector.x + deltaMovement.z * viewVector.z) / Math.sqrt(d2 * d3);
                final double d5 = deltaMovement.x * viewVector.z - deltaMovement.z * viewVector.x;
                f3 = (float)(Math.signum(d5) * Math.acos(d4));
            }
            else {
                f3 = 0.0f;
            }
            return this.getPosition(partialTick).add(new Vec3(d, -0.11, 0.85).zRot(-f3).xRot(-f).yRot(-f2));
        }
        if (this.isVisuallySwimming()) {
            return this.getPosition(partialTick).add(new Vec3(d, 0.2, -0.15).xRot(-f).yRot(-f2));
        }
        final double d6 = this.getBoundingBox().getYsize() - 1.0;
        final double d2 = this.isCrouching() ? -0.2 : 0.07;
        return this.getPosition(partialTick).add(new Vec3(d, d6, d2).yRot(-f2));
    }
    
    @Override
    public boolean isAlwaysTicking() {
        return true;
    }
    
    public boolean isScoping() {
        return this.isUsingItem() && this.getUseItem().is(Items.SPYGLASS);
    }
    
    @Override
    public boolean shouldBeSaved() {
        return false;
    }
    
    public Optional<GlobalPos> getLastDeathLocation() {
        return this.lastDeathLocation;
    }
    
    public void setLastDeathLocation(final Optional<GlobalPos> lastDeathLocation) {
        this.lastDeathLocation = lastDeathLocation;
    }
    
    @Override
    public float getHurtDir() {
        return this.hurtDir;
    }
    
    @Override
    public void animateHurt(final float yaw) {
        super.animateHurt(yaw);
        this.hurtDir = yaw;
    }
    
    public boolean isMobilityRestricted() {
        return this.hasEffect(MobEffects.BLINDNESS);
    }
    
    @Override
    public boolean canSprint() {
        return true;
    }
    
    @Override
    protected float getFlyingSpeed() {
        if (this.abilities.flying && !this.isPassenger()) {
            return this.isSprinting() ? (this.abilities.getFlyingSpeed() * 2.0f) : this.abilities.getFlyingSpeed();
        }
        return this.isSprinting() ? 0.025999999f : 0.02f;
    }
    
    @Override
    public boolean hasContainerOpen(final ContainerOpenersCounter openersCounter, final BlockPos pos) {
        return openersCounter.isOwnContainer(this);
    }
    
    @Override
    public double getContainerInteractionRange() {
        return this.blockInteractionRange();
    }
    
    public double blockInteractionRange() {
        return this.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
    }
    
    public double entityInteractionRange() {
        return this.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
    }
    
    public boolean isWithinEntityInteractionRange(final Entity entity, final double buffer) {
        return !entity.isRemoved() && this.isWithinEntityInteractionRange(entity.getBoundingBox(), buffer);
    }
    
    public boolean isWithinEntityInteractionRange(final AABB aabb, final double buffer) {
        final double d = this.entityInteractionRange() + buffer;
        final double d2 = aabb.distanceToSqr(this.getEyePosition());
        return d2 < d * d;
    }
    
    public boolean isWithinAttackRange(final AABB aabb, final double buffer) {
        return this.entityAttackRange().isInRange(this, aabb, buffer);
    }
    
    public boolean isWithinBlockInteractionRange(final BlockPos pos, final double buffer) {
        final double d = this.blockInteractionRange() + buffer;
        return new AABB(pos).distanceToSqr(this.getEyePosition()) < d * d;
    }
    
    public void setIgnoreFallDamageFromCurrentImpulse(final boolean ignoreFallDamageFromCurrentImpulse) {
        this.ignoreFallDamageFromCurrentImpulse = ignoreFallDamageFromCurrentImpulse;
        if (ignoreFallDamageFromCurrentImpulse) {
            this.applyPostImpulseGraceTime(40);
        }
        else {
            this.currentImpulseContextResetGraceTime = 0;
        }
    }
    
    public void applyPostImpulseGraceTime(final int ticks) {
        this.currentImpulseContextResetGraceTime = Math.max(this.currentImpulseContextResetGraceTime, ticks);
    }
    
    public boolean isIgnoringFallDamageFromCurrentImpulse() {
        return this.ignoreFallDamageFromCurrentImpulse;
    }
    
    public void tryResetCurrentImpulseContext() {
        if (this.currentImpulseContextResetGraceTime == 0) {
            this.resetCurrentImpulseContext();
        }
    }
    
    public boolean isInPostImpulseGraceTime() {
        return this.currentImpulseContextResetGraceTime > 0;
    }
    
    public void resetCurrentImpulseContext() {
        this.currentImpulseContextResetGraceTime = 0;
        this.currentExplosionCause = null;
        this.currentImpulseImpactPos = null;
        this.ignoreFallDamageFromCurrentImpulse = false;
    }
    
    public boolean shouldRotateWithMinecart() {
        return false;
    }
    
    @Override
    public boolean onClimbable() {
        return !this.abilities.flying && super.onClimbable();
    }
    
    public String debugInfo() {
        return MoreObjects.toStringHelper(this).add("name", (Object)this.getPlainTextName()).add("id", this.getId()).add("pos", (Object)this.position()).add("mode", (Object)this.gameMode()).add("permission", (Object)this.permissions()).toString();
    }
    
    static {
        DATA_PLAYER_ABSORPTION_ID = SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);
        DATA_SCORE_ID = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);
        DATA_SHOULDER_PARROT_LEFT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
        DATA_SHOULDER_PARROT_RIGHT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
    }
    
    record BedSleepingProblem(Component message) {
        public static final BedSleepingProblem TOO_FAR_AWAY;
        public static final BedSleepingProblem OBSTRUCTED;
        public static final BedSleepingProblem OTHER_PROBLEM;
        public static final BedSleepingProblem NOT_SAFE;
        public static final BedSleepingProblem EXPLOSION;
        
        static {
            TOO_FAR_AWAY = new BedSleepingProblem(Component.translatable("block.minecraft.bed.too_far_away"));
            OBSTRUCTED = new BedSleepingProblem(Component.translatable("block.minecraft.bed.obstructed"));
            OTHER_PROBLEM = new BedSleepingProblem(null);
            NOT_SAFE = new BedSleepingProblem(Component.translatable("block.minecraft.bed.not_safe"));
            EXPLOSION = new BedSleepingProblem(null);
        }
    }
}
