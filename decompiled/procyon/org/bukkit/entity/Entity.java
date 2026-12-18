// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import java.util.Collection;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import org.bukkit.Material;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.Chunk;
import net.kyori.adventure.key.Key;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import org.bukkit.block.BlockFace;
import org.bukkit.block.PistonMoveReaction;
import java.util.Set;
import org.bukkit.EntityEffect;
import java.util.UUID;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Server;
import net.kyori.adventure.util.TriState;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import io.papermc.paper.entity.LookAnchor;
import org.bukkit.event.player.PlayerTeleportEvent;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.World;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.math.Position;
import io.papermc.paper.datacomponent.DataComponentView;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.Nameable;
import org.bukkit.command.CommandSender;
import org.bukkit.metadata.Metadatable;

public interface Entity extends Metadatable, CommandSender, Nameable, PersistentDataHolder, HoverEventSource<HoverEvent.ShowEntity>, Sound.Emitter, DataComponentView
{
    @Contract("null -> null; !null -> !null")
    @Nullable
    Position supportingBlock();
    
    @NotNull
    String getUniqueIdString();
    
    int getUniqueIdHash();
    
    @NotNull
    Location getLocation();
    
    @Contract("null -> null; !null -> !null")
    @Nullable
    Location getLocation(@Nullable final Location p0);
    
    void setVelocity(@NotNull final Vector p0);
    
    @NotNull
    Vector getVelocity();
    
    double getHeight();
    
    double getWidth();
    
    @NotNull
    BoundingBox getBoundingBox();
    
    boolean isOnGround();
    
    boolean isInWater();
    
    @NotNull
    World getWorld();
    
    void setRotation(final float p0, final float p1);
    
    default boolean teleport(@NotNull final Location location, @NotNull final TeleportFlag... teleportFlags) {
        return this.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN, teleportFlags);
    }
    
    boolean teleport(@NotNull final Location p0, @NotNull final PlayerTeleportEvent.TeleportCause p1, @NotNull final TeleportFlag... p2);
    
    void lookAt(final double p0, final double p1, final double p2, @NotNull final LookAnchor p3);
    
    default void lookAt(@NotNull final Position position, @NotNull final LookAnchor entityAnchor) {
        this.lookAt(position.x(), position.y(), position.z(), entityAnchor);
    }
    
    boolean teleport(@NotNull final Location p0);
    
    boolean teleport(@NotNull final Location p0, @NotNull final PlayerTeleportEvent.TeleportCause p1);
    
    boolean teleport(@NotNull final Entity p0);
    
    boolean teleport(@NotNull final Entity p0, @NotNull final PlayerTeleportEvent.TeleportCause p1);
    
    default CompletableFuture<Boolean> teleportAsync(@NotNull final Location loc) {
        return this.teleportAsync(loc, PlayerTeleportEvent.TeleportCause.PLUGIN);
    }
    
    default CompletableFuture<Boolean> teleportAsync(@NotNull final Location loc, @NotNull final PlayerTeleportEvent.TeleportCause cause) {
        final class Holder
        {
            static final TeleportFlag[] EMPTY_FLAGS;
            
            Holder(final Entity this$0) {
            }
            
            static {
                EMPTY_FLAGS = new TeleportFlag[0];
            }
        }
        
        return this.teleportAsync(loc, cause, Holder.EMPTY_FLAGS);
    }
    
    default CompletableFuture<Boolean> teleportAsync(@NotNull final Location loc, @NotNull final TeleportFlag... teleportFlags) {
        return this.teleportAsync(loc, PlayerTeleportEvent.TeleportCause.PLUGIN, teleportFlags);
    }
    
    CompletableFuture<Boolean> teleportAsync(@NotNull final Location p0, @NotNull final PlayerTeleportEvent.TeleportCause p1, @NotNull final TeleportFlag... p2);
    
    @NotNull
    List<Entity> getNearbyEntities(final double p0, final double p1, final double p2);
    
    int getEntityId();
    
    int getFireTicks();
    
    int getMaxFireTicks();
    
    void setFireTicks(final int p0);
    
    @Deprecated
    void setVisualFire(final boolean p0);
    
    void setVisualFire(@NotNull final TriState p0);
    
    @Deprecated
    boolean isVisualFire();
    
    @NotNull
    TriState getVisualFire();
    
    int getFreezeTicks();
    
    int getMaxFreezeTicks();
    
    void setFreezeTicks(final int p0);
    
    boolean isFrozen();
    
    void setInvisible(final boolean p0);
    
    boolean isInvisible();
    
    void setNoPhysics(final boolean p0);
    
    boolean hasNoPhysics();
    
    boolean isFreezeTickingLocked();
    
    void lockFreezeTicks(final boolean p0);
    
    void remove();
    
    boolean isDead();
    
    boolean isValid();
    
    @NotNull
    Server getServer();
    
    boolean isPersistent();
    
    void setPersistent(final boolean p0);
    
    @Deprecated(since = "1.11.2")
    @Nullable
    Entity getPassenger();
    
    @Deprecated(since = "1.11.2")
    boolean setPassenger(@NotNull final Entity p0);
    
    @NotNull
    List<Entity> getPassengers();
    
    boolean addPassenger(@NotNull final Entity p0);
    
    boolean removePassenger(@NotNull final Entity p0);
    
    boolean isEmpty();
    
    boolean eject();
    
    @NotNull
    ItemStack getPickItemStack();
    
    float getFallDistance();
    
    void setFallDistance(final float p0);
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @ApiStatus.Internal
    void setLastDamageCause(@Nullable final EntityDamageEvent p0);
    
    @Nullable
    EntityDamageEvent getLastDamageCause();
    
    @NotNull
    UUID getUniqueId();
    
    int getTicksLived();
    
    void setTicksLived(final int p0);
    
    void playEffect(@NotNull final EntityEffect p0);
    
    @NotNull
    EntityType getType();
    
    @NotNull
    org.bukkit.Sound getSwimSound();
    
    @NotNull
    org.bukkit.Sound getSwimSplashSound();
    
    @NotNull
    org.bukkit.Sound getSwimHighSpeedSplashSound();
    
    boolean isInsideVehicle();
    
    boolean leaveVehicle();
    
    @Nullable
    Entity getVehicle();
    
    void setCustomNameVisible(final boolean p0);
    
    boolean isCustomNameVisible();
    
    void setVisibleByDefault(final boolean p0);
    
    boolean isVisibleByDefault();
    
    @NotNull
    Set<Player> getTrackedBy();
    
    boolean isTrackedBy(@NotNull final Player p0);
    
    void setGlowing(final boolean p0);
    
    boolean isGlowing();
    
    void setInvulnerable(final boolean p0);
    
    boolean isInvulnerable();
    
    boolean isSilent();
    
    void setSilent(final boolean p0);
    
    boolean hasGravity();
    
    void setGravity(final boolean p0);
    
    int getPortalCooldown();
    
    void setPortalCooldown(final int p0);
    
    @NotNull
    Set<String> getScoreboardTags();
    
    boolean addScoreboardTag(@NotNull final String p0);
    
    boolean removeScoreboardTag(@NotNull final String p0);
    
    @NotNull
    PistonMoveReaction getPistonMoveReaction();
    
    @NotNull
    BlockFace getFacing();
    
    @NotNull
    Pose getPose();
    
    boolean isSneaking();
    
    void setSneaking(final boolean p0);
    
    default void setPose(@NotNull final Pose pose) {
        this.setPose(pose, false);
    }
    
    void setPose(@NotNull final Pose p0, final boolean p1);
    
    boolean hasFixedPose();
    
    @NotNull
    SpawnCategory getSpawnCategory();
    
    boolean isInWorld();
    
    @Nullable
    @ApiStatus.Experimental
    String getAsString();
    
    @Nullable
    @ApiStatus.Experimental
    EntitySnapshot createSnapshot();
    
    @NotNull
    @ApiStatus.Experimental
    Entity copy();
    
    @NotNull
    @ApiStatus.Experimental
    Entity copy(@NotNull final Location p0);
    
    @NotNull
    Spigot spigot();
    
    Component teamDisplayName();
    
    @NotNull
    default HoverEvent<HoverEvent.ShowEntity> asHoverEvent(@NotNull final UnaryOperator<HoverEvent.ShowEntity> op) {
        return HoverEvent.showEntity(op.apply(HoverEvent.ShowEntity.of(this.getType().getKey(), this.getUniqueId(), this.customName())));
    }
    
    @Nullable
    Location getOrigin();
    
    boolean fromMobSpawner();
    
    @NotNull
    default Chunk getChunk() {
        return this.getLocation().getChunk();
    }
    
    @NotNull
    CreatureSpawnEvent.SpawnReason getEntitySpawnReason();
    
    boolean isUnderWater();
    
    boolean isInRain();
    
    @Deprecated(since = "1.21.5")
    default boolean isInBubbleColumn() {
        return this.getWorld().getBlockAt(this.getLocation()).getType() == Material.BUBBLE_COLUMN;
    }
    
    @Deprecated(since = "1.21.5")
    default boolean isInWaterOrRain() {
        return this.isInWater() || this.isInRain();
    }
    
    @Deprecated(since = "1.21.5")
    default boolean isInWaterOrBubbleColumn() {
        return this.isInWater();
    }
    
    @Deprecated(since = "1.21.5")
    default boolean isInWaterOrRainOrBubbleColumn() {
        return this.isInWaterOrRain();
    }
    
    boolean isInLava();
    
    boolean isTicking();
    
    @Deprecated
    @NotNull
    Set<Player> getTrackedPlayers();
    
    default boolean spawnAt(@NotNull final Location location) {
        return this.spawnAt(location, CreatureSpawnEvent.SpawnReason.DEFAULT);
    }
    
    boolean spawnAt(@NotNull final Location p0, @NotNull final CreatureSpawnEvent.SpawnReason p1);
    
    boolean isInPowderedSnow();
    
    double getX();
    
    double getY();
    
    double getZ();
    
    float getPitch();
    
    float getYaw();
    
    boolean collidesAt(@NotNull final Location p0);
    
    boolean wouldCollideUsing(@NotNull final BoundingBox p0);
    
    @NotNull
    EntityScheduler getScheduler();
    
    @NotNull
    String getScoreboardEntryName();
    
    void broadcastHurtAnimation(@NotNull final Collection<Player> p0);
    
    public static class Spigot extends CommandSender.Spigot
    {
    }
}
