// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.villager;

import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import com.google.common.collect.ImmutableMap;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.ai.gossip.GossipType;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.sensing.GolemSensor;
import net.minecraft.util.SpawnUtil;
import net.minecraft.SharedConstants;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.concurrentutil.util.Priority;
import com.universeprojects.config.UniverseConfig;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import org.spigotmc.SpigotConfig;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.item.trading.MerchantOffers;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.event.entity.VillagerReplenishTradeEvent;
import java.util.Iterator;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import java.util.function.BiPredicate;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.player.Player;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.item.Item;
import java.util.Map;
import net.minecraft.network.syncher.EntityDataAccessor;
import org.slf4j.Logger;
import net.minecraft.world.entity.ReputationEventHandler;

public class Villager extends AbstractVillager implements ReputationEventHandler, VillagerDataHolder
{
    private static final Logger LOGGER;
    public static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA;
    public static final int BREEDING_FOOD_THRESHOLD = 12;
    public static final Map<Item, Integer> FOOD_POINTS;
    public static final Item[] FOOD_POINTS_KEY_ARRAY;
    private static final int TRADES_PER_LEVEL = 2;
    private static final int MAX_GOSSIP_TOPICS = 10;
    private static final int GOSSIP_COOLDOWN = 1200;
    private static final int GOSSIP_DECAY_INTERVAL = 24000;
    private static final int HOW_FAR_AWAY_TO_TALK_TO_OTHER_VILLAGERS_ABOUT_GOLEMS = 10;
    private static final int HOW_MANY_VILLAGERS_NEED_TO_AGREE_TO_SPAWN_A_GOLEM = 5;
    private static final long TIME_SINCE_SLEEPING_FOR_GOLEM_SPAWNING = 24000L;
    @VisibleForTesting
    public static final float SPEED_MODIFIER = 0.5f;
    private static final int DEFAULT_XP = 0;
    private static final byte DEFAULT_FOOD_LEVEL = 0;
    private static final int DEFAULT_LAST_RESTOCK = 0;
    private static final int DEFAULT_LAST_GOSSIP_DECAY = 0;
    private static final int DEFAULT_RESTOCKS_TODAY = 0;
    private static final boolean DEFAULT_ASSIGN_PROFESSION_WHEN_SPAWNED = false;
    private int updateMerchantTimer;
    private boolean increaseProfessionLevelOnUpdate;
    private Player lastTradedPlayer;
    private boolean chasing;
    private int foodLevel;
    private final GossipContainer gossips;
    private long lastGossipTime;
    private long lastGossipDecayTime;
    private int villagerXp;
    private long lastRestockGameTime;
    public int numberOfRestocksToday;
    private long lastRestockCheckDay;
    private boolean assignProfessionWhenSpawned;
    public long nextGolemPanic;
    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES;
    private static final ImmutableList<SensorType<? extends Sensor<? super Villager>>> SENSOR_TYPES;
    public static final Map<MemoryModuleType<GlobalPos>, BiPredicate<Villager, Holder<PoiType>>> POI_MEMORIES;
    private boolean isLobotomized;
    private int notLobotomizedCount;
    
    public Villager(final EntityType<? extends Villager> type, final Level level) {
        this(type, level, VillagerType.PLAINS);
    }
    
    public Villager(final EntityType<? extends Villager> type, final Level level, final ResourceKey<VillagerType> villagerType) {
        this(type, level, level.registryAccess().getOrThrow(villagerType));
    }
    
    public Villager(final EntityType<? extends Villager> type, final Level level, final Holder<VillagerType> villagerType) {
        super(type, level);
        this.foodLevel = 0;
        this.gossips = new GossipContainer();
        this.lastGossipDecayTime = 0L;
        this.villagerXp = 0;
        this.lastRestockGameTime = 0L;
        this.numberOfRestocksToday = 0;
        this.assignProfessionWhenSpawned = false;
        this.nextGolemPanic = -1L;
        this.isLobotomized = false;
        this.notLobotomizedCount = 0;
        this.getNavigation().setCanOpenDoors(true);
        this.getNavigation().setCanFloat(true);
        this.getNavigation().setRequiredPathLength(48.0f);
        this.setCanPickUpLoot(true);
        this.setVillagerData(this.getVillagerData().withType(villagerType).withProfession(level.registryAccess(), VillagerProfession.NONE));
    }
    
    public boolean isLobotomized() {
        return this.isLobotomized;
    }
    
    private boolean checkLobotomized() {
        int interval = this.level().purpurConfig.villagerLobotomizeCheckInterval;
        final boolean shouldCheckForTradeLocked = this.level().purpurConfig.villagerLobotomizeWaitUntilTradeLocked;
        if (this.notLobotomizedCount > 3) {
            interval *= 2;
        }
        if (this.level().getGameTime() % interval == 0L) {
            this.isLobotomized = ((!shouldCheckForTradeLocked || this.getVillagerXp() != 0) && !this.canTravelFrom(BlockPos.containing(this.position().x, this.getBoundingBox().minY + 0.0625, this.position().z)));
            if (this.isLobotomized) {
                this.notLobotomizedCount = 0;
            }
            else {
                ++this.notLobotomizedCount;
            }
        }
        return this.isLobotomized;
    }
    
    private boolean canTravelFrom(final BlockPos pos) {
        return this.canTravelTo(pos.east()) || this.canTravelTo(pos.west()) || this.canTravelTo(pos.north()) || this.canTravelTo(pos.south());
    }
    
    private boolean canTravelTo(final BlockPos pos) {
        final BlockState state = this.level().getBlockStateIfLoaded(pos);
        if (state == null) {
            return false;
        }
        final Block bottom = state.getBlock();
        if (bottom instanceof FenceBlock || bottom instanceof FenceGateBlock || bottom instanceof WallBlock) {
            return false;
        }
        final Block top = this.level().getBlockState(pos.above()).getBlock();
        return !bottom.hasCollision && !top.hasCollision;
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
    public Brain<Villager> getBrain() {
        return (Brain<Villager>)super.getBrain();
    }
    
    @Override
    protected Brain.Provider<Villager> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Villager.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Villager>>>)Villager.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        final Brain<Villager> brain = this.brainProvider().makeBrain(dynamic);
        this.registerBrainGoals(brain);
        return brain;
    }
    
    public void refreshBrain(final ServerLevel level) {
        final Brain<Villager> brain = this.getBrain();
        brain.stopAll(level, this);
        super.brain = brain.copyWithoutBehaviors();
        this.registerBrainGoals(this.getBrain());
    }
    
    private void registerBrainGoals(final Brain<Villager> villagerBrain) {
        final Holder<VillagerProfession> holder = this.getVillagerData().profession();
        if (this.isBaby()) {
            villagerBrain.setSchedule(EnvironmentAttributes.BABY_VILLAGER_ACTIVITY);
            villagerBrain.addActivity(Activity.PLAY, VillagerGoalPackages.getPlayPackage(0.5f));
        }
        else {
            villagerBrain.setSchedule(EnvironmentAttributes.VILLAGER_ACTIVITY);
            villagerBrain.addActivityWithConditions(Activity.WORK, VillagerGoalPackages.getWorkPackage(holder, 0.5f), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT)));
        }
        villagerBrain.addActivity(Activity.CORE, VillagerGoalPackages.getCorePackage(holder, 0.5f));
        villagerBrain.addActivityWithConditions(Activity.MEET, VillagerGoalPackages.getMeetPackage(holder, 0.5f), (Set<Pair<MemoryModuleType<?>, MemoryStatus>>)ImmutableSet.of(Pair.of(MemoryModuleType.MEETING_POINT, MemoryStatus.VALUE_PRESENT)));
        villagerBrain.addActivity(Activity.REST, VillagerGoalPackages.getRestPackage(holder, 0.5f));
        villagerBrain.addActivity(Activity.IDLE, VillagerGoalPackages.getIdlePackage(holder, 0.5f));
        villagerBrain.addActivity(Activity.PANIC, VillagerGoalPackages.getPanicPackage(holder, 0.5f));
        villagerBrain.addActivity(Activity.PRE_RAID, VillagerGoalPackages.getPreRaidPackage(holder, 0.5f));
        villagerBrain.addActivity(Activity.RAID, VillagerGoalPackages.getRaidPackage(holder, 0.5f));
        villagerBrain.addActivity(Activity.HIDE, VillagerGoalPackages.getHidePackage(holder, 0.5f));
        villagerBrain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        villagerBrain.setDefaultActivity(Activity.IDLE);
        villagerBrain.setActiveActivityIfPossible(Activity.IDLE);
        villagerBrain.updateActivityFromSchedule(this.level().environmentAttributes(), this.level().getGameTime(), this.position());
    }
    
    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (this.level() instanceof final ServerLevel serverLevel) {
            this.refreshBrain(serverLevel);
        }
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5);
    }
    
    public boolean assignProfessionWhenSpawned() {
        return this.assignProfessionWhenSpawned;
    }
    
    @Override
    public void inactiveTick() {
        if (this.getUnhappyCounter() > 0) {
            this.setUnhappyCounter(this.getUnhappyCounter() - 1);
        }
        if (this.isEffectiveAi()) {
            if (this.level().spigotConfig.tickInactiveVillagers) {
                this.customServerAiStep(this.level().getMinecraftWorld());
            }
            else {
                this.customServerAiStep(this.level().getMinecraftWorld(), true);
            }
        }
        this.maybeDecayGossip();
        super.inactiveTick();
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.customServerAiStep(level, false);
    }
    
    protected void customServerAiStep(final ServerLevel level, boolean inactive) {
        if (this.level().purpurConfig.villagerLobotomizeEnabled) {
            inactive = (inactive || this.checkLobotomized());
        }
        else {
            this.isLobotomized = false;
        }
        if (!inactive) {
            this.getBrain().tick(level, this);
        }
        else if (this.isLobotomized && this.shouldRestock(level)) {
            this.restock();
        }
        if (this.assignProfessionWhenSpawned) {
            this.assignProfessionWhenSpawned = false;
        }
        if (!this.isTrading() && this.updateMerchantTimer > 0) {
            --this.updateMerchantTimer;
            if (this.updateMerchantTimer <= 0) {
                if (this.increaseProfessionLevelOnUpdate) {
                    this.increaseMerchantCareer(level);
                    this.increaseProfessionLevelOnUpdate = false;
                }
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0), EntityPotionEffectEvent.Cause.VILLAGER_TRADE);
            }
        }
        if (this.lastTradedPlayer != null) {
            level.onReputationEvent(ReputationEventType.TRADE, this.lastTradedPlayer, this);
            level.broadcastEntityEvent(this, (byte)14);
            this.lastTradedPlayer = null;
        }
        if (!inactive && !this.isNoAi() && super.random.nextInt(100) == 0) {
            final Raid raidAt = level.getRaidAt(this.blockPosition());
            if (raidAt != null && raidAt.isActive() && !raidAt.isOver()) {
                level.broadcastEntityEvent(this, (byte)42);
            }
        }
        if (this.getVillagerData().profession().is(VillagerProfession.NONE) && this.isTrading()) {
            this.stopTrading();
        }
        if (inactive) {
            return;
        }
        super.customServerAiStep(level);
    }
    
    @Override
    public void tick() {
        super.tick();
        if (this.getUnhappyCounter() > 0) {
            this.setUnhappyCounter(this.getUnhappyCounter() - 1);
        }
        this.maybeDecayGossip();
    }
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.VILLAGER_SPAWN_EGG) || !this.isAlive() || this.isTrading() || this.isSleeping()) {
            return super.mobInteract(player, hand);
        }
        if (this.isBaby()) {
            this.setUnhappy();
            return InteractionResult.SUCCESS;
        }
        if (!this.level().isClientSide()) {
            final boolean isEmpty = this.getOffers().isEmpty();
            if (hand == InteractionHand.MAIN_HAND) {
                if (isEmpty) {
                    this.setUnhappy();
                }
                player.awardStat(Stats.TALKED_TO_VILLAGER);
            }
            if (isEmpty) {
                return InteractionResult.CONSUME;
            }
            this.startTrading(player);
        }
        return InteractionResult.SUCCESS;
    }
    
    public void setUnhappy() {
        this.setUnhappyCounter(40);
        if (!this.level().isClientSide()) {
            this.makeSound(SoundEvents.VILLAGER_NO);
        }
    }
    
    private void startTrading(final Player player) {
        this.updateSpecialPrices(player);
        this.setTradingPlayer(player);
        this.openTradingScreen(player, this.getDisplayName(), this.getVillagerData().level());
    }
    
    @Override
    public void setTradingPlayer(final Player player) {
        final boolean flag = this.getTradingPlayer() != null && player == null;
        super.setTradingPlayer(player);
        if (flag) {
            this.stopTrading();
        }
    }
    
    @Override
    protected void stopTrading() {
        super.stopTrading();
        this.resetSpecialPrices();
    }
    
    private void resetSpecialPrices() {
        if (!this.level().isClientSide()) {
            for (final MerchantOffer merchantOffer : this.getOffers()) {
                merchantOffer.resetSpecialPriceDiff();
            }
        }
    }
    
    @Override
    public boolean canRestock() {
        return true;
    }
    
    public void restock() {
        this.updateDemand();
        for (final MerchantOffer merchantOffer : this.getOffers()) {
            final VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((org.bukkit.entity.AbstractVillager)this.getBukkitEntity(), merchantOffer.asBukkit());
            if (event.callEvent()) {
                merchantOffer.resetUses();
            }
        }
        this.resendOffersToTradingPlayer();
        this.lastRestockGameTime = this.level().getGameTime();
        ++this.numberOfRestocksToday;
    }
    
    private void resendOffersToTradingPlayer() {
        final MerchantOffers offers = this.getOffers();
        final Player tradingPlayer = this.getTradingPlayer();
        if (tradingPlayer != null && !offers.isEmpty()) {
            tradingPlayer.sendMerchantOffers(tradingPlayer.containerMenu.containerId, offers, this.getVillagerData().level(), this.getVillagerXp(), this.showProgressBar(), this.canRestock());
        }
    }
    
    private boolean needsToRestock() {
        for (final MerchantOffer merchantOffer : this.getOffers()) {
            if (merchantOffer.needsRestock()) {
                return true;
            }
        }
        return false;
    }
    
    private boolean allowedToRestock() {
        return this.numberOfRestocksToday == 0 || (this.numberOfRestocksToday < 2 && this.level().getGameTime() > this.lastRestockGameTime + 2400L);
    }
    
    public boolean shouldRestock(final ServerLevel level) {
        final long l = this.lastRestockGameTime + 12000L;
        final long gameTime = this.level().getGameTime();
        boolean flag = gameTime > l;
        final long dayCount = level.getDayCount();
        flag |= (this.lastRestockCheckDay > 0L && dayCount > this.lastRestockCheckDay);
        this.lastRestockCheckDay = dayCount;
        if (flag) {
            this.lastRestockGameTime = gameTime;
            this.resetNumberOfRestocks();
        }
        return this.allowedToRestock() && this.needsToRestock();
    }
    
    private void catchUpDemand() {
        final int i = 2 - this.numberOfRestocksToday;
        if (i > 0) {
            for (final MerchantOffer merchantOffer : this.getOffers()) {
                final VillagerReplenishTradeEvent event = new VillagerReplenishTradeEvent((org.bukkit.entity.AbstractVillager)this.getBukkitEntity(), merchantOffer.asBukkit());
                if (event.callEvent()) {
                    merchantOffer.resetUses();
                }
            }
        }
        for (int i2 = 0; i2 < i; ++i2) {
            this.updateDemand();
        }
        this.resendOffersToTradingPlayer();
    }
    
    public void updateDemand() {
        for (final MerchantOffer merchantOffer : this.getOffers()) {
            merchantOffer.updateDemand();
        }
    }
    
    private void updateSpecialPrices(final Player player) {
        final int playerReputation = this.getPlayerReputation(player);
        if (playerReputation != 0) {
            for (final MerchantOffer merchantOffer : this.getOffers()) {
                if (merchantOffer.ignoreDiscounts) {
                    continue;
                }
                merchantOffer.addToSpecialPriceDiff(-Mth.floor(playerReputation * merchantOffer.getPriceMultiplier()));
            }
        }
        if (player.hasEffect(MobEffects.HERO_OF_THE_VILLAGE)) {
            final MobEffectInstance effect = player.getEffect(MobEffects.HERO_OF_THE_VILLAGE);
            final int amplifier = effect.getAmplifier();
            for (final MerchantOffer merchantOffer2 : this.getOffers()) {
                if (merchantOffer2.ignoreDiscounts) {
                    continue;
                }
                final double d = 0.3 + 0.0625 * amplifier;
                final int i = (int)Math.floor(d * merchantOffer2.getBaseCostA().getCount());
                merchantOffer2.addToSpecialPriceDiff(-Math.max(i, 1));
            }
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Villager.DATA_VILLAGER_DATA, createDefaultVillagerData());
    }
    
    public static VillagerData createDefaultVillagerData() {
        return new VillagerData(BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.PLAINS), BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE), 1);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("VillagerData", VillagerData.CODEC, this.getVillagerData());
        output.putByte("FoodLevel", (byte)this.foodLevel);
        output.store("Gossips", GossipContainer.CODEC, this.gossips);
        output.putInt("Xp", this.villagerXp);
        output.putLong("LastRestock", this.lastRestockGameTime);
        output.putLong("LastGossipDecay", this.lastGossipDecayTime);
        output.putInt("RestocksToday", this.numberOfRestocksToday);
        if (this.assignProfessionWhenSpawned) {
            output.putBoolean("AssignProfessionWhenSpawned", true);
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        super.entityData.set(Villager.DATA_VILLAGER_DATA, input.read("VillagerData", VillagerData.CODEC).orElseGet(Villager::createDefaultVillagerData));
        this.foodLevel = input.getByteOr("FoodLevel", (byte)0);
        this.gossips.clear();
        final Optional<GossipContainer> read = input.read("Gossips", GossipContainer.CODEC);
        final GossipContainer gossips = this.gossips;
        Objects.requireNonNull(gossips);
        read.ifPresent(gossips::putAll);
        this.villagerXp = input.getIntOr("Xp", 0);
        this.lastRestockGameTime = input.getLongOr("LastRestock", 0L);
        this.lastGossipDecayTime = input.getLongOr("LastGossipDecay", 0L);
        if (this.level() instanceof final ServerLevel serverLevel) {
            this.refreshBrain(serverLevel);
        }
        this.numberOfRestocksToday = input.getIntOr("RestocksToday", 0);
        this.assignProfessionWhenSpawned = input.getBooleanOr("AssignProfessionWhenSpawned", false);
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return false;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return null;
        }
        return this.isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.VILLAGER_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }
    
    public void playWorkSound() {
        this.makeSound(this.getVillagerData().profession().value().workSound());
    }
    
    @Override
    public void setVillagerData(final VillagerData data) {
        final VillagerData villagerData = this.getVillagerData();
        if (!villagerData.profession().equals(data.profession())) {
            super.offers = null;
        }
        super.entityData.set(Villager.DATA_VILLAGER_DATA, data);
    }
    
    @Override
    public VillagerData getVillagerData() {
        return super.entityData.get(Villager.DATA_VILLAGER_DATA);
    }
    
    @Override
    protected void rewardTradeXp(final MerchantOffer offer) {
        int i = 3 + super.random.nextInt(4);
        this.villagerXp += offer.getXp();
        this.lastTradedPlayer = this.getTradingPlayer();
        if (this.shouldIncreaseLevel()) {
            this.updateMerchantTimer = 40;
            this.increaseProfessionLevelOnUpdate = true;
            i += 5;
        }
        if (offer.shouldRewardExp()) {
            this.level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), i, ExperienceOrb.SpawnReason.VILLAGER_TRADE, this.getTradingPlayer(), this));
        }
    }
    
    @Override
    public void setLastHurtByMob(final LivingEntity livingEntity) {
        if (livingEntity != null && this.level() instanceof ServerLevel) {
            ((ServerLevel)this.level()).onReputationEvent(ReputationEventType.VILLAGER_HURT, livingEntity, this);
            if (this.isAlive() && livingEntity instanceof Player) {
                this.level().broadcastEntityEvent(this, (byte)13);
            }
        }
        super.setLastHurtByMob(livingEntity);
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        if (SpigotConfig.logVillagerDeaths) {
            Villager.LOGGER.info("Villager {} died, message: '{}'", this, damageSource.getLocalizedDeathMessage(this).getString());
        }
        final Entity entity = damageSource.getEntity();
        if (entity != null) {
            this.tellWitnessesThatIWasMurdered(entity);
        }
        this.releaseAllPois();
        super.die(damageSource);
    }
    
    public void releaseAllPois() {
        this.releasePoi(MemoryModuleType.HOME);
        this.releasePoi(MemoryModuleType.JOB_SITE);
        this.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        this.releasePoi(MemoryModuleType.MEETING_POINT);
    }
    
    private void tellWitnessesThatIWasMurdered(final Entity murderer) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final Optional<NearestVisibleLivingEntities> memory = super.brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
            if (!memory.isEmpty()) {
                final NearestVisibleLivingEntities nearestVisibleLivingEntities = memory.get();
                final Class<ReputationEventHandler> obj = ReputationEventHandler.class;
                Objects.requireNonNull(obj);
                nearestVisibleLivingEntities.findAll((Predicate<LivingEntity>)obj::isInstance).forEach(entity -> serverLevel.onReputationEvent(ReputationEventType.VILLAGER_KILLED, murderer, (ReputationEventHandler)entity));
            }
        }
    }
    
    public void releasePoi(final MemoryModuleType<GlobalPos> moduleType) {
        if (this.level() instanceof final ServerLevel serverLevel) {
            final MinecraftServer server = serverLevel.getServer();
            super.brain.getMemory(moduleType).ifPresent(pos -> {
                final ServerLevel level = server.getLevel(pos.dimension());
                if (level != null) {
                    if (!UniverseConfig.enableParallelWorldTicking) {
                        final PoiManager poiManager = level.getPoiManager();
                        final Optional<Holder<PoiType>> type = poiManager.getType(pos.pos());
                        final BiPredicate<Villager, Holder<PoiType>> biPredicate = Villager.POI_MEMORIES.get(moduleType);
                        if (type.isPresent() && biPredicate.test(this, type.get())) {
                            poiManager.release(pos.pos());
                            level.debugSynchronizers().updatePoi(pos.pos());
                        }
                    }
                    else {
                        level.moonrise$getChunkTaskScheduler().scheduleChunkTask(0, 0, () -> {
                            final PoiManager poiManager2 = level.getPoiManager();
                            final Optional<Holder<PoiType>> type2 = poiManager2.getType(pos.pos());
                            final BiPredicate<Villager, Holder<PoiType>> biPredicate2 = Villager.POI_MEMORIES.get(moduleType);
                            if (type2.isPresent() && biPredicate2.test(this, type2.get())) {
                                poiManager2.release(pos.pos());
                                level.debugSynchronizers().updatePoi(pos.pos());
                            }
                        }, Priority.BLOCKING);
                    }
                }
            });
        }
    }
    
    @Override
    public boolean canBreed() {
        return this.foodLevel + this.countFoodPointsInInventory() >= 12 && !this.isSleeping() && this.getAge() == 0;
    }
    
    private boolean hungry() {
        return this.foodLevel < 12;
    }
    
    private void eatUntilFull() {
        if (this.hungry() && this.countFoodPointsInInventory() != 0) {
            for (int i = 0; i < this.getInventory().getContainerSize(); ++i) {
                final ItemStack item = this.getInventory().getItem(i);
                if (!item.isEmpty()) {
                    final Integer integer = Villager.FOOD_POINTS.get(item.getItem());
                    if (integer != null) {
                        int i2;
                        for (int count = i2 = item.getCount(); i2 > 0; --i2) {
                            this.foodLevel += integer;
                            this.getInventory().removeItem(i, 1);
                            if (!this.hungry()) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
    
    public int getPlayerReputation(final Player player) {
        return this.gossips.getReputation(player.getUUID(), type -> true);
    }
    
    private void digestFood(final int level) {
        this.foodLevel -= level;
    }
    
    public void eatAndDigestFood() {
        this.eatUntilFull();
        this.digestFood(12);
    }
    
    public void setOffers(final MerchantOffers offers) {
        super.offers = offers;
    }
    
    private boolean shouldIncreaseLevel() {
        final int level = this.getVillagerData().level();
        return VillagerData.canLevelUp(level) && this.villagerXp >= VillagerData.getMaxXpPerLevel(level);
    }
    
    public void increaseMerchantCareer(final ServerLevel level) {
        this.setVillagerData(this.getVillagerData().withLevel(this.getVillagerData().level() + 1));
        this.updateTrades(level);
    }
    
    @Override
    protected Component getTypeName() {
        return this.getVillagerData().profession().value().name();
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 12) {
            this.addParticlesAroundSelf(ParticleTypes.HEART);
        }
        else if (id == 13) {
            this.addParticlesAroundSelf(ParticleTypes.ANGRY_VILLAGER);
        }
        else if (id == 14) {
            this.addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
        }
        else if (id == 42) {
            this.addParticlesAroundSelf(ParticleTypes.SPLASH);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        if (spawnReason == EntitySpawnReason.BREEDING) {
            this.setVillagerData(this.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.NONE));
        }
        if (spawnReason == EntitySpawnReason.COMMAND || spawnReason == EntitySpawnReason.SPAWN_ITEM_USE || EntitySpawnReason.isSpawner(spawnReason) || spawnReason == EntitySpawnReason.DISPENSER) {
            this.setVillagerData(this.getVillagerData().withType(level.registryAccess(), VillagerType.byBiome(level.getBiome(this.blockPosition()))));
        }
        if (spawnReason == EntitySpawnReason.STRUCTURE) {
            this.assignProfessionWhenSpawned = true;
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public Villager getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final double randomDouble = super.random.nextDouble();
        Holder<VillagerType> orThrow;
        if (randomDouble < 0.5) {
            orThrow = level.registryAccess().getOrThrow(VillagerType.byBiome(level.getBiome(this.blockPosition())));
        }
        else if (randomDouble < 0.75) {
            orThrow = this.getVillagerData().type();
        }
        else {
            orThrow = ((Villager)partner).getVillagerData().type();
        }
        final Villager villager = new Villager(EntityType.VILLAGER, level, orThrow);
        villager.finalizeSpawn(level, level.getCurrentDifficultyAt(villager.blockPosition()), EntitySpawnReason.BREEDING, null);
        return villager;
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            final Witch witch = this.convertTo(EntityType.WITCH, ConversionParams.single(this, false, false), witch1 -> {
                if (CraftEventFactory.callEntityZapEvent(this, lightning, witch1).isCancelled()) {
                    return false;
                }
                else {
                    if (SpigotConfig.logVillagerDeaths) {
                        Villager.LOGGER.info("Villager {} was struck by lightning {}.", this, lightning);
                    }
                    witch1.finalizeSpawn(level, level.getCurrentDifficultyAt(witch1.blockPosition()), EntitySpawnReason.CONVERSION, null);
                    witch1.setPersistenceRequired();
                    this.releaseAllPois();
                    return true;
                }
            }, EntityTransformEvent.TransformReason.LIGHTNING, CreatureSpawnEvent.SpawnReason.LIGHTNING);
            if (witch == null) {
                super.thunderHit(level, lightning);
            }
        }
        else {
            super.thunderHit(level, lightning);
        }
    }
    
    @Override
    protected void pickUpItem(final ServerLevel level, final ItemEntity entity) {
        InventoryCarrier.pickUpItem(level, this, this, entity);
    }
    
    @Override
    public boolean wantsToPickUp(final ServerLevel level, final ItemStack stack) {
        final Item item = stack.getItem();
        boolean isDesired = stack.is(ItemTags.VILLAGER_PICKS_UP);
        if (!isDesired) {
            final Item[] requestedItems = this.getVillagerData().profession().value().requestedItems();
            if (requestedItems == null) {
                return false;
            }
            for (final Item requestedItem : requestedItems) {
                if (requestedItem == item) {
                    isDesired = true;
                    break;
                }
            }
        }
        return isDesired && this.getInventory().canAddItem(stack);
    }
    
    public boolean hasExcessFood() {
        return this.countFoodPointsInInventory() >= 24;
    }
    
    public boolean wantsMoreFood() {
        return this.countFoodPointsInInventory() < 12;
    }
    
    private int countFoodPointsInInventory() {
        final SimpleContainer inventory = this.getInventory();
        int totalFoodPoints = 0;
        for (final Map.Entry<Item, Integer> entry : Villager.FOOD_POINTS.entrySet()) {
            totalFoodPoints += inventory.countItem(entry.getKey()) * entry.getValue();
        }
        return totalFoodPoints;
    }
    
    public boolean hasFarmSeeds() {
        return this.getInventory().hasAnyMatching(stack -> stack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS));
    }
    
    @Override
    protected void updateTrades(final ServerLevel level) {
        this.updateTrades(2);
    }
    
    public boolean updateTrades(final int amount) {
        final VillagerData villagerData = this.getVillagerData();
        final ResourceKey<VillagerProfession> resourceKey = villagerData.profession().unwrapKey().orElse(null);
        if (resourceKey != null) {
            Int2ObjectMap<VillagerTrades.ItemListing[]> map2;
            if (this.level().enabledFeatures().contains(FeatureFlags.TRADE_REBALANCE)) {
                final Int2ObjectMap<VillagerTrades.ItemListing[]> map = VillagerTrades.EXPERIMENTAL_TRADES.get(resourceKey);
                map2 = ((map != null) ? map : VillagerTrades.TRADES.get(resourceKey));
            }
            else {
                map2 = VillagerTrades.TRADES.get(resourceKey);
            }
            if (map2 != null && !map2.isEmpty()) {
                final VillagerTrades.ItemListing[] itemListings = map2.get(villagerData.level());
                if (itemListings != null) {
                    final MerchantOffers offers = this.getOffers();
                    this.addOffersFromItemListings((ServerLevel)this.level(), offers, itemListings, amount);
                    if (SharedConstants.DEBUG_UNLOCK_ALL_TRADES && villagerData.level() < map2.size()) {
                        this.increaseMerchantCareer((ServerLevel)this.level());
                    }
                    return true;
                }
            }
        }
        return false;
    }
    
    public void gossip(final ServerLevel level, final Villager target, final long gameTime) {
        if ((gameTime < this.lastGossipTime || gameTime >= this.lastGossipTime + 1200L) && (gameTime < target.lastGossipTime || gameTime >= target.lastGossipTime + 1200L)) {
            this.gossips.transferFrom(target.gossips, super.random, 10);
            this.lastGossipTime = gameTime;
            this.spawnGolemIfNeeded(level, target.lastGossipTime = gameTime, 5);
        }
    }
    
    private void maybeDecayGossip() {
        final long gameTime = this.level().getGameTime();
        if (this.lastGossipDecayTime == 0L) {
            this.lastGossipDecayTime = gameTime;
        }
        else if (gameTime >= this.lastGossipDecayTime + 24000L) {
            this.gossips.decay();
            this.lastGossipDecayTime = gameTime;
        }
    }
    
    public void spawnGolemIfNeeded(final ServerLevel level, final long gameTime, final int minVillagerAmount) {
        if (this.wantsToSpawnGolem(gameTime)) {
            final AABB aabb = this.getBoundingBox().inflate(10.0, 10.0, 10.0);
            final List<Villager> entitiesOfClass = level.getEntitiesOfClass(Villager.class, aabb);
            int count = 0;
            for (int itr = 0, len = entitiesOfClass.size(); itr < len && (!entitiesOfClass.get(itr).wantsToSpawnGolem(gameTime) || ++count < 5); ++itr) {}
            if (count >= minVillagerAmount && SpawnUtil.trySpawnMob(EntityType.IRON_GOLEM, EntitySpawnReason.MOB_SUMMONED, level, this.blockPosition(), 10, 8, 6, SpawnUtil.Strategy.LEGACY_IRON_GOLEM, false, CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE, () -> GolemSensor.golemDetected(this)).isPresent()) {
                entitiesOfClass.forEach(GolemSensor::golemDetected);
            }
        }
    }
    
    public boolean wantsToSpawnGolem(final long gameTime) {
        return this.golemSpawnConditionsMet(this.level().getGameTime()) && !super.brain.hasMemoryValue(MemoryModuleType.GOLEM_DETECTED_RECENTLY);
    }
    
    @Override
    public void onReputationEventFrom(final ReputationEventType type, final Entity target) {
        if (type == ReputationEventType.ZOMBIE_VILLAGER_CURED) {
            this.gossips.add(target.getUUID(), GossipType.MAJOR_POSITIVE, 20);
            this.gossips.add(target.getUUID(), GossipType.MINOR_POSITIVE, 25);
        }
        else if (type == ReputationEventType.TRADE) {
            this.gossips.add(target.getUUID(), GossipType.TRADING, 2);
        }
        else if (type == ReputationEventType.VILLAGER_HURT) {
            this.gossips.add(target.getUUID(), GossipType.MINOR_NEGATIVE, 25);
        }
        else if (type == ReputationEventType.VILLAGER_KILLED) {
            this.gossips.add(target.getUUID(), GossipType.MAJOR_NEGATIVE, 25);
        }
    }
    
    @Override
    public int getVillagerXp() {
        return this.villagerXp;
    }
    
    public void setVillagerXp(final int villagerXp) {
        this.villagerXp = villagerXp;
    }
    
    private void resetNumberOfRestocks() {
        this.catchUpDemand();
        this.numberOfRestocksToday = 0;
    }
    
    public GossipContainer getGossips() {
        return this.gossips;
    }
    
    public void setGossips(final GossipContainer gossips) {
        this.gossips.putAll(gossips);
    }
    
    @Override
    public void startSleeping(final BlockPos pos) {
        super.startSleeping(pos);
        super.brain.setMemory(MemoryModuleType.LAST_SLEPT, this.level().getGameTime());
        super.brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        super.brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
    }
    
    @Override
    public void stopSleeping() {
        super.stopSleeping();
        super.brain.setMemory(MemoryModuleType.LAST_WOKEN, this.level().getGameTime());
    }
    
    private boolean golemSpawnConditionsMet(final long gameTime) {
        final Optional<Long> memory = super.brain.getMemory(MemoryModuleType.LAST_SLEPT);
        return memory.filter(lastSlept -> gameTime - lastSlept < 24000L).isPresent();
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.VILLAGER_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVillagerData().type()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.VILLAGER_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.VILLAGER_VARIANT) {
            final Holder<VillagerType> holder = Entity.castComponentValue(DataComponents.VILLAGER_VARIANT, value);
            this.setVillagerData(this.getVillagerData().withType(holder));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_VILLAGER_DATA = SynchedEntityData.defineId(Villager.class, EntityDataSerializers.VILLAGER_DATA);
        FOOD_POINTS = ImmutableMap.of(Items.BREAD, Integer.valueOf(4), Items.POTATO, Integer.valueOf(1), Items.CARROT, Integer.valueOf(1), Items.BEETROOT, Integer.valueOf(1));
        FOOD_POINTS_KEY_ARRAY = Villager.FOOD_POINTS.keySet().toArray(Item[]::new);
        MEMORY_TYPES = ImmutableList.of(MemoryModuleType.HOME, MemoryModuleType.JOB_SITE, MemoryModuleType.POTENTIAL_JOB_SITE, MemoryModuleType.MEETING_POINT, (MemoryModuleType<GlobalPos>)MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<GlobalPos>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<GlobalPos>)MemoryModuleType.VISIBLE_VILLAGER_BABIES, (MemoryModuleType<GlobalPos>)MemoryModuleType.NEAREST_PLAYERS, (MemoryModuleType<GlobalPos>)MemoryModuleType.NEAREST_VISIBLE_PLAYER, (MemoryModuleType<GlobalPos>)MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, (MemoryModuleType<GlobalPos>)MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, (MemoryModuleType<GlobalPos>)MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, MemoryModuleType.WALK_TARGET, MemoryModuleType.LOOK_TARGET, MemoryModuleType.INTERACTION_TARGET, MemoryModuleType.BREED_TARGET, MemoryModuleType.PATH, MemoryModuleType.DOORS_TO_CLOSE, MemoryModuleType.NEAREST_BED, MemoryModuleType.HURT_BY, MemoryModuleType.HURT_BY_ENTITY, MemoryModuleType.NEAREST_HOSTILE, MemoryModuleType.SECONDARY_JOB_SITE, MemoryModuleType.HIDING_PLACE, MemoryModuleType.HEARD_BELL_TIME, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.LAST_SLEPT, MemoryModuleType.LAST_WOKEN, MemoryModuleType.LAST_WORKED_AT_POI, MemoryModuleType.GOLEM_DETECTED_RECENTLY);
        SENSOR_TYPES = ImmutableList.of(SensorType.NEAREST_LIVING_ENTITIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_PLAYERS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_ITEMS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.NEAREST_BED, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.HURT_BY, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.VILLAGER_HOSTILES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.VILLAGER_BABIES, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.SECONDARY_POIS, (SensorType<NearestLivingEntitySensor<LivingEntity>>)SensorType.GOLEM_DETECTED);
        POI_MEMORIES = ImmutableMap.of(MemoryModuleType.HOME, (villager, poiType) -> poiType.is(PoiTypes.HOME), MemoryModuleType.JOB_SITE, (villager, poiType) -> villager.getVillagerData().profession().value().heldJobSite().test(poiType), MemoryModuleType.POTENTIAL_JOB_SITE, (villager, poiType) -> VillagerProfession.ALL_ACQUIRABLE_JOBS.test(poiType), MemoryModuleType.MEETING_POINT, (villager, poiType) -> poiType.is(PoiTypes.MEETING));
    }
}
