/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.datacomponent.DataComponentView;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.entity.TeleportFlag;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.util.TriState;
import org.bukkit.Chunk;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Nameable;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.Metadatable;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Entity
extends Metadatable,
CommandSender,
Nameable,
PersistentDataHolder,
HoverEventSource<HoverEvent.ShowEntity>,
Sound.Emitter,
DataComponentView {
    @Contract(value="null -> null; !null -> !null")
    @Nullable
    public Position supportingBlock();

    @NotNull
    public String getUniqueIdString();

    public int getUniqueIdHash();

    @NotNull
    public Location getLocation();

    @Contract(value="null -> null; !null -> !null")
    @Nullable
    public Location getLocation(@Nullable Location var1);

    public void setVelocity(@NotNull Vector var1);

    @NotNull
    public Vector getVelocity();

    public double getHeight();

    public double getWidth();

    @NotNull
    public BoundingBox getBoundingBox();

    public boolean isOnGround();

    public boolean isInWater();

    @NotNull
    public World getWorld();

    public void setRotation(float var1, float var2);

    default public boolean teleport(@NotNull Location location, TeleportFlag ... teleportFlags) {
        return this.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN, teleportFlags);
    }

    public boolean teleport(@NotNull Location var1, @NotNull PlayerTeleportEvent.TeleportCause var2, TeleportFlag ... var3);

    public void lookAt(double var1, double var3, double var5, @NotNull LookAnchor var7);

    default public void lookAt(@NotNull Position position, @NotNull LookAnchor entityAnchor) {
        this.lookAt(position.x(), position.y(), position.z(), entityAnchor);
    }

    public boolean teleport(@NotNull Location var1);

    public boolean teleport(@NotNull Location var1, @NotNull PlayerTeleportEvent.TeleportCause var2);

    public boolean teleport(@NotNull Entity var1);

    public boolean teleport(@NotNull Entity var1, @NotNull PlayerTeleportEvent.TeleportCause var2);

    default public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc) {
        return this.teleportAsync(loc, PlayerTeleportEvent.TeleportCause.PLUGIN);
    }

    default public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc, @NotNull PlayerTeleportEvent.TeleportCause cause) {
        final class Holder {
            static final TeleportFlag[] EMPTY_FLAGS = new TeleportFlag[0];
            private static transient /* synthetic */ String wEtkixtApc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            Holder(Entity this$0) {
            }
        }
        return this.teleportAsync(loc, cause, Holder.EMPTY_FLAGS);
    }

    default public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc, TeleportFlag ... teleportFlags) {
        return this.teleportAsync(loc, PlayerTeleportEvent.TeleportCause.PLUGIN, teleportFlags);
    }

    public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location var1, @NotNull PlayerTeleportEvent.TeleportCause var2, TeleportFlag ... var3);

    @NotNull
    public List<Entity> getNearbyEntities(double var1, double var3, double var5);

    public int getEntityId();

    public int getFireTicks();

    public int getMaxFireTicks();

    public void setFireTicks(int var1);

    @Deprecated
    public void setVisualFire(boolean var1);

    public void setVisualFire(@NotNull TriState var1);

    @Deprecated
    public boolean isVisualFire();

    @NotNull
    public TriState getVisualFire();

    public int getFreezeTicks();

    public int getMaxFreezeTicks();

    public void setFreezeTicks(int var1);

    public boolean isFrozen();

    public void setInvisible(boolean var1);

    public boolean isInvisible();

    public void setNoPhysics(boolean var1);

    public boolean hasNoPhysics();

    public boolean isFreezeTickingLocked();

    public void lockFreezeTicks(boolean var1);

    public void remove();

    public boolean isDead();

    public boolean isValid();

    @Override
    @NotNull
    public Server getServer();

    public boolean isPersistent();

    public void setPersistent(boolean var1);

    @Deprecated(since="1.11.2")
    @Nullable
    public Entity getPassenger();

    @Deprecated(since="1.11.2")
    public boolean setPassenger(@NotNull Entity var1);

    @NotNull
    public List<Entity> getPassengers();

    public boolean addPassenger(@NotNull Entity var1);

    public boolean removePassenger(@NotNull Entity var1);

    public boolean isEmpty();

    public boolean eject();

    @NotNull
    public ItemStack getPickItemStack();

    public float getFallDistance();

    public void setFallDistance(float var1);

    @Deprecated(since="1.20.4", forRemoval=true)
    @ApiStatus.Internal
    public void setLastDamageCause(@Nullable EntityDamageEvent var1);

    @Nullable
    public EntityDamageEvent getLastDamageCause();

    @NotNull
    public UUID getUniqueId();

    public int getTicksLived();

    public void setTicksLived(int var1);

    public void playEffect(@NotNull EntityEffect var1);

    @NotNull
    public EntityType getType();

    @NotNull
    public Sound getSwimSound();

    @NotNull
    public Sound getSwimSplashSound();

    @NotNull
    public Sound getSwimHighSpeedSplashSound();

    public boolean isInsideVehicle();

    public boolean leaveVehicle();

    @Nullable
    public Entity getVehicle();

    public void setCustomNameVisible(boolean var1);

    public boolean isCustomNameVisible();

    public void setVisibleByDefault(boolean var1);

    public boolean isVisibleByDefault();

    @NotNull
    public Set<Player> getTrackedBy();

    public boolean isTrackedBy(@NotNull Player var1);

    public void setGlowing(boolean var1);

    public boolean isGlowing();

    public void setInvulnerable(boolean var1);

    public boolean isInvulnerable();

    public boolean isSilent();

    public void setSilent(boolean var1);

    public boolean hasGravity();

    public void setGravity(boolean var1);

    public int getPortalCooldown();

    public void setPortalCooldown(int var1);

    @NotNull
    public Set<String> getScoreboardTags();

    public boolean addScoreboardTag(@NotNull String var1);

    public boolean removeScoreboardTag(@NotNull String var1);

    @NotNull
    public PistonMoveReaction getPistonMoveReaction();

    @NotNull
    public BlockFace getFacing();

    @NotNull
    public Pose getPose();

    public boolean isSneaking();

    public void setSneaking(boolean var1);

    default public void setPose(@NotNull Pose pose) {
        this.setPose(pose, false);
    }

    public void setPose(@NotNull Pose var1, boolean var2);

    public boolean hasFixedPose();

    @NotNull
    public SpawnCategory getSpawnCategory();

    public boolean isInWorld();

    @Nullable
    @ApiStatus.Experimental
    public String getAsString();

    @Nullable
    @ApiStatus.Experimental
    public EntitySnapshot createSnapshot();

    @NotNull
    @ApiStatus.Experimental
    public Entity copy();

    @NotNull
    @ApiStatus.Experimental
    public Entity copy(@NotNull Location var1);

    @Override
    @NotNull
    public Spigot spigot();

    public @NotNull Component teamDisplayName();

    @Override
    @NotNull
    default public HoverEvent<HoverEvent.ShowEntity> asHoverEvent(@NotNull UnaryOperator<HoverEvent.ShowEntity> op) {
        return HoverEvent.showEntity((HoverEvent.ShowEntity)op.apply(HoverEvent.ShowEntity.of(this.getType().getKey(), this.getUniqueId(), this.customName())));
    }

    @Nullable
    public Location getOrigin();

    public boolean fromMobSpawner();

    @NotNull
    default public Chunk getChunk() {
        return this.getLocation().getChunk();
    }

    @NotNull
    public CreatureSpawnEvent.SpawnReason getEntitySpawnReason();

    public boolean isUnderWater();

    public boolean isInRain();

    @Deprecated(since="1.21.5")
    default public boolean isInBubbleColumn() {
        return this.getWorld().getBlockAt(this.getLocation()).getType() == Material.BUBBLE_COLUMN;
    }

    @Deprecated(since="1.21.5")
    default public boolean isInWaterOrRain() {
        return this.isInWater() || this.isInRain();
    }

    @Deprecated(since="1.21.5")
    default public boolean isInWaterOrBubbleColumn() {
        return this.isInWater();
    }

    @Deprecated(since="1.21.5")
    default public boolean isInWaterOrRainOrBubbleColumn() {
        return this.isInWaterOrRain();
    }

    public boolean isInLava();

    public boolean isTicking();

    @Deprecated
    @NotNull
    public Set<Player> getTrackedPlayers();

    default public boolean spawnAt(@NotNull Location location) {
        return this.spawnAt(location, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }

    public boolean spawnAt(@NotNull Location var1, @NotNull CreatureSpawnEvent.SpawnReason var2);

    public boolean isInPowderedSnow();

    public double getX();

    public double getY();

    public double getZ();

    public float getPitch();

    public float getYaw();

    public boolean collidesAt(@NotNull Location var1);

    public boolean wouldCollideUsing(@NotNull BoundingBox var1);

    @NotNull
    public EntityScheduler getScheduler();

    @NotNull
    public String getScoreboardEntryName();

    public void broadcastHurtAnimation(@NotNull Collection<Player> var1);

    public static class Spigot
    extends CommandSender.Spigot {
        private static transient /* synthetic */ String pcgubCefeT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

