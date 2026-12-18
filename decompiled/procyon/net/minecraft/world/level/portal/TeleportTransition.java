// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.portal;

import net.minecraft.world.level.storage.LevelData;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.world.entity.Relative;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

record TeleportTransition(ServerLevel newLevel, Vec3 position, Vec3 deltaMovement, float yRot, float xRot, boolean missingRespawnBlock, boolean asPassenger, Set<Relative> relatives, PostTeleportTransition postTeleportTransition, PlayerTeleportEvent.TeleportCause cause) {
    public static final PostTeleportTransition DO_NOTHING;
    public static final PostTeleportTransition PLAY_PORTAL_SOUND;
    public static final PostTeleportTransition PLACE_PORTAL_TICKET;
    
    public TeleportTransition(final ServerLevel newLevel, final Vec3 position, final Vec3 deltaMovement, final float yRot, final float xRot, final boolean missingRespawnBlock, final boolean asPassenger, final Set<Relative> relatives, final PostTeleportTransition postTeleportTransition) {
        this(newLevel, position, deltaMovement, yRot, xRot, missingRespawnBlock, asPassenger, relatives, postTeleportTransition, PlayerTeleportEvent.TeleportCause.UNKNOWN);
    }
    
    public TeleportTransition(final ServerLevel newLevel, final Vec3 position, final Vec3 deltaMovement, final float yRot, final float xRot, final PostTeleportTransition postTeleportTransition) {
        this(newLevel, position, deltaMovement, yRot, xRot, Set.of(), postTeleportTransition);
    }
    
    public TeleportTransition(final ServerLevel newLevel, final Vec3 position, final Vec3 deltaMovement, final float yRot, final float xRot, final Set<Relative> relatives, final PostTeleportTransition postTeleportTransition) {
        this(newLevel, position, deltaMovement, yRot, xRot, relatives, postTeleportTransition, PlayerTeleportEvent.TeleportCause.UNKNOWN);
    }
    
    public TeleportTransition(final ServerLevel newLevel, final Vec3 position, final Vec3 deltaMovement, final float yRot, final float xRot, final Set<Relative> relatives, final PostTeleportTransition postTeleportTransition, final PlayerTeleportEvent.TeleportCause cause) {
        this(newLevel, position, deltaMovement, yRot, xRot, false, false, relatives, postTeleportTransition, cause);
    }
    
    private static void playPortalSound(final Entity entity) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundLevelEventPacket(1032, BlockPos.ZERO, 0, false));
        }
    }
    
    private static void placePortalTicket(final Entity entity) {
        entity.placePortalTicket(BlockPos.containing(entity.position()));
    }
    
    public static TeleportTransition createDefault(final ServerPlayer player, final PostTeleportTransition postTeleportTransition) {
        final ServerLevel serverLevel = player.level().getServer().findRespawnDimension();
        final LevelData.RespawnData respawnData = serverLevel.getRespawnData();
        return new TeleportTransition(serverLevel, findAdjustedSharedSpawnPos(serverLevel, player), Vec3.ZERO, respawnData.yaw(), respawnData.pitch(), false, false, Set.of(), postTeleportTransition);
    }
    
    public static TeleportTransition missingRespawnBlock(final ServerPlayer player, final PostTeleportTransition postTeleportTransition) {
        final ServerLevel serverLevel = player.level().getServer().findRespawnDimension();
        final LevelData.RespawnData respawnData = serverLevel.getRespawnData();
        return new TeleportTransition(serverLevel, findAdjustedSharedSpawnPos(serverLevel, player), Vec3.ZERO, respawnData.yaw(), respawnData.pitch(), true, false, Set.of(), postTeleportTransition);
    }
    
    private static Vec3 findAdjustedSharedSpawnPos(final ServerLevel level, final Entity entity) {
        return entity.adjustSpawnLocation(level, level.getRespawnData().pos()).getBottomCenter();
    }
    
    public TeleportTransition withRotation(final float yRot, final float xRot) {
        return new TeleportTransition(this.newLevel(), this.position(), this.deltaMovement(), yRot, xRot, this.missingRespawnBlock(), this.asPassenger(), this.relatives(), this.postTeleportTransition(), this.cause());
    }
    
    public TeleportTransition withPosition(final Vec3 position) {
        return new TeleportTransition(this.newLevel(), position, this.deltaMovement(), this.yRot(), this.xRot(), this.missingRespawnBlock(), this.asPassenger(), this.relatives(), this.postTeleportTransition(), this.cause());
    }
    
    public TeleportTransition transitionAsPassenger() {
        return new TeleportTransition(this.newLevel(), this.position(), this.deltaMovement(), this.yRot(), this.xRot(), this.missingRespawnBlock(), true, this.relatives(), this.postTeleportTransition(), this.cause());
    }
    
    static {
        DO_NOTHING = (entity -> {});
        PLAY_PORTAL_SOUND = TeleportTransition::playPortalSound;
        PLACE_PORTAL_TICKET = TeleportTransition::placePortalTicket;
    }
    
    @FunctionalInterface
    public interface PostTeleportTransition
    {
        void onTransition(final Entity p0);
        
        default PostTeleportTransition then(final PostTeleportTransition postTeleportTransition) {
            return entity -> {
                this.onTransition(entity);
                postTeleportTransition.onTransition(entity);
            };
        }
    }
}
