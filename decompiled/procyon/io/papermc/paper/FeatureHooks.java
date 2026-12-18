// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import java.util.concurrent.Executor;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.server.level.DistanceManager;
import java.util.stream.Collector;
import java.util.function.Function;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.Ticket;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import com.google.common.collect.ImmutableList;
import org.bukkit.plugin.Plugin;
import java.util.Collection;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import net.minecraft.world.entity.monster.spider.Spider;
import it.unimi.dsi.fastutil.longs.LongIterator;
import org.bukkit.World;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import org.bukkit.Chunk;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.IdMap;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import java.util.Iterator;
import java.util.BitSet;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import java.util.HashMap;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import io.papermc.paper.command.subcommands.ChunkDebugCommand;
import io.papermc.paper.command.subcommands.FixLightCommand;
import io.papermc.paper.command.PaperSubcommand;
import java.util.Set;
import java.util.Map;
import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;

public final class FeatureHooks
{
    public static Iterable<Entity> getAllEntities(final ServerLevel world) {
        return ((EntityLookup)world.getEntities()).getAllMapped();
    }
    
    public static void setPlayerChunkUnloadDelay(final long ticks) {
        RegionizedPlayerChunkLoader.setUnloadDelay(ticks);
    }
    
    public static void registerPaperCommands(final Map<Set<String>, PaperSubcommand> commands) {
        commands.put(Set.of("fixlight"), new FixLightCommand());
        commands.put(Set.of("debug", "chunkinfo", "holderinfo"), new ChunkDebugCommand());
    }
    
    public static LevelChunkSection createSection(final PalettedContainerFactory palettedContainerFactory, final Level level, final ChunkPos chunkPos, final int chunkSection) {
        return new LevelChunkSection(palettedContainerFactory, level, chunkPos, chunkSection);
    }
    
    public static void sendChunkRefreshPackets(final List<ServerPlayer> playersInRange, final LevelChunk chunk) {
        final Map<Object, ClientboundLevelChunkWithLightPacket> refreshPackets = new HashMap<Object, ClientboundLevelChunkWithLightPacket>();
        for (final ServerPlayer player : playersInRange) {
            if (player.connection == null) {
                continue;
            }
            final Boolean shouldModify = chunk.getLevel().chunkPacketBlockController.shouldModify(player, chunk);
            player.connection.send(refreshPackets.computeIfAbsent(shouldModify, s -> new ClientboundLevelChunkWithLightPacket(chunk, chunk.level.getLightEngine(), null, null, (boolean)s)));
        }
    }
    
    public static PalettedContainer<BlockState> emptyPalettedBlockContainer() {
        return new PalettedContainer<BlockState>(Blocks.AIR.defaultBlockState(), Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY), null);
    }
    
    public static Set<Long> getSentChunkKeys(final ServerPlayer player) {
        return LongSets.unmodifiable((LongSet)player.moonrise$getChunkLoader().getSentChunksRaw().clone());
    }
    
    public static Set<Chunk> getSentChunks(final ServerPlayer player) {
        if (player.moonrise$getChunkLoader() == null) {
            return ObjectSets.EMPTY_SET;
        }
        final LongOpenHashSet rawChunkKeys = player.moonrise$getChunkLoader().getSentChunksRaw();
        final ObjectSet<Chunk> chunks = new ObjectOpenHashSet<Chunk>(rawChunkKeys.size());
        final World world = player.level().getWorld();
        final LongIterator iter = player.moonrise$getChunkLoader().getSentChunksRaw().longIterator();
        while (iter.hasNext()) {
            chunks.add(world.getChunkAt(iter.nextLong(), false));
        }
        return (Set<Chunk>)ObjectSets.unmodifiable((ObjectSet<?>)chunks);
    }
    
    public static boolean isChunkSent(final ServerPlayer player, final long chunkKey) {
        return player.moonrise$getChunkLoader() != null && player.moonrise$getChunkLoader().getSentChunksRaw().contains(chunkKey);
    }
    
    public static boolean isSpiderCollidingWithWorldBorder(final Spider spider) {
        return CollisionUtil.isCollidingWithBorder(spider.level().getWorldBorder(), spider.getBoundingBox().inflate(1.0E-7));
    }
    
    public static void dumpAllChunkLoadInfo(final MinecraftServer server, final boolean isLongTimeout) {
        ChunkTaskScheduler.dumpAllChunkLoadInfo(server, isLongTimeout);
    }
    
    private static void dumpEntity(final Entity entity) {
    }
    
    public static org.bukkit.entity.Entity[] getChunkEntities(final ServerLevel world, final int chunkX, final int chunkZ) {
        return world.getChunkEntities(chunkX, chunkZ);
    }
    
    public static Collection<Plugin> getPluginChunkTickets(final ServerLevel world, final int x, final int z) {
        return world.moonrise$getChunkTaskScheduler().chunkHolderManager.getPluginChunkTickets(x, z);
    }
    
    public static Map<Plugin, Collection<Chunk>> getPluginChunkTickets(final ServerLevel world) {
        final Map<Plugin, ImmutableList.Builder<Chunk>> ret = new HashMap<Plugin, ImmutableList.Builder<Chunk>>();
        final DistanceManager chunkDistanceManager = world.getChunkSource().chunkMap.distanceManager;
        for (final Long2ObjectMap.Entry<Collection<Ticket>> chunkTickets : chunkDistanceManager.moonrise$getChunkHolderManager().getTicketsCopy().long2ObjectEntrySet()) {
            final long chunkKey = chunkTickets.getLongKey();
            final Collection<Ticket> tickets = chunkTickets.getValue();
            Chunk chunk = null;
            for (final Ticket ticket : tickets) {
                if (ticket.getType() != TicketType.PLUGIN_TICKET) {
                    continue;
                }
                if (chunk == null) {
                    chunk = world.getWorld().getChunkAt(ChunkPos.getX(chunkKey), ChunkPos.getZ(chunkKey));
                }
                ret.computeIfAbsent((Plugin)ticket.getIdentifier(), key -> ImmutableList.builder()).add(chunk);
            }
        }
        return ret.entrySet().stream().collect((Collector<? super Object, ?, Map<Plugin, Collection<Chunk>>>)ImmutableMap.toImmutableMap((Function<? super Object, ?>)Map.Entry::getKey, entry -> entry.getValue().build()));
    }
    
    public static int getViewDistance(final ServerLevel world) {
        return world.moonrise$getPlayerChunkLoader().getAPIViewDistance();
    }
    
    public static int getSimulationDistance(final ServerLevel world) {
        return world.moonrise$getPlayerChunkLoader().getAPITickDistance();
    }
    
    public static int getSendViewDistance(final ServerLevel world) {
        return world.moonrise$getPlayerChunkLoader().getAPISendViewDistance();
    }
    
    public static void setViewDistance(final ServerLevel world, final int distance) {
        if (distance < 2 || distance > 32) {
            throw new IllegalArgumentException("View distance " + distance + " is out of range of [2, 32]");
        }
        world.chunkSource.chunkMap.setServerViewDistance(distance);
    }
    
    public static void setSimulationDistance(final ServerLevel world, final int distance) {
        if (distance < 2 || distance > 32) {
            throw new IllegalArgumentException("Simulation distance " + distance + " is out of range of [2, 32]");
        }
        world.chunkSource.chunkMap.distanceManager.updateSimulationDistance(distance);
    }
    
    public static void setSendViewDistance(final ServerLevel world, final int distance) {
        world.chunkSource.setSendViewDistance(distance);
    }
    
    public static void tickEntityManager(final ServerLevel world) {
    }
    
    public static void closeEntityManager(final ServerLevel world, final boolean save) {
    }
    
    public static Executor getWorldgenExecutor() {
        return Runnable::run;
    }
    
    public static void setViewDistance(final ServerPlayer player, final int distance) {
        player.moonrise$getViewDistanceHolder().setLoadViewDistance((distance == -1) ? distance : (distance + 1));
    }
    
    public static void setSimulationDistance(final ServerPlayer player, final int distance) {
        player.moonrise$getViewDistanceHolder().setTickViewDistance(distance);
    }
    
    public static void setSendViewDistance(final ServerPlayer player, final int distance) {
        player.moonrise$getViewDistanceHolder().setSendViewDistance(distance);
    }
}
