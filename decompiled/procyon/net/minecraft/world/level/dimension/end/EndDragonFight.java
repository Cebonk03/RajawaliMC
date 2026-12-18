// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.dimension.end;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import com.google.common.collect.Lists;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.data.worldgen.features.EndFeatures;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.boss.DragonBattle;
import org.bukkit.block.Block;
import io.papermc.paper.event.block.DragonEggFormEvent;
import org.bukkit.craftbukkit.boss.CraftDragonBattle;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import java.util.Set;
import com.google.common.collect.Sets;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Iterator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.TicketType;
import java.util.Optional;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.predicate.BlockPredicate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import com.google.common.collect.ContiguousSet;
import com.google.common.collect.DiscreteDomain;
import com.google.common.collect.Range;
import java.util.Collection;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import org.slf4j.Logger;

public class EndDragonFight
{
    private static final Logger LOGGER;
    private static final int MAX_TICKS_BEFORE_DRAGON_RESPAWN = 1200;
    private static final int TIME_BETWEEN_CRYSTAL_SCANS = 100;
    public static final int TIME_BETWEEN_PLAYER_SCANS = 20;
    private static final int ARENA_SIZE_CHUNKS = 8;
    public static final int ARENA_TICKET_LEVEL = 9;
    public static final int GATEWAY_COUNT = 20;
    private static final int GATEWAY_DISTANCE = 96;
    public static final int DRAGON_SPAWN_Y = 128;
    private final Predicate<Entity> validPlayer;
    private static final Component DEFAULT_BOSS_EVENT_NAME;
    public final ServerBossEvent dragonEvent;
    public final ServerLevel level;
    private final BlockPos origin;
    public final ObjectArrayList<Integer> gateways;
    private final BlockPattern exitPortalPattern;
    private int ticksSinceDragonSeen;
    private int crystalsAlive;
    private int ticksSinceCrystalsScanned;
    private int ticksSinceLastPlayerScan;
    private boolean dragonKilled;
    public boolean previouslyKilled;
    private boolean skipArenaLoadedCheck;
    public UUID dragonUUID;
    private boolean needsStateScanning;
    public BlockPos portalLocation;
    public DragonRespawnAnimation respawnStage;
    private int respawnTime;
    public List<EndCrystal> respawnCrystals;
    
    public EndDragonFight(final ServerLevel level, final long seed, final Data data) {
        this(level, seed, data, BlockPos.ZERO);
    }
    
    public EndDragonFight(final ServerLevel level, final long seed, final Data data, final BlockPos origin) {
        this.dragonEvent = (ServerBossEvent)new ServerBossEvent(EndDragonFight.DEFAULT_BOSS_EVENT_NAME, BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS).setPlayBossMusic(true).setCreateWorldFog(true);
        this.gateways = new ObjectArrayList<Integer>();
        this.ticksSinceLastPlayerScan = 21;
        this.skipArenaLoadedCheck = false;
        this.needsStateScanning = true;
        this.level = level;
        this.origin = origin;
        this.validPlayer = EntitySelector.ENTITY_STILL_ALIVE.and(EntitySelector.withinDistance(origin.getX(), 128 + origin.getY(), origin.getZ(), 192.0));
        this.needsStateScanning = data.needsStateScanning;
        this.dragonUUID = data.dragonUUID.orElse(null);
        this.dragonKilled = data.dragonKilled;
        this.previouslyKilled = data.previouslyKilled;
        if (data.isRespawning) {
            this.respawnStage = DragonRespawnAnimation.START;
        }
        if (data == Data.DEFAULT && !level.paperConfig().entities.spawning.scanForLegacyEnderDragon) {
            this.needsStateScanning = false;
            this.dragonKilled = true;
        }
        this.portalLocation = data.exitPortalLocation.orElse(null);
        this.gateways.addAll((Collection<?>)data.gateways.orElseGet(() -> {
            final ObjectArrayList<Integer> list = new ObjectArrayList<Integer>((Collection<? extends Integer>)ContiguousSet.create((Range)Range.closedOpen(0, 20), DiscreteDomain.integers()));
            Util.shuffle(list, RandomSource.create(seed));
            return list;
        }));
        (this.exitPortalPattern = BlockPatternBuilder.start().aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ").aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ").aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ").aisle("  ###  ", " #   # ", "#     #", "#  #  #", "#     #", " #   # ", "  ###  ").aisle("       ", "  ###  ", " ##### ", " ##### ", " ##### ", "  ###  ", "       ").where('#', BlockInWorld.hasState(BlockPredicate.forBlock(Blocks.BEDROCK))).build()).setRequiredBlock(Blocks.BEDROCK, 41);
    }
    
    @Deprecated
    @VisibleForTesting
    public void skipArenaLoadedCheck() {
        this.skipArenaLoadedCheck = true;
    }
    
    public Data saveData() {
        return new Data(this.needsStateScanning, this.dragonKilled, this.previouslyKilled, false, Optional.ofNullable(this.dragonUUID), Optional.ofNullable(this.portalLocation), (Optional<List<Integer>>)Optional.of(this.gateways));
    }
    
    public void tick() {
        this.dragonEvent.setVisible(!this.dragonKilled);
        if (++this.ticksSinceLastPlayerScan >= 20) {
            this.updatePlayers();
            this.ticksSinceLastPlayerScan = 0;
        }
        if (!this.dragonEvent.getPlayers().isEmpty()) {
            this.level.getChunkSource().addTicketWithRadius(TicketType.DRAGON, new ChunkPos(0, 0), 9);
            final boolean isArenaLoaded = this.isArenaLoaded();
            if (this.needsStateScanning && isArenaLoaded) {
                this.scanState();
                this.needsStateScanning = false;
            }
            if (this.respawnStage != null) {
                if (this.respawnCrystals == null && isArenaLoaded) {
                    this.respawnStage = null;
                    this.tryRespawn();
                }
                this.respawnStage.tick(this.level, this, this.respawnCrystals, this.respawnTime++, this.portalLocation);
            }
            if (!this.dragonKilled) {
                if ((this.dragonUUID == null || ++this.ticksSinceDragonSeen >= 1200) && isArenaLoaded) {
                    this.findOrCreateDragon();
                    this.ticksSinceDragonSeen = 0;
                }
                if (++this.ticksSinceCrystalsScanned >= 100 && isArenaLoaded) {
                    this.updateCrystalCount();
                    this.ticksSinceCrystalsScanned = 0;
                }
            }
        }
        else {
            this.level.getChunkSource().removeTicketWithRadius(TicketType.DRAGON, new ChunkPos(0, 0), 9);
        }
    }
    
    private void scanState() {
        EndDragonFight.LOGGER.info("Scanning for legacy world dragon fight...");
        final boolean hasActiveExitPortal = this.hasActiveExitPortal();
        if (hasActiveExitPortal) {
            EndDragonFight.LOGGER.info("Found that the dragon has been killed in this world already.");
            this.previouslyKilled = true;
        }
        else {
            EndDragonFight.LOGGER.info("Found that the dragon has not yet been killed in this world.");
            this.previouslyKilled = false;
            if (this.findExitPortal() == null) {
                this.spawnExitPortal(false);
            }
        }
        final List<? extends EnderDragon> dragons = this.level.getDragons();
        if (dragons.isEmpty()) {
            this.dragonKilled = true;
        }
        else {
            final EnderDragon enderDragon = (EnderDragon)dragons.get(0);
            this.dragonUUID = enderDragon.getUUID();
            EndDragonFight.LOGGER.info("Found that there's a dragon still alive ({})", enderDragon);
            this.dragonKilled = false;
            if (!hasActiveExitPortal && this.level.paperConfig().entities.behavior.shouldRemoveDragon) {
                EndDragonFight.LOGGER.info("But we didn't have a portal, let's remove it.");
                enderDragon.discard(null);
                this.dragonUUID = null;
            }
        }
        if (!this.previouslyKilled && this.dragonKilled) {
            this.dragonKilled = false;
        }
    }
    
    private void findOrCreateDragon() {
        final List<? extends EnderDragon> dragons = this.level.getDragons();
        if (dragons.isEmpty()) {
            EndDragonFight.LOGGER.debug("Haven't seen the dragon, respawning it");
            this.createNewDragon();
        }
        else {
            EndDragonFight.LOGGER.debug("Haven't seen our dragon, but found another one to use.");
            this.dragonUUID = ((EnderDragon)dragons.get(0)).getUUID();
        }
    }
    
    public void setRespawnStage(final DragonRespawnAnimation state) {
        if (this.respawnStage == null) {
            throw new IllegalStateException("Dragon respawn isn't in progress, can't skip ahead in the animation.");
        }
        this.respawnTime = 0;
        if (state == DragonRespawnAnimation.END) {
            this.respawnStage = null;
            this.dragonKilled = false;
            final EnderDragon enderDragon = this.createNewDragon();
            if (enderDragon != null) {
                for (final ServerPlayer serverPlayer : this.dragonEvent.getPlayers()) {
                    CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, enderDragon);
                }
            }
        }
        else {
            this.respawnStage = state;
        }
    }
    
    private boolean hasActiveExitPortal() {
        for (int i = -8; i <= 8; ++i) {
            for (int i2 = -8; i2 <= 8; ++i2) {
                final LevelChunk chunk = this.level.getChunk(i, i2);
                for (final BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof TheEndPortalBlockEntity) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    public BlockPattern.BlockPatternMatch findExitPortal() {
        final ChunkPos chunkPos = new ChunkPos(this.origin);
        for (int i = -8 + chunkPos.x; i <= 8 + chunkPos.x; ++i) {
            for (int i2 = -8 + chunkPos.z; i2 <= 8 + chunkPos.z; ++i2) {
                final LevelChunk chunk = this.level.getChunk(i, i2);
                for (final BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof TheEndPortalBlockEntity) {
                        final BlockPattern.BlockPatternMatch blockPatternMatch = this.exitPortalPattern.find(this.level, blockEntity.getBlockPos());
                        if (blockPatternMatch != null) {
                            final BlockPos pos = blockPatternMatch.getBlock(3, 3, 3).getPos();
                            if (this.portalLocation == null) {
                                this.portalLocation = pos;
                            }
                            return blockPatternMatch;
                        }
                        continue;
                    }
                }
            }
        }
        final BlockPos location = EndPodiumFeature.getLocation(this.origin);
        int i3;
        for (int i2 = i3 = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, location).getY(); i3 >= this.level.getMinY(); --i3) {
            final BlockPattern.BlockPatternMatch blockPatternMatch2 = this.exitPortalPattern.find(this.level, new BlockPos(location.getX(), i3, location.getZ()));
            if (blockPatternMatch2 != null) {
                if (this.portalLocation == null) {
                    this.portalLocation = blockPatternMatch2.getBlock(3, 3, 3).getPos();
                }
                return blockPatternMatch2;
            }
        }
        return null;
    }
    
    private boolean isArenaLoaded() {
        if (this.skipArenaLoadedCheck) {
            return true;
        }
        final ChunkPos chunkPos = new ChunkPos(this.origin);
        for (int i = -8 + chunkPos.x; i <= 8 + chunkPos.x; ++i) {
            for (int i2 = 8 + chunkPos.z; i2 <= 8 + chunkPos.z; ++i2) {
                final ChunkAccess chunk = this.level.getChunk(i, i2, ChunkStatus.FULL, false);
                if (!(chunk instanceof LevelChunk)) {
                    return false;
                }
                final FullChunkStatus fullStatus = ((LevelChunk)chunk).getFullStatus();
                if (!fullStatus.isOrAfterBlockTicking) {
                    return false;
                }
            }
        }
        return true;
    }
    
    private void updatePlayers() {
        final Set<ServerPlayer> set = (Set<ServerPlayer>)Sets.newHashSet();
        for (final ServerPlayer serverPlayer : this.level.getPlayers(this.validPlayer)) {
            this.dragonEvent.addPlayer(serverPlayer);
            set.add(serverPlayer);
        }
        final Set<ServerPlayer> set2 = (Set<ServerPlayer>)Sets.newHashSet((Iterable<?>)this.dragonEvent.getPlayers());
        set2.removeAll(set);
        for (final ServerPlayer serverPlayer2 : set2) {
            this.dragonEvent.removePlayer(serverPlayer2);
        }
    }
    
    private void updateCrystalCount() {
        this.ticksSinceCrystalsScanned = 0;
        this.crystalsAlive = 0;
        for (final SpikeFeature.EndSpike endSpike : SpikeFeature.getSpikesForLevel(this.level)) {
            this.crystalsAlive += this.level.getEntitiesOfClass(EndCrystal.class, endSpike.getTopBoundingBox()).size();
        }
        EndDragonFight.LOGGER.debug("Found {} end crystals still alive", (Object)this.crystalsAlive);
    }
    
    public void setDragonKilled(final EnderDragon dragon) {
        if (dragon.getUUID().equals(this.dragonUUID)) {
            this.dragonEvent.setProgress(0.0f);
            this.dragonEvent.setVisible(false);
            this.spawnExitPortal(true);
            this.spawnNewGateway();
            final BlockPos eggPosition = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.getLocation(this.origin));
            final CraftBlockState eggState = CraftBlockStates.getBlockState(this.level, eggPosition);
            eggState.setData(Blocks.DRAGON_EGG.defaultBlockState());
            final DragonEggFormEvent eggEvent = new DragonEggFormEvent(CraftBlock.at(this.level, eggPosition), eggState, new CraftDragonBattle(this));
            if (!this.level.paperConfig().entities.behavior.enderDragonsDeathAlwaysPlacesDragonEgg) {
                if (this.previouslyKilled) {
                    eggEvent.setCancelled(true);
                }
            }
            if (eggEvent.callEvent()) {
                ((CraftBlockState)eggEvent.getNewState()).place(3);
            }
            this.previouslyKilled = true;
            this.dragonKilled = true;
        }
    }
    
    @Deprecated
    @VisibleForTesting
    public void removeAllGateways() {
        this.gateways.clear();
    }
    
    public boolean spawnNewGatewayIfPossible() {
        if (!this.gateways.isEmpty()) {
            this.spawnNewGateway();
            return true;
        }
        return false;
    }
    
    public List<EndCrystal> getSpikeCrystals() {
        final List<EndCrystal> endCrystals = new ArrayList<EndCrystal>();
        for (final SpikeFeature.EndSpike spike : SpikeFeature.getSpikesForLevel(this.level)) {
            endCrystals.addAll(this.level.getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()));
        }
        return endCrystals;
    }
    
    private void spawnNewGateway() {
        if (!this.gateways.isEmpty()) {
            final int i = this.gateways.remove(this.gateways.size() - 1);
            final int floor = Mth.floor(96.0 * Math.cos(2.0 * (-3.141592653589793 + 0.15707963267948966 * i)));
            final int floor2 = Mth.floor(96.0 * Math.sin(2.0 * (-3.141592653589793 + 0.15707963267948966 * i)));
            this.spawnNewGateway(new BlockPos(floor, 75, floor2));
        }
    }
    
    public void spawnNewGateway(final BlockPos pos) {
        this.level.levelEvent(3000, pos, 0);
        this.level.registryAccess().lookup((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).flatMap(registry -> registry.get(EndFeatures.END_GATEWAY_DELAYED)).ifPresent(endGatewayFeature -> endGatewayFeature.value().place(this.level, this.level.getChunkSource().getGenerator(), RandomSource.create(), pos));
    }
    
    public void spawnExitPortal(final boolean active) {
        final EndPodiumFeature endPodiumFeature = new EndPodiumFeature(active);
        if (this.portalLocation == null) {
            this.portalLocation = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.origin)).below();
            while (this.level.getBlockState(this.portalLocation).is(Blocks.BEDROCK) && this.portalLocation.getY() > 63) {
                this.portalLocation = this.portalLocation.below();
            }
            this.portalLocation = this.portalLocation.atY(Math.max(this.level.getMinY() + 1, this.portalLocation.getY()));
        }
        if (this.portalLocation.getY() <= this.level.getMinY()) {
            this.portalLocation = this.portalLocation.atY(this.level.getMinY() + 1);
        }
        if (endPodiumFeature.place(FeatureConfiguration.NONE, this.level, this.level.getChunkSource().getGenerator(), RandomSource.create(), this.portalLocation)) {
            final int i = Mth.positiveCeilDiv(4, 16);
            this.level.getChunkSource().chunkMap.waitForLightBeforeSending(new ChunkPos(this.portalLocation), i);
        }
    }
    
    private EnderDragon createNewDragon() {
        this.level.getChunkAt(new BlockPos(this.origin.getX(), 128 + this.origin.getY(), this.origin.getZ()));
        final EnderDragon enderDragon = EntityType.ENDER_DRAGON.create(this.level, EntitySpawnReason.EVENT);
        if (enderDragon != null) {
            enderDragon.setDragonFight(this);
            enderDragon.setFightOrigin(this.origin);
            enderDragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
            enderDragon.snapTo(this.origin.getX(), 128 + this.origin.getY(), this.origin.getZ(), this.level.random.nextFloat() * 360.0f, 0.0f);
            this.level.addFreshEntity(enderDragon);
            this.dragonUUID = enderDragon.getUUID();
            this.resetSpikeCrystals();
        }
        return enderDragon;
    }
    
    public void updateDragon(final EnderDragon dragon) {
        if (dragon.getUUID().equals(this.dragonUUID)) {
            this.dragonEvent.setProgress(dragon.getHealth() / dragon.getMaxHealth());
            this.ticksSinceDragonSeen = 0;
            if (dragon.hasCustomName()) {
                this.dragonEvent.setName(dragon.getDisplayName());
            }
            else {
                this.dragonEvent.setName(EndDragonFight.DEFAULT_BOSS_EVENT_NAME);
            }
        }
    }
    
    public int getCrystalsAlive() {
        return this.crystalsAlive;
    }
    
    public void onCrystalDestroyed(final EndCrystal crystal, final DamageSource damageSource) {
        if (this.respawnStage != null && this.respawnCrystals.contains(crystal)) {
            EndDragonFight.LOGGER.debug("Aborting respawn sequence");
            this.respawnStage = null;
            this.respawnTime = 0;
            this.resetSpikeCrystals();
            this.spawnExitPortal(true);
        }
        else {
            this.updateCrystalCount();
            final Entity entity = this.level.getEntity(this.dragonUUID);
            if (entity instanceof final EnderDragon enderDragon) {
                enderDragon.onCrystalDestroyed(this.level, crystal, crystal.blockPosition(), damageSource);
            }
        }
    }
    
    public boolean hasPreviouslyKilledDragon() {
        return this.previouslyKilled;
    }
    
    public boolean tryRespawn() {
        return this.tryRespawn(null);
    }
    
    public boolean tryRespawn(final BlockPos placedEndCrystalPos) {
        if (this.dragonKilled && this.respawnStage == null) {
            BlockPos blockPos = this.portalLocation;
            if (blockPos == null) {
                EndDragonFight.LOGGER.debug("Tried to respawn, but need to find the portal first.");
                final BlockPattern.BlockPatternMatch blockPatternMatch = this.findExitPortal();
                if (blockPatternMatch == null) {
                    EndDragonFight.LOGGER.debug("Couldn't find a portal, so we made one.");
                    this.spawnExitPortal(true);
                }
                else {
                    EndDragonFight.LOGGER.debug("Found the exit portal & saved its location for next time.");
                }
                blockPos = this.portalLocation;
            }
            if (placedEndCrystalPos != null && !this.level.paperConfig().misc.allowRemoteEnderDragonRespawning) {
                final int dy = placedEndCrystalPos.getY() - blockPos.getY();
                if (dy != 0 && dy != 1) {
                    return false;
                }
                final int dx = placedEndCrystalPos.getX() - blockPos.getX();
                final int dz = placedEndCrystalPos.getZ() - blockPos.getZ();
                if ((dx < -1 || dx > 1 || dz < -3 || dz > 3) && (dx < -3 || dx > 3 || dz < -1 || dz > 1)) {
                    return false;
                }
            }
            final List<EndCrystal> list = (List<EndCrystal>)Lists.newArrayList();
            final BlockPos blockPos2 = blockPos.above(1);
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                final List<EndCrystal> entitiesOfClass = this.level.getEntitiesOfClass(EndCrystal.class, new AABB(blockPos2.relative(direction, 2)));
                if (entitiesOfClass.isEmpty()) {
                    return false;
                }
                list.addAll(entitiesOfClass);
            }
            EndDragonFight.LOGGER.debug("Found all crystals, respawning dragon.");
            return this.respawnDragon(list);
        }
        return false;
    }
    
    public boolean respawnDragon(final List<EndCrystal> crystals) {
        if (this.dragonKilled && this.respawnStage == null) {
            for (BlockPattern.BlockPatternMatch blockPatternMatch = this.findExitPortal(); blockPatternMatch != null; blockPatternMatch = this.findExitPortal()) {
                for (int i = 0; i < this.exitPortalPattern.getWidth(); ++i) {
                    for (int i2 = 0; i2 < this.exitPortalPattern.getHeight(); ++i2) {
                        for (int i3 = 0; i3 < this.exitPortalPattern.getDepth(); ++i3) {
                            final BlockInWorld block = blockPatternMatch.getBlock(i, i2, i3);
                            if (block.getState().is(Blocks.BEDROCK) || block.getState().is(Blocks.END_PORTAL)) {
                                this.level.setBlockAndUpdate(block.getPos(), Blocks.END_STONE.defaultBlockState());
                            }
                        }
                    }
                }
            }
            this.respawnStage = DragonRespawnAnimation.START;
            this.respawnTime = 0;
            this.spawnExitPortal(false);
            this.respawnCrystals = crystals;
            return true;
        }
        return false;
    }
    
    public void resetSpikeCrystals() {
        for (final SpikeFeature.EndSpike endSpike : SpikeFeature.getSpikesForLevel(this.level)) {
            for (final EndCrystal endCrystal : this.level.getEntitiesOfClass(EndCrystal.class, endSpike.getTopBoundingBox())) {
                endCrystal.setInvulnerable(false);
                endCrystal.setBeamTarget(null);
            }
        }
    }
    
    public UUID getDragonUUID() {
        return this.dragonUUID;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DEFAULT_BOSS_EVENT_NAME = Component.translatable("entity.minecraft.ender_dragon");
    }
    
    record Data(boolean needsStateScanning, boolean dragonKilled, boolean previouslyKilled, boolean isRespawning, Optional<UUID> dragonUUID, Optional<BlockPos> exitPortalLocation, Optional<List<Integer>> gateways) {
        public static final Codec<Data> CODEC;
        public static final Data DEFAULT;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.fieldOf("NeedsStateScanning").orElse(true).forGetter(Data::needsStateScanning), Codec.BOOL.fieldOf("DragonKilled").orElse(false).forGetter(Data::dragonKilled), Codec.BOOL.fieldOf("PreviouslyKilled").orElse(false).forGetter(Data::previouslyKilled), Codec.BOOL.lenientOptionalFieldOf("IsRespawning", false).forGetter(Data::isRespawning), UUIDUtil.CODEC.lenientOptionalFieldOf("Dragon").forGetter(Data::dragonUUID), BlockPos.CODEC.lenientOptionalFieldOf("ExitPortalLocation").forGetter(Data::exitPortalLocation), Codec.list(Codec.INT).lenientOptionalFieldOf("Gateways").forGetter(Data::gateways)).apply(instance, Data::new));
            DEFAULT = new Data(true, false, false, false, Optional.empty(), Optional.empty(), Optional.empty());
        }
    }
}
