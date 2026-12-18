// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import org.bukkit.Location;
import org.bukkit.craftbukkit.event.PortalEventResult;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.LevelData;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.CraftWorld;
import java.util.Collection;
import org.bukkit.event.player.PlayerRespawnEvent;
import net.minecraft.world.entity.Relative;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import net.minecraft.core.Position;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.PortalType;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class EndPortalBlock extends BaseEntityBlock implements Portal
{
    public static final MapCodec<EndPortalBlock> CODEC;
    private static final VoxelShape SHAPE;
    
    public MapCodec<EndPortalBlock> codec() {
        return EndPortalBlock.CODEC;
    }
    
    protected EndPortalBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new TheEndPortalBlockEntity(pos, state);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return EndPortalBlock.SHAPE;
    }
    
    @Override
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return state.getShape(level, pos);
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (entity.canUsePortal(false)) {
            final EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), CraftLocation.toBukkit(pos, level), PortalType.ENDER);
            level.getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            if (!level.isClientSide() && level.dimension() == Level.END && entity instanceof ServerPlayer) {
                final ServerPlayer serverPlayer = (ServerPlayer)entity;
                if (!serverPlayer.seenCredits) {
                    if (level.paperConfig().misc.disableEndCredits) {
                        serverPlayer.seenCredits = true;
                        return;
                    }
                    serverPlayer.showEndCredits();
                    return;
                }
            }
            entity.setAsInsidePortal(this, pos);
        }
    }
    
    @Override
    public TeleportTransition getPortalDestination(final ServerLevel level, final Entity entity, final BlockPos pos) {
        final LevelData.RespawnData respawnData = level.getRespawnData();
        final ResourceKey<Level> resourceKey = level.dimension();
        final boolean flag = level.getTypeKey() == LevelStem.END;
        final ResourceKey<Level> resourceKey2 = flag ? respawnData.dimension() : Level.END;
        final BlockPos blockPos = flag ? respawnData.pos() : ServerLevel.END_SPAWN_POINT;
        ServerLevel level2 = level.getServer().getLevel(resourceKey2);
        level2 = CraftEventFactory.callEndPortalTargetWorldEvent(level, level2, entity);
        if (level2 == null) {
            return null;
        }
        Vec3 bottomCenter = blockPos.getBottomCenter();
        float f;
        float f2;
        Set<Relative> set;
        if (!flag) {
            EndPlatformFeature.createEndPlatform(level2, BlockPos.containing(bottomCenter).below(), true, entity);
            f = Direction.WEST.toYRot();
            f2 = 0.0f;
            set = Relative.union(Relative.DELTA, Set.of(Relative.X_ROT));
            if (entity instanceof ServerPlayer) {
                bottomCenter = bottomCenter.subtract(0.0, 1.0, 0.0);
            }
        }
        else {
            f = respawnData.yaw();
            f2 = respawnData.pitch();
            set = Relative.union(Relative.DELTA, Relative.ROTATION);
            if (entity instanceof final ServerPlayer serverPlayer) {
                return serverPlayer.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING, PlayerRespawnEvent.RespawnReason.END_PORTAL);
            }
            bottomCenter = entity.adjustSpawnLocation(level2, blockPos).getBottomCenter();
        }
        set.removeAll(Relative.ROTATION);
        final float absoluteYaw = flag ? (entity.getYRot() + f) : f;
        final float absolutePitch = entity.getXRot() + f2;
        final PortalEventResult result = CraftEventFactory.handlePortalEvents(entity, CraftLocation.toBukkit(bottomCenter, level2, absoluteYaw, absolutePitch), PortalType.ENDER, 0, 0);
        if (result == null) {
            return null;
        }
        final Location to = result.to();
        return new TeleportTransition(((CraftWorld)to.getWorld()).getHandle(), CraftLocation.toVec3(to), Vec3.ZERO, to.getYaw(), to.getPitch(), set, TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET), PlayerTeleportEvent.TeleportCause.END_PORTAL);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final double d = pos.getX() + random.nextDouble();
        final double d2 = pos.getY() + 0.8;
        final double d3 = pos.getZ() + random.nextDouble();
        level.addParticle(ParticleTypes.SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return ItemStack.EMPTY;
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
        return false;
    }
    
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.INVISIBLE;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(EndPortalBlock::new);
        SHAPE = Block.column(16.0, 6.0, 12.0);
    }
}
