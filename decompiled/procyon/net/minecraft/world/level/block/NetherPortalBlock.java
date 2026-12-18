// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityDimensions;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.world.entity.Relative;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.bukkit.craftbukkit.event.PortalEventResult;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.dimension.DimensionType;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import io.papermc.paper.event.entity.EntityPortalReadyEvent;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.PortalType;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class NetherPortalBlock extends Block implements Portal
{
    private static final Logger LOGGER;
    public static final MapCodec<NetherPortalBlock> CODEC;
    public static final EnumProperty<Direction.Axis> AXIS;
    private static final Map<Direction.Axis, VoxelShape> SHAPES;
    
    public MapCodec<NetherPortalBlock> codec() {
        return NetherPortalBlock.CODEC;
    }
    
    public NetherPortalBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(NetherPortalBlock.AXIS, Direction.Axis.X));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return NetherPortalBlock.SHAPES.get(state.getValue(NetherPortalBlock.AXIS));
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, BlockPos pos, final RandomSource random) {
        if (level.spigotConfig.enableZombiePigmenPortalSpawns && level.isSpawningMonsters() && level.environmentAttributes().getValue(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLINS, pos) && random.nextInt(2000) < level.getDifficulty().getId() && level.anyPlayerCloseEnoughForSpawning(pos)) {
            while (level.getBlockState(pos).is(this)) {
                pos = pos.below();
            }
            if (level.getBlockState(pos).isValidSpawn(level, pos, EntityType.ZOMBIFIED_PIGLIN)) {
                final Entity entity = EntityType.ZOMBIFIED_PIGLIN.spawn(level, pos.above(), EntitySpawnReason.STRUCTURE, CreatureSpawnEvent.SpawnReason.NETHER_PORTAL);
                if (entity != null) {
                    entity.setPortalCooldown();
                    entity.fromNetherPortal = true;
                    if (level.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) {
                        ((Mob)entity).aware = false;
                    }
                    final Entity vehicle = entity.getVehicle();
                    if (vehicle != null) {
                        vehicle.setPortalCooldown();
                    }
                }
            }
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final Direction.Axis axis = direction.getAxis();
        final Direction.Axis axis2 = state.getValue(NetherPortalBlock.AXIS);
        final boolean flag = axis2 != axis && axis.isHorizontal();
        return (!flag && !neighborState.is(this) && !PortalShape.findAnyShape(level, pos, axis2).isComplete()) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (entity.canUsePortal(false)) {
            final EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), CraftLocation.toBukkit(pos, level), PortalType.NETHER);
            level.getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            entity.setAsInsidePortal(this, pos);
        }
    }
    
    @Override
    public int getPortalTransitionTime(final ServerLevel level, final Entity entity) {
        int max;
        if (entity instanceof final Player player) {
            max = Math.max(0, level.getGameRules().get(player.getAbilities().invulnerable ? GameRules.PLAYERS_NETHER_PORTAL_CREATIVE_DELAY : GameRules.PLAYERS_NETHER_PORTAL_DEFAULT_DELAY));
        }
        else {
            max = 0;
        }
        return max;
    }
    
    @Override
    public TeleportTransition getPortalDestination(final ServerLevel level, final Entity entity, final BlockPos pos) {
        final ResourceKey<Level> resourceKey = (level.getTypeKey() == LevelStem.NETHER) ? Level.OVERWORLD : Level.NETHER;
        ServerLevel level2 = level.getServer().getLevel(resourceKey);
        final EntityPortalReadyEvent portalReadyEvent = new EntityPortalReadyEvent(entity.getBukkitEntity(), (level2 == null) ? null : level2.getWorld(), PortalType.NETHER);
        if (!portalReadyEvent.callEvent()) {
            entity.portalProcess = null;
            return null;
        }
        level2 = ((portalReadyEvent.getTargetWorld() == null) ? null : ((CraftWorld)portalReadyEvent.getTargetWorld()).getHandle());
        if (level2 == null) {
            return null;
        }
        final boolean flag = level2.getTypeKey() == LevelStem.NETHER;
        WorldBorder worldBorder = level2.getWorldBorder();
        final double teleportationScale = DimensionType.getTeleportationScale(level.dimensionType(), level2.dimensionType());
        BlockPos blockPos = worldBorder.clampToBounds(entity.getX() * teleportationScale, entity.getY(), entity.getZ() * teleportationScale);
        int portalSearchRadius = level2.paperConfig().environment.portalSearchRadius;
        if (entity.level().paperConfig().environment.portalSearchVanillaDimensionScaling && flag) {
            portalSearchRadius /= (int)level2.dimensionType().coordinateScale();
        }
        final PortalEventResult result = CraftEventFactory.handlePortalEvents(entity, CraftLocation.toBukkit(blockPos, level2), PortalType.NETHER, portalSearchRadius, level2.paperConfig().environment.portalCreateRadius);
        if (result == null) {
            return null;
        }
        level2 = ((CraftWorld)result.to().getWorld()).getHandle();
        worldBorder = level2.getWorldBorder();
        blockPos = worldBorder.clampToBounds(result.to().getX(), result.to().getY(), result.to().getZ());
        return this.getExitPortal(level2, entity, pos, blockPos, worldBorder, result);
    }
    
    private TeleportTransition getExitPortal(final ServerLevel level, final Entity entity, final BlockPos pos, final BlockPos exitPos, final WorldBorder worldBorder, final PortalEventResult result) {
        final Optional<BlockPos> optional = level.getPortalForcer().findClosestPortalPosition(exitPos, worldBorder, result.searchRadius());
        BlockUtil.FoundRectangle largestRectangleAround;
        TeleportTransition.PostTeleportTransition postTeleportTransition;
        if (optional.isPresent()) {
            final BlockPos blockPos = optional.get();
            final BlockState blockState = level.getBlockState(blockPos);
            largestRectangleAround = BlockUtil.getLargestRectangleAround(blockPos, blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS), 21, Direction.Axis.Y, 21, blockPos1 -> level.getBlockState(blockPos1) == blockState);
            postTeleportTransition = TeleportTransition.PLAY_PORTAL_SOUND.then(entity1 -> entity1.placePortalTicket(blockPos));
        }
        else {
            if (!result.canCreatePortal()) {
                return null;
            }
            final Direction.Axis axis = entity.level().getBlockState(pos).getOptionalValue(NetherPortalBlock.AXIS).orElse(Direction.Axis.X);
            final Optional<BlockUtil.FoundRectangle> optional2 = level.getPortalForcer().createPortal(exitPos, axis, entity, result.createRadius());
            if (optional2.isEmpty()) {
                return null;
            }
            largestRectangleAround = optional2.get();
            postTeleportTransition = TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET);
        }
        return getDimensionTransitionFromExit(entity, pos, largestRectangleAround, level, postTeleportTransition);
    }
    
    private static TeleportTransition getDimensionTransitionFromExit(final Entity entity, final BlockPos pos, final BlockUtil.FoundRectangle rectangle, final ServerLevel level, final TeleportTransition.PostTeleportTransition postTeleportTransition) {
        final BlockState blockState = entity.level().getBlockState(pos);
        Direction.Axis axis;
        Vec3 relativePortalPosition;
        if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
            axis = blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS);
            final BlockUtil.FoundRectangle largestRectangleAround = BlockUtil.getLargestRectangleAround(pos, axis, 21, Direction.Axis.Y, 21, blockPos -> entity.level().getBlockState(blockPos) == blockState);
            relativePortalPosition = entity.getRelativePortalPosition(axis, largestRectangleAround);
        }
        else {
            axis = Direction.Axis.X;
            relativePortalPosition = new Vec3(0.5, 0.0, 0.0);
        }
        return createDimensionTransition(level, rectangle, axis, relativePortalPosition, entity, postTeleportTransition);
    }
    
    private static TeleportTransition createDimensionTransition(final ServerLevel level, final BlockUtil.FoundRectangle rectangle, final Direction.Axis axis, final Vec3 offset, final Entity entity, final TeleportTransition.PostTeleportTransition postTeleportTransition) {
        final BlockPos blockPos = rectangle.minCorner;
        final BlockState blockState = level.getBlockState(blockPos);
        final Direction.Axis axis2 = blockState.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS).orElse(Direction.Axis.X);
        final double d = rectangle.axis1Size;
        final double d2 = rectangle.axis2Size;
        final EntityDimensions dimensions = entity.getDimensions(entity.getPose());
        final int i = (axis == axis2) ? 0 : 90;
        final double d3 = dimensions.width() / 2.0 + (d - dimensions.width()) * offset.x();
        final double d4 = (d2 - dimensions.height()) * offset.y();
        final double d5 = 0.5 + offset.z();
        final boolean flag = axis2 == Direction.Axis.X;
        final Vec3 vec3 = new Vec3(blockPos.getX() + (flag ? d3 : d5), blockPos.getY() + d4, blockPos.getZ() + (flag ? d5 : d3));
        final Vec3 vec4 = PortalShape.findCollisionFreePosition(vec3, level, entity, dimensions);
        return new TeleportTransition(level, vec4, Vec3.ZERO, (float)i, 0.0f, Relative.union(Relative.DELTA, Relative.ROTATION), postTeleportTransition, PlayerTeleportEvent.TeleportCause.NETHER_PORTAL);
    }
    
    @Override
    public Transition getLocalTransition() {
        return Transition.CONFUSION;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(100) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5f, random.nextFloat() * 0.4f + 0.8f, false);
        }
        for (int i = 0; i < 4; ++i) {
            double d = pos.getX() + random.nextDouble();
            final double d2 = pos.getY() + random.nextDouble();
            double d3 = pos.getZ() + random.nextDouble();
            double d4 = (random.nextFloat() - 0.5) * 0.5;
            final double d5 = (random.nextFloat() - 0.5) * 0.5;
            double d6 = (random.nextFloat() - 0.5) * 0.5;
            final int i2 = random.nextInt(2) * 2 - 1;
            if (!level.getBlockState(pos.west()).is(this) && !level.getBlockState(pos.east()).is(this)) {
                d = pos.getX() + 0.5 + 0.25 * i2;
                d4 = random.nextFloat() * 2.0f * i2;
            }
            else {
                d3 = pos.getZ() + 0.5 + 0.25 * i2;
                d6 = random.nextFloat() * 2.0f * i2;
            }
            level.addParticle(ParticleTypes.PORTAL, d, d2, d3, d4, d5, d6);
        }
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return ItemStack.EMPTY;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90: {
                switch (state.getValue(NetherPortalBlock.AXIS)) {
                    case X: {
                        return ((StateHolder<O, BlockState>)state).setValue(NetherPortalBlock.AXIS, Direction.Axis.Z);
                    }
                    case Z: {
                        return ((StateHolder<O, BlockState>)state).setValue(NetherPortalBlock.AXIS, Direction.Axis.X);
                    }
                    default: {
                        return state;
                    }
                }
                break;
            }
            default: {
                return state;
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NetherPortalBlock.AXIS);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = BlockBehaviour.simpleCodec(NetherPortalBlock::new);
        AXIS = BlockStateProperties.HORIZONTAL_AXIS;
        SHAPES = Shapes.rotateHorizontalAxis(Block.column(4.0, 16.0, 0.0, 16.0));
    }
}
