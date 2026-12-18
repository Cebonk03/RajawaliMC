// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.Iterator;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.google.common.collect.ImmutableList;
import java.util.stream.Stream;
import java.util.function.Function;
import net.minecraft.world.phys.AABB;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.ArrayList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.entity.EntityUnleashEvent;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import java.util.Optional;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.core.BlockPos;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.List;
import net.minecraft.world.phys.Vec3;

public interface Leashable
{
    public static final String LEASH_TAG = "leash";
    public static final double LEASH_TOO_FAR_DIST = 12.0;
    public static final double LEASH_ELASTIC_DIST = 6.0;
    public static final double MAXIMUM_ALLOWED_LEASHED_DIST = 16.0;
    public static final Vec3 AXIS_SPECIFIC_ELASTICITY = new Vec3(0.8, 0.2, 0.8);
    public static final float SPRING_DAMPENING = 0.7f;
    public static final double TORSIONAL_ELASTICITY = 10.0;
    public static final double STIFFNESS = 0.11;
    public static final List<Vec3> ENTITY_ATTACHMENT_POINT = ImmutableList.of(new Vec3(0.0, 0.5, 0.5));
    public static final List<Vec3> LEASHER_ATTACHMENT_POINT = ImmutableList.of(new Vec3(0.0, 0.5, 0.0));
    public static final List<Vec3> SHARED_QUAD_ATTACHMENT_POINTS = ImmutableList.of(new Vec3(-0.5, 0.5, 0.5), new Vec3(-0.5, 0.5, -0.5), new Vec3(0.5, 0.5, -0.5), new Vec3(0.5, 0.5, 0.5));
    
    LeashData getLeashData();
    
    void setLeashData(final LeashData p0);
    
    default boolean isLeashed() {
        return this.getLeashData() != null && this.getLeashData().leashHolder != null;
    }
    
    default boolean mayBeLeashed() {
        return this.getLeashData() != null;
    }
    
    default boolean canHaveALeashAttachedTo(final Entity entity) {
        return this != entity && this.leashDistanceTo(entity) <= this.leashSnapDistance() && this.canBeLeashed();
    }
    
    default double leashDistanceTo(final Entity entity) {
        return entity.getBoundingBox().getCenter().distanceTo(((Entity)this).getBoundingBox().getCenter());
    }
    
    default boolean canBeLeashed() {
        return true;
    }
    
    default void setDelayedLeashHolderId(final int delayedLeashHolderId) {
        this.setLeashData(new LeashData(delayedLeashHolderId));
        dropLeash((Entity)this, false, false);
    }
    
    default void readLeashData(final ValueInput input) {
        final LeashData leashData = input.read("leash", LeashData.CODEC).orElse(null);
        if (this.getLeashData() != null && leashData == null) {
            this.removeLeash();
        }
        this.setLeashData(leashData);
    }
    
    default void writeLeashData(final ValueOutput output, final LeashData leashData) {
        if (leashData != null && leashData.leashHolder != null && leashData.leashHolder.pluginRemoved) {
            return;
        }
        output.storeNullable("leash", LeashData.CODEC, leashData);
    }
    
    default <E extends Entity & Leashable> void restoreLeashFromSave(final E entity, final LeashData leashData) {
        if (leashData.delayedLeashInfo != null) {
            final Level level = entity.level();
            if (level instanceof final ServerLevel serverLevel) {
                final Optional<UUID> optional = leashData.delayedLeashInfo.left();
                final Optional<BlockPos> optional2 = leashData.delayedLeashInfo.right();
                if (optional.isPresent()) {
                    final Entity entity2 = serverLevel.getEntity(optional.get());
                    if (entity2 != null) {
                        setLeashedTo(entity, entity2, true);
                        return;
                    }
                }
                else if (optional2.isPresent()) {
                    setLeashedTo(entity, LeashFenceKnotEntity.getOrCreateKnot(serverLevel, optional2.get()), true);
                    return;
                }
                if (entity.tickCount > 100) {
                    entity.forceDrops = true;
                    entity.spawnAtLocation(serverLevel, Items.LEAD);
                    entity.forceDrops = false;
                    entity.setLeashData(null);
                }
            }
        }
    }
    
    default void dropLeash() {
        dropLeash((Entity)this, true, true);
    }
    
    default void removeLeash() {
        dropLeash((Entity)this, true, false);
    }
    
    default void onLeashRemoved() {
    }
    
    default <E extends Entity & Leashable> void dropLeash(final E entity, final boolean broadcastPacket, final boolean dropItem) {
        final LeashData leashData = entity.getLeashData();
        if (leashData != null && leashData.leashHolder != null) {
            entity.setLeashData(null);
            entity.onLeashRemoved();
            final Level level = entity.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (dropItem) {
                    entity.forceDrops = true;
                    entity.spawnAtLocation(serverLevel, Items.LEAD);
                    entity.forceDrops = false;
                }
                if (broadcastPacket) {
                    serverLevel.getChunkSource().sendToTrackingPlayers(entity, new ClientboundSetEntityLinkPacket(entity, null));
                }
                leashData.leashHolder.notifyLeasheeRemoved(entity);
            }
        }
    }
    
    default <E extends Entity & Leashable> void tickLeash(final ServerLevel level, final E entity) {
        final LeashData leashData = entity.getLeashData();
        if (leashData != null && leashData.delayedLeashInfo != null) {
            restoreLeashFromSave(entity, leashData);
        }
        if (leashData != null && leashData.leashHolder != null) {
            if (!entity.canInteractWithLevel() || !leashData.leashHolder.canInteractWithLevel()) {
                final EntityUnleashEvent event = new EntityUnleashEvent(entity.getBukkitEntity(), entity.isAlive() ? EntityUnleashEvent.UnleashReason.HOLDER_GONE : EntityUnleashEvent.UnleashReason.PLAYER_UNLEASH, level.getGameRules().get(GameRules.ENTITY_DROPS) && !entity.pluginRemoved);
                event.callEvent();
                if (event.isDropLeash()) {
                    entity.dropLeash();
                }
                else {
                    entity.removeLeash();
                }
            }
            final Entity leashHolder = entity.getLeashHolder();
            if (leashHolder != null && leashHolder.level() == entity.level()) {
                final double d = entity.leashDistanceTo(leashHolder);
                entity.whenLeashedTo(leashHolder);
                if (d > entity.leashSnapDistanceOrConfig()) {
                    entity.leashTooFarBehaviour();
                }
                else if (d > entity.leashElasticDistance() - leashHolder.getBbWidth() - entity.getBbWidth() && entity.checkElasticInteractions(leashHolder, leashData)) {
                    entity.onElasticLeashPull();
                }
                else {
                    entity.closeRangeLeashBehaviour(leashHolder);
                }
                entity.setYRot((float)(entity.getYRot() - leashData.angularMomentum));
                leashData.angularMomentum *= angularFriction(entity);
            }
        }
    }
    
    default void onElasticLeashPull() {
        final Entity entity = (Entity)this;
        entity.checkFallDistanceAccumulation();
    }
    
    default double leashSnapDistanceOrConfig() {
        if (this instanceof final Entity entity) {
            return entity.level().paperConfig().misc.maxLeashDistance.or(this.leashSnapDistance());
        }
        return this.leashSnapDistance();
    }
    
    default double leashSnapDistance() {
        return 12.0;
    }
    
    default double leashElasticDistance() {
        return 6.0;
    }
    
    default <E extends Entity & Leashable> float angularFriction(final E entity) {
        if (entity.onGround()) {
            return entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.91f;
        }
        return entity.isInLiquid() ? 0.8f : 0.91f;
    }
    
    default void whenLeashedTo(final Entity entity) {
        entity.notifyLeashHolder(this);
    }
    
    default void leashTooFarBehaviour() {
        boolean dropLeash = true;
        if (this instanceof final Entity entity) {
            final EntityUnleashEvent event = new EntityUnleashEvent(entity.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE, true);
            if (!event.callEvent()) {
                return;
            }
            final Entity leashHolder = this.getLeashHolder();
            final Level level = leashHolder.level();
            dropLeash = event.isDropLeash();
            level.playSound(null, leashHolder.getX(), leashHolder.getY(), leashHolder.getZ(), SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL, 1.0f, 1.0f);
        }
        if (dropLeash) {
            this.dropLeash();
        }
        else {
            this.removeLeash();
        }
    }
    
    default void closeRangeLeashBehaviour(final Entity entity) {
    }
    
    default boolean checkElasticInteractions(final Entity entity, final LeashData leashData) {
        final boolean flag = entity.supportQuadLeashAsHolder() && this.supportQuadLeash();
        final List<Wrench> list = computeElasticInteraction((Entity)this, entity, flag ? Leashable.SHARED_QUAD_ATTACHMENT_POINTS : Leashable.ENTITY_ATTACHMENT_POINT, flag ? Leashable.SHARED_QUAD_ATTACHMENT_POINTS : Leashable.LEASHER_ATTACHMENT_POINT);
        if (list.isEmpty()) {
            return false;
        }
        final Wrench wrench = Wrench.accumulate(list).scale(flag ? 0.25 : 1.0);
        leashData.angularMomentum += 10.0 * wrench.torque();
        final Vec3 vec3 = getHolderMovement(entity).subtract(((Entity)this).getKnownMovement());
        ((Entity)this).addDeltaMovement(wrench.force().multiply(Leashable.AXIS_SPECIFIC_ELASTICITY).add(vec3.scale(0.11)));
        return true;
    }
    
    default Vec3 getHolderMovement(final Entity holder) {
        if (holder instanceof final Mob mob) {
            if (mob.isNoAi()) {
                return Vec3.ZERO;
            }
        }
        return holder.getKnownMovement();
    }
    
    default <E extends Entity & Leashable> List<Wrench> computeElasticInteraction(final E entity, final Entity leashHolder, final List<Vec3> entityAttachmentPoint, final List<Vec3> leasherAttachmentPoint) {
        final double d = entity.leashElasticDistance();
        final Vec3 holderMovement = getHolderMovement(entity);
        final float f = entity.getYRot() * 0.017453292f;
        final Vec3 vec3 = new Vec3(entity.getBbWidth(), entity.getBbHeight(), entity.getBbWidth());
        final float f2 = leashHolder.getYRot() * 0.017453292f;
        final Vec3 vec4 = new Vec3(leashHolder.getBbWidth(), leashHolder.getBbHeight(), leashHolder.getBbWidth());
        final List<Wrench> list = new ArrayList<Wrench>();
        for (int i = 0; i < entityAttachmentPoint.size(); ++i) {
            final Vec3 vec5 = entityAttachmentPoint.get(i).multiply(vec3).yRot(-f);
            final Vec3 vec6 = entity.position().add(vec5);
            final Vec3 vec7 = leasherAttachmentPoint.get(i).multiply(vec4).yRot(-f2);
            final Vec3 vec8 = leashHolder.position().add(vec7);
            final Optional<Wrench> computeDampenedSpringInteraction = computeDampenedSpringInteraction(vec8, vec6, d, holderMovement, vec5);
            final List<Wrench> obj = list;
            Objects.requireNonNull((ArrayList)obj);
            computeDampenedSpringInteraction.ifPresent(obj::add);
        }
        return list;
    }
    
    default Optional<Wrench> computeDampenedSpringInteraction(final Vec3 entityAttachmentPoint, final Vec3 leasherAttachmentPoint, final double elasticDistance, final Vec3 knownMovement, final Vec3 relativeAttachmentPoint) {
        final double d = leasherAttachmentPoint.distanceTo(entityAttachmentPoint);
        if (d < elasticDistance) {
            return Optional.empty();
        }
        Vec3 vec3 = entityAttachmentPoint.subtract(leasherAttachmentPoint).normalize().scale(d - elasticDistance);
        final double d2 = Wrench.torqueFromForce(relativeAttachmentPoint, vec3);
        final boolean flag = knownMovement.dot(vec3) >= 0.0;
        if (flag) {
            vec3 = vec3.scale(0.30000001192092896);
        }
        return Optional.of(new Wrench(vec3, d2));
    }
    
    default boolean supportQuadLeash() {
        return false;
    }
    
    default Vec3[] getQuadLeashOffsets() {
        return createQuadLeashOffsets((Entity)this, 0.0, 0.5, 0.5, 0.5);
    }
    
    default Vec3[] createQuadLeashOffsets(final Entity entity, final double zOffset, final double z, final double x, final double y) {
        final float bbWidth = entity.getBbWidth();
        final double d = zOffset * bbWidth;
        final double d2 = z * bbWidth;
        final double d3 = x * bbWidth;
        final double d4 = y * entity.getBbHeight();
        return new Vec3[] { new Vec3(-d3, d4, d2 + d), new Vec3(-d3, d4, -d2 + d), new Vec3(d3, d4, -d2 + d), new Vec3(d3, d4, d2 + d) };
    }
    
    default Vec3 getLeashOffset(final float partialTick) {
        return this.getLeashOffset();
    }
    
    default Vec3 getLeashOffset() {
        final Entity entity = (Entity)this;
        return new Vec3(0.0, entity.getEyeHeight(), entity.getBbWidth() * 0.4f);
    }
    
    default void setLeashedTo(final Entity leashHolder, final boolean broadcastPacket) {
        if (this != leashHolder) {
            setLeashedTo((Entity)this, leashHolder, broadcastPacket);
        }
    }
    
    default <E extends Entity & Leashable> void setLeashedTo(final E entity, final Entity leashHolder, final boolean broadcastPacket) {
        LeashData leashData = entity.getLeashData();
        if (leashData == null) {
            leashData = new LeashData(leashHolder);
            entity.setLeashData(leashData);
        }
        else {
            final Entity entity2 = leashData.leashHolder;
            leashData.setLeashHolder(leashHolder);
            if (entity2 != null && entity2 != leashHolder) {
                entity2.notifyLeasheeRemoved(entity);
            }
        }
        if (broadcastPacket) {
            final Level level = entity.level();
            if (level instanceof final ServerLevel serverLevel) {
                serverLevel.getChunkSource().sendToTrackingPlayers(entity, new ClientboundSetEntityLinkPacket(entity, leashHolder));
            }
        }
        if (entity.isPassenger()) {
            entity.stopRiding();
        }
    }
    
    default Entity getLeashHolder() {
        return getLeashHolder((Entity)this);
    }
    
    default <E extends Entity & Leashable> Entity getLeashHolder(final E entity) {
        final LeashData leashData = entity.getLeashData();
        if (leashData == null) {
            return null;
        }
        if (leashData.delayedLeashHolderId != 0 && entity.level().isClientSide()) {
            final Entity var3 = entity.level().getEntity(leashData.delayedLeashHolderId);
            if (var3 instanceof Entity) {
                leashData.setLeashHolder(var3);
            }
        }
        return leashData.leashHolder;
    }
    
    default List<Leashable> leashableLeashedTo(final Entity entity) {
        return leashableInArea(entity, leashable -> leashable.getLeashHolder() == entity);
    }
    
    default List<Leashable> leashableInArea(final Entity entity, final Predicate<Leashable> predicate) {
        return leashableInArea(entity.level(), entity.getBoundingBox().getCenter(), predicate);
    }
    
    default List<Leashable> leashableInArea(final Level level, final Vec3 pos, final Predicate<Leashable> predicate) {
        final double d = 32.0;
        final AABB aabb = AABB.ofSize(pos, 32.0, 32.0, 32.0);
        final Stream<Object> stream = level.getEntitiesOfClass(Entity.class, aabb, entity -> {
            final boolean b;
            if (entity instanceof final Leashable leashable) {
                if (predicate.test(leashable)) {
                    return b;
                }
            }
            return b;
        }).stream();
        final Class<Leashable> obj = Leashable.class;
        Objects.requireNonNull(obj);
        return stream.map((Function<? super Object, ?>)obj::cast).toList();
    }
    
    public static final class LeashData
    {
        public static final Codec<LeashData> CODEC;
        int delayedLeashHolderId;
        public Entity leashHolder;
        public Either<UUID, BlockPos> delayedLeashInfo;
        public double angularMomentum;
        
        private LeashData(final Either<UUID, BlockPos> delayedLeashInfo) {
            this.delayedLeashInfo = delayedLeashInfo;
        }
        
        LeashData(final Entity leashHolder) {
            this.leashHolder = leashHolder;
        }
        
        LeashData(final int delayedLeashHolderId) {
            this.delayedLeashHolderId = delayedLeashHolderId;
        }
        
        public void setLeashHolder(final Entity leashHolder) {
            this.leashHolder = leashHolder;
            this.delayedLeashInfo = null;
            this.delayedLeashHolderId = 0;
        }
        
        static {
            CODEC = Codec.xor(UUIDUtil.CODEC.fieldOf("UUID").codec(), BlockPos.CODEC).xmap((Function<? super Either<UUID, BlockPos>, ? extends LeashData>)LeashData::new, leashData -> {
                final Entity patt0$temp = leashData.leashHolder;
                if (patt0$temp instanceof final LeashFenceKnotEntity leashFenceKnotEntity) {
                    return Either.right(leashFenceKnotEntity.getPos());
                }
                else {
                    return (Either<Object, BlockPos>)((leashData.leashHolder != null) ? Either.left(leashData.leashHolder.getUUID()) : Objects.requireNonNull(leashData.delayedLeashInfo, "Invalid LeashData had no attachment"));
                }
            });
        }
    }
    
    record Wrench(Vec3 force, double torque) {
        static Wrench ZERO;
        
        static double torqueFromForce(final Vec3 attachmentPoint, final Vec3 force) {
            return attachmentPoint.z * force.x - attachmentPoint.x * force.z;
        }
        
        static Wrench accumulate(final List<Wrench> wrenches) {
            if (wrenches.isEmpty()) {
                return Wrench.ZERO;
            }
            double d = 0.0;
            double d2 = 0.0;
            double d3 = 0.0;
            double d4 = 0.0;
            for (final Wrench wrench : wrenches) {
                final Vec3 vec3 = wrench.force;
                d += vec3.x;
                d2 += vec3.y;
                d3 += vec3.z;
                d4 += wrench.torque;
            }
            return new Wrench(new Vec3(d, d2, d3), d4);
        }
        
        public Wrench scale(final double scale) {
            return new Wrench(this.force.scale(scale), this.torque * scale);
        }
        
        static {
            Wrench.ZERO = new Wrench(Vec3.ZERO, 0.0);
        }
    }
}
