// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import com.mojang.logging.LogUtils;
import com.google.gson.GsonBuilder;
import java.util.HashMap;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.util.Util;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.SharedConstants;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import com.google.gson.JsonObject;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.datafixers.DataFixer;
import com.google.common.collect.Sets;
import net.minecraft.world.entity.player.Player;
import java.io.Writer;
import com.google.gson.JsonIOException;
import java.nio.file.OpenOption;
import net.minecraft.util.FileUtil;
import java.util.Iterator;
import com.google.gson.JsonElement;
import java.io.Reader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.spigotmc.SpigotConfig;
import com.google.gson.JsonParseException;
import java.io.IOException;
import net.minecraft.util.StrictJsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.server.MinecraftServer;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.Set;
import java.nio.file.Path;
import java.util.Map;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;
import com.google.gson.Gson;

public class ServerStatsCounter extends StatsCounter
{
    private static final Gson GSON;
    private static final Logger LOGGER;
    private static final Codec<Map<Stat<?>, Integer>> STATS_CODEC;
    private final Path file;
    private final Set<Stat<?>> dirty;
    
    private static <T> Codec<Map<Stat<?>, Integer>> createTypedStatsCodec(final StatType<T> type) {
        final Codec<T> byNameCodec;
        final Codec<T> codec = byNameCodec = type.getRegistry().byNameCodec();
        Objects.requireNonNull(type);
        final Codec<Stat<?>> codec2 = (Codec<Stat<?>>)byNameCodec.flatComapMap((Function<? super T, ?>)type::get, stat -> (stat.getType() == type) ? DataResult.success(stat.getValue()) : DataResult.error(() -> "Expected type " + String.valueOf(type) + ", but got " + String.valueOf(stat.getType())));
        return Codec.unboundedMap(codec2, Codec.INT);
    }
    
    public ServerStatsCounter(final MinecraftServer server, final Path file) {
        this.dirty = new ObjectOpenHashSet<Stat<?>>();
        this.file = file;
        if (Files.isRegularFile(file, new LinkOption[0])) {
            try (final Reader bufferedReader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                final JsonElement jsonElement = StrictJsonParser.parse(bufferedReader);
                this.parse(server.getFixerUpper(), jsonElement);
            }
            catch (final IOException var8) {
                ServerStatsCounter.LOGGER.error("Couldn't read statistics file {}", file, var8);
            }
            catch (final JsonParseException var9) {
                ServerStatsCounter.LOGGER.error("Couldn't parse statistics file {}", file, var9);
            }
        }
        for (final Map.Entry<Identifier, Integer> entry : SpigotConfig.forcedStats.entrySet()) {
            final Stat<Identifier> wrapper = Stats.CUSTOM.get(Objects.requireNonNull(BuiltInRegistries.CUSTOM_STAT.getValue(entry.getKey())));
            super.stats.put(wrapper, (int)entry.getValue());
        }
    }
    
    public void save() {
        if (SpigotConfig.disableStatSaving) {
            return;
        }
        try {
            FileUtil.createDirectoriesSafe(this.file.getParent());
            try (final Writer bufferedWriter = Files.newBufferedWriter(this.file, StandardCharsets.UTF_8, new OpenOption[0])) {
                ServerStatsCounter.GSON.toJson(this.toJson(), ServerStatsCounter.GSON.newJsonWriter(bufferedWriter));
            }
        }
        catch (final JsonIOException | IOException var6) {
            ServerStatsCounter.LOGGER.error("Couldn't save stats to {}", this.file, var6);
        }
    }
    
    @Override
    public void setValue(final Player player, final Stat<?> stat, final int value) {
        if (SpigotConfig.disableStatSaving) {
            return;
        }
        if (stat.getType() == Stats.CUSTOM) {
            final Object value2 = stat.getValue();
            if (value2 instanceof final Identifier key) {
                if (SpigotConfig.forcedStats.get(key) != null) {
                    return;
                }
            }
        }
        super.setValue(player, stat, value);
        this.dirty.add(stat);
    }
    
    private Set<Stat<?>> getDirty() {
        final Set<Stat<?>> set = (Set<Stat<?>>)Sets.newHashSet((Iterable<?>)this.dirty);
        this.dirty.clear();
        return set;
    }
    
    public void parse(final DataFixer fixerUpper, final JsonElement json) {
        Dynamic<JsonElement> dynamic = new Dynamic<JsonElement>(JsonOps.INSTANCE, json);
        dynamic = DataFixTypes.STATS.updateToCurrentVersion(fixerUpper, dynamic, NbtUtils.getDataVersion(dynamic, 1343));
        super.stats.putAll(ServerStatsCounter.STATS_CODEC.parse(dynamic.get("stats").orElseEmptyMap()).resultOrPartial(string -> ServerStatsCounter.LOGGER.error("Failed to parse statistics for {}: {}", this.file, string)).orElse(Map.of()));
    }
    
    protected JsonElement toJson() {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.add("stats", ServerStatsCounter.STATS_CODEC.encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, super.stats).getOrThrow());
        jsonObject.addProperty("DataVersion", SharedConstants.getCurrentVersion().dataVersion().version());
        return jsonObject;
    }
    
    public void markAllDirty() {
        this.dirty.addAll(super.stats.keySet());
    }
    
    public void sendStats(final ServerPlayer player) {
        final Object2IntMap<Stat<?>> map = new Object2IntOpenHashMap<Stat<?>>();
        for (final Stat<?> stat : this.getDirty()) {
            map.put(stat, this.getValue(stat));
        }
        player.connection.send(new ClientboundAwardStatsPacket(map));
    }
    
    static {
        GSON = new GsonBuilder().setPrettyPrinting().create();
        LOGGER = LogUtils.getLogger();
        STATS_CODEC = Codec.dispatchedMap(BuiltInRegistries.STAT_TYPE.byNameCodec(), (Function<StatType<?>, Codec<?>>)Util.memoize((Function<K, Codec>)ServerStatsCounter::createTypedStatsCodec)).xmap(map -> {
            final HashMap<Stat<?>, Integer> map2 = new HashMap<Stat<?>, Integer>();
            map.forEach((statType, map2) -> map1.putAll(map2));
            return map2;
        }, map -> map.entrySet().stream().collect(Collectors.groupingBy(entry -> entry.getKey().getType(), (Collector<? super Object, ?, Map<Object, Object>>)Util.toMap())));
    }
}
