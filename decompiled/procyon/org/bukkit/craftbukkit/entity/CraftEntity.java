// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.metadata.MetadataStoreBase;
import net.kyori.adventure.identity.Identity;
import com.mojang.logging.LogUtils;
import net.kyori.adventure.permission.PermissionChecker;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.Nullable;
import io.papermc.paper.datacomponent.PaperDataComponentType;
import io.papermc.paper.datacomponent.DataComponentType;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import java.util.HashSet;
import java.util.Collections;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.Bukkit;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.chunk.ChunkAccess;
import ca.spottedleaf.concurrentutil.util.Priority;
import java.util.concurrent.CompletableFuture;
import org.bukkit.permissions.ServerOperator;
import net.minecraft.network.protocol.Packet;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import org.bukkit.entity.EntitySnapshot;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.entity.Pose;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.BlockFace;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.Permission;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.server.level.ChunkMap;
import com.google.common.collect.ImmutableSet;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import net.kyori.adventure.pointer.Pointers;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import org.bukkit.EntityEffect;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Server;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.kyori.adventure.util.TriState;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.function.Predicate;
import com.google.common.base.Predicates;
import org.spigotmc.AsyncCatcher;
import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import io.papermc.paper.entity.LookAnchor;
import java.util.Set;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.CraftWorld;
import java.util.EnumSet;
import net.minecraft.world.entity.Relative;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.NumberConversions;
import org.bukkit.World;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.AABB;
import org.bukkit.util.BoundingBox;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Projectile;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import io.papermc.paper.math.Position;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import com.google.common.base.Preconditions;
import java.util.UUID;
import net.md_5.bungee.api.chat.BaseComponent;
import io.papermc.paper.threadedregions.scheduler.FoliaEntityScheduler;
import io.papermc.paper.threadedregions.EntityScheduler;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.entity.EntityType;
import org.bukkit.craftbukkit.CraftServer;
import net.kyori.adventure.pointer.PointersSupplier;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.permissions.PermissibleBase;
import org.slf4j.Logger;
import org.bukkit.entity.Entity;

public abstract class CraftEntity implements Entity
{
    private static final Logger LOGGER;
    private static PermissibleBase perm;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    static final PointersSupplier<Entity> POINTERS_SUPPLIER;
    protected final CraftServer server;
    protected net.minecraft.world.entity.Entity entity;
    private final EntityType entityType;
    private EntityDamageEvent lastDamageEvent;
    private final CraftPersistentDataContainer persistentDataContainer;
    public final EntityScheduler taskScheduler;
    private final FoliaEntityScheduler apiScheduler;
    private final Spigot spigot;
    
    @Override
    public final io.papermc.paper.threadedregions.scheduler.EntityScheduler getScheduler() {
        return this.apiScheduler;
    }
    
    public CraftEntity(final CraftServer server, final net.minecraft.world.entity.Entity entity) {
        this.persistentDataContainer = new CraftPersistentDataContainer(CraftEntity.DATA_TYPE_REGISTRY);
        this.taskScheduler = new EntityScheduler(this);
        this.apiScheduler = new FoliaEntityScheduler(this);
        this.spigot = new Spigot() {
            @Override
            public void sendMessage(final BaseComponent component) {
            }
            
            @Override
            public void sendMessage(final BaseComponent... components) {
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent... components) {
            }
            
            @Override
            public void sendMessage(final UUID sender, final BaseComponent component) {
            }
        };
        this.server = server;
        this.entity = entity;
        this.entityType = CraftEntityType.minecraftToBukkit(entity.getType());
    }
    
    public static <T extends net.minecraft.world.entity.Entity> CraftEntity getEntity(final CraftServer server, final T entity) {
        Preconditions.checkArgument(entity != null, (Object)"Unknown entity");
        if (entity instanceof Player && !(entity instanceof ServerPlayer)) {
            return new CraftHumanEntity(server, (Player)entity);
        }
        if (entity instanceof final EnderDragonPart complexPart) {
            if (complexPart.parentMob instanceof EnderDragon) {
                return new CraftEnderDragonPart(server, complexPart);
            }
            return new CraftComplexPart(server, complexPart);
        }
        else {
            final CraftEntityTypes.EntityTypeData<?, T> entityTypeData = CraftEntityTypes.getEntityTypeData(CraftEntityType.minecraftToBukkit(entity.getType()));
            if (entityTypeData != null) {
                return (CraftEntity)entityTypeData.convertFunction().apply(server, entity);
            }
            throw new AssertionError("Unknown entity " + String.valueOf((entity == null) ? null : entity.getClass()));
        }
    }
    
    public net.minecraft.world.entity.Entity getHandle() {
        return this.entity;
    }
    
    public net.minecraft.world.entity.Entity getHandleRaw() {
        return this.entity;
    }
    
    public void setHandle(final net.minecraft.world.entity.Entity entity) {
        this.entity = entity;
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{uuid=" + String.valueOf(this.getUniqueId());
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftEntity other = (CraftEntity)obj;
        return this.entity == other.entity;
    }
    
    @Override
    public int hashCode() {
        return this.getUniqueId().hashCode();
    }
    
    @Override
    public Location getLocation() {
        return CraftLocation.toBukkit(this.entity.position(), this.getWorld(), this.entity.getBukkitYaw(), this.entity.getXRot());
    }
    
    @Override
    public Location getLocation(final Location loc) {
        if (loc != null) {
            loc.setWorld(this.getWorld());
            loc.setX(this.entity.getX());
            loc.setY(this.entity.getY());
            loc.setZ(this.entity.getZ());
            loc.setYaw(this.entity.getBukkitYaw());
            loc.setPitch(this.entity.getXRot());
        }
        return loc;
    }
    
    @Override
    public Position supportingBlock() {
        final Optional<BlockPos> position = this.entity.mainSupportingBlockPos;
        if (position.isEmpty()) {
            return null;
        }
        final BlockPos blockPos = position.get();
        return Position.block(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }
    
    @Override
    public String getUniqueIdString() {
        return this.getHandle().getStringUUID();
    }
    
    @Override
    public int getUniqueIdHash() {
        return this.entity.uuidHash;
    }
    
    @Override
    public Vector getVelocity() {
        return CraftVector.toBukkit(this.entity.getDeltaMovement());
    }
    
    @Override
    public void setVelocity(final Vector velocity) {
        Preconditions.checkArgument(velocity != null, (Object)"velocity");
        if (!velocity.isFinite()) {
            MinecraftServer.LOGGER.warn("Tried to set velocity of {} to infinite velocity: {} (Current velocity: {}, Current location: {}) ", this.entity.getName(), velocity, this.entity.getBukkitEntity().getVelocity(), this.entity.getBukkitEntity().getLocation());
            return;
        }
        if (!(this instanceof Projectile) && !(this instanceof Minecart) && isUnsafeVelocity(velocity)) {
            CraftServer.excessiveVelEx = new Exception("Excessive velocity set detected: tried to set velocity of entity " + this.entity.getScoreboardName() + " id #" + this.getEntityId() + " to (" + velocity.getX() + "," + velocity.getY() + "," + velocity.getZ() + ").");
        }
        this.entity.setDeltaMovement(CraftVector.toVec3(velocity));
        this.entity.hurtMarked = true;
    }
    
    private static boolean isUnsafeVelocity(final Vector vel) {
        final double x = vel.getX();
        final double y = vel.getY();
        final double z = vel.getZ();
        return x > 4.0 || x < -4.0 || y > 4.0 || y < -4.0 || z > 4.0 || z < -4.0;
    }
    
    @Override
    public double getHeight() {
        return this.getHandle().getBbHeight();
    }
    
    @Override
    public double getWidth() {
        return this.getHandle().getBbWidth();
    }
    
    @Override
    public BoundingBox getBoundingBox() {
        final AABB bb = this.getHandle().getBoundingBox();
        return new BoundingBox(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ);
    }
    
    @Override
    public boolean isOnGround() {
        final net.minecraft.world.entity.Entity entity = this.entity;
        if (entity instanceof final AbstractArrow abstractArrow) {
            return abstractArrow.isInGround();
        }
        return this.entity.onGround();
    }
    
    @Override
    public boolean isInWater() {
        return this.entity.isInWater();
    }
    
    @Override
    public World getWorld() {
        return this.entity.level().getWorld();
    }
    
    @Override
    public void setRotation(float yaw, float pitch) {
        NumberConversions.checkFinite(pitch, "pitch not finite");
        NumberConversions.checkFinite(yaw, "yaw not finite");
        yaw = Location.normalizeYaw(yaw);
        pitch = Location.normalizePitch(pitch);
        this.getHandle().forceSetRotation(yaw, false, pitch, false);
    }
    
    @Override
    public boolean teleport(final Location location) {
        return this.teleport(location, PlayerTeleportEvent.TeleportCause.PLUGIN);
    }
    
    @Override
    public boolean teleport(final Location location, final PlayerTeleportEvent.TeleportCause cause) {
        return this.teleport(location, cause, new TeleportFlag[0]);
    }
    
    @Override
    public boolean teleport(final Location location, final PlayerTeleportEvent.TeleportCause cause, final TeleportFlag... flags) {
        Preconditions.checkArgument(location != null, (Object)"location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Target world cannot be null");
        Preconditions.checkState(!this.entity.generation, (Object)"Cannot teleport entity to an other world during world generation");
        location.checkFinite();
        return this.teleport0(location, cause, flags);
    }
    
    protected boolean teleport0(final Location location, final PlayerTeleportEvent.TeleportCause cause, final TeleportFlag... flags) {
        final net.minecraft.world.entity.Entity entity = this.getHandle();
        if (!entity.isAlive() || !entity.valid) {
            return false;
        }
        final Set<Relative> relativeFlags = EnumSet.noneOf(Relative.class);
        for (final TeleportFlag flag : flags) {
            if (flag instanceof final TeleportFlag.Relative relativeFlag) {
                relativeFlags.add(deltaRelativeToNMS(relativeFlag));
            }
        }
        return this.entity.teleport(new TeleportTransition(((CraftWorld)location.getWorld()).getHandle(), CraftLocation.toVec3(location), Vec3.ZERO, location.getYaw(), location.getPitch(), relativeFlags, TeleportTransition.DO_NOTHING, cause)) != null;
    }
    
    public static Relative deltaRelativeToNMS(final TeleportFlag.Relative apiFlag) {
        return switch (apiFlag) {
            default -> throw new MatchException(null, null);
            case VELOCITY_X -> Relative.DELTA_X;
            case VELOCITY_Y -> Relative.DELTA_Y;
            case VELOCITY_Z -> Relative.DELTA_Z;
            case VELOCITY_ROTATION -> Relative.ROTATE_DELTA;
        };
    }
    
    public static TeleportFlag.Relative deltaRelativeToAPI(final Relative nmsFlag) {
        return switch (nmsFlag) {
            default -> throw new MatchException(null, null);
            case DELTA_X -> TeleportFlag.Relative.VELOCITY_X;
            case DELTA_Y -> TeleportFlag.Relative.VELOCITY_Y;
            case DELTA_Z -> TeleportFlag.Relative.VELOCITY_Z;
            case ROTATE_DELTA -> TeleportFlag.Relative.VELOCITY_ROTATION;
            case X,  Y,  Z,  Y_ROT,  X_ROT -> null;
        };
    }
    
    @Override
    public boolean teleport(final Entity destination) {
        return this.teleport(destination.getLocation());
    }
    
    @Override
    public boolean teleport(final Entity destination, final PlayerTeleportEvent.TeleportCause cause) {
        return this.teleport(destination.getLocation(), cause);
    }
    
    @Override
    public void lookAt(final double x, final double y, final double z, final LookAnchor entityAnchor) {
        this.getHandle().lookAt(toNmsAnchor(entityAnchor), new Vec3(x, y, z));
    }
    
    public static EntityAnchorArgument.Anchor toNmsAnchor(final LookAnchor nmsAnchor) {
        return switch (nmsAnchor) {
            default -> throw new MatchException(null, null);
            case EYES -> EntityAnchorArgument.Anchor.EYES;
            case FEET -> EntityAnchorArgument.Anchor.FEET;
        };
    }
    
    public static LookAnchor toApiAnchor(final EntityAnchorArgument.Anchor playerAnchor) {
        return switch (playerAnchor) {
            default -> throw new MatchException(null, null);
            case EYES -> LookAnchor.EYES;
            case FEET -> LookAnchor.FEET;
        };
    }
    
    @Override
    public List<Entity> getNearbyEntities(final double x, final double y, final double z) {
        Preconditions.checkState(!this.entity.generation, (Object)"Cannot get nearby entities during world generation");
        AsyncCatcher.catchOp("getNearbyEntities");
        final List<net.minecraft.world.entity.Entity> entities = this.getHandle().level().getEntities(this.entity, this.entity.getBoundingBox().inflate(x, y, z), Predicates.alwaysTrue());
        final List<Entity> result = new ArrayList<Entity>(entities.size());
        for (final net.minecraft.world.entity.Entity entity : entities) {
            result.add(entity.getBukkitEntity());
        }
        return result;
    }
    
    @Override
    public int getEntityId() {
        return this.entity.getId();
    }
    
    @Override
    public int getFireTicks() {
        return this.entity.getRemainingFireTicks();
    }
    
    @Override
    public int getMaxFireTicks() {
        return this.entity.getFireImmuneTicks();
    }
    
    @Override
    public void setFireTicks(final int ticks) {
        this.getHandle().setRemainingFireTicks(ticks);
    }
    
    @Deprecated
    @Override
    public void setVisualFire(final boolean fire) {
        this.setVisualFire(fire ? TriState.TRUE : TriState.NOT_SET);
    }
    
    @Override
    public void setVisualFire(final TriState fire) {
        Preconditions.checkArgument(fire != null, (Object)"TriState cannot be null");
        this.getHandle().visualFire = fire;
    }
    
    @Override
    public boolean isVisualFire() {
        return this.getVisualFire().toBooleanOrElse(false);
    }
    
    @Override
    public TriState getVisualFire() {
        return this.getHandle().visualFire;
    }
    
    @Override
    public int getFreezeTicks() {
        return this.getHandle().getTicksFrozen();
    }
    
    @Override
    public int getMaxFreezeTicks() {
        return this.getHandle().getTicksRequiredToFreeze();
    }
    
    @Override
    public void setFreezeTicks(final int ticks) {
        Preconditions.checkArgument(0 <= ticks, "Ticks (%s) cannot be less than 0", ticks);
        this.getHandle().setTicksFrozen(ticks);
    }
    
    @Override
    public boolean isFrozen() {
        return this.getHandle().isFullyFrozen();
    }
    
    @Override
    public boolean isFreezeTickingLocked() {
        return this.entity.freezeLocked;
    }
    
    @Override
    public void lockFreezeTicks(final boolean locked) {
        this.entity.freezeLocked = locked;
    }
    
    @Override
    public void remove() {
        this.entity.pluginRemoved = true;
        this.entity.discard(this.getHandle().generation ? null : EntityRemoveEvent.Cause.PLUGIN);
    }
    
    @Override
    public boolean isDead() {
        return !this.entity.isAlive();
    }
    
    @Override
    public boolean isValid() {
        return this.entity.isAlive() && this.entity.valid;
    }
    
    @Override
    public Server getServer() {
        return this.server;
    }
    
    @Override
    public boolean isPersistent() {
        return this.entity.persist;
    }
    
    @Override
    public void setPersistent(final boolean persistent) {
        this.entity.persist = persistent;
    }
    
    @Override
    public Entity getPassenger() {
        return this.isEmpty() ? null : this.entity.getPassengers().getFirst().getBukkitEntity();
    }
    
    @Override
    public boolean setPassenger(final Entity passenger) {
        Preconditions.checkArgument(!this.equals(passenger), (Object)"Entity cannot ride itself.");
        if (passenger instanceof CraftEntity) {
            this.eject();
            return ((CraftEntity)passenger).getHandle().startRiding(this.getHandle());
        }
        return false;
    }
    
    @Override
    public List<Entity> getPassengers() {
        final List<net.minecraft.world.entity.Entity> passengers = this.entity.getPassengers();
        final List<Entity> result = new ArrayList<Entity>(passengers.size());
        for (int itr = 0, len = passengers.size(); itr < len; ++itr) {
            result.add(passengers.get(itr).getBukkitEntity());
        }
        return result;
    }
    
    @Override
    public boolean addPassenger(final Entity passenger) {
        Preconditions.checkArgument(passenger != null, (Object)"Entity passenger cannot be null");
        Preconditions.checkArgument(!this.equals(passenger), (Object)"Entity cannot ride itself.");
        return ((CraftEntity)passenger).getHandle().startRiding(this.getHandle(), true, true);
    }
    
    @Override
    public boolean removePassenger(final Entity passenger) {
        Preconditions.checkArgument(passenger != null, (Object)"Entity passenger cannot be null");
        ((CraftEntity)passenger).getHandle().stopRiding();
        return true;
    }
    
    @Override
    public boolean isEmpty() {
        return !this.entity.isVehicle();
    }
    
    @Override
    public boolean eject() {
        if (this.isEmpty()) {
            return false;
        }
        this.entity.ejectPassengers();
        return true;
    }
    
    @Override
    public ItemStack getPickItemStack() {
        final net.minecraft.world.item.ItemStack stack = this.getHandle().getPickResult();
        return (stack == null) ? ItemStack.empty() : stack.asBukkitCopy();
    }
    
    @Override
    public float getFallDistance() {
        return (float)this.getHandle().fallDistance;
    }
    
    @Override
    public void setFallDistance(final float distance) {
        this.getHandle().fallDistance = distance;
    }
    
    @Override
    public void setLastDamageCause(final EntityDamageEvent event) {
        this.lastDamageEvent = event;
    }
    
    @Override
    public EntityDamageEvent getLastDamageCause() {
        return this.lastDamageEvent;
    }
    
    @Override
    public UUID getUniqueId() {
        return this.entity.getUUID();
    }
    
    @Override
    public int getTicksLived() {
        return this.getHandle().totalEntityAge;
    }
    
    @Override
    public void setTicksLived(final int value) {
        Preconditions.checkArgument(value > 0, "Age value (%s) must be greater than 0", value);
        this.getHandle().tickCount = value;
        this.getHandle().totalEntityAge = value;
    }
    
    @Override
    public final EntityType getType() {
        return this.entityType;
    }
    
    @Override
    public void playEffect(final EntityEffect effect) {
        Preconditions.checkArgument(effect != null, (Object)"Entity effect cannot be null");
        Preconditions.checkState(!this.entity.generation, (Object)"Cannot play effect during world generation");
        Preconditions.checkArgument(effect.isApplicableTo(this), (Object)"Entity effect cannot apply to this entity");
        this.getHandle().level().broadcastEntityEvent(this.getHandle(), effect.getData());
    }
    
    @Override
    public Sound getSwimSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getSwimSound());
    }
    
    @Override
    public Sound getSwimSplashSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getSwimSplashSound());
    }
    
    @Override
    public Sound getSwimHighSpeedSplashSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getSwimHighSpeedSplashSound());
    }
    
    @Override
    public void setMetadata(final String metadataKey, final MetadataValue newMetadataValue) {
        ((MetadataStoreBase<CraftEntity>)this.server.getEntityMetadata()).setMetadata(this, metadataKey, newMetadataValue);
    }
    
    @Override
    public List<MetadataValue> getMetadata(final String metadataKey) {
        return ((MetadataStoreBase<CraftEntity>)this.server.getEntityMetadata()).getMetadata(this, metadataKey);
    }
    
    @Override
    public boolean hasMetadata(final String metadataKey) {
        return ((MetadataStoreBase<CraftEntity>)this.server.getEntityMetadata()).hasMetadata(this, metadataKey);
    }
    
    @Override
    public void removeMetadata(final String metadataKey, final Plugin owningPlugin) {
        ((MetadataStoreBase<CraftEntity>)this.server.getEntityMetadata()).removeMetadata(this, metadataKey, owningPlugin);
    }
    
    @Override
    public boolean isInsideVehicle() {
        return this.entity.isPassenger();
    }
    
    @Override
    public boolean leaveVehicle() {
        if (!this.isInsideVehicle()) {
            return false;
        }
        this.getHandle().stopRiding();
        return true;
    }
    
    @Override
    public Entity getVehicle() {
        if (!this.isInsideVehicle()) {
            return null;
        }
        return this.entity.getVehicle().getBukkitEntity();
    }
    
    @Override
    public Component customName() {
        final net.minecraft.network.chat.Component name = this.entity.getCustomName();
        return (name != null) ? PaperAdventure.asAdventure(name) : null;
    }
    
    @Override
    public void customName(final Component customName) {
        this.entity.setCustomName((customName != null) ? PaperAdventure.asVanilla(customName) : null);
    }
    
    public Pointers pointers() {
        return CraftEntity.POINTERS_SUPPLIER.view(this);
    }
    
    @Override
    public void setCustomName(String name) {
        if (name != null && name.length() > 256) {
            name = name.substring(0, 256);
        }
        this.entity.setCustomName(CraftChatMessage.fromStringOrNull(name));
    }
    
    @Override
    public String getCustomName() {
        final net.minecraft.network.chat.Component name = this.entity.getCustomName();
        if (name == null) {
            return null;
        }
        return CraftChatMessage.fromComponent(name);
    }
    
    @Override
    public void setCustomNameVisible(final boolean flag) {
        this.getHandle().setCustomNameVisible(flag);
    }
    
    @Override
    public boolean isCustomNameVisible() {
        return this.getHandle().isCustomNameVisible();
    }
    
    @Override
    public void setVisibleByDefault(final boolean visible) {
        if (this.getHandle().visibleByDefault != visible) {
            if (visible) {
                for (final org.bukkit.entity.Player player : this.server.getOnlinePlayers()) {
                    ((CraftPlayer)player).resetAndShowEntity(this);
                }
            }
            else {
                for (final org.bukkit.entity.Player player : this.server.getOnlinePlayers()) {
                    ((CraftPlayer)player).resetAndHideEntity(this);
                }
            }
            this.getHandle().visibleByDefault = visible;
        }
    }
    
    @Override
    public boolean isVisibleByDefault() {
        return this.entity.visibleByDefault;
    }
    
    @Override
    public Set<org.bukkit.entity.Player> getTrackedBy() {
        Preconditions.checkState(!this.entity.generation, (Object)"Cannot get tracking players during world generation");
        final ImmutableSet.Builder<org.bukkit.entity.Player> players = ImmutableSet.builder();
        final ServerLevel world = ((CraftWorld)this.getWorld()).getHandle();
        final ChunkMap.TrackedEntity entityTracker = world.getChunkSource().chunkMap.entityMap.get(this.getEntityId());
        if (entityTracker != null) {
            for (final ServerPlayerConnection connection : entityTracker.seenBy) {
                players.add(connection.getPlayer().getBukkitEntity());
            }
        }
        return players.build();
    }
    
    @Override
    public boolean isTrackedBy(final org.bukkit.entity.Player player) {
        Preconditions.checkState(!this.entity.generation, (Object)"Cannot check tracking players during world generation");
        Preconditions.checkArgument(player != null, (Object)"Player cannot be null");
        final ServerLevel world = ((CraftWorld)this.getWorld()).getHandle();
        final ChunkMap.TrackedEntity entityTracker = world.getChunkSource().chunkMap.entityMap.get(this.getEntityId());
        return entityTracker != null && entityTracker.seenBy.contains(((CraftPlayer)player).getHandle().connection);
    }
    
    @Override
    public void sendMessage(final String message) {
    }
    
    @Override
    public void sendMessage(final String... messages) {
    }
    
    @Override
    public void sendMessage(final UUID sender, final String message) {
        this.sendMessage(message);
    }
    
    @Override
    public void sendMessage(final UUID sender, final String... messages) {
        this.sendMessage(messages);
    }
    
    @Override
    public String getName() {
        return CraftChatMessage.fromComponent(this.getHandle().getName());
    }
    
    @Override
    public Component name() {
        return PaperAdventure.asAdventure(this.getHandle().getName());
    }
    
    @Override
    public Component teamDisplayName() {
        return PaperAdventure.asAdventure(this.getHandle().getDisplayName());
    }
    
    public boolean isPermissionSet(final String name) {
        return getPermissibleBase().isPermissionSet(name);
    }
    
    public boolean isPermissionSet(final Permission perm) {
        return getPermissibleBase().isPermissionSet(perm);
    }
    
    public boolean hasPermission(final String name) {
        return getPermissibleBase().hasPermission(name);
    }
    
    public boolean hasPermission(final Permission perm) {
        return getPermissibleBase().hasPermission(perm);
    }
    
    public PermissionAttachment addAttachment(final Plugin plugin, final String name, final boolean value) {
        return getPermissibleBase().addAttachment(plugin, name, value);
    }
    
    public PermissionAttachment addAttachment(final Plugin plugin) {
        return getPermissibleBase().addAttachment(plugin);
    }
    
    public PermissionAttachment addAttachment(final Plugin plugin, final String name, final boolean value, final int ticks) {
        return getPermissibleBase().addAttachment(plugin, name, value, ticks);
    }
    
    public PermissionAttachment addAttachment(final Plugin plugin, final int ticks) {
        return getPermissibleBase().addAttachment(plugin, ticks);
    }
    
    public void removeAttachment(final PermissionAttachment attachment) {
        getPermissibleBase().removeAttachment(attachment);
    }
    
    public void recalculatePermissions() {
        getPermissibleBase().recalculatePermissions();
    }
    
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return getPermissibleBase().getEffectivePermissions();
    }
    
    public boolean isOp() {
        return getPermissibleBase().isOp();
    }
    
    public void setOp(final boolean value) {
        getPermissibleBase().setOp(value);
    }
    
    @Override
    public void setGlowing(final boolean flag) {
        this.getHandle().setGlowingTag(flag);
    }
    
    @Override
    public boolean isGlowing() {
        return this.getHandle().isCurrentlyGlowing();
    }
    
    @Override
    public void setInvulnerable(final boolean flag) {
        this.getHandle().setInvulnerable(flag);
    }
    
    @Override
    public boolean isInvulnerable() {
        return this.getHandle().isInvulnerableToBase(this.getHandle().damageSources().generic());
    }
    
    @Override
    public boolean isSilent() {
        return this.getHandle().isSilent();
    }
    
    @Override
    public void setSilent(final boolean flag) {
        this.getHandle().setSilent(flag);
    }
    
    @Override
    public boolean hasGravity() {
        return !this.getHandle().isNoGravity();
    }
    
    @Override
    public void setGravity(final boolean gravity) {
        this.getHandle().setNoGravity(!gravity);
    }
    
    @Override
    public int getPortalCooldown() {
        return this.getHandle().getPortalCooldown();
    }
    
    @Override
    public void setPortalCooldown(final int cooldown) {
        this.getHandle().setPortalCooldown(cooldown);
    }
    
    @Override
    public Set<String> getScoreboardTags() {
        return this.entity.getTags();
    }
    
    @Override
    public boolean addScoreboardTag(final String tag) {
        return this.getHandle().addTag(tag);
    }
    
    @Override
    public boolean removeScoreboardTag(final String tag) {
        return this.getHandle().removeTag(tag);
    }
    
    @Override
    public PistonMoveReaction getPistonMoveReaction() {
        return PistonMoveReaction.getById(this.getHandle().getPistonPushReaction().ordinal());
    }
    
    @Override
    public BlockFace getFacing() {
        return CraftBlock.notchToBlockFace(this.getHandle().getMotionDirection());
    }
    
    @Override
    public CraftPersistentDataContainer getPersistentDataContainer() {
        return this.persistentDataContainer;
    }
    
    @Override
    public Pose getPose() {
        return Pose.values()[this.getHandle().getPose().ordinal()];
    }
    
    @Override
    public void setSneaking(final boolean sneak) {
        this.getHandle().setShiftKeyDown(sneak);
    }
    
    @Override
    public boolean isSneaking() {
        return this.getHandle().isShiftKeyDown();
    }
    
    @Override
    public void setPose(final Pose pose, final boolean fixed) {
        Preconditions.checkArgument(pose != null, (Object)"pose cannot be null");
        this.setPose0(net.minecraft.world.entity.Pose.values()[pose.ordinal()], fixed);
    }
    
    public void setPose0(final net.minecraft.world.entity.Pose pose, final boolean fixed) {
        final net.minecraft.world.entity.Entity handle = this.getHandle();
        handle.fixedPose = false;
        handle.setPose(pose);
        handle.fixedPose = fixed;
    }
    
    @Override
    public boolean hasFixedPose() {
        return this.getHandle().fixedPose;
    }
    
    @Override
    public SpawnCategory getSpawnCategory() {
        return CraftSpawnCategory.toBukkit(this.getHandle().getType().getCategory());
    }
    
    @Override
    public boolean isInWorld() {
        return this.entity.inWorld;
    }
    
    @Override
    public String getAsString() {
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "Entity#toString", CraftEntity.LOGGER)) {
            final TagValueOutput output = TagValueOutput.createWithContext(problemReporter, this.getHandle().registryAccess());
            if (!this.getHandle().saveAsPassenger(output, false, true, true)) {
                final String s = null;
                problemReporter.close();
                return s;
            }
            return output.buildResult().toString();
        }
    }
    
    @Override
    public EntitySnapshot createSnapshot() {
        return CraftEntitySnapshot.create(this);
    }
    
    @Override
    public Entity copy() {
        final net.minecraft.world.entity.Entity copy = this.copy(this.getHandle().level());
        Preconditions.checkArgument(copy != null, (Object)"Error creating new entity.");
        return copy.getBukkitEntity();
    }
    
    @Override
    public Entity copy(final Location location) {
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Location has no world");
        final net.minecraft.world.entity.Entity copy = this.copy(((CraftWorld)location.getWorld()).getHandle());
        Preconditions.checkArgument(copy != null, (Object)"Error creating new entity.");
        copy.setPos(location.getX(), location.getY(), location.getZ());
        return location.getWorld().addEntity(copy.getBukkitEntity());
    }
    
    private net.minecraft.world.entity.Entity copy(final Level level) {
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "Entity#copy", CraftEntity.LOGGER)) {
            final TagValueOutput output = TagValueOutput.createWithContext(problemReporter, level.registryAccess());
            this.getHandle().saveAsPassenger(output, false, true, true);
            return net.minecraft.world.entity.EntityType.loadEntityRecursive(output.buildResult(), level, EntitySpawnReason.LOAD, EntityProcessor.NOP);
        }
    }
    
    public void storeBukkitValues(final ValueOutput output) {
        if (!this.persistentDataContainer.isEmpty()) {
            output.store("BukkitValues", CompoundTag.CODEC, this.persistentDataContainer.toTagCompound());
        }
    }
    
    public void readBukkitValues(final ValueInput input) {
        final Optional<CompoundTag> read = input.read("BukkitValues", CompoundTag.CODEC);
        final CraftPersistentDataContainer persistentDataContainer = this.persistentDataContainer;
        Objects.requireNonNull(persistentDataContainer);
        read.ifPresent(persistentDataContainer::putAll);
    }
    
    protected CompoundTag save() {
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "Entity#save", CraftEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(problemReporter, this.getHandle().registryAccess());
            tagValueOutput.putString("id", this.getHandle().getEncodeId(true));
            this.getHandle().saveWithoutId(tagValueOutput);
            return tagValueOutput.buildResult();
        }
    }
    
    protected void update() {
        if (!this.getHandle().isAlive()) {
            return;
        }
        final ServerLevel world = ((CraftWorld)this.getWorld()).getHandle();
        final ChunkMap.TrackedEntity entityTracker = world.getChunkSource().chunkMap.entityMap.get(this.getEntityId());
        if (entityTracker == null) {
            return;
        }
        for (final ServerPlayerConnection connection : entityTracker.seenBy) {
            this.getHandle().resendPossiblyDesyncedEntityData(connection.getPlayer());
        }
    }
    
    public void update(final ServerPlayer player) {
        if (!this.getHandle().isAlive()) {
            return;
        }
        final ServerLevel world = ((CraftWorld)this.getWorld()).getHandle();
        final ChunkMap.TrackedEntity entityTracker = world.getChunkSource().chunkMap.entityMap.get(this.getEntityId());
        if (entityTracker == null) {
            return;
        }
        player.connection.send(this.getHandle().getAddEntityPacket(entityTracker.serverEntity));
    }
    
    private static PermissibleBase getPermissibleBase() {
        if (CraftEntity.perm == null) {
            CraftEntity.perm = new PermissibleBase(new ServerOperator() {
                @Override
                public boolean isOp() {
                    return false;
                }
                
                @Override
                public void setOp(final boolean value) {
                }
            });
        }
        return CraftEntity.perm;
    }
    
    @Override
    public CompletableFuture<Boolean> teleportAsync(final Location location, final PlayerTeleportEvent.TeleportCause cause, final TeleportFlag... teleportFlags) {
        Preconditions.checkArgument(location != null, (Object)"location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Target world cannot be null");
        Preconditions.checkState(!this.entity.generation, (Object)"Cannot teleport entity to an other world during world generation");
        location.checkFinite();
        final Location locationClone = location.clone();
        final ServerLevel world = ((CraftWorld)locationClone.getWorld()).getHandle();
        final CompletableFuture<Boolean> ret = new CompletableFuture<Boolean>();
        world.loadChunksForMoveAsync(this.getHandle().getBoundingBoxAt(locationClone.getX(), locationClone.getY(), locationClone.getZ()), (this instanceof CraftPlayer) ? Priority.HIGHER : Priority.NORMAL, chunks -> MinecraftServer.getServer().scheduleOnMain(() -> {
            final ServerChunkCache chunkCache = world.getChunkSource();
            chunks.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final ChunkAccess chunk = iterator.next();
                chunkCache.addTicketAtLevel(TicketType.POST_TELEPORT, chunk.getPos(), 33);
            }
            try {
                ret.complete(this.teleport0(locationClone, cause, teleportFlags) ? Boolean.TRUE : Boolean.FALSE);
            }
            catch (final Throwable throwable) {
                MinecraftServer.LOGGER.error("Failed to teleport entity {}", this, throwable);
                ret.completeExceptionally(throwable);
            }
        }));
        return ret;
    }
    
    @Override
    public Spigot spigot() {
        return this.spigot;
    }
    
    @Override
    public Location getOrigin() {
        if (this.getHandle().origin == null) {
            return null;
        }
        World world = this.getWorld();
        if (this.getHandle().originWorld != null) {
            world = Bukkit.getWorld(this.getHandle().originWorld);
        }
        return CraftVector.toBukkit(this.getHandle().origin).toLocation(world);
    }
    
    @Override
    public boolean fromMobSpawner() {
        return this.getHandle().spawnedViaMobSpawner;
    }
    
    @Override
    public CreatureSpawnEvent.SpawnReason getEntitySpawnReason() {
        return this.getHandle().spawnReason;
    }
    
    @Override
    public boolean isUnderWater() {
        return this.getHandle().isUnderWater();
    }
    
    @Override
    public boolean isInRain() {
        return this.getHandle().isInRain();
    }
    
    @Override
    public boolean isInLava() {
        return this.getHandle().isInLava();
    }
    
    @Override
    public boolean isTicking() {
        return this.getHandle().isTicking();
    }
    
    @Override
    public Set<org.bukkit.entity.Player> getTrackedPlayers() {
        final ServerLevel world = (ServerLevel)this.entity.level();
        final ChunkMap.TrackedEntity tracker = (world == null) ? null : world.getChunkSource().chunkMap.entityMap.get(this.entity.getId());
        if (tracker == null) {
            return Collections.emptySet();
        }
        final Set<org.bukkit.entity.Player> set = new HashSet<org.bukkit.entity.Player>(tracker.seenBy.size());
        for (final ServerPlayerConnection connection : tracker.seenBy) {
            set.add(connection.getPlayer().getBukkitEntity().getPlayer());
        }
        return set;
    }
    
    @Override
    public boolean spawnAt(final Location location, final CreatureSpawnEvent.SpawnReason reason) {
        Preconditions.checkNotNull(location, (Object)"location cannot be null");
        Preconditions.checkNotNull(reason, (Object)"reason cannot be null");
        this.entity.setLevel(((CraftWorld)location.getWorld()).getHandle());
        this.entity.setPos(location.getX(), location.getY(), location.getZ());
        this.entity.setRot(location.getYaw(), location.getPitch());
        final boolean spawned = !this.entity.valid && this.entity.level().addFreshEntity(this.entity, reason);
        if (!spawned) {
            return false;
        }
        this.entity.getIndirectPassengers().forEach(e -> e.level().addFreshEntity(e, reason));
        return true;
    }
    
    @Override
    public boolean isInPowderedSnow() {
        return this.getHandle().isInPowderSnow || this.getHandle().wasInPowderSnow;
    }
    
    @Override
    public double getX() {
        return this.entity.getX();
    }
    
    @Override
    public double getY() {
        return this.entity.getY();
    }
    
    @Override
    public double getZ() {
        return this.entity.getZ();
    }
    
    @Override
    public float getPitch() {
        return this.entity.getXRot();
    }
    
    @Override
    public float getYaw() {
        return this.entity.getBukkitYaw();
    }
    
    @Override
    public boolean isInvisible() {
        return this.getHandle().isInvisible();
    }
    
    @Override
    public void setInvisible(final boolean invisible) {
        this.getHandle().persistentInvisibility = invisible;
        this.getHandle().setSharedFlag(5, invisible);
    }
    
    @Override
    public void setNoPhysics(final boolean noPhysics) {
        this.getHandle().noPhysics = noPhysics;
    }
    
    @Override
    public boolean hasNoPhysics() {
        return this.getHandle().noPhysics;
    }
    
    @Override
    public boolean collidesAt(@NotNull final Location location) {
        final AABB box = this.getHandle().getBoundingBoxAt(location.getX(), location.getY(), location.getZ());
        return !this.getHandle().level().noCollision(this.getHandle(), box);
    }
    
    @Override
    public boolean wouldCollideUsing(@NotNull final BoundingBox boundingBox) {
        final AABB box = new AABB(boundingBox.getMinX(), boundingBox.getMinY(), boundingBox.getMinZ(), boundingBox.getMaxX(), boundingBox.getMaxY(), boundingBox.getMaxZ());
        return !this.getHandle().level().noCollision(this.getHandle(), box);
    }
    
    @Override
    public String getScoreboardEntryName() {
        return this.getHandle().getScoreboardName();
    }
    
    @Override
    public void broadcastHurtAnimation(final Collection<org.bukkit.entity.Player> players) {
        Preconditions.checkArgument(!players.contains(this), (Object)"Cannot broadcast hurt animation to self without a yaw");
        for (final org.bukkit.entity.Player player : players) {
            ((CraftPlayer)player).sendHurtAnimation(0.0f, this);
        }
    }
    
    @Nullable
    public <T> T getData(@NotNull final DataComponentType.Valued<T> type) {
        return this.entity.get(PaperDataComponentType.bukkitToMinecraft(type));
    }
    
    @Nullable
    public <T> T getDataOrDefault(@NotNull final DataComponentType.Valued<? extends T> type, @Nullable final T fallback) {
        return this.entity.getOrDefault(PaperDataComponentType.bukkitToMinecraft(type), fallback);
    }
    
    public boolean hasData(@NotNull final DataComponentType type) {
        return this.entity.get(PaperDataComponentType.bukkitToMinecraft(type)) != null;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
        POINTERS_SUPPLIER = PointersSupplier.builder().resolving(Identity.DISPLAY_NAME, CommandSender::name).resolving(Identity.UUID, Entity::getUniqueId).resolving(PermissionChecker.POINTER, entity1 -> {
            Objects.requireNonNull(entity1);
            return entity1::permissionValue;
        }).build();
    }
}
