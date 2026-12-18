/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.entity.HumanEntity;
import org.jspecify.annotations.Nullable;

public interface EntityGetter
extends ChunkSystemEntityGetter {
    public List<Entity> getEntities(@Nullable Entity var1, AABB var2, Predicate<? super Entity> var3);

    public <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> var1, AABB var2, Predicate<? super T> var3);

    default public <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB area, Predicate<? super T> filter) {
        return this.getEntities(EntityTypeTest.forClass(entityClass), area, filter);
    }

    public List<? extends Player> players();

    default public List<Entity> getEntities(@Nullable Entity entity, AABB area) {
        return this.getEntities(entity, area, EntitySelector.NO_SPECTATORS);
    }

    @Override
    default public List<Entity> moonrise$getHardCollidingEntities(Entity entity, AABB box, Predicate<? super Entity> predicate) {
        return this.getEntities(entity, box, predicate);
    }

    default public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxel) {
        if (voxel.isEmpty()) {
            return true;
        }
        AABB singleAABB = voxel.moonrise$getSingleAABBRepresentation();
        List<Entity> entities = this.getEntities(entity, singleAABB == null ? voxel.bounds() : singleAABB.inflate(-1.0E-7, -1.0E-7, -1.0E-7));
        int len = entities.size();
        for (int i = 0; i < len; ++i) {
            AABB entityBB;
            Entity otherEntity = entities.get(i);
            if (otherEntity.isRemoved() || !otherEntity.blocksBuilding || entity != null && otherEntity.isPassengerOfSameVehicle(entity) || singleAABB == null && (CollisionUtil.isEmpty(entityBB = otherEntity.getBoundingBox()) || !CollisionUtil.voxelShapeIntersectNoEmpty(voxel, entityBB))) continue;
            return false;
        }
        return true;
    }

    default public <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB area) {
        return this.getEntitiesOfClass(entityClass, area, EntitySelector.NO_SPECTATORS);
    }

    default public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB collisionBox) {
        if (CollisionUtil.isEmpty(collisionBox)) {
            return new ArrayList<VoxelShape>();
        }
        collisionBox = collisionBox.inflate(-1.0E-7, -1.0E-7, -1.0E-7);
        List<Entity> entities = entity != null && entity.moonrise$isHardColliding() ? this.getEntities(entity, collisionBox, null) : this.moonrise$getHardCollidingEntities(entity, collisionBox, null);
        ArrayList<VoxelShape> ret = new ArrayList<VoxelShape>(Math.min(25, entities.size()));
        int len = entities.size();
        for (int i = 0; i < len; ++i) {
            Entity otherEntity = entities.get(i);
            if (otherEntity.isSpectator() || (entity != null || !otherEntity.canBeCollidedWith(entity)) && (entity == null || !entity.canCollideWith(otherEntity))) continue;
            ret.add(Shapes.create(otherEntity.getBoundingBox()));
        }
        return ret;
    }

    default public @Nullable Player findNearbyPlayer(Entity entity, double maxDistance, @Nullable Predicate<Entity> predicate) {
        return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), maxDistance, predicate);
    }

    default public @Nullable Player getNearestPlayer(double x, double y, double z, double distance, @Nullable Predicate<Entity> predicate) {
        distance = distance < 0.0 ? Double.MAX_VALUE : distance * distance;
        Player player = null;
        List<? extends Player> players = this.players();
        if (predicate == null) {
            int len = players.size();
            for (int i = 0; i < len; ++i) {
                Player player1 = players.get(i);
                double d1 = player1.distanceToSqr(x, y, z);
                if (!(d1 < distance)) continue;
                distance = d1;
                player = player1;
            }
        } else {
            int len = players.size();
            for (int i = 0; i < len; ++i) {
                Player player1 = players.get(i);
                double d1 = player1.distanceToSqr(x, y, z);
                if (!(d1 < distance) || !predicate.test(player1)) continue;
                distance = d1;
                player = player1;
            }
        }
        return player;
    }

    default public List<HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, boolean notSpectator) {
        return this.findNearbyBukkitPlayers(x, y, z, radius, notSpectator ? EntitySelector.NO_SPECTATORS : EntitySelector.NO_CREATIVE_OR_SPECTATOR);
    }

    default public List<HumanEntity> findNearbyBukkitPlayers(double x, double y, double z, double radius, @Nullable Predicate<Entity> predicate) {
        ImmutableList.Builder builder = ImmutableList.builder();
        for (Player player : this.players()) {
            if (!(radius < 0.0) && !(player.distanceToSqr(x, y, z) < radius * radius) || predicate != null && !predicate.test(player)) continue;
            builder.add(player.getBukkitEntity());
        }
        return builder.build();
    }

    default public @Nullable Player getNearestPlayer(Entity entity, double distance) {
        return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), distance, false);
    }

    default public @Nullable Player getNearestPlayer(double x, double y, double z, double distance, boolean creativePlayers) {
        return this.getNearestPlayer(x, y, z, distance, creativePlayers ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS);
    }

    default public boolean hasNearbyAlivePlayerThatAffectsSpawning(double x, double y, double z, double range) {
        for (Player player : this.players()) {
            if (!player.affectsSpawning || player.isSpectator() || !player.isAlive() || !(range < 0.0) && !(player.distanceToSqr(x, y, z) < range * range)) continue;
            return true;
        }
        return false;
    }

    default public boolean hasNearbyAlivePlayer(double x, double y, double z, double distance) {
        for (Player player : this.players()) {
            if (player.isSpectator() || !player.isAlive() || !(distance < 0.0) && !(player.distanceToSqr(x, y, z) < distance * distance)) continue;
            return true;
        }
        return false;
    }

    default public @Nullable Player getPlayerByUUID(UUID uniqueId) {
        for (int i = 0; i < this.players().size(); ++i) {
            Player player = this.players().get(i);
            if (!uniqueId.equals(player.getUUID())) continue;
            return player;
        }
        return null;
    }

    default public @Nullable Player getGlobalPlayerByUUID(UUID uuid) {
        return this.getPlayerByUUID(uuid);
    }
}

