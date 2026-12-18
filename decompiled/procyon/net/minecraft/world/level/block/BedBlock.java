// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.shapes.Shapes;
import com.mojang.math.OctahedralGroup;
import org.apache.commons.lang3.ArrayUtils;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.entity.vehicle.DismountHelper;
import java.util.Optional;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import io.papermc.paper.event.player.PlayerBedFailEnterEvent;
import net.minecraft.network.chat.Component;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class BedBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    public static final MapCodec<BedBlock> CODEC;
    public static final EnumProperty<BedPart> PART;
    public static final BooleanProperty OCCUPIED;
    private static final Map<Direction, VoxelShape> SHAPES;
    private final DyeColor color;
    
    public MapCodec<BedBlock> codec() {
        return BedBlock.CODEC;
    }
    
    public BedBlock(final DyeColor color, final Properties properties) {
        super(properties);
        this.color = color;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(BedBlock.PART, BedPart.FOOT)).setValue((Property<Comparable>)BedBlock.OCCUPIED, false));
    }
    
    public static Direction getBedOrientation(final BlockGetter level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return (blockState.getBlock() instanceof BedBlock) ? blockState.getValue(HorizontalDirectionalBlock.FACING) : null;
    }
    
    @Override
    protected InteractionResult useWithoutItem(BlockState state, final Level level, BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS_SERVER;
        }
        if (state.getValue(BedBlock.PART) != BedPart.HEAD) {
            pos = pos.relative(state.getValue(HorizontalDirectionalBlock.FACING));
            state = level.getBlockState(pos);
            if (!state.is(this)) {
                return InteractionResult.CONSUME;
            }
        }
        final BedRule bedRule = level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, pos);
        if (!state.getValue((Property<Boolean>)BedBlock.OCCUPIED)) {
            final BlockState finalBlockState = state;
            final BlockPos finalBlockPos = pos;
            player.startSleepInBed(pos).ifLeft(bedSleepingProblem -> {
                if (bedSleepingProblem != null) {
                    final PlayerBedFailEnterEvent event = CraftEventFactory.callPlayerBedFailEnterEvent(player, finalBlockPos, bedSleepingProblem);
                    if (!event.isCancelled()) {
                        if (event.getWillExplode()) {
                            this.explodeBed(finalBlockState, level, finalBlockPos);
                        }
                        final net.kyori.adventure.text.Component message = event.getMessage();
                        if (message != null) {
                            player.displayClientMessage(PaperAdventure.asVanilla(message), true);
                        }
                    }
                }
                return;
            });
            return InteractionResult.SUCCESS_SERVER;
        }
        if (bedRule.explodes()) {
            return this.explodeBed(state, level, pos);
        }
        if (!this.kickVillagerOutOfBed(level, pos)) {
            player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
        }
        return InteractionResult.SUCCESS_SERVER;
    }
    
    private InteractionResult explodeBed(final BlockState state, final Level level, final BlockPos pos) {
        final org.bukkit.block.BlockState blockState = CraftBlock.at(level, pos).getState();
        level.removeBlock(pos, false);
        final BlockPos blockPos = pos.relative(state.getValue(HorizontalDirectionalBlock.FACING).getOpposite());
        if (level.getBlockState(blockPos).is(this)) {
            level.removeBlock(blockPos, false);
        }
        final Vec3 center = pos.getCenter();
        level.explode(null, level.damageSources().badRespawnPointExplosion(center).causingBlockSnapshot(blockState), null, center, 5.0f, true, Level.ExplosionInteraction.BLOCK);
        return InteractionResult.SUCCESS_SERVER;
    }
    
    private boolean kickVillagerOutOfBed(final Level level, final BlockPos pos) {
        final List<Villager> entitiesOfClass = level.getEntitiesOfClass(Villager.class, new AABB(pos), LivingEntity::isSleeping);
        if (entitiesOfClass.isEmpty()) {
            return false;
        }
        entitiesOfClass.get(0).stopSleeping();
        return true;
    }
    
    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance * 0.5);
    }
    
    @Override
    public void updateEntityMovementAfterFallOn(final BlockGetter level, final Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityMovementAfterFallOn(level, entity);
        }
        else {
            this.bounceUp(entity);
        }
    }
    
    private void bounceUp(final Entity entity) {
        final Vec3 deltaMovement = entity.getDeltaMovement();
        if (deltaMovement.y < 0.0) {
            final double d = (entity instanceof LivingEntity) ? 1.0 : 0.8;
            entity.setDeltaMovement(deltaMovement.x, -deltaMovement.y * 0.6600000262260437 * d, deltaMovement.z);
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == getNeighbourDirection(state.getValue(BedBlock.PART), state.getValue(HorizontalDirectionalBlock.FACING))) {
            return (neighborState.is(this) && neighborState.getValue(BedBlock.PART) != state.getValue(BedBlock.PART)) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BedBlock.OCCUPIED, (Boolean)neighborState.getValue((Property<V>)BedBlock.OCCUPIED)) : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    private static Direction getNeighbourDirection(final BedPart part, final Direction direction) {
        return (part == BedPart.FOOT) ? direction : direction.getOpposite();
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide() && player.preventsBlockDrops()) {
            final BedPart bedPart = state.getValue(BedBlock.PART);
            if (bedPart == BedPart.FOOT) {
                final BlockPos blockPos = pos.relative(getNeighbourDirection(bedPart, state.getValue(HorizontalDirectionalBlock.FACING)));
                final BlockState blockState = level.getBlockState(blockPos);
                if (blockState.is(this) && blockState.getValue(BedBlock.PART) == BedPart.HEAD) {
                    level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 35);
                    level.levelEvent(player, 2001, blockPos, Block.getId(blockState));
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction horizontalDirection = context.getHorizontalDirection();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockPos blockPos = clickedPos.relative(horizontalDirection);
        final Level level = context.getLevel();
        return (level.getBlockState(blockPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(blockPos)) ? ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(HorizontalDirectionalBlock.FACING, horizontalDirection) : null;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BedBlock.SHAPES.get(getConnectedDirection(state).getOpposite());
    }
    
    public static Direction getConnectedDirection(final BlockState state) {
        final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
        return (state.getValue(BedBlock.PART) == BedPart.HEAD) ? direction.getOpposite() : direction;
    }
    
    public static DoubleBlockCombiner.BlockType getBlockType(final BlockState state) {
        final BedPart bedPart = state.getValue(BedBlock.PART);
        return (bedPart == BedPart.HEAD) ? DoubleBlockCombiner.BlockType.FIRST : DoubleBlockCombiner.BlockType.SECOND;
    }
    
    private static boolean isBunkBed(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos.below()).getBlock() instanceof BedBlock;
    }
    
    public static Optional<Vec3> findStandUpPosition(final EntityType<?> entityType, final CollisionGetter collisionGetter, final BlockPos pos, final Direction direction, final float yRot) {
        final Direction clockWise = direction.getClockWise();
        final Direction direction2 = clockWise.isFacingAngle(yRot) ? clockWise.getOpposite() : clockWise;
        if (isBunkBed(collisionGetter, pos)) {
            return findBunkBedStandUpPosition(entityType, collisionGetter, pos, direction, direction2);
        }
        final int[][] ints = bedStandUpOffsets(direction, direction2);
        final Optional<Vec3> optional = findStandUpPositionAtOffset(entityType, collisionGetter, pos, ints, true);
        return optional.isPresent() ? optional : findStandUpPositionAtOffset(entityType, collisionGetter, pos, ints, false);
    }
    
    private static Optional<Vec3> findBunkBedStandUpPosition(final EntityType<?> entityType, final CollisionGetter collisionGetter, final BlockPos pos, final Direction stateFacing, final Direction entityFacing) {
        final int[][] ints = bedSurroundStandUpOffsets(stateFacing, entityFacing);
        final Optional<Vec3> optional = findStandUpPositionAtOffset(entityType, collisionGetter, pos, ints, true);
        if (optional.isPresent()) {
            return optional;
        }
        final BlockPos blockPos = pos.below();
        final Optional<Vec3> optional2 = findStandUpPositionAtOffset(entityType, collisionGetter, blockPos, ints, true);
        if (optional2.isPresent()) {
            return optional2;
        }
        final int[][] ints2 = bedAboveStandUpOffsets(stateFacing);
        final Optional<Vec3> optional3 = findStandUpPositionAtOffset(entityType, collisionGetter, pos, ints2, true);
        if (optional3.isPresent()) {
            return optional3;
        }
        final Optional<Vec3> optional4 = findStandUpPositionAtOffset(entityType, collisionGetter, pos, ints, false);
        if (optional4.isPresent()) {
            return optional4;
        }
        final Optional<Vec3> optional5 = findStandUpPositionAtOffset(entityType, collisionGetter, blockPos, ints, false);
        return optional5.isPresent() ? optional5 : findStandUpPositionAtOffset(entityType, collisionGetter, pos, ints2, false);
    }
    
    private static Optional<Vec3> findStandUpPositionAtOffset(final EntityType<?> entityType, final CollisionGetter collisionGetter, final BlockPos pos, final int[][] offsets, final boolean simulate) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final int[] ints : offsets) {
            mutableBlockPos.set(pos.getX() + ints[0], pos.getY(), pos.getZ() + ints[1]);
            final Vec3 vec3 = DismountHelper.findSafeDismountLocation(entityType, collisionGetter, mutableBlockPos, simulate);
            if (vec3 != null) {
                return Optional.of(vec3);
            }
        }
        return Optional.empty();
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, BedBlock.PART, BedBlock.OCCUPIED);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new BedBlockEntity(pos, state, this.color);
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            final BlockPos blockPos = pos.relative(state.getValue(HorizontalDirectionalBlock.FACING));
            level.setBlock(blockPos, ((StateHolder<O, BlockState>)state).setValue(BedBlock.PART, BedPart.HEAD), 3);
            if (level.captureBlockStates) {
                return;
            }
            level.updateNeighborsAt(pos, Blocks.AIR);
            state.updateNeighbourShapes(level, pos, 3);
        }
    }
    
    public DyeColor getColor() {
        return this.color;
    }
    
    @Override
    protected long getSeed(final BlockState state, final BlockPos pos) {
        final BlockPos blockPos = pos.relative(state.getValue(HorizontalDirectionalBlock.FACING), (state.getValue(BedBlock.PART) != BedPart.HEAD) ? 1 : 0);
        return Mth.getSeed(blockPos.getX(), pos.getY(), blockPos.getZ());
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    private static int[][] bedStandUpOffsets(final Direction firstDir, final Direction secondDir) {
        return ArrayUtils.addAll(bedSurroundStandUpOffsets(firstDir, secondDir), bedAboveStandUpOffsets(firstDir));
    }
    
    private static int[][] bedSurroundStandUpOffsets(final Direction firstDir, final Direction secondDir) {
        return new int[][] { { secondDir.getStepX(), secondDir.getStepZ() }, { secondDir.getStepX() - firstDir.getStepX(), secondDir.getStepZ() - firstDir.getStepZ() }, { secondDir.getStepX() - firstDir.getStepX() * 2, secondDir.getStepZ() - firstDir.getStepZ() * 2 }, { -firstDir.getStepX() * 2, -firstDir.getStepZ() * 2 }, { -secondDir.getStepX() - firstDir.getStepX() * 2, -secondDir.getStepZ() - firstDir.getStepZ() * 2 }, { -secondDir.getStepX() - firstDir.getStepX(), -secondDir.getStepZ() - firstDir.getStepZ() }, { -secondDir.getStepX(), -secondDir.getStepZ() }, { -secondDir.getStepX() + firstDir.getStepX(), -secondDir.getStepZ() + firstDir.getStepZ() }, { firstDir.getStepX(), firstDir.getStepZ() }, { secondDir.getStepX() + firstDir.getStepX(), secondDir.getStepZ() + firstDir.getStepZ() } };
    }
    
    private static int[][] bedAboveStandUpOffsets(final Direction dir) {
        return new int[][] { { 0, 0 }, { -dir.getStepX(), -dir.getStepZ() } };
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DyeColor.CODEC.fieldOf("color").forGetter(BedBlock::getColor), BlockBehaviour.propertiesCodec()).apply(instance, BedBlock::new));
        PART = BlockStateProperties.BED_PART;
        OCCUPIED = BlockStateProperties.OCCUPIED;
        SHAPES = Util.make(() -> {
            final VoxelShape voxelShape = Block.box(0.0, 0.0, 0.0, 3.0, 3.0, 3.0);
            final VoxelShape voxelShape2 = Shapes.rotate(voxelShape, OctahedralGroup.BLOCK_ROT_Y_90);
            return Shapes.rotateHorizontal(Shapes.or(Block.column(16.0, 3.0, 9.0), voxelShape, voxelShape2));
        });
    }
}
