// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network.config;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.Objects;
import java.io.File;
import net.minecraft.server.level.TicketType;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import java.util.concurrent.Executor;
import io.papermc.paper.connection.PaperConfigurationTask;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import io.papermc.paper.math.Position;
import io.papermc.paper.util.MCUtil;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.server.level.ClientInformation;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;
import ca.spottedleaf.moonrise.patches.chunk_system.MoonriseChunkLoadCounter;
import net.minecraft.server.level.ChunkLoadCounter;
import org.bukkit.Location;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelData;
import org.bukkit.World;
import java.util.Optional;
import net.minecraft.world.phys.Vec2;
import net.minecraft.server.level.PlayerSpawnFinder;
import java.util.function.Function;
import net.minecraft.world.phys.Vec3;
import java.util.concurrent.CompletableFuture;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.CraftWorld;
import java.util.UUID;
import org.bukkit.Bukkit;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import net.minecraft.server.network.ConfigurationTask;

public class PrepareSpawnTask implements ConfigurationTask
{
    static final Logger LOGGER;
    public static final Type TYPE;
    public static final int PREPARE_CHUNK_RADIUS = 3;
    final MinecraftServer server;
    final NameAndId nameAndId;
    final LevelLoadListener loadListener;
    private State state;
    private final GameProfile profile;
    private final ServerConfigurationPacketListenerImpl listener;
    private boolean newPlayer;
    
    public PrepareSpawnTask(final MinecraftServer server, final GameProfile profile, final ServerConfigurationPacketListenerImpl listener) {
        this.profile = profile;
        this.listener = listener;
        this.server = server;
        this.nameAndId = new NameAndId(profile);
        this.loadListener = LevelLoadListener.noop();
    }
    
    @Override
    public void start(final Consumer<Packet<?>> task) {
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(PrepareSpawnTask.LOGGER)) {
            final Optional<ValueInput> optional = this.server.getPlayerList().loadPlayerData(this.nameAndId).map(compoundTag -> TagValueInput.create(scopedCollector, this.server.registryAccess(), compoundTag));
            this.newPlayer = optional.isEmpty();
            ResourceKey<Level> resourceKey = null;
            final boolean[] invalidPlayerWorld = { false };
            Label_0220: {
                if (optional.isPresent()) {
                    final ValueInput playerData = optional.get();
                    final Optional<Long> worldUUIDMost = playerData.getLong("WorldUUIDMost");
                    final Optional<Long> worldUUIDLeast = playerData.getLong("WorldUUIDLeast");
                    final Optional<String> worldName = playerData.getString("world");
                    World bWorld;
                    if (worldUUIDMost.isPresent() && worldUUIDLeast.isPresent()) {
                        bWorld = Bukkit.getServer().getWorld(new UUID(worldUUIDMost.get(), worldUUIDLeast.get()));
                    }
                    else {
                        if (!worldName.isPresent()) {
                            break Label_0220;
                        }
                        bWorld = Bukkit.getServer().getWorld(worldName.get());
                    }
                    if (bWorld != null) {
                        resourceKey = ((CraftWorld)bWorld).getHandle().dimension();
                    }
                    else {
                        resourceKey = Level.OVERWORLD;
                        invalidPlayerWorld[0] = true;
                    }
                }
            }
            final ServerPlayer.SavedPosition savedPosition = optional.flatMap(valueInput -> valueInput.read(ServerPlayer.SavedPosition.MAP_CODEC)).orElse(ServerPlayer.SavedPosition.EMPTY);
            final LevelData.RespawnData respawnData = this.server.getWorldData().overworldData().getRespawnData();
            if (resourceKey == null) {
                resourceKey = savedPosition.dimension().orElse(null);
            }
            ServerLevel vanillaDefaultLevel = this.server.getLevel(respawnData.dimension());
            if (vanillaDefaultLevel == null) {
                vanillaDefaultLevel = this.server.overworld();
            }
            ServerLevel serverLevel1;
            if (resourceKey == null) {
                serverLevel1 = vanillaDefaultLevel;
            }
            else {
                serverLevel1 = this.server.getLevel(resourceKey);
                if (serverLevel1 == null) {
                    PrepareSpawnTask.LOGGER.warn("Unknown respawn dimension {}, defaulting to overworld", resourceKey);
                    serverLevel1 = vanillaDefaultLevel;
                }
            }
            final ServerLevel serverLevel2 = serverLevel1;
            final CompletableFuture<Vec3> completableFuture = savedPosition.position().map((Function<? super Vec3, ? extends CompletableFuture<Vec3>>)CompletableFuture::completedFuture).orElseGet(() -> PlayerSpawnFinder.findSpawn(serverLevel, respawnData.pos()));
            final Vec2 vec2 = savedPosition.rotation().orElse(new Vec2(respawnData.yaw(), respawnData.pitch()));
            this.state = new Preparing(serverLevel2, completableFuture, vec2);
        }
    }
    
    @Override
    public boolean tick() {
        final State state = this.state;
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_34.invoke(state, false)) {
            case -1 -> false;
            case 0 -> {
                final Preparing preparing = (Preparing)state;
                final Ready ready = preparing.tick();
                if (ready != null) {
                    this.state = ready;
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                final Ready ready = (Ready)state;
                yield true;
            }
            default -> throw new MatchException(null, null);
        };
    }
    
    public ServerPlayer spawnPlayer(final Connection connection, final CommonListenerCookie cookie) {
        final State state = this.state;
        if (state instanceof final Ready ready) {
            return ready.spawn(connection, cookie);
        }
        throw new IllegalStateException("Player spawn was not ready");
    }
    
    public void keepAlive() {
        final State state = this.state;
        if (state instanceof final Ready ready) {
            ready.keepAlive();
        }
    }
    
    public void close() {
        final State state = this.state;
        if (state instanceof final Preparing preparing) {
            preparing.cancel();
        }
        this.state = null;
    }
    
    @Override
    public Type type() {
        return PrepareSpawnTask.TYPE;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        TYPE = new Type("prepare_spawn");
    }
    
    final class Preparing implements State
    {
        private ServerLevel spawnLevel;
        private CompletableFuture<Vec3> spawnPosition;
        private Vec2 spawnAngle;
        private CompletableFuture<?> chunkLoadFuture;
        private CompletableFuture<Location> eventFuture;
        private final ChunkLoadCounter chunkLoadCounter;
        
        Preparing(final ServerLevel spawnLevel, final CompletableFuture<Vec3> spawnPosition, final Vec2 spawnAngle) {
            this.chunkLoadCounter = new MoonriseChunkLoadCounter();
            this.spawnLevel = spawnLevel;
            this.spawnPosition = spawnPosition;
            this.spawnAngle = spawnAngle;
        }
        
        public void cancel() {
            this.spawnPosition.cancel(false);
        }
        
        public Ready tick() {
            if (!this.spawnPosition.isDone()) {
                return null;
            }
            Vec3 vec3 = this.spawnPosition.join();
            if (this.chunkLoadFuture == null) {
                if (this.eventFuture == null && PlayerSpawnLocationEvent.getHandlerList().getRegisteredListeners().length != 0) {
                    ServerPlayer serverPlayer;
                    if (PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents != null) {
                        serverPlayer = PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents;
                    }
                    else {
                        serverPlayer = new ServerPlayer(PrepareSpawnTask.this.server, PrepareSpawnTask.this.server.overworld(), PrepareSpawnTask.this.profile, ClientInformation.createDefault());
                        PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents = serverPlayer;
                    }
                    final PlayerSpawnLocationEvent ev = new PlayerSpawnLocationEvent(serverPlayer.getBukkitEntity(), CraftLocation.toBukkit(vec3, this.spawnLevel, this.spawnAngle.x, this.spawnAngle.y));
                    ev.callEvent();
                    vec3 = MCUtil.toVec3(ev.getSpawnLocation());
                    this.spawnLevel = ((CraftWorld)ev.getSpawnLocation().getWorld()).getHandle();
                    this.spawnPosition = CompletableFuture.completedFuture(vec3);
                    this.spawnAngle = new Vec2(ev.getSpawnLocation().getYaw(), ev.getSpawnLocation().getPitch());
                }
                if (this.eventFuture == null && AsyncPlayerSpawnLocationEvent.getHandlerList().getRegisteredListeners().length != 0) {
                    final Vec3 vec3final = vec3;
                    this.eventFuture = CompletableFuture.supplyAsync(() -> {
                        final AsyncPlayerSpawnLocationEvent ev2 = new AsyncPlayerSpawnLocationEvent(PrepareSpawnTask.this.listener.paperConnection, CraftLocation.toBukkit(vec3final, this.spawnLevel, this.spawnAngle.x, this.spawnAngle.y), PrepareSpawnTask.this.newPlayer);
                        ev2.callEvent();
                        return ev2.getSpawnLocation();
                    }, PaperConfigurationTask.CONFIGURATION_POOL);
                }
                if (this.eventFuture != null) {
                    if (!this.eventFuture.isDone()) {
                        return null;
                    }
                    final Location location = this.eventFuture.join();
                    vec3 = MCUtil.toVec3(location);
                    this.spawnLevel = ((CraftWorld)location.getWorld()).getHandle();
                    this.spawnPosition = CompletableFuture.completedFuture(vec3);
                    this.spawnAngle = new Vec2(location.getYaw(), location.getPitch());
                }
                final ChunkPos chunkPos = new ChunkPos(BlockPos.containing(vec3));
                this.chunkLoadFuture = ((MoonriseChunkLoadCounter)this.chunkLoadCounter).trackLoadWithRadius(this.spawnLevel, chunkPos, 3, ChunkStatus.FULL, Priority.HIGH, () -> this.spawnLevel.getChunkSource().addTicketWithRadius(TicketType.PLAYER_SPAWN, chunkPos, 3));
                PrepareSpawnTask.this.loadListener.start(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS, this.chunkLoadCounter.totalChunks());
                PrepareSpawnTask.this.loadListener.updateFocus(this.spawnLevel.dimension(), chunkPos);
            }
            PrepareSpawnTask.this.loadListener.update(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS, this.chunkLoadCounter.readyChunks(), this.chunkLoadCounter.totalChunks());
            if (!this.chunkLoadFuture.isDone()) {
                return null;
            }
            PrepareSpawnTask.this.loadListener.finish(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS);
            return new Ready(this.spawnLevel, vec3, this.spawnAngle);
        }
    }
    
    final class Ready implements State
    {
        private final ServerLevel spawnLevel;
        private final Vec3 spawnPosition;
        private final Vec2 spawnAngle;
        
        Ready(final ServerLevel spawnLevel, final Vec3 spawnPosition, final Vec2 spawnAngle) {
            this.spawnLevel = spawnLevel;
            this.spawnPosition = spawnPosition;
            this.spawnAngle = spawnAngle;
        }
        
        public void keepAlive() {
            this.spawnLevel.getChunkSource().addTicketWithRadius(TicketType.PLAYER_SPAWN, new ChunkPos(BlockPos.containing(this.spawnPosition)), 3);
        }
        
        public ServerPlayer spawn(final Connection connection, final CommonListenerCookie cookie) {
            final ChunkPos chunkPos = new ChunkPos(BlockPos.containing(this.spawnPosition));
            this.spawnLevel.waitForEntities(chunkPos, 3);
            ServerPlayer serverPlayer;
            if (connection.savedPlayerForLegacyEvents != null) {
                serverPlayer = connection.savedPlayerForLegacyEvents;
                connection.savedPlayerForLegacyEvents = null;
                serverPlayer.gameProfile = cookie.gameProfile();
                serverPlayer.updateOptionsNoEvents(cookie.clientInformation());
                serverPlayer.setServerLevel(this.spawnLevel);
            }
            else {
                serverPlayer = new ServerPlayer(PrepareSpawnTask.this.server, this.spawnLevel, cookie.gameProfile(), cookie.clientInformation());
            }
            final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(serverPlayer.problemPath(), PrepareSpawnTask.LOGGER);
            ServerPlayer var7;
            try {
                final Optional<Object> map;
                final Optional<ValueInput> optional = (Optional<ValueInput>)(map = PrepareSpawnTask.this.server.getPlayerList().loadPlayerData(PrepareSpawnTask.this.nameAndId).map(tag -> {
                    final CraftPlayer craftPlayer = serverPlayer.getBukkitEntity();
                    final long modified = new File(PrepareSpawnTask.this.server.playerDataStorage.getPlayerDir(), serverPlayer.getStringUUID() + ".dat").lastModified();
                    if (modified < craftPlayer.getFirstPlayed()) {
                        craftPlayer.setFirstPlayed(modified);
                    }
                    return tag;
                }).map(compoundTag -> TagValueInput.create(scopedCollector, PrepareSpawnTask.this.server.registryAccess(), compoundTag)));
                final ServerPlayer obj = serverPlayer;
                Objects.requireNonNull(obj);
                map.ifPresent((Consumer<? super Object>)obj::load);
                if (optional.isPresent()) {
                    final Throwable t;
                    serverPlayer.lastKnownName = optional.flatMap(t -> t.child("bukkit")).flatMap(t -> t.getString("lastKnownName")).orElse(null);
                }
                if (optional.isEmpty()) {
                    serverPlayer.spawnReason = CreatureSpawnEvent.SpawnReason.DEFAULT;
                }
                serverPlayer.snapTo(this.spawnPosition, this.spawnAngle.x, this.spawnAngle.y);
                PrepareSpawnTask.this.server.getPlayerList().placeNewPlayer(connection, serverPlayer, cookie);
                optional.ifPresent(valueInput -> {
                    serverPlayer.loadAndSpawnEnderPearls(valueInput);
                    serverPlayer.loadAndSpawnParentVehicle(valueInput);
                    return;
                });
                var7 = serverPlayer;
                scopedCollector.close();
            }
            catch (final Throwable t) {
                try {
                    scopedCollector.close();
                }
                catch (final Throwable exception) {
                    t.addSuppressed(exception);
                }
                throw t;
            }
            return var7;
        }
    }
    
    sealed interface State permits Preparing, Ready
    {
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_34
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_34.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_34.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_34.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_34.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_34.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), Preparing.class, Ready.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_34.fence = 1;
                ProcyonInvokeDynamicHelper_34.handle = handle;
                ProcyonInvokeDynamicHelper_34.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_34.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
