// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.raid;

import net.minecraft.util.StringRepresentable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.SpawnPlacements;
import com.mojang.datafixers.util.Function13;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.Rarity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.HolderGetter;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.network.protocol.Packet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Comparator;
import net.minecraft.core.Vec3i;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.SharedConstants;
import com.universeprojects.util.raids.RaidUtil;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.raid.RaidStopEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.Predicate;
import java.util.Iterator;
import java.util.Collection;
import net.minecraft.world.BossEvent;
import com.google.common.collect.Sets;
import com.google.common.collect.Maps;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.core.BlockPos;
import java.util.UUID;
import java.util.Set;
import java.util.Map;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.SpawnPlacementType;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;

public class Raid
{
    private static final String PDC_NBT_KEY = "BukkitValues";
    private static final CraftPersistentDataTypeRegistry PDC_TYPE_REGISTRY;
    public final CraftPersistentDataContainer persistentDataContainer;
    public int idOrNegativeOne;
    public static final SpawnPlacementType RAVAGER_SPAWN_PLACEMENT_TYPE;
    public static final MapCodec<Raid> MAP_CODEC;
    private static final int ALLOW_SPAWNING_WITHIN_VILLAGE_SECONDS_THRESHOLD = 7;
    private static final int SECTION_RADIUS_FOR_FINDING_NEW_VILLAGE_CENTER = 2;
    private static final int VILLAGE_SEARCH_RADIUS = 32;
    private static final int RAID_TIMEOUT_TICKS = 48000;
    private static final int NUM_SPAWN_ATTEMPTS = 5;
    private static final Component OMINOUS_BANNER_PATTERN_NAME;
    private static final String RAIDERS_REMAINING = "event.minecraft.raid.raiders_remaining";
    public static final int VILLAGE_RADIUS_BUFFER = 16;
    private static final int POST_RAID_TICK_LIMIT = 40;
    private static final int DEFAULT_PRE_RAID_TICKS = 300;
    public static final int MAX_NO_ACTION_TIME = 2400;
    public static final int MAX_CELEBRATION_TICKS = 600;
    private static final int OUTSIDE_RAID_BOUNDS_TIMEOUT = 30;
    public static final int DEFAULT_MAX_RAID_OMEN_LEVEL = 5;
    private static final int LOW_MOB_THRESHOLD = 2;
    private static final Component RAID_NAME_COMPONENT;
    private static final Component RAID_BAR_VICTORY_COMPONENT;
    private static final Component RAID_BAR_DEFEAT_COMPONENT;
    private static final int HERO_OF_THE_VILLAGE_DURATION = 48000;
    private static final int VALID_RAID_RADIUS = 96;
    public static final int VALID_RAID_RADIUS_SQR = 9216;
    public static final int RAID_REMOVAL_THRESHOLD_SQR = 12544;
    private final Map<Integer, Raider> groupToLeaderMap;
    private final Map<Integer, Set<Raider>> groupRaiderMap;
    public final Set<UUID> heroesOfTheVillage;
    public long ticksActive;
    private BlockPos center;
    private boolean started;
    public float totalHealth;
    public int raidOmenLevel;
    private boolean active;
    private int groupsSpawned;
    public final ServerBossEvent raidEvent;
    private int postRaidTicks;
    private int raidCooldownTicks;
    private final RandomSource random;
    public int numGroups;
    private RaidStatus status;
    private int celebrationTicks;
    private Optional<BlockPos> waveSpawnPos;
    private boolean isBarDirty;
    public static final ItemStack RAID_OMINOUS_BANNER_ITEM;
    
    public Raid(final BlockPos center, final Difficulty difficulty) {
        this.idOrNegativeOne = -1;
        this.groupToLeaderMap = (Map<Integer, Raider>)Maps.newHashMap();
        this.groupRaiderMap = (Map<Integer, Set<Raider>>)Maps.newHashMap();
        this.heroesOfTheVillage = (Set<UUID>)Sets.newHashSet();
        this.raidEvent = new ServerBossEvent(Raid.RAID_NAME_COMPONENT, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        this.random = RandomSource.create();
        this.waveSpawnPos = Optional.empty();
        this.active = true;
        this.raidCooldownTicks = 300;
        this.raidEvent.setProgress(0.0f);
        this.center = center;
        this.numGroups = this.getNumGroups(difficulty);
        this.status = RaidStatus.ONGOING;
        this.persistentDataContainer = new CraftPersistentDataContainer(Raid.PDC_TYPE_REGISTRY);
    }
    
    private Raid(final boolean started, final boolean active, final long ticksActive, final int raidOmenLevel, final int groupsSpawned, final int raidCooldownTicks, final int postRaidTicks, final float totalHealth, final int numGroups, final RaidStatus status, final BlockPos center, final Set<UUID> heroesOfTheVillage, final Optional<CraftPersistentDataContainer> persistentDataContainer) {
        this.idOrNegativeOne = -1;
        this.groupToLeaderMap = (Map<Integer, Raider>)Maps.newHashMap();
        this.groupRaiderMap = (Map<Integer, Set<Raider>>)Maps.newHashMap();
        this.heroesOfTheVillage = (Set<UUID>)Sets.newHashSet();
        this.raidEvent = new ServerBossEvent(Raid.RAID_NAME_COMPONENT, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        this.random = RandomSource.create();
        this.waveSpawnPos = Optional.empty();
        this.started = started;
        this.active = active;
        this.ticksActive = ticksActive;
        this.raidOmenLevel = raidOmenLevel;
        this.groupsSpawned = groupsSpawned;
        this.raidCooldownTicks = raidCooldownTicks;
        this.postRaidTicks = postRaidTicks;
        this.totalHealth = totalHealth;
        this.center = center;
        this.numGroups = numGroups;
        this.status = status;
        this.heroesOfTheVillage.addAll(heroesOfTheVillage);
        this.persistentDataContainer = persistentDataContainer.orElseGet(() -> new CraftPersistentDataContainer(Raid.PDC_TYPE_REGISTRY));
    }
    
    public boolean isOver() {
        return this.isVictory() || this.isLoss();
    }
    
    public boolean isBetweenWaves() {
        return this.hasFirstWaveSpawned() && this.getTotalRaidersAlive() == 0 && this.raidCooldownTicks > 0;
    }
    
    public boolean hasFirstWaveSpawned() {
        return this.groupsSpawned > 0;
    }
    
    public boolean isStopped() {
        return this.status == RaidStatus.STOPPED;
    }
    
    public boolean isVictory() {
        return this.status == RaidStatus.VICTORY;
    }
    
    public boolean isLoss() {
        return this.status == RaidStatus.LOSS;
    }
    
    public boolean isInProgress() {
        return this.status == RaidStatus.ONGOING;
    }
    
    public float getTotalHealth() {
        return this.totalHealth;
    }
    
    public Set<Raider> getAllRaiders() {
        final Set<Raider> set = (Set<Raider>)Sets.newHashSet();
        for (final Set<Raider> set2 : this.groupRaiderMap.values()) {
            set.addAll(set2);
        }
        return set;
    }
    
    public boolean isStarted() {
        return this.started;
    }
    
    public int getGroupsSpawned() {
        return this.groupsSpawned;
    }
    
    private Predicate<ServerPlayer> validPlayer() {
        return player -> {
            final BlockPos blockPos = player.blockPosition();
            return player.isAlive() && player.level().getRaidAt(blockPos) == this;
        };
    }
    
    private void updatePlayers(final ServerLevel level) {
        final Set<ServerPlayer> set = (Set<ServerPlayer>)Sets.newHashSet((Iterable<?>)this.raidEvent.getPlayers());
        final List<ServerPlayer> players = level.getPlayers(this.validPlayer());
        for (final ServerPlayer serverPlayer : players) {
            if (!set.contains(serverPlayer)) {
                this.raidEvent.addPlayer(serverPlayer);
            }
        }
        for (final ServerPlayer serverPlayerx : set) {
            if (!players.contains(serverPlayerx)) {
                this.raidEvent.removePlayer(serverPlayerx);
            }
        }
    }
    
    public int getMaxRaidOmenLevel() {
        return 5;
    }
    
    public int getRaidOmenLevel() {
        return this.raidOmenLevel;
    }
    
    public void setRaidOmenLevel(final int raidOmenLevel) {
        this.raidOmenLevel = raidOmenLevel;
    }
    
    public boolean absorbRaidOmen(final ServerPlayer player) {
        final MobEffectInstance effect = player.getEffect(MobEffects.RAID_OMEN);
        if (effect == null) {
            return false;
        }
        this.raidOmenLevel = this.raidOmenLevel + effect.getAmplifier() + 1;
        this.raidOmenLevel = Mth.clamp(this.raidOmenLevel, 0, this.getMaxRaidOmenLevel());
        if (!this.hasFirstWaveSpawned()) {
            player.awardStat(Stats.RAID_TRIGGER);
            CriteriaTriggers.RAID_OMEN.trigger(player);
        }
        return true;
    }
    
    public void stop() {
        this.active = false;
        this.raidEvent.removeAllPlayers();
        this.status = RaidStatus.STOPPED;
    }
    
    public void tick(final ServerLevel level) {
        if (this.isBarDirty) {
            this.updateBossbarInternal();
            this.isBarDirty = false;
        }
        if (!this.isStopped()) {
            if (this.status == RaidStatus.ONGOING) {
                final boolean flag = this.active;
                this.active = level.hasChunkAt(this.center);
                if (level.getDifficulty() == Difficulty.PEACEFUL) {
                    CraftEventFactory.callRaidStopEvent(level, this, RaidStopEvent.Reason.PEACE);
                    this.stop();
                    return;
                }
                if (flag != this.active) {
                    this.raidEvent.setVisible(this.active);
                }
                if (!this.active) {
                    return;
                }
                if (!level.isVillage(this.center)) {
                    this.moveRaidCenterToNearbyVillageSection(level);
                }
                if (!level.isVillage(this.center)) {
                    if (this.groupsSpawned > 0) {
                        this.status = RaidStatus.LOSS;
                        CraftEventFactory.callRaidFinishEvent(level, this, new ArrayList<Player>());
                    }
                    else {
                        CraftEventFactory.callRaidStopEvent(level, this, RaidStopEvent.Reason.NOT_IN_VILLAGE);
                        this.stop();
                    }
                }
                ++this.ticksActive;
                if (this.ticksActive >= 48000L) {
                    CraftEventFactory.callRaidStopEvent(level, this, RaidStopEvent.Reason.TIMEOUT);
                    this.stop();
                    return;
                }
                final int totalRaidersAlive = this.getTotalRaidersAlive();
                if (totalRaidersAlive == 0 && this.hasMoreWaves()) {
                    if (this.raidCooldownTicks <= 0) {
                        if (this.raidCooldownTicks == 0 && this.groupsSpawned > 0) {
                            this.raidCooldownTicks = 300;
                            this.raidEvent.setName(Raid.RAID_NAME_COMPONENT);
                            return;
                        }
                    }
                    else {
                        final boolean isPresent = this.waveSpawnPos.isPresent();
                        boolean flag2 = !isPresent && this.raidCooldownTicks % 5 == 0;
                        if (isPresent && !level.isPositionEntityTicking(this.waveSpawnPos.get())) {
                            flag2 = true;
                        }
                        if (flag2) {
                            if (UniverseConfig.oldRaidBehavior) {
                                final byte b0 = (byte)((this.raidCooldownTicks < 100) ? 1 : ((this.raidCooldownTicks < 40) ? 2 : 0));
                                this.waveSpawnPos = RaidUtil.getValidSpawnPos(level, this.center, b0);
                            }
                            else {
                                this.waveSpawnPos = this.getValidSpawnPos(level);
                            }
                        }
                        if (this.raidCooldownTicks == 300 || this.raidCooldownTicks % 20 == 0) {
                            this.updatePlayers(level);
                        }
                        --this.raidCooldownTicks;
                        this.raidEvent.setProgress(Mth.clamp((300 - this.raidCooldownTicks) / 300.0f, 0.0f, 1.0f));
                    }
                }
                if (this.ticksActive % 20L == 0L) {
                    this.updatePlayers(level);
                    this.updateRaiders(level);
                    if (totalRaidersAlive > 0) {
                        if (totalRaidersAlive <= 2) {
                            this.raidEvent.setName(Raid.RAID_NAME_COMPONENT.copy().append(" - ").append(Component.translatable("event.minecraft.raid.raiders_remaining", totalRaidersAlive)));
                        }
                        else {
                            this.raidEvent.setName(Raid.RAID_NAME_COMPONENT);
                        }
                    }
                    else {
                        this.raidEvent.setName(Raid.RAID_NAME_COMPONENT);
                    }
                }
                if (SharedConstants.DEBUG_RAIDS) {
                    this.raidEvent.setName(Raid.RAID_NAME_COMPONENT.copy().append(" wave: ").append("" + this.groupsSpawned).append(CommonComponents.SPACE).append("Raiders alive: ").append("" + this.getTotalRaidersAlive()).append(CommonComponents.SPACE).append("" + this.getHealthOfLivingRaiders()).append(" / ").append("" + this.totalHealth).append(" Is bonus? ").append("" + (this.hasBonusWave() && this.hasSpawnedBonusWave())).append(" Status: ").append(this.status.getSerializedName()));
                }
                boolean isPresentx = false;
                int i = 0;
                while (this.shouldSpawnGroup()) {
                    final BlockPos blockPos = UniverseConfig.oldRaidBehavior ? (this.waveSpawnPos.isPresent() ? this.waveSpawnPos.get() : RaidUtil.findRandomSpawnPos(level, this.center, i, 20)) : this.waveSpawnPos.orElseGet(() -> this.findRandomSpawnPos(level, 20));
                    if (blockPos != null) {
                        this.started = true;
                        this.spawnGroup(level, blockPos);
                        if (!isPresentx) {
                            this.playSound(level, blockPos);
                            isPresentx = true;
                        }
                    }
                    else {
                        ++i;
                    }
                    if (i > (UniverseConfig.oldRaidBehavior ? 3 : 5)) {
                        CraftEventFactory.callRaidStopEvent(level, this, RaidStopEvent.Reason.UNSPAWNABLE);
                        this.stop();
                        break;
                    }
                }
                if (this.isStarted() && !this.hasMoreWaves() && totalRaidersAlive == 0) {
                    if (this.postRaidTicks < 40) {
                        ++this.postRaidTicks;
                    }
                    else {
                        this.status = RaidStatus.VICTORY;
                        final List<Player> winners = new ArrayList<Player>();
                        for (final UUID uuid : this.heroesOfTheVillage) {
                            final Entity entity = level.getEntity(uuid);
                            if (entity instanceof final LivingEntity livingEntity) {
                                if (entity.isSpectator()) {
                                    continue;
                                }
                                livingEntity.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 48000, this.raidOmenLevel - 1, false, false, true));
                                if (!(livingEntity instanceof ServerPlayer)) {
                                    continue;
                                }
                                final ServerPlayer serverPlayer = (ServerPlayer)livingEntity;
                                serverPlayer.awardStat(Stats.RAID_WIN);
                                CriteriaTriggers.RAID_WIN.trigger(serverPlayer);
                                winners.add(serverPlayer.getBukkitEntity());
                            }
                        }
                        CraftEventFactory.callRaidFinishEvent(level, this, winners);
                    }
                }
                this.setDirty(level);
            }
            else if (this.isOver()) {
                ++this.celebrationTicks;
                if (this.celebrationTicks >= 600) {
                    CraftEventFactory.callRaidStopEvent(level, this, RaidStopEvent.Reason.FINISHED);
                    this.stop();
                    return;
                }
                if (this.celebrationTicks % 20 == 0) {
                    this.updatePlayers(level);
                    this.raidEvent.setVisible(true);
                    if (this.isVictory()) {
                        this.raidEvent.setProgress(0.0f);
                        this.raidEvent.setName(Raid.RAID_BAR_VICTORY_COMPONENT);
                    }
                    else {
                        this.raidEvent.setName(Raid.RAID_BAR_DEFEAT_COMPONENT);
                    }
                }
            }
        }
    }
    
    private void moveRaidCenterToNearbyVillageSection(final ServerLevel level) {
        final Stream<SectionPos> cube;
        final Stream<SectionPos> stream = cube = SectionPos.cube(SectionPos.of(this.center), 2);
        Objects.requireNonNull(level);
        cube.filter(level::isVillage).map((Function<? super SectionPos, ?>)SectionPos::center).min(Comparator.comparingDouble(pos -> pos.distSqr(this.center))).ifPresent((Consumer<? super Object>)this::setCenter);
    }
    
    private Optional<BlockPos> getValidSpawnPos(final ServerLevel level) {
        final BlockPos blockPos = this.findRandomSpawnPos(level, 8);
        return (blockPos != null) ? Optional.of(blockPos) : Optional.empty();
    }
    
    private boolean hasMoreWaves() {
        return this.hasBonusWave() ? (!this.hasSpawnedBonusWave()) : (!this.isFinalWave());
    }
    
    private boolean isFinalWave() {
        return this.getGroupsSpawned() == this.numGroups;
    }
    
    private boolean hasBonusWave() {
        return this.raidOmenLevel > 1;
    }
    
    private boolean hasSpawnedBonusWave() {
        return this.getGroupsSpawned() > this.numGroups;
    }
    
    private boolean shouldSpawnBonusGroup() {
        return this.isFinalWave() && this.getTotalRaidersAlive() == 0 && this.hasBonusWave();
    }
    
    private void updateRaiders(final ServerLevel level) {
        final Iterator<Set<Raider>> iterator = this.groupRaiderMap.values().iterator();
        final Set<Raider> set = (Set<Raider>)Sets.newHashSet();
        while (iterator.hasNext()) {
            final Set<Raider> set2 = iterator.next();
            for (final Raider raider : set2) {
                final BlockPos blockPos = raider.blockPosition();
                if (raider.isRemoved() || raider.level().dimension() != level.dimension() || this.center.distSqr(blockPos) >= 12544.0) {
                    set.add(raider);
                }
                else {
                    if (raider.tickCount <= 600) {
                        continue;
                    }
                    if (level.getEntity(raider.getUUID()) == null) {
                        set.add(raider);
                    }
                    if (!level.isVillage(blockPos) && raider.getNoActionTime() > 2400) {
                        raider.setTicksOutsideRaid(raider.getTicksOutsideRaid() + 1);
                    }
                    if (raider.getTicksOutsideRaid() < 30) {
                        continue;
                    }
                    set.add(raider);
                }
            }
        }
        for (final Raider raider2 : set) {
            this.removeFromRaid(level, raider2, true);
            if (raider2.isPatrolLeader()) {
                this.removeLeader(raider2.getWave());
            }
        }
    }
    
    private void playSound(final ServerLevel level, final BlockPos pos) {
        final float f = 13.0f;
        final int i = 64;
        final Collection<ServerPlayer> players = this.raidEvent.getPlayers();
        final long randomLong = this.random.nextLong();
        for (final ServerPlayer serverPlayer : level.players()) {
            final Vec3 vec3 = serverPlayer.position();
            final Vec3 vec4 = Vec3.atCenterOf(pos);
            final double squareRoot = Math.sqrt((vec4.x - vec3.x) * (vec4.x - vec3.x) + (vec4.z - vec3.z) * (vec4.z - vec3.z));
            final double d = vec3.x + 13.0 / squareRoot * (vec4.x - vec3.x);
            final double d2 = vec3.z + 13.0 / squareRoot * (vec4.z - vec3.z);
            if (squareRoot <= 64.0 || players.contains(serverPlayer)) {
                serverPlayer.connection.send(new ClientboundSoundPacket(SoundEvents.RAID_HORN, SoundSource.NEUTRAL, d, serverPlayer.getY(), d2, 64.0f, 1.0f, randomLong));
            }
        }
    }
    
    private void spawnGroup(final ServerLevel level, final BlockPos pos) {
        boolean flag = false;
        final int wave;
        final int i = wave = this.groupsSpawned + 1;
        this.totalHealth = 0.0f;
        final DifficultyInstance currentDifficultyAt = level.getCurrentDifficultyAt(pos);
        final boolean shouldSpawnBonusGroup = this.shouldSpawnBonusGroup();
        for (final RaiderType raiderType : RaiderType.VALUES) {
            final int i2 = this.getDefaultNumSpawns(raiderType, i, shouldSpawnBonusGroup) + this.getPotentialBonusSpawns(raiderType, this.random, i, currentDifficultyAt, shouldSpawnBonusGroup);
            int i3 = 0;
            for (int i4 = 0; i4 < i2; ++i4) {
                final Raider raider = (Raider)raiderType.entityType.create(level, EntitySpawnReason.EVENT);
                if (raider == null) {
                    break;
                }
                if (!flag && raider.canBeLeader()) {
                    raider.setPatrolLeader(true);
                    this.setLeader(i, raider);
                    flag = true;
                }
                this.joinRaid(level, i, raider, pos, false);
                if (raiderType.entityType == EntityType.RAVAGER) {
                    Raider raider2 = null;
                    if (i == this.getNumGroups(Difficulty.NORMAL)) {
                        raider2 = EntityType.PILLAGER.create(level, EntitySpawnReason.EVENT);
                    }
                    else if (i >= this.getNumGroups(Difficulty.HARD)) {
                        if (i3 == 0) {
                            raider2 = EntityType.EVOKER.create(level, EntitySpawnReason.EVENT);
                        }
                        else {
                            raider2 = EntityType.VINDICATOR.create(level, EntitySpawnReason.EVENT);
                        }
                    }
                    ++i3;
                    if (raider2 != null) {
                        this.joinRaid(level, i, raider2, pos, false);
                        raider2.snapTo(pos, 0.0f, 0.0f);
                        raider2.startRiding(raider, false, false);
                    }
                }
            }
        }
        this.waveSpawnPos = Optional.empty();
        ++this.groupsSpawned;
        this.updateBossbar();
        this.setDirty(level);
        CraftEventFactory.callRaidSpawnWaveEvent(level, this, Objects.requireNonNull(this.getLeader(wave)), this.groupRaiderMap.get(wave));
    }
    
    public void joinRaid(final ServerLevel level, final int wave, final Raider raider, final BlockPos pos, final boolean isRecruited) {
        final boolean flag = this.addWaveMob(level, wave, raider);
        if (flag) {
            raider.setCurrentRaid(this);
            raider.setWave(wave);
            raider.setCanJoinRaid(true);
            raider.setTicksOutsideRaid(0);
            if (!isRecruited && pos != null) {
                raider.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
                raider.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
                raider.applyRaidBuffs(level, wave, false);
                raider.setOnGround(true);
                level.addFreshEntityWithPassengers(raider, CreatureSpawnEvent.SpawnReason.RAID);
            }
        }
    }
    
    public void updateBossbar() {
        this.isBarDirty = true;
    }
    
    private void updateBossbarInternal() {
        this.raidEvent.setProgress(Mth.clamp(this.getHealthOfLivingRaiders() / this.totalHealth, 0.0f, 1.0f));
    }
    
    public float getHealthOfLivingRaiders() {
        float f = 0.0f;
        for (final Set<Raider> set : this.groupRaiderMap.values()) {
            for (final Raider raider : set) {
                f += raider.getHealth();
            }
        }
        return f;
    }
    
    private boolean shouldSpawnGroup() {
        return this.raidCooldownTicks == 0 && (this.groupsSpawned < this.numGroups || this.shouldSpawnBonusGroup()) && this.getTotalRaidersAlive() == 0;
    }
    
    public int getTotalRaidersAlive() {
        int total = 0;
        for (final Set<Raider> group : this.groupRaiderMap.values()) {
            total += group.size();
        }
        return total;
    }
    
    public void removeFromRaid(final ServerLevel level, final Raider raider, final boolean wanderedOutOfRaid) {
        final Set<Raider> set = this.groupRaiderMap.get(raider.getWave());
        if (set != null) {
            final boolean flag = set.remove(raider);
            if (flag) {
                if (wanderedOutOfRaid) {
                    this.totalHealth -= raider.getHealth();
                }
                raider.setCurrentRaid(null);
                this.updateBossbar();
                this.setDirty(level);
            }
        }
    }
    
    private void setDirty(final ServerLevel level) {
        level.getRaids().setDirty();
    }
    
    public static ItemStack getOminousBannerInstance(final HolderGetter<BannerPattern> patternRegistry) {
        final ItemStack itemStack = new ItemStack(Items.WHITE_BANNER);
        final BannerPatternLayers bannerPatternLayers = new BannerPatternLayers.Builder().addIfRegistered(patternRegistry, BannerPatterns.RHOMBUS_MIDDLE, DyeColor.CYAN).addIfRegistered(patternRegistry, BannerPatterns.STRIPE_BOTTOM, DyeColor.LIGHT_GRAY).addIfRegistered(patternRegistry, BannerPatterns.STRIPE_CENTER, DyeColor.GRAY).addIfRegistered(patternRegistry, BannerPatterns.BORDER, DyeColor.LIGHT_GRAY).addIfRegistered(patternRegistry, BannerPatterns.STRIPE_MIDDLE, DyeColor.BLACK).addIfRegistered(patternRegistry, BannerPatterns.HALF_HORIZONTAL, DyeColor.LIGHT_GRAY).addIfRegistered(patternRegistry, BannerPatterns.CIRCLE_MIDDLE, DyeColor.LIGHT_GRAY).addIfRegistered(patternRegistry, BannerPatterns.BORDER, DyeColor.BLACK).build();
        itemStack.set(DataComponents.BANNER_PATTERNS, bannerPatternLayers);
        itemStack.set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.BANNER_PATTERNS, true));
        itemStack.set(DataComponents.ITEM_NAME, Raid.OMINOUS_BANNER_PATTERN_NAME);
        itemStack.set(DataComponents.RARITY, Rarity.UNCOMMON);
        return itemStack;
    }
    
    public Raider getLeader(final int wave) {
        return this.groupToLeaderMap.get(wave);
    }
    
    private BlockPos findRandomSpawnPos(final ServerLevel level, final int attempts) {
        final int i = this.raidCooldownTicks / 20;
        final float f = 0.22f * i - 0.24f;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final float f2 = level.random.nextFloat() * 6.2831855f;
        for (int i2 = 0; i2 < attempts; ++i2) {
            final float f3 = f2 + 3.1415927f * i2 / 8.0f;
            final int i3 = this.center.getX() + Mth.floor(Mth.cos(f3) * 32.0f * f) + level.random.nextInt(3) * Mth.floor(f);
            final int i4 = this.center.getZ() + Mth.floor(Mth.sin(f3) * 32.0f * f) + level.random.nextInt(3) * Mth.floor(f);
            final int height = level.getHeight(Heightmap.Types.WORLD_SURFACE, i3, i4);
            if (UniverseConfig.oldRaidBehavior || Mth.abs(height - this.center.getY()) <= 96) {
                mutableBlockPos.set(i3, height, i4);
                if (!level.isVillage(mutableBlockPos) || i <= 7) {
                    final int i5 = 10;
                    if (level.hasChunksAt(mutableBlockPos.getX() - 10, mutableBlockPos.getZ() - 10, mutableBlockPos.getX() + 10, mutableBlockPos.getZ() + 10) && level.isPositionEntityTicking(mutableBlockPos) && (Raid.RAVAGER_SPAWN_PLACEMENT_TYPE.isSpawnPositionOk(level, mutableBlockPos, EntityType.RAVAGER) || (level.getBlockState(mutableBlockPos.below()).is(Blocks.SNOW) && level.getBlockState(mutableBlockPos).isAir()))) {
                        return mutableBlockPos;
                    }
                }
            }
        }
        return null;
    }
    
    private boolean addWaveMob(final ServerLevel level, final int wave, final Raider raider) {
        return this.addWaveMob(level, wave, raider, true);
    }
    
    public boolean addWaveMob(final ServerLevel level, final int wave, final Raider raider, final boolean isRecruited) {
        this.groupRaiderMap.computeIfAbsent(Integer.valueOf(wave), integer -> Sets.newHashSet());
        final Set<Raider> set = this.groupRaiderMap.get(wave);
        Raider raider2 = null;
        for (final Raider raider3 : set) {
            if (raider3.getUUID().equals(raider.getUUID())) {
                raider2 = raider3;
                break;
            }
        }
        if (raider2 != null) {
            set.remove(raider2);
            set.add(raider);
        }
        set.add(raider);
        if (isRecruited) {
            this.totalHealth += raider.getHealth();
        }
        this.updateBossbar();
        this.setDirty(level);
        return true;
    }
    
    public void setLeader(final int wave, final Raider raider) {
        this.groupToLeaderMap.put(wave, raider);
        raider.setItemSlot(EquipmentSlot.HEAD, getOminousBannerInstance((HolderGetter<BannerPattern>)raider.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BANNER_PATTERN)));
        raider.setDropChance(EquipmentSlot.HEAD, 2.0f);
    }
    
    public void removeLeader(final int wave) {
        this.groupToLeaderMap.remove(wave);
    }
    
    public BlockPos getCenter() {
        return this.center;
    }
    
    private void setCenter(final BlockPos center) {
        this.center = center;
    }
    
    private int getDefaultNumSpawns(final RaiderType raiderType, final int wave, final boolean shouldSpawnBonusGroup) {
        return shouldSpawnBonusGroup ? raiderType.spawnsPerWaveBeforeBonus[this.numGroups] : raiderType.spawnsPerWaveBeforeBonus[wave];
    }
    
    private int getPotentialBonusSpawns(final RaiderType raiderType, final RandomSource random, final int wave, final DifficultyInstance difficulty, final boolean shouldSpawnBonusGroup) {
        final Difficulty difficulty2 = difficulty.getDifficulty();
        final boolean flag = difficulty2 == Difficulty.EASY;
        final boolean flag2 = difficulty2 == Difficulty.NORMAL;
        int i = 0;
        switch (raiderType.ordinal()) {
            case 0:
            case 2: {
                if (flag) {
                    i = random.nextInt(2);
                    break;
                }
                if (flag2) {
                    i = 1;
                    break;
                }
                i = 2;
                break;
            }
            default: {
                return 0;
            }
            case 3: {
                if (flag || wave <= 2 || wave == 4) {
                    return 0;
                }
                i = 1;
                break;
            }
            case 4: {
                i = ((!flag && shouldSpawnBonusGroup) ? 1 : 0);
                break;
            }
        }
        return (i > 0) ? random.nextInt(i + 1) : 0;
    }
    
    public boolean isActive() {
        return this.active;
    }
    
    public int getNumGroups(final Difficulty difficulty) {
        return switch (difficulty) {
            default -> throw new MatchException(null, null);
            case PEACEFUL -> 0;
            case EASY -> 3;
            case NORMAL -> 5;
            case HARD -> 7;
        };
    }
    
    public float getEnchantOdds() {
        final int raidOmenLevel = this.getRaidOmenLevel();
        if (raidOmenLevel == 2) {
            return 0.1f;
        }
        if (raidOmenLevel == 3) {
            return 0.25f;
        }
        if (raidOmenLevel == 4) {
            return 0.5f;
        }
        return (raidOmenLevel == 5) ? 0.75f : 0.0f;
    }
    
    public void addHeroOfTheVillage(final Entity player) {
        this.heroesOfTheVillage.add(player.getUUID());
    }
    
    public Collection<Raider> getRaiders() {
        final Set<Raider> allRaiders = new HashSet<Raider>();
        for (final Set<Raider> group : this.groupRaiderMap.values()) {
            allRaiders.addAll(group);
        }
        return allRaiders;
    }
    
    static {
        PDC_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
        RAVAGER_SPAWN_PLACEMENT_TYPE = SpawnPlacements.getPlacementType(EntityType.RAVAGER);
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.fieldOf("started").forGetter(raid -> raid.started), Codec.BOOL.fieldOf("active").forGetter(raid -> raid.active), Codec.LONG.fieldOf("ticks_active").forGetter(raid -> raid.ticksActive), Codec.INT.fieldOf("raid_omen_level").forGetter(raid -> raid.raidOmenLevel), Codec.INT.fieldOf("groups_spawned").forGetter(raid -> raid.groupsSpawned), Codec.INT.fieldOf("cooldown_ticks").forGetter(raid -> raid.raidCooldownTicks), Codec.INT.fieldOf("post_raid_ticks").forGetter(raid -> raid.postRaidTicks), Codec.FLOAT.fieldOf("total_health").forGetter(raid -> raid.totalHealth), Codec.INT.fieldOf("group_count").forGetter(raid -> raid.numGroups), RaidStatus.CODEC.fieldOf("status").forGetter(raid -> raid.status), BlockPos.CODEC.fieldOf("center").forGetter(raid -> raid.center), UUIDUtil.CODEC_SET.fieldOf("heroes_of_the_village").forGetter(raid -> raid.heroesOfTheVillage), CraftPersistentDataContainer.createCodec(Raid.PDC_TYPE_REGISTRY).lenientOptionalFieldOf("BukkitValues").forGetter(raid -> raid.persistentDataContainer.isEmpty() ? Optional.empty() : Optional.of(raid.persistentDataContainer))).apply(instance, Raid::new));
        OMINOUS_BANNER_PATTERN_NAME = Component.translatable("block.minecraft.ominous_banner");
        RAID_NAME_COMPONENT = Component.translatable("event.minecraft.raid");
        RAID_BAR_VICTORY_COMPONENT = Component.translatable("event.minecraft.raid.victory.full");
        RAID_BAR_DEFEAT_COMPONENT = Component.translatable("event.minecraft.raid.defeat.full");
        RAID_OMINOUS_BANNER_ITEM = getOminousBannerInstance((HolderGetter<BannerPattern>)MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BANNER_PATTERN));
    }
    
    enum RaidStatus implements StringRepresentable
    {
        ONGOING("ongoing"), 
        VICTORY("victory"), 
        LOSS("loss"), 
        STOPPED("stopped");
        
        public static final Codec<RaidStatus> CODEC;
        private final String name;
        
        private RaidStatus(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(RaidStatus::values);
        }
    }
    
    enum RaiderType
    {
        VINDICATOR((EntityType<? extends Raider>)EntityType.VINDICATOR, new int[] { 0, 0, 2, 0, 1, 4, 2, 5 }), 
        EVOKER((EntityType<? extends Raider>)EntityType.EVOKER, new int[] { 0, 0, 0, 0, 0, 1, 1, 2 }), 
        PILLAGER((EntityType<? extends Raider>)EntityType.PILLAGER, new int[] { 0, 4, 3, 3, 4, 4, 4, 2 }), 
        WITCH((EntityType<? extends Raider>)EntityType.WITCH, new int[] { 0, 0, 0, 0, 3, 0, 0, 1 }), 
        RAVAGER((EntityType<? extends Raider>)EntityType.RAVAGER, new int[] { 0, 0, 0, 1, 0, 1, 0, 2 });
        
        static final RaiderType[] VALUES;
        final EntityType<? extends Raider> entityType;
        final int[] spawnsPerWaveBeforeBonus;
        
        private RaiderType(final EntityType<? extends Raider> entityType, final int[] spawnsPerWaveBeforeBonus) {
            this.entityType = entityType;
            this.spawnsPerWaveBeforeBonus = spawnsPerWaveBeforeBonus;
        }
        
        static {
            VALUES = values();
        }
    }
}
