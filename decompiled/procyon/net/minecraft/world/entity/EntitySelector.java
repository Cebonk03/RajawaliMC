// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.Container;
import net.minecraft.util.Mth;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerPlayer;
import io.papermc.paper.configuration.GlobalConfiguration;
import com.google.common.base.Predicates;
import net.minecraft.world.scores.Team;
import net.minecraft.world.entity.player.Player;
import java.util.function.Predicate;

public final class EntitySelector
{
    public static final Predicate<Entity> ENTITY_STILL_ALIVE;
    public static final Predicate<Entity> LIVING_ENTITY_STILL_ALIVE;
    public static final Predicate<Entity> ENTITY_NOT_BEING_RIDDEN;
    public static final Predicate<Entity> CONTAINER_ENTITY_SELECTOR;
    public static final Predicate<Entity> NO_CREATIVE_OR_SPECTATOR;
    public static final Predicate<Entity> NO_SPECTATORS;
    public static final Predicate<Entity> CAN_BE_COLLIDED_WITH;
    public static final Predicate<Entity> CAN_BE_PICKED;
    public static Predicate<Player> IS_INSOMNIAC;
    public static final Predicate<Entity> PLAYER_AFFECTS_SPAWNING;
    
    private EntitySelector() {
    }
    
    public static Predicate<Entity> withinDistance(final double x, final double y, final double z, final double range) {
        final double d = range * range;
        return entity -> entity.distanceToSqr(x, y, z) <= d;
    }
    
    public static Predicate<Entity> pushableBy(final Entity entity) {
        final Team team = entity.getTeam();
        final Team.CollisionRule collisionRule = (team == null) ? Team.CollisionRule.ALWAYS : team.getCollisionRule();
        return (Predicate<Entity>)((collisionRule == Team.CollisionRule.NEVER) ? Predicates.alwaysFalse() : (entity1 -> {
            final Entity pushedEntity = entity1;
            if (pushedEntity.isSpectator() || !pushedEntity.isPushable() || !pushedEntity.canCollideWithBukkit(entity) || !entity.canCollideWithBukkit(pushedEntity)) {
                return false;
            }
            else {
                Label_0070_1: {
                    if (entity.level().isClientSide()) {
                        if (entity1 instanceof final Player player) {
                            if (player.isLocalPlayer()) {
                                break Label_0070_1;
                            }
                        }
                        return false;
                    }
                }
                final Team team2 = entity1.getTeam();
                final Team.CollisionRule collisionRule2 = (team2 == null) ? Team.CollisionRule.ALWAYS : team2.getCollisionRule();
                if (collisionRule2 == Team.CollisionRule.NEVER || (pushedEntity instanceof Player && !GlobalConfiguration.get().collisions.enablePlayerCollisions)) {
                    return false;
                }
                else {
                    final boolean flag = team != null && team.isAlliedTo(team2);
                    return ((collisionRule != Team.CollisionRule.PUSH_OWN_TEAM && collisionRule2 != Team.CollisionRule.PUSH_OWN_TEAM) || !flag) && ((collisionRule != Team.CollisionRule.PUSH_OTHER_TEAMS && collisionRule2 != Team.CollisionRule.PUSH_OTHER_TEAMS) || flag);
                }
            }
        }));
    }
    
    public static Predicate<Entity> notRiding(final Entity entity) {
        return vehicle -> {
            while (vehicle.isPassenger()) {
                vehicle = vehicle.getVehicle();
                if (vehicle == entity) {
                    return false;
                }
            }
            return true;
        };
    }
    
    static {
        ENTITY_STILL_ALIVE = Entity::isAlive;
        LIVING_ENTITY_STILL_ALIVE = (entity -> entity.isAlive() && entity instanceof LivingEntity);
        ENTITY_NOT_BEING_RIDDEN = (entity -> entity.isAlive() && !entity.isVehicle() && !entity.isPassenger());
        CONTAINER_ENTITY_SELECTOR = (entity -> entity instanceof Container && entity.isAlive());
        NO_CREATIVE_OR_SPECTATOR = (entity -> {
            final boolean b;
            if (entity instanceof final Player player) {
                if (entity.isSpectator() || player.isCreative()) {
                    return !b;
                }
            }
            return !b;
        });
        NO_SPECTATORS = (entity -> !entity.isSpectator());
        CAN_BE_COLLIDED_WITH = EntitySelector.NO_SPECTATORS.and(entity -> entity.canBeCollidedWith(null));
        CAN_BE_PICKED = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
        EntitySelector.IS_INSOMNIAC = (player -> {
            final int playerInsomniaTicks = player.level().paperConfig().entities.behavior.playerInsomniaStartTicks;
            if (playerInsomniaTicks <= 0) {
                return false;
            }
            else {
                final ServerPlayer serverPlayer = (ServerPlayer)player;
                return Mth.clamp(serverPlayer.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= playerInsomniaTicks;
            }
        });
        PLAYER_AFFECTS_SPAWNING = (entity -> {
            final boolean b2;
            if (!entity.isSpectator() && entity.isAlive() && entity instanceof Player) {
                final Player player2 = (Player)entity;
                if (player2.affectsSpawning) {
                    return b2;
                }
            }
            return b2;
        });
    }
}
