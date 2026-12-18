/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity.trialspawner;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public interface PlayerDetector {
    public static final PlayerDetector NO_CREATIVE_PLAYERS = (world, selector, center, radius, spawner) -> {
        ArrayList<UUID> playerUUIDs = new ArrayList<UUID>();
        List<? extends Player> players = selector.getPlayers(world, player -> !player.isCreative() && !player.isSpectator() && player.blockPosition().closerThan(center, radius) && (!spawner || PlayerDetector.inLineOfSight(world, center.getCenter(), player.getEyePosition())));
        int len = players.size();
        for (int itr = 0; itr < len; ++itr) {
            playerUUIDs.add(players.get(itr).getUUID());
        }
        return playerUUIDs;
    };
    public static final PlayerDetector INCLUDING_CREATIVE_PLAYERS = (world, selector, center, radius, spawner) -> {
        ArrayList<UUID> playerUUIDs = new ArrayList<UUID>();
        List<? extends Player> players = selector.getPlayers(world, player -> player.blockPosition().closerThan(center, radius) && !player.isSpectator() && (!spawner || PlayerDetector.inLineOfSight(world, center.getCenter(), player.getEyePosition())));
        int len = players.size();
        for (int itr = 0; itr < len; ++itr) {
            playerUUIDs.add(players.get(itr).getUUID());
        }
        return playerUUIDs;
    };
    public static final PlayerDetector SHEEP = (level, entitySelector, pos, maxDistance, requireLineOfSight) -> {
        AABB aabb = new AABB(pos).inflate(maxDistance);
        ArrayList<UUID> sheepUUIDs = new ArrayList<UUID>();
        List<Sheep> sheepEntities = entitySelector.getEntities(level, EntityType.SHEEP, aabb, LivingEntity::isAlive);
        int len = sheepEntities.size();
        for (int itr = 0; itr < len; ++itr) {
            Entity entity = sheepEntities.get(itr);
            if (requireLineOfSight && !PlayerDetector.inLineOfSight(level, pos.getCenter(), entity.getEyePosition())) continue;
            sheepUUIDs.add(entity.getUUID());
        }
        return sheepUUIDs;
    };

    public List<UUID> detect(ServerLevel var1, EntitySelector var2, BlockPos var3, double var4, boolean var6);

    private static boolean inLineOfSight(Level level, Vec3 pos, Vec3 targetPos) {
        BlockHitResult blockHitResult = level.clip(new ClipContext(targetPos, pos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return blockHitResult.getType() == HitResult.Type.MISS || blockHitResult.getBlockPos().equals(BlockPos.containing(pos));
    }

    public static interface EntitySelector {
        public static final EntitySelector SELECT_FROM_LEVEL = new EntitySelector(){
            private static transient /* synthetic */ String YCtnAUXMyj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            public List<ServerPlayer> getPlayers(ServerLevel level, Predicate<? super Player> predicate) {
                return level.getPlayers(predicate);
            }

            @Override
            public <T extends Entity> List<T> getEntities(ServerLevel level, EntityTypeTest<Entity, T> typeTest, AABB boundingBox, Predicate<? super T> predicate) {
                return level.getEntities(typeTest, boundingBox, predicate);
            }
        };

        public List<? extends Player> getPlayers(ServerLevel var1, Predicate<? super Player> var2);

        public <T extends Entity> List<T> getEntities(ServerLevel var1, EntityTypeTest<Entity, T> var2, AABB var3, Predicate<? super T> var4);

        public static EntitySelector onlySelectPlayer(Player player) {
            return EntitySelector.onlySelectPlayers(List.of(player));
        }

        public static EntitySelector onlySelectPlayers(final List<Player> players) {
            return new EntitySelector(){
                private static transient /* synthetic */ String NZelWfvGau = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                public List<Player> getPlayers(ServerLevel level, Predicate<? super Player> predicate) {
                    ArrayList<Player> selectedPlayers = new ArrayList<Player>();
                    int len = players.size();
                    for (int itr = 0; itr < len; ++itr) {
                        Player player = (Player)players.get(itr);
                        if (!predicate.test(player)) continue;
                        selectedPlayers.add(player);
                    }
                    return selectedPlayers;
                }

                @Override
                public <T extends Entity> List<T> getEntities(ServerLevel level, EntityTypeTest<Entity, T> typeTest, AABB boundingBox, Predicate<? super T> predicate) {
                    ArrayList<Entity> selectedEntities = new ArrayList<Entity>();
                    int len = players.size();
                    for (int itr = 0; itr < len; ++itr) {
                        Player player = (Player)players.get(itr);
                        Entity entity = (Entity)typeTest.tryCast(player);
                        if (entity == null || !predicate.test(entity)) continue;
                        selectedEntities.add(entity);
                    }
                    return selectedEntities;
                }
            };
        }
    }
}

