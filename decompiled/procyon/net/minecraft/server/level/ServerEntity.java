// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.function.Predicate;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.world.entity.Leashable;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.EquipmentSlot;
import com.google.common.collect.Lists;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.ArrayList;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import java.util.Collection;
import net.minecraft.network.protocol.game.ClientboundMoveMinecartPacket;
import org.bukkit.util.Vector;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import java.util.Iterator;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.item.ItemStack;
import org.bukkit.event.player.PlayerVelocityEvent;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.util.Mth;
import com.google.common.collect.ImmutableList;
import net.minecraft.server.network.ServerPlayerConnection;
import java.util.Set;
import net.minecraft.network.syncher.SynchedEntityData;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import com.universeprojects.api.entity.AbstractServerEntity;

public class ServerEntity extends AbstractServerEntity
{
    private static final Logger LOGGER;
    private static final int TOLERANCE_LEVEL_ROTATION = 1;
    private static final double TOLERANCE_LEVEL_POSITION = 7.62939453125E-6;
    public static final int FORCED_POS_UPDATE_PERIOD = 60;
    private static final int FORCED_TELEPORT_PERIOD = 400;
    private final ServerLevel level;
    private final Entity entity;
    private final int updateInterval;
    private final boolean trackDelta;
    private final Synchronizer synchronizer;
    private final VecDeltaCodec positionCodec;
    private byte lastSentYRot;
    private byte lastSentXRot;
    private byte lastSentYHeadRot;
    private Vec3 lastSentMovement;
    private int tickCount;
    private int teleportDelay;
    private List<Entity> lastPassengers;
    private boolean wasRiding;
    private boolean wasOnGround;
    private List<SynchedEntityData.DataValue<?>> trackedDataValues;
    private final Set<ServerPlayerConnection> trackedPlayers;
    private boolean forceStateResync;
    
    public ServerEntity(final ServerLevel level, final Entity entity, final int updateInterval, final boolean trackDelta, final Synchronizer synchronizer, final Set<ServerPlayerConnection> trackedPlayers) {
        this.positionCodec = new VecDeltaCodec();
        this.lastPassengers = (List<Entity>)ImmutableList.of();
        this.trackedPlayers = trackedPlayers;
        this.level = level;
        this.synchronizer = synchronizer;
        this.entity = entity;
        this.updateInterval = updateInterval;
        this.trackDelta = trackDelta;
        this.positionCodec.setBase(entity.trackingPosition());
        this.lastSentMovement = entity.getDeltaMovement();
        this.lastSentYRot = Mth.packDegrees(entity.getYRot());
        this.lastSentXRot = Mth.packDegrees(entity.getXRot());
        this.lastSentYHeadRot = Mth.packDegrees(entity.getYHeadRot());
        this.wasOnGround = entity.onGround();
        this.trackedDataValues = entity.getEntityData().getNonDefaultValues();
    }
    
    public void onPlayerAdd() {
        this.forceStateResync = true;
    }
    
    @Override
    public void sendChanges() {
        if (this.entity.moonrise$isHardColliding()) {
            this.teleportDelay = 9999;
        }
        this.entity.updateDataBeforeSync();
        final List<Entity> passengers = this.entity.getPassengers();
        if (!passengers.equals(this.lastPassengers)) {
            this.synchronizer.sendToTrackingPlayersFiltered(new ClientboundSetPassengersPacket(this.entity), serverPlayer1 -> passengers.contains(serverPlayer1) == this.lastPassengers.contains(serverPlayer1));
            final Entity entity = this.entity;
            if (entity instanceof final ServerPlayer player) {
                player.connection.send(new ClientboundSetPassengersPacket(this.entity));
            }
            this.lastPassengers = passengers;
        }
        if (!this.trackedPlayers.isEmpty()) {
            final Entity entity2 = this.entity;
            if (entity2 instanceof final ItemFrame itemFrame) {
                final ItemStack item;
                if (this.level.paperConfig().maps.itemFrameCursorUpdateInterval > 0 && this.tickCount % this.level.paperConfig().maps.itemFrameCursorUpdateInterval == 0 && (item = itemFrame.getItem()).getItem() instanceof MapItem) {
                    final MapId mapId = itemFrame.cachedMapId;
                    final MapItemSavedData savedData = MapItem.getSavedData(mapId, this.level);
                    if (savedData != null) {
                        for (final ServerPlayerConnection connection : this.trackedPlayers) {
                            final ServerPlayer serverPlayer = connection.getPlayer();
                            savedData.tickCarriedBy(serverPlayer, item);
                            final Packet<?> updatePacket = savedData.getUpdatePacket(mapId, serverPlayer);
                            if (updatePacket != null) {
                                serverPlayer.connection.send(updatePacket);
                            }
                        }
                    }
                }
                this.sendDirtyEntityData();
            }
        }
        if (this.forceStateResync || this.tickCount % this.updateInterval == 0 || this.entity.needsSync || this.entity.getEntityData().isDirty()) {
            final byte b = Mth.packDegrees(this.entity.getYRot());
            final byte b2 = Mth.packDegrees(this.entity.getXRot());
            final boolean flag = Math.abs(b - this.lastSentYRot) >= 1 || Math.abs(b2 - this.lastSentXRot) >= 1;
            Label_1242: {
                if (this.entity.isPassenger()) {
                    if (flag) {
                        this.synchronizer.sendToTrackingPlayers(new ClientboundMoveEntityPacket.Rot(this.entity.getId(), b, b2, this.entity.onGround()));
                        this.lastSentYRot = b;
                        this.lastSentXRot = b2;
                    }
                    this.positionCodec.setBase(this.entity.trackingPosition());
                    this.sendDirtyEntityData();
                    this.wasRiding = true;
                }
                else {
                    final Entity entity3 = this.entity;
                    if (entity3 instanceof final AbstractMinecart abstractMinecart) {
                        final MinecartBehavior behavior = abstractMinecart.getBehavior();
                        if (behavior instanceof final NewMinecartBehavior newMinecartBehavior) {
                            this.handleMinecartPosRot(newMinecartBehavior, b, b2, flag);
                            break Label_1242;
                        }
                    }
                    ++this.teleportDelay;
                    final Vec3 vec3 = this.entity.trackingPosition();
                    final Vec3 base = this.positionCodec.base;
                    final double vec3_dx = vec3.x - base.x;
                    final double vec3_dy = vec3.y - base.y;
                    final double vec3_dz = vec3.z - base.z;
                    final boolean flag2 = vec3_dx * vec3_dx + vec3_dy * vec3_dy + vec3_dz * vec3_dz >= 7.62939453125E-6;
                    Packet<ClientGamePacketListener> packet = null;
                    final boolean flag3 = flag2 || this.tickCount % 60 == 0;
                    boolean flag4 = false;
                    boolean flag5 = false;
                    final long l = this.positionCodec.encodeX(vec3);
                    final long l2 = this.positionCodec.encodeY(vec3);
                    final long l3 = this.positionCodec.encodeZ(vec3);
                    final boolean flag6 = l < -32768L || l > 32767L || l2 < -32768L || l2 > 32767L || l3 < -32768L || l3 > 32767L;
                    if (this.forceStateResync || this.entity.getRequiresPrecisePosition() || flag6 || this.teleportDelay > 400 || this.wasRiding || this.wasOnGround != this.entity.onGround()) {
                        this.wasOnGround = this.entity.onGround();
                        this.teleportDelay = 0;
                        packet = ClientboundEntityPositionSyncPacket.of(this.entity);
                        flag4 = true;
                        flag5 = true;
                    }
                    else if ((!flag3 || !flag) && !(this.entity instanceof AbstractArrow)) {
                        if (flag3) {
                            packet = new ClientboundMoveEntityPacket.Pos(this.entity.getId(), (short)l, (short)l2, (short)l3, this.entity.onGround());
                            flag4 = true;
                        }
                        else if (flag) {
                            packet = new ClientboundMoveEntityPacket.Rot(this.entity.getId(), b, b2, this.entity.onGround());
                            flag5 = true;
                        }
                    }
                    else {
                        packet = new ClientboundMoveEntityPacket.PosRot(this.entity.getId(), (short)l, (short)l2, (short)l3, b, b2, this.entity.onGround());
                        flag4 = true;
                        flag5 = true;
                    }
                    if (this.entity.needsSync || this.trackDelta || (this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isFallFlying())) {
                        final Vec3 deltaMovement = this.entity.getDeltaMovement();
                        final double d = deltaMovement.distanceToSqr(this.lastSentMovement);
                        if (d > 1.0E-7 || (d > 0.0 && deltaMovement.lengthSqr() == 0.0)) {
                            this.lastSentMovement = deltaMovement;
                            final Entity entity4 = this.entity;
                            if (entity4 instanceof final AbstractHurtingProjectile abstractHurtingProjectile) {
                                this.synchronizer.sendToTrackingPlayers(new ClientboundBundlePacket((Iterable<Packet<? super ClientGamePacketListener>>)List.of(new ClientboundSetEntityMotionPacket(this.entity.getId(), this.lastSentMovement), new ClientboundProjectilePowerPacket(abstractHurtingProjectile.getId(), abstractHurtingProjectile.accelerationPower))));
                            }
                            else {
                                this.synchronizer.sendToTrackingPlayers(new ClientboundSetEntityMotionPacket(this.entity.getId(), this.lastSentMovement));
                            }
                        }
                    }
                    if (packet != null) {
                        this.synchronizer.sendToTrackingPlayers(packet);
                    }
                    this.sendDirtyEntityData();
                    if (flag4) {
                        this.positionCodec.setBase(vec3);
                    }
                    if (flag5) {
                        this.lastSentYRot = b;
                        this.lastSentXRot = b2;
                    }
                    this.wasRiding = false;
                }
            }
            final byte b3 = Mth.packDegrees(this.entity.getYHeadRot());
            if (Math.abs(b3 - this.lastSentYHeadRot) >= 1) {
                this.synchronizer.sendToTrackingPlayers(new ClientboundRotateHeadPacket(this.entity, b3));
                this.lastSentYHeadRot = b3;
            }
            this.entity.needsSync = false;
            this.forceStateResync = false;
        }
        ++this.tickCount;
        if (this.entity.hurtMarked) {
            boolean cancelled = false;
            if (this.entity instanceof ServerPlayer) {
                final org.bukkit.entity.Player player2 = (org.bukkit.entity.Player)this.entity.getBukkitEntity();
                final Vector velocity = player2.getVelocity();
                final PlayerVelocityEvent event = new PlayerVelocityEvent(player2, velocity.clone());
                if (!event.callEvent()) {
                    cancelled = true;
                }
                else if (!velocity.equals(event.getVelocity())) {
                    player2.setVelocity(event.getVelocity());
                }
            }
            if (cancelled) {
                return;
            }
            this.entity.hurtMarked = false;
            this.synchronizer.sendToTrackingPlayersAndSelf(new ClientboundSetEntityMotionPacket(this.entity));
        }
    }
    
    private void handleMinecartPosRot(final NewMinecartBehavior behavior, final byte yRot, final byte xRot, final boolean dirty) {
        this.sendDirtyEntityData();
        if (behavior.lerpSteps.isEmpty()) {
            final Vec3 deltaMovement = this.entity.getDeltaMovement();
            final double d = deltaMovement.distanceToSqr(this.lastSentMovement);
            final Vec3 vec3 = this.entity.trackingPosition();
            final boolean flag = this.positionCodec.delta(vec3).lengthSqr() >= 7.62939453125E-6;
            final boolean flag2 = flag || this.tickCount % 60 == 0;
            if (flag2 || dirty || d > 1.0E-7) {
                this.synchronizer.sendToTrackingPlayers(new ClientboundMoveMinecartPacket(this.entity.getId(), List.of(new NewMinecartBehavior.MinecartStep(this.entity.position(), this.entity.getDeltaMovement(), this.entity.getYRot(), this.entity.getXRot(), 1.0f))));
            }
        }
        else {
            this.synchronizer.sendToTrackingPlayers(new ClientboundMoveMinecartPacket(this.entity.getId(), List.copyOf((Collection<? extends NewMinecartBehavior.MinecartStep>)behavior.lerpSteps)));
            behavior.lerpSteps.clear();
        }
        this.lastSentYRot = yRot;
        this.lastSentXRot = xRot;
        this.positionCodec.setBase(this.entity.position());
    }
    
    public void a(final ServerPlayer player) {
        this.removePairing(player);
    }
    
    @Override
    public boolean removePairing(final ServerPlayer player) {
        this.entity.stopSeenByPlayer(player);
        player.connection.send(new ClientboundRemoveEntitiesPacket(new int[] { this.entity.getId() }));
        return true;
    }
    
    public void b(final ServerPlayer player) {
        this.addPairing(player);
    }
    
    @Override
    public boolean addPairing(final ServerPlayer player) {
        final ArrayList obj;
        final List<Packet<? super ClientGamePacketListener>> list = obj = new ArrayList();
        Objects.requireNonNull(obj);
        this.sendPairingData(player, (Consumer<Packet<ClientGamePacketListener>>)obj::add);
        player.connection.send(new ClientboundBundlePacket(list));
        this.entity.startSeenByPlayer(player);
        return true;
    }
    
    public void sendPairingData(final ServerPlayer player, final Consumer<Packet<ClientGamePacketListener>> consumer) {
        this.entity.updateDataBeforeSync();
        if (this.entity.isRemoved()) {
            return;
        }
        final Packet<ClientGamePacketListener> addEntityPacket = this.entity.getAddEntityPacket(this);
        consumer.accept(addEntityPacket);
        if (this.trackedDataValues != null) {
            consumer.accept(new ClientboundSetEntityDataPacket(this.entity.getId(), this.trackedDataValues));
        }
        final Entity entity = this.entity;
        if (entity instanceof final LivingEntity livingEntity) {
            final Collection<AttributeInstance> syncableAttributes = livingEntity.getAttributes().getSyncableAttributes();
            if (this.entity.getId() == player.getId()) {
                ((ServerPlayer)this.entity).getBukkitEntity().injectScaledMaxHealth(syncableAttributes, false);
            }
            if (!syncableAttributes.isEmpty()) {
                consumer.accept(new ClientboundUpdateAttributesPacket(this.entity.getId(), syncableAttributes));
            }
        }
        final Entity entity2 = this.entity;
        if (entity2 instanceof final LivingEntity livingEntityx) {
            final List<Pair<EquipmentSlot, ItemStack>> list = (List<Pair<EquipmentSlot, ItemStack>>)Lists.newArrayList();
            for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
                final ItemStack itemBySlot = livingEntityx.getItemBySlot(equipmentSlot);
                if (!itemBySlot.isEmpty()) {
                    list.add(Pair.of(equipmentSlot, itemBySlot.copy()));
                }
            }
            if (!list.isEmpty()) {
                consumer.accept(new ClientboundSetEquipmentPacket(this.entity.getId(), list, true));
            }
            if (!UniverseConfig.enableAsynchronousTracker) {
                ((LivingEntity)this.entity).detectEquipmentUpdates();
            }
        }
        if (!this.entity.getPassengers().isEmpty()) {
            consumer.accept(new ClientboundSetPassengersPacket(this.entity));
        }
        if (this.entity.isPassenger()) {
            consumer.accept(new ClientboundSetPassengersPacket(this.entity.getVehicle()));
        }
        final Entity entity3 = this.entity;
        if (entity3 instanceof final Leashable leashable) {
            if (leashable.isLeashed()) {
                consumer.accept(new ClientboundSetEntityLinkPacket(this.entity, leashable.getLeashHolder()));
            }
        }
    }
    
    public Vec3 getPositionBase() {
        return this.positionCodec.getBase();
    }
    
    public Vec3 getLastSentMovement() {
        return this.lastSentMovement;
    }
    
    public float getLastSentXRot() {
        return Mth.unpackDegrees(this.lastSentXRot);
    }
    
    public float getLastSentYRot() {
        return Mth.unpackDegrees(this.lastSentYRot);
    }
    
    public float getLastSentYHeadRot() {
        return Mth.unpackDegrees(this.lastSentYHeadRot);
    }
    
    private void sendDirtyEntityData() {
        final SynchedEntityData entityData = this.entity.getEntityData();
        final List<SynchedEntityData.DataValue<?>> list = entityData.packDirty();
        if (list != null) {
            this.trackedDataValues = entityData.getNonDefaultValues();
            this.synchronizer.sendToTrackingPlayersAndSelf(new ClientboundSetEntityDataPacket(this.entity.getId(), list));
        }
        if (this.entity instanceof final LivingEntity livingEntity) {
            final Set<AttributeInstance> attributesToSync = livingEntity.getAttributes().getAttributesToSync();
            if (!attributesToSync.isEmpty()) {
                final Entity entity = this.entity;
                if (entity instanceof final ServerPlayer serverPlayer) {
                    serverPlayer.getBukkitEntity().injectScaledMaxHealth(attributesToSync, false);
                }
                this.synchronizer.sendToTrackingPlayersAndSelf(new ClientboundUpdateAttributesPacket(this.entity.getId(), attributesToSync));
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public interface Synchronizer
    {
        void sendToTrackingPlayers(final Packet<? super ClientGamePacketListener> p0);
        
        void sendToTrackingPlayersAndSelf(final Packet<? super ClientGamePacketListener> p0);
        
        void sendToTrackingPlayersFiltered(final Packet<? super ClientGamePacketListener> p0, final Predicate<ServerPlayer> p1);
    }
}
