// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.UUID;
import java.util.Iterator;
import com.google.common.collect.ImmutableList;
import org.bukkit.entity.HumanEntity;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.ArrayList;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import ca.spottedleaf.moonrise.patches.chunk_system.world.ChunkSystemEntityGetter;

public interface EntityGetter extends ChunkSystemEntityGetter
{
    List<Entity> getEntities(final Entity p0, final AABB p1, final Predicate<? super Entity> p2);
    
     <T extends Entity> List<T> getEntities(final EntityTypeTest<Entity, T> p0, final AABB p1, final Predicate<? super T> p2);
    
    default <T extends Entity> List<T> getEntitiesOfClass(final Class<T> entityClass, final AABB area, final Predicate<? super T> filter) {
        return this.getEntities((EntityTypeTest<Entity, T>)EntityTypeTest.forClass((Class<T>)entityClass), area, filter);
    }
    
    List<? extends Player> players();
    
    default List<Entity> getEntities(final Entity entity, final AABB area) {
        return this.getEntities(entity, area, EntitySelector.NO_SPECTATORS);
    }
    
    default List<Entity> moonrise$getHardCollidingEntities(final Entity entity, final AABB box, final Predicate<? super Entity> predicate) {
        return this.getEntities(entity, box, predicate);
    }
    
    default boolean isUnobstructed(final Entity entity, final VoxelShape voxel) {
        if (voxel.isEmpty()) {
            return true;
        }
        final AABB singleAABB = voxel.moonrise$getSingleAABBRepresentation();
        final List<Entity> entities = this.getEntities(entity, (singleAABB == null) ? voxel.bounds() : singleAABB.inflate(-1.0E-7, -1.0E-7, -1.0E-7));
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final Entity otherEntity = entities.get(i);
            if (!otherEntity.isRemoved() && otherEntity.blocksBuilding) {
                if (entity == null || !otherEntity.isPassengerOfSameVehicle(entity)) {
                    if (singleAABB == null) {
                        final AABB entityBB = otherEntity.getBoundingBox();
                        if (CollisionUtil.isEmpty(entityBB)) {
                            continue;
                        }
                        if (!CollisionUtil.voxelShapeIntersectNoEmpty(voxel, entityBB)) {
                            continue;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }
    
    default <T extends Entity> List<T> getEntitiesOfClass(final Class<T> entityClass, final AABB area) {
        return this.getEntitiesOfClass(entityClass, area, EntitySelector.NO_SPECTATORS);
    }
    
    default List<VoxelShape> getEntityCollisions(final Entity entity, AABB collisionBox) {
        if (CollisionUtil.isEmpty(collisionBox)) {
            return new ArrayList<VoxelShape>();
        }
        collisionBox = collisionBox.inflate(-1.0E-7, -1.0E-7, -1.0E-7);
        List<Entity> entities;
        if (entity != null && entity.moonrise$isHardColliding()) {
            entities = this.getEntities(entity, collisionBox, null);
        }
        else {
            entities = this.moonrise$getHardCollidingEntities(entity, collisionBox, null);
        }
        final List<VoxelShape> ret = new ArrayList<VoxelShape>(Math.min(25, entities.size()));
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final Entity otherEntity = entities.get(i);
            if (!otherEntity.isSpectator()) {
                if ((entity == null && otherEntity.canBeCollidedWith(entity)) || (entity != null && entity.canCollideWith(otherEntity))) {
                    ret.add(Shapes.create(otherEntity.getBoundingBox()));
                }
            }
        }
        return ret;
    }
    
    default Player findNearbyPlayer(final Entity entity, final double maxDistance, final Predicate<Entity> predicate) {
        return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), maxDistance, predicate);
    }
    
    default Player getNearestPlayer(final double x, final double y, final double z, double distance, final Predicate<Entity> predicate) {
        distance = ((distance < 0.0) ? Double.MAX_VALUE : (distance * distance));
        Player player = null;
        final List<? extends Player> players = this.players();
        if (predicate == null) {
            for (int i = 0, len = players.size(); i < len; ++i) {
                final Player player2 = (Player)players.get(i);
                final double d1 = player2.distanceToSqr(x, y, z);
                if (d1 < distance) {
                    distance = d1;
                    player = player2;
                }
            }
        }
        else {
            for (int i = 0, len = players.size(); i < len; ++i) {
                final Player player2 = (Player)players.get(i);
                final double d1 = player2.distanceToSqr(x, y, z);
                if (d1 < distance && predicate.test(player2)) {
                    distance = d1;
                    player = player2;
                }
            }
        }
        return player;
    }
    
    default List<HumanEntity> findNearbyBukkitPlayers(final double x, final double y, final double z, final double radius, final boolean notSpectator) {
        return this.findNearbyBukkitPlayers(x, y, z, radius, notSpectator ? EntitySelector.NO_SPECTATORS : EntitySelector.NO_CREATIVE_OR_SPECTATOR);
    }
    
    default List<HumanEntity> findNearbyBukkitPlayers(final double x, final double y, final double z, final double radius, final Predicate<Entity> predicate) {
        final ImmutableList.Builder<HumanEntity> builder = ImmutableList.builder();
        for (final Player human : this.players()) {
            if ((radius < 0.0 || human.distanceToSqr(x, y, z) < radius * radius) && (predicate == null || predicate.test(human))) {
                builder.add(human.getBukkitEntity());
            }
        }
        return builder.build();
    }
    
    default Player getNearestPlayer(final Entity entity, final double distance) {
        return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), distance, false);
    }
    
    default Player getNearestPlayer(final double x, final double y, final double z, final double distance, final boolean creativePlayers) {
        return this.getNearestPlayer(x, y, z, distance, creativePlayers ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS);
    }
    
    default boolean hasNearbyAlivePlayerThatAffectsSpawning(final double x, final double y, final double z, final double range) {
        for (final Player player : this.players()) {
            if (player.affectsSpawning && !player.isSpectator() && player.isAlive() && (range < 0.0 || player.distanceToSqr(x, y, z) < range * range)) {
                return true;
            }
        }
        return false;
    }
    
    default boolean hasNearbyAlivePlayer(final double x, final double y, final double z, final double distance) {
        for (final Player player : this.players()) {
            if (!player.isSpectator() && player.isAlive() && (distance < 0.0 || player.distanceToSqr(x, y, z) < distance * distance)) {
                return true;
            }
        }
        return false;
    }
    
    default Player getPlayerByUUID(final UUID uniqueId) {
        for (int i = 0; i < this.players().size(); ++i) {
            final Player player = (Player)this.players().get(i);
            if (uniqueId.equals(player.getUUID())) {
                return player;
            }
        }
        return null;
    }
    
    default Player getGlobalPlayerByUUID(final UUID uuid) {
        return this.getPlayerByUUID(uuid);
    }
}
