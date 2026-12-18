package net.minecraft.server.network.config;

import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.moonrise.patches.chunk_system.MoonriseChunkLoadCounter;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.papermc.paper.connection.PaperConfigurationTask;
import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import io.papermc.paper.util.MCUtil;
import java.io.File;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkLoadCounter;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.PlayerSpawnFinder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spigotmc.event.player.PlayerSpawnLocationEvent;

public class PrepareSpawnTask implements ConfigurationTask {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type("prepare_spawn");
   public static final int PREPARE_CHUNK_RADIUS = 3;
   final MinecraftServer server;
   final NameAndId nameAndId;
   final LevelLoadListener loadListener;
   private PrepareSpawnTask.@Nullable State state;
   private final GameProfile profile;
   private final ServerConfigurationPacketListenerImpl listener;
   private boolean newPlayer;

   public PrepareSpawnTask(MinecraftServer server, GameProfile profile, ServerConfigurationPacketListenerImpl listener) {
      this.profile = profile;
      this.listener = listener;
      this.server = server;
      this.nameAndId = new NameAndId(profile);
      this.loadListener = LevelLoadListener.noop();
   }

   @Override
   public void start(Consumer<Packet<?>> task) {
      try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(LOGGER)) {
         Optional<ValueInput> optional;
         ResourceKey<Level> resourceKey;
         optional = this.server
            .getPlayerList()
            .loadPlayerData(this.nameAndId)
            .map(compoundTag -> TagValueInput.create(scopedCollector, this.server.registryAccess(), compoundTag));
         this.newPlayer = optional.isEmpty();
         resourceKey = null;
         boolean[] invalidPlayerWorld = new boolean[]{false};
         label44:
         if (optional.isPresent()) {
            ValueInput playerData = optional.get();
            Optional<Long> worldUUIDMost = playerData.getLong("WorldUUIDMost");
            Optional<Long> worldUUIDLeast = playerData.getLong("WorldUUIDLeast");
            Optional<String> worldName = playerData.getString("world");
            World bWorld;
            if (worldUUIDMost.isPresent() && worldUUIDLeast.isPresent()) {
               bWorld = Bukkit.getServer().getWorld(new UUID(worldUUIDMost.get(), worldUUIDLeast.get()));
            } else {
               if (!worldName.isPresent()) {
                  break label44;
               }

               bWorld = Bukkit.getServer().getWorld(worldName.get());
            }

            if (bWorld != null) {
               resourceKey = ((CraftWorld)bWorld).getHandle().dimension();
            } else {
               resourceKey = Level.OVERWORLD;
               invalidPlayerWorld[0] = true;
            }
         }

         ServerPlayer.SavedPosition savedPosition = optional.<ServerPlayer.SavedPosition>flatMap(
               valueInput -> valueInput.read(ServerPlayer.SavedPosition.MAP_CODEC)
            )
            .orElse(ServerPlayer.SavedPosition.EMPTY);
         LevelData.RespawnData respawnData = this.server.getWorldData().overworldData().getRespawnData();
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
         } else {
            serverLevel1 = this.server.getLevel(resourceKey);
            if (serverLevel1 == null) {
               LOGGER.warn("Unknown respawn dimension {}, defaulting to overworld", resourceKey);
               serverLevel1 = vanillaDefaultLevel;
            }
         }

         ServerLevel serverLevel = serverLevel1;
         CompletableFuture<Vec3> completableFuture = savedPosition.position()
            .map(CompletableFuture::completedFuture)
            .orElseGet(() -> PlayerSpawnFinder.findSpawn(serverLevel, respawnData.pos()));
         Vec2 vec2 = savedPosition.rotation().orElse(new Vec2(respawnData.yaw(), respawnData.pitch()));
         this.state = new PrepareSpawnTask.Preparing(serverLevel, completableFuture, vec2);
      }
   }

   @Override
   public boolean tick() {
      return switch (this.state) {
         case null -> false;
         case PrepareSpawnTask.Preparing preparing -> {
            PrepareSpawnTask.Ready ready = preparing.tick();
            if (ready != null) {
               this.state = ready;
               yield true;
            } else {
               yield false;
            }
         }
         case PrepareSpawnTask.Ready ready -> true;
         default -> throw new MatchException(null, null);
      };
   }

   public ServerPlayer spawnPlayer(Connection connection, CommonListenerCookie cookie) {
      if (this.state instanceof PrepareSpawnTask.Ready ready) {
         return ready.spawn(connection, cookie);
      } else {
         throw new IllegalStateException("Player spawn was not ready");
      }
   }

   public void keepAlive() {
      if (this.state instanceof PrepareSpawnTask.Ready ready) {
         ready.keepAlive();
      }
   }

   public void close() {
      if (this.state instanceof PrepareSpawnTask.Preparing preparing) {
         preparing.cancel();
      }

      this.state = null;
   }

   @Override
   public ConfigurationTask.Type type() {
      return TYPE;
   }

   final class Preparing implements PrepareSpawnTask.State {
      private ServerLevel spawnLevel;
      private CompletableFuture<Vec3> spawnPosition;
      private Vec2 spawnAngle;
      private @Nullable CompletableFuture<?> chunkLoadFuture;
      private @Nullable CompletableFuture<Location> eventFuture;
      private final ChunkLoadCounter chunkLoadCounter = new MoonriseChunkLoadCounter();

      Preparing(final ServerLevel spawnLevel, final CompletableFuture<Vec3> spawnPosition, final Vec2 spawnAngle) {
         this.spawnLevel = spawnLevel;
         this.spawnPosition = spawnPosition;
         this.spawnAngle = spawnAngle;
      }

      public void cancel() {
         this.spawnPosition.cancel(false);
      }

      public PrepareSpawnTask.@Nullable Ready tick() {
         if (!this.spawnPosition.isDone()) {
            return null;
         }

         Vec3 vec3 = this.spawnPosition.join();
         if (this.chunkLoadFuture == null) {
            if (this.eventFuture == null && PlayerSpawnLocationEvent.getHandlerList().getRegisteredListeners().length != 0) {
               ServerPlayer serverPlayer;
               if (PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents != null) {
                  serverPlayer = PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents;
               } else {
                  serverPlayer = new ServerPlayer(
                     PrepareSpawnTask.this.server, PrepareSpawnTask.this.server.overworld(), PrepareSpawnTask.this.profile, ClientInformation.createDefault()
                  );
                  PrepareSpawnTask.this.listener.connection.savedPlayerForLegacyEvents = serverPlayer;
               }

               PlayerSpawnLocationEvent ev = new PlayerSpawnLocationEvent(
                  serverPlayer.getBukkitEntity(), CraftLocation.toBukkit(vec3, this.spawnLevel, this.spawnAngle.x, this.spawnAngle.y)
               );
               ev.callEvent();
               vec3 = MCUtil.toVec3(ev.getSpawnLocation());
               this.spawnLevel = ((CraftWorld)ev.getSpawnLocation().getWorld()).getHandle();
               this.spawnPosition = CompletableFuture.completedFuture(vec3);
               this.spawnAngle = new Vec2(ev.getSpawnLocation().getYaw(), ev.getSpawnLocation().getPitch());
            }

            if (this.eventFuture == null && AsyncPlayerSpawnLocationEvent.getHandlerList().getRegisteredListeners().length != 0) {
               Vec3 vec3final = vec3;
               this.eventFuture = CompletableFuture.supplyAsync(
                  () -> {
                     AsyncPlayerSpawnLocationEvent evx = new AsyncPlayerSpawnLocationEvent(
                        PrepareSpawnTask.this.listener.paperConnection,
                        CraftLocation.toBukkit(vec3final, this.spawnLevel, this.spawnAngle.x, this.spawnAngle.y),
                        PrepareSpawnTask.this.newPlayer
                     );
                     evx.callEvent();
                     return evx.getSpawnLocation();
                  },
                  PaperConfigurationTask.CONFIGURATION_POOL
               );
            }

            if (this.eventFuture != null) {
               if (!this.eventFuture.isDone()) {
                  return null;
               }

               Location location = this.eventFuture.join();
               vec3 = MCUtil.toVec3(location);
               this.spawnLevel = ((CraftWorld)location.getWorld()).getHandle();
               this.spawnPosition = CompletableFuture.completedFuture(vec3);
               this.spawnAngle = new Vec2(location.getYaw(), location.getPitch());
            }

            ChunkPos chunkPos = new ChunkPos(BlockPos.containing(vec3));
            this.chunkLoadFuture = ((MoonriseChunkLoadCounter)this.chunkLoadCounter)
               .trackLoadWithRadius(
                  this.spawnLevel,
                  chunkPos,
                  3,
                  ChunkStatus.FULL,
                  Priority.HIGH,
                  () -> this.spawnLevel.getChunkSource().addTicketWithRadius(TicketType.PLAYER_SPAWN, chunkPos, 3)
               );
            PrepareSpawnTask.this.loadListener.start(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS, this.chunkLoadCounter.totalChunks());
            PrepareSpawnTask.this.loadListener.updateFocus(this.spawnLevel.dimension(), chunkPos);
         }

         PrepareSpawnTask.this.loadListener
            .update(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS, this.chunkLoadCounter.readyChunks(), this.chunkLoadCounter.totalChunks());
         if (!this.chunkLoadFuture.isDone()) {
            return null;
         }

         PrepareSpawnTask.this.loadListener.finish(LevelLoadListener.Stage.LOAD_PLAYER_CHUNKS);
         return PrepareSpawnTask.this.new Ready(this.spawnLevel, vec3, this.spawnAngle);
      }
   }

   final class Ready implements PrepareSpawnTask.State {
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

      public ServerPlayer spawn(Connection connection, CommonListenerCookie cookie) {
         ChunkPos chunkPos = new ChunkPos(BlockPos.containing(this.spawnPosition));
         this.spawnLevel.waitForEntities(chunkPos, 3);
         ServerPlayer serverPlayer;
         if (connection.savedPlayerForLegacyEvents != null) {
            serverPlayer = connection.savedPlayerForLegacyEvents;
            connection.savedPlayerForLegacyEvents = null;
            serverPlayer.gameProfile = cookie.gameProfile();
            serverPlayer.updateOptionsNoEvents(cookie.clientInformation());
            serverPlayer.setServerLevel(this.spawnLevel);
         } else {
            serverPlayer = new ServerPlayer(PrepareSpawnTask.this.server, this.spawnLevel, cookie.gameProfile(), cookie.clientInformation());
         }

         try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(serverPlayer.problemPath(), PrepareSpawnTask.LOGGER)) {
            Optional<ValueInput> optional = PrepareSpawnTask.this.server.getPlayerList().loadPlayerData(PrepareSpawnTask.this.nameAndId).map(tag -> {
               CraftPlayer craftPlayer = serverPlayer.getBukkitEntity();
               long modified = new File(PrepareSpawnTask.this.server.playerDataStorage.getPlayerDir(), serverPlayer.getStringUUID() + ".dat").lastModified();
               if (modified < craftPlayer.getFirstPlayed()) {
                  craftPlayer.setFirstPlayed(modified);
               }

               return (CompoundTag)tag;
            }).map(compoundTag -> TagValueInput.create(scopedCollector, PrepareSpawnTask.this.server.registryAccess(), compoundTag));
            optional.ifPresent(serverPlayer::load);
            if (optional.isPresent()) {
               serverPlayer.lastKnownName = optional.<ValueInput>flatMap(t -> t.child("bukkit")).flatMap(t -> t.getString("lastKnownName")).orElse(null);
            }

            if (optional.isEmpty()) {
               serverPlayer.spawnReason = CreatureSpawnEvent.SpawnReason.DEFAULT;
            }

            serverPlayer.snapTo(this.spawnPosition, this.spawnAngle.x, this.spawnAngle.y);
            PrepareSpawnTask.this.server.getPlayerList().placeNewPlayer(connection, serverPlayer, cookie);
            optional.ifPresent(valueInput -> {
               serverPlayer.loadAndSpawnEnderPearls(valueInput);
               serverPlayer.loadAndSpawnParentVehicle(valueInput);
            });
            return serverPlayer;
         }
      }
   }

   sealed interface State permits PrepareSpawnTask.Preparing, PrepareSpawnTask.Ready {
   }
}
