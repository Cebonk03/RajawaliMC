// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.Containers;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.stats.Stats;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.DyeColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class ShulkerBoxBlock extends BaseEntityBlock
{
    public static final MapCodec<ShulkerBoxBlock> CODEC;
    public static final Map<Direction, VoxelShape> SHAPES_OPEN_SUPPORT;
    public static final EnumProperty<Direction> FACING;
    public static final Identifier CONTENTS;
    public final DyeColor color;
    
    public MapCodec<ShulkerBoxBlock> codec() {
        return ShulkerBoxBlock.CODEC;
    }
    
    public ShulkerBoxBlock(final DyeColor color, final Properties properties) {
        super(properties);
        this.color = color;
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(ShulkerBoxBlock.FACING, Direction.UP));
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ShulkerBoxBlockEntity(this.color, pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.SHULKER_BOX, ShulkerBoxBlockEntity::tick);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (level instanceof final ServerLevel serverLevel) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final ShulkerBoxBlockEntity shulkerBoxBlockEntity) {
                if (canOpen(state, level, pos, shulkerBoxBlockEntity) && player.openMenu(shulkerBoxBlockEntity).isPresent()) {
                    player.awardStat(Stats.OPEN_SHULKER_BOX);
                    PiglinAi.angerNearbyPiglins(serverLevel, player, true);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
    
    private static boolean canOpen(final BlockState state, final Level level, final BlockPos pos, final ShulkerBoxBlockEntity blockEntity) {
        if (blockEntity.getAnimationStatus() != ShulkerBoxBlockEntity.AnimationStatus.CLOSED) {
            return true;
        }
        final AABB aabb = Shulker.getProgressDeltaAabb(1.0f, state.getValue(ShulkerBoxBlock.FACING), 0.0f, 0.5f, pos.getBottomCenter()).deflate(1.0E-6);
        return level.noCollision(aabb);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(ShulkerBoxBlock.FACING, context.getClickedFace());
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ShulkerBoxBlock.FACING);
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final ShulkerBoxBlockEntity shulkerBoxBlockEntity) {
            if (!level.isClientSide() && player.preventsBlockDrops() && !shulkerBoxBlockEntity.isEmpty()) {
                final ItemStack coloredItemStack = getColoredItemStack(this.getColor());
                coloredItemStack.applyComponents(blockEntity.collectComponents());
                final ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, coloredItemStack);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
            }
            else {
                shulkerBoxBlockEntity.unpackLootTable(player, true);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    protected List<ItemStack> getDrops(final BlockState state, LootParams.Builder params) {
        final BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        Runnable reAdd = null;
        if (blockEntity instanceof final ShulkerBoxBlockEntity shulkerBoxBlockEntity) {
            if (shulkerBoxBlockEntity.lootableData().getLastFill() != -1L || !params.getLevel().paperConfig().lootables.retainUnlootedShulkerBoxLootTableOnNonPlayerBreak) {
                final ResourceKey<LootTable> lootTableResourceKey = shulkerBoxBlockEntity.getLootTable();
                reAdd = (() -> shulkerBoxBlockEntity.setLootTable(lootTableResourceKey));
                shulkerBoxBlockEntity.setLootTable(null);
            }
            params = params.withDynamicDrop(ShulkerBoxBlock.CONTENTS, output -> {
                for (int i = 0; i < shulkerBoxBlockEntity.getContainerSize(); ++i) {
                    output.accept(shulkerBoxBlockEntity.getItem(i));
                }
                return;
            });
        }
        try {
            return super.getDrops(state, params);
        }
        finally {
            if (reAdd != null) {
                reAdd.run();
            }
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final ShulkerBoxBlockEntity shulkerBoxBlockEntity) {
            if (!shulkerBoxBlockEntity.isClosed()) {
                return ShulkerBoxBlock.SHAPES_OPEN_SUPPORT.get(state.getValue(ShulkerBoxBlock.FACING).getOpposite());
            }
        }
        return Shapes.block();
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        VoxelShape voxelShape;
        if (blockEntity instanceof final ShulkerBoxBlockEntity shulkerBoxBlockEntity) {
            voxelShape = Shapes.create(shulkerBoxBlockEntity.getBoundingBox(state));
        }
        else {
            voxelShape = Shapes.block();
        }
        return voxelShape;
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return false;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
    
    public static Block getBlockByColor(final DyeColor color) {
        if (color == null) {
            return Blocks.SHULKER_BOX;
        }
        return switch (color) {
            default -> throw new MatchException(null, null);
            case WHITE -> Blocks.WHITE_SHULKER_BOX;
            case ORANGE -> Blocks.ORANGE_SHULKER_BOX;
            case MAGENTA -> Blocks.MAGENTA_SHULKER_BOX;
            case LIGHT_BLUE -> Blocks.LIGHT_BLUE_SHULKER_BOX;
            case YELLOW -> Blocks.YELLOW_SHULKER_BOX;
            case LIME -> Blocks.LIME_SHULKER_BOX;
            case PINK -> Blocks.PINK_SHULKER_BOX;
            case GRAY -> Blocks.GRAY_SHULKER_BOX;
            case LIGHT_GRAY -> Blocks.LIGHT_GRAY_SHULKER_BOX;
            case CYAN -> Blocks.CYAN_SHULKER_BOX;
            case BLUE -> Blocks.BLUE_SHULKER_BOX;
            case BROWN -> Blocks.BROWN_SHULKER_BOX;
            case GREEN -> Blocks.GREEN_SHULKER_BOX;
            case RED -> Blocks.RED_SHULKER_BOX;
            case BLACK -> Blocks.BLACK_SHULKER_BOX;
            case PURPLE -> Blocks.PURPLE_SHULKER_BOX;
        };
    }
    
    public DyeColor getColor() {
        return this.color;
    }
    
    public static ItemStack getColoredItemStack(final DyeColor color) {
        return new ItemStack(getBlockByColor(color));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(ShulkerBoxBlock.FACING, rotation.rotate(state.getValue(ShulkerBoxBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(ShulkerBoxBlock.FACING)));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DyeColor.CODEC.optionalFieldOf("color").forGetter(shulkerBoxBlock -> Optional.ofNullable(shulkerBoxBlock.color)), BlockBehaviour.propertiesCodec()).apply(instance, (optional, properties) -> new ShulkerBoxBlock(optional.orElse(null), properties)));
        SHAPES_OPEN_SUPPORT = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
        FACING = DirectionalBlock.FACING;
        CONTENTS = Identifier.withDefaultNamespace("contents");
    }
}
