// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.trialspawner;

import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.stream.Stream;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Mob;
import java.util.function.Function;
import java.util.Objects;
import java.util.Iterator;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.core.Position;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import java.util.Collection;
import java.util.HashSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.SpawnData;
import java.util.Optional;
import java.util.UUID;
import java.util.Set;

public class TrialSpawnerStateData
{
    private static final String TAG_SPAWN_DATA = "spawn_data";
    private static final String TAG_NEXT_MOB_SPAWNS_AT = "next_mob_spawns_at";
    private static final int DELAY_BETWEEN_PLAYER_SCANS = 20;
    private static final int TRIAL_OMEN_PER_BAD_OMEN_LEVEL = 18000;
    public final Set<UUID> detectedPlayers;
    public final Set<UUID> currentMobs;
    public long cooldownEndsAt;
    public long nextMobSpawnsAt;
    int totalMobsSpawned;
    public Optional<SpawnData> nextSpawnData;
    Optional<ResourceKey<LootTable>> ejectingLootTable;
    private Entity displayEntity;
    private WeightedList<ItemStack> dispensing;
    double spin;
    double oSpin;
    
    public TrialSpawnerStateData() {
        this.detectedPlayers = new HashSet<UUID>();
        this.currentMobs = new HashSet<UUID>();
        this.nextSpawnData = Optional.empty();
        this.ejectingLootTable = Optional.empty();
    }
    
    public Packed pack() {
        return new Packed(Set.copyOf((Collection<? extends UUID>)this.detectedPlayers), Set.copyOf((Collection<? extends UUID>)this.currentMobs), this.cooldownEndsAt, this.nextMobSpawnsAt, this.totalMobsSpawned, this.nextSpawnData, this.ejectingLootTable);
    }
    
    public void apply(final Packed data) {
        this.detectedPlayers.clear();
        this.detectedPlayers.addAll(data.detectedPlayers);
        this.currentMobs.clear();
        this.currentMobs.addAll(data.currentMobs);
        this.cooldownEndsAt = data.cooldownEndsAt;
        this.nextMobSpawnsAt = data.nextMobSpawnsAt;
        this.totalMobsSpawned = data.totalMobsSpawned;
        this.nextSpawnData = data.nextSpawnData;
        this.ejectingLootTable = data.ejectingLootTable;
    }
    
    public void reset() {
        this.currentMobs.clear();
        this.nextSpawnData = Optional.empty();
        this.resetStatistics();
    }
    
    public void resetStatistics() {
        this.detectedPlayers.clear();
        this.totalMobsSpawned = 0;
        this.nextMobSpawnsAt = 0L;
        this.cooldownEndsAt = 0L;
    }
    
    public boolean hasMobToSpawn(final TrialSpawner spawner, final RandomSource random) {
        final boolean isPresent = this.getOrCreateNextSpawnData(spawner, random).getEntityToSpawn().getString("id").isPresent();
        return isPresent || !spawner.activeConfig().spawnPotentialsDefinition().isEmpty();
    }
    
    public boolean hasFinishedSpawningAllMobs(final TrialSpawnerConfig config, final int players) {
        return this.totalMobsSpawned >= config.calculateTargetTotalMobs(players);
    }
    
    public boolean haveAllCurrentMobsDied() {
        return this.currentMobs.isEmpty();
    }
    
    public boolean isReadyToSpawnNextMob(final ServerLevel level, final TrialSpawnerConfig config, final int players) {
        return level.getGameTime() >= this.nextMobSpawnsAt && this.currentMobs.size() < config.calculateTargetSimultaneousMobs(players);
    }
    
    public int countAdditionalPlayers(final BlockPos pos) {
        if (this.detectedPlayers.isEmpty()) {
            Util.logAndPauseIfInIde("Trial Spawner at " + String.valueOf(pos) + " has no detected players");
        }
        return Math.max(0, this.detectedPlayers.size() - 1);
    }
    
    public void tryDetectPlayers(final ServerLevel level, final BlockPos pos, final TrialSpawner spawner) {
        final boolean flag = (pos.asLong() + level.getGameTime()) % 20L != 0L;
        if (!flag && (!spawner.getState().equals(TrialSpawnerState.COOLDOWN) || !spawner.isOminous())) {
            final List<UUID> list = spawner.getPlayerDetector().detect(level, spawner.getEntitySelector(), pos, spawner.getRequiredPlayerRange(), true);
            boolean flag2;
            if (!spawner.isOminous() && !list.isEmpty()) {
                final Optional<Pair<Player, Holder<MobEffect>>> optional = findPlayerWithOminousEffect(level, list);
                optional.ifPresent(pair -> {
                    final Player player = pair.getFirst();
                    if (pair.getSecond() == MobEffects.BAD_OMEN) {
                        transformBadOmenIntoTrialOmen(player);
                    }
                    level.levelEvent(3020, BlockPos.containing(player.getEyePosition()), 0);
                    spawner.applyOminous(level, pos);
                    return;
                });
                flag2 = optional.isPresent();
            }
            else {
                flag2 = false;
            }
            if (!spawner.getState().equals(TrialSpawnerState.COOLDOWN) || flag2) {
                final boolean isEmpty = spawner.getStateData().detectedPlayers.isEmpty();
                final List<UUID> list2 = isEmpty ? list : spawner.getPlayerDetector().detect(level, spawner.getEntitySelector(), pos, spawner.getRequiredPlayerRange(), false);
                if (this.detectedPlayers.addAll(list2)) {
                    this.nextMobSpawnsAt = Math.max(level.getGameTime() + 40L, this.nextMobSpawnsAt);
                    if (!flag2) {
                        final int i = spawner.isOminous() ? 3019 : 3013;
                        level.levelEvent(i, pos, this.detectedPlayers.size());
                    }
                }
            }
        }
    }
    
    private static Optional<Pair<Player, Holder<MobEffect>>> findPlayerWithOminousEffect(final ServerLevel level, final List<UUID> players) {
        Player player = null;
        for (final UUID uuid : players) {
            final Player playerByUuid = level.getPlayerByUUID(uuid);
            if (playerByUuid != null) {
                final Holder<MobEffect> holder = MobEffects.TRIAL_OMEN;
                if (playerByUuid.hasEffect(holder)) {
                    return Optional.of(Pair.of(playerByUuid, holder));
                }
                if (!playerByUuid.hasEffect(MobEffects.BAD_OMEN)) {
                    continue;
                }
                player = playerByUuid;
            }
        }
        return Optional.ofNullable(player).map(player1 -> Pair.of(player1, MobEffects.BAD_OMEN));
    }
    
    public void resetAfterBecomingOminous(final TrialSpawner spawner, final ServerLevel level) {
        final Stream<Object> stream = this.currentMobs.stream();
        Objects.requireNonNull(level);
        stream.map((Function<? super Object, ?>)level::getEntity).forEach(entity -> {
            if (entity != null) {
                level.levelEvent(3012, entity.blockPosition(), TrialSpawner.FlameParticle.NORMAL.encode());
                if (entity instanceof final Mob mob) {
                    mob.dropPreservedEquipment(level);
                }
                entity.remove(Entity.RemovalReason.DISCARDED, EntityRemoveEvent.Cause.DESPAWN);
            }
            return;
        });
        if (!spawner.ominousConfig().spawnPotentialsDefinition().isEmpty()) {
            this.nextSpawnData = Optional.empty();
        }
        this.totalMobsSpawned = 0;
        this.currentMobs.clear();
        this.nextMobSpawnsAt = level.getGameTime() + spawner.ominousConfig().ticksBetweenSpawn();
        spawner.markUpdated();
        this.cooldownEndsAt = level.getGameTime() + spawner.ominousConfig().ticksBetweenItemSpawners();
    }
    
    private static void transformBadOmenIntoTrialOmen(final Player player) {
        final MobEffectInstance effect = player.getEffect(MobEffects.BAD_OMEN);
        if (effect != null) {
            final int i = effect.getAmplifier() + 1;
            final int i2 = 18000 * i;
            player.removeEffect(MobEffects.BAD_OMEN);
            player.addEffect(new MobEffectInstance(MobEffects.TRIAL_OMEN, i2, 0));
        }
    }
    
    public boolean isReadyToOpenShutter(final ServerLevel level, final float delay, final int targetCooldownLength) {
        final long l = this.cooldownEndsAt - targetCooldownLength;
        return level.getGameTime() >= l + delay;
    }
    
    public boolean isReadyToEjectItems(final ServerLevel level, final float delay, final int targetCooldownLength) {
        final long l = this.cooldownEndsAt - targetCooldownLength;
        return (level.getGameTime() - l) % delay == 0.0f;
    }
    
    public boolean isCooldownFinished(final ServerLevel level) {
        return level.getGameTime() >= this.cooldownEndsAt;
    }
    
    protected SpawnData getOrCreateNextSpawnData(final TrialSpawner spawner, final RandomSource random) {
        if (this.nextSpawnData.isPresent()) {
            return this.nextSpawnData.get();
        }
        final WeightedList<SpawnData> weightedList = spawner.activeConfig().spawnPotentialsDefinition();
        final Optional<SpawnData> optional = weightedList.isEmpty() ? this.nextSpawnData : weightedList.getRandom(random);
        this.nextSpawnData = Optional.of(optional.orElseGet(SpawnData::new));
        spawner.markUpdated();
        return this.nextSpawnData.get();
    }
    
    public Entity getOrCreateDisplayEntity(final TrialSpawner spawner, final Level level, final TrialSpawnerState spawnerState) {
        if (!spawnerState.hasSpinningMob()) {
            return null;
        }
        if (this.displayEntity == null) {
            final CompoundTag entityToSpawn = this.getOrCreateNextSpawnData(spawner, level.getRandom()).getEntityToSpawn();
            if (entityToSpawn.getString("id").isPresent()) {
                this.displayEntity = EntityType.loadEntityRecursive(entityToSpawn, level, EntitySpawnReason.TRIAL_SPAWNER, EntityProcessor.NOP);
            }
        }
        return this.displayEntity;
    }
    
    public CompoundTag getUpdateTag(final TrialSpawnerState spawnerState) {
        final CompoundTag compoundTag = new CompoundTag();
        if (spawnerState == TrialSpawnerState.ACTIVE) {
            compoundTag.putLong("next_mob_spawns_at", this.nextMobSpawnsAt);
        }
        this.nextSpawnData.ifPresent(data -> compoundTag.store("spawn_data", SpawnData.CODEC, data));
        return compoundTag;
    }
    
    public double getSpin() {
        return this.spin;
    }
    
    public double getOSpin() {
        return this.oSpin;
    }
    
    WeightedList<ItemStack> getDispensingItems(final ServerLevel level, final TrialSpawnerConfig config, final BlockPos pos) {
        if (this.dispensing != null) {
            return this.dispensing;
        }
        final LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(config.itemsToDropWhenOminous());
        final LootParams lootParams = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        final long l = lowResolutionPosition(level, pos);
        final ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(lootParams, l);
        if (randomItems.isEmpty()) {
            return WeightedList.of();
        }
        final WeightedList.Builder<ItemStack> builder = WeightedList.builder();
        for (final ItemStack itemStack : randomItems) {
            builder.add(itemStack.copyWithCount(1), itemStack.getCount());
        }
        return this.dispensing = builder.build();
    }
    
    private static long lowResolutionPosition(final ServerLevel level, final BlockPos pos) {
        final BlockPos blockPos = new BlockPos(Mth.floor(pos.getX() / 30.0f), Mth.floor(pos.getY() / 20.0f), Mth.floor(pos.getZ() / 30.0f));
        return level.getSeed() + blockPos.asLong();
    }
    
    record Packed(Set<UUID> detectedPlayers, Set<UUID> currentMobs, long cooldownEndsAt, long nextMobSpawnsAt, int totalMobsSpawned, Optional<SpawnData> nextSpawnData, Optional<ResourceKey<LootTable>> ejectingLootTable) {
        public static final MapCodec<Packed> MAP_CODEC;
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(UUIDUtil.CODEC_SET.lenientOptionalFieldOf("registered_players", Set.of()).forGetter(Packed::detectedPlayers), UUIDUtil.CODEC_SET.lenientOptionalFieldOf("current_mobs", Set.of()).forGetter(Packed::currentMobs), Codec.LONG.lenientOptionalFieldOf("cooldown_ends_at", 0L).forGetter(Packed::cooldownEndsAt), Codec.LONG.lenientOptionalFieldOf("next_mob_spawns_at", 0L).forGetter(Packed::nextMobSpawnsAt), Codec.intRange(0, Integer.MAX_VALUE).lenientOptionalFieldOf("total_mobs_spawned", 0).forGetter(Packed::totalMobsSpawned), SpawnData.CODEC.lenientOptionalFieldOf("spawn_data").forGetter(Packed::nextSpawnData), LootTable.KEY_CODEC.lenientOptionalFieldOf("ejecting_loot_table").forGetter(Packed::ejectingLootTable)).apply(instance, Packed::new));
        }
    }
}
