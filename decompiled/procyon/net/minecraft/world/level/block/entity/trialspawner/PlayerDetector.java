// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.trialspawner;

import net.minecraft.server.level.ServerPlayer;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import java.util.ArrayList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Position;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import java.util.UUID;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public interface PlayerDetector
{
    public static final PlayerDetector NO_CREATIVE_PLAYERS = (world, selector, center, radius, spawner) -> {
        final ArrayList<UUID> playerUUIDs = new ArrayList<UUID>();
        final List<? extends Player> players = selector.getPlayers(world, player -> !player.isCreative() && !player.isSpectator() && player.blockPosition().closerThan(center, radius) && (!spawner || inLineOfSight(world, center.getCenter(), player.getEyePosition())));
        for (int itr = 0, len = players.size(); itr < len; ++itr) {
            playerUUIDs.add(((Player)players.get(itr)).getUUID());
        }
        return playerUUIDs;
    };
    public static final PlayerDetector INCLUDING_CREATIVE_PLAYERS = (world, selector, center, radius, spawner) -> {
        final ArrayList<UUID> playerUUIDs2 = new ArrayList<UUID>();
        final List<? extends Player> players2 = selector.getPlayers(world, player -> player.blockPosition().closerThan(center, radius) && !player.isSpectator() && (!spawner || inLineOfSight(world, center.getCenter(), player.getEyePosition())));
        for (int itr2 = 0, len2 = players2.size(); itr2 < len2; ++itr2) {
            playerUUIDs2.add(((Player)players2.get(itr2)).getUUID());
        }
        return playerUUIDs2;
    };
    public static final PlayerDetector SHEEP = (level, entitySelector, pos, maxDistance, requireLineOfSight) -> {
        final AABB aabb = new AABB(pos).inflate(maxDistance);
        final ArrayList<UUID> sheepUUIDs = new ArrayList<UUID>();
        final List<? extends Entity> sheepEntities = entitySelector.getEntities(level, (EntityTypeTest<Entity, ? extends Entity>)EntityType.SHEEP, aabb, LivingEntity::isAlive);
        for (int itr3 = 0, len3 = sheepEntities.size(); itr3 < len3; ++itr3) {
            final Entity entity = sheepEntities.get(itr3);
            if (!requireLineOfSight || inLineOfSight(level, pos.getCenter(), entity.getEyePosition())) {
                sheepUUIDs.add(entity.getUUID());
            }
        }
        return sheepUUIDs;
    };
    
    List<UUID> detect(final ServerLevel p0, final EntitySelector p1, final BlockPos p2, final double p3, final boolean p4);
    
    default boolean inLineOfSight(final Level level, final Vec3 pos, final Vec3 targetPos) {
        final BlockHitResult blockHitResult = level.clip(new ClipContext(targetPos, pos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return blockHitResult.getType() == HitResult.Type.MISS || blockHitResult.getBlockPos().equals(BlockPos.containing(pos));
    }
    
    public interface EntitySelector
    {
        public static final EntitySelector SELECT_FROM_LEVEL = new EntitySelector() {
            @Override
            public List<ServerPlayer> getPlayers(final ServerLevel level, final Predicate<? super Player> predicate) {
                return level.getPlayers(predicate);
            }
            
            @Override
            public <T extends Entity> List<T> getEntities(final ServerLevel level, final EntityTypeTest<Entity, T> typeTest, final AABB boundingBox, final Predicate<? super T> predicate) {
                return level.getEntities(typeTest, boundingBox, predicate);
            }
        };
        
        List<? extends Player> getPlayers(final ServerLevel p0, final Predicate<? super Player> p1);
        
         <T extends Entity> List<T> getEntities(final ServerLevel p0, final EntityTypeTest<Entity, T> p1, final AABB p2, final Predicate<? super T> p3);
        
        default EntitySelector onlySelectPlayer(final Player player) {
            return onlySelectPlayers(List.of(player));
        }
        
        default EntitySelector onlySelectPlayers(final List<Player> players) {
            return new EntitySelector() {
                @Override
                public List<Player> getPlayers(final ServerLevel level, final Predicate<? super Player> predicate) {
                    final List<Player> selectedPlayers = new ArrayList<Player>();
                    for (int itr = 0, len = players.size(); itr < len; ++itr) {
                        final Player player = players.get(itr);
                        if (predicate.test(player)) {
                            selectedPlayers.add(player);
                        }
                    }
                    return selectedPlayers;
                }
                
                @Override
                public <T extends Entity> List<T> getEntities(final ServerLevel level, final EntityTypeTest<Entity, T> typeTest, final AABB boundingBox, final Predicate<? super T> predicate) {
                    final List<T> selectedEntities = new ArrayList<T>();
                    for (int itr = 0, len = players.size(); itr < len; ++itr) {
                        final Player player = players.get(itr);
                        final T entity = typeTest.tryCast(player);
                        if (entity != null && predicate.test(entity)) {
                            selectedEntities.add(entity);
                        }
                    }
                    return selectedEntities;
                }
            };
        }
    }
}
