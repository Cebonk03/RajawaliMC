// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.logging.LogUtils;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.util.StringUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.slf4j.Logger;
import com.mojang.serialization.MapCodec;

public class CommandBlock extends BaseEntityBlock implements GameMasterBlock
{
    public static final MapCodec<CommandBlock> CODEC;
    private static final Logger LOGGER;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty CONDITIONAL;
    private final boolean automatic;
    
    public MapCodec<CommandBlock> codec() {
        return CommandBlock.CODEC;
    }
    
    public CommandBlock(final boolean automatic, final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(CommandBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)CommandBlock.CONDITIONAL, false));
        this.automatic = automatic;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        final CommandBlockEntity commandBlockEntity = new CommandBlockEntity(pos, state);
        commandBlockEntity.setAutomatic(this.automatic);
        return commandBlockEntity;
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final CommandBlockEntity commandBlockEntity) {
                this.setPoweredAndUpdate(level, pos, commandBlockEntity, level.hasNeighborSignal(pos));
            }
        }
    }
    
    private void setPoweredAndUpdate(final Level level, final BlockPos pos, final CommandBlockEntity blockEntity, boolean powered) {
        final boolean isPowered = blockEntity.isPowered();
        final org.bukkit.block.Block bukkitBlock = CraftBlock.at(level, pos);
        final int old = isPowered ? 15 : 0;
        final int current = powered ? 15 : 0;
        final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bukkitBlock, old, current);
        level.getCraftServer().getPluginManager().callEvent(eventRedstone);
        powered = (eventRedstone.getNewCurrent() > 0);
        if (powered != isPowered) {
            blockEntity.setPowered(powered);
            if (powered) {
                if (blockEntity.isAutomatic() || blockEntity.getMode() == CommandBlockEntity.Mode.SEQUENCE) {
                    return;
                }
                blockEntity.markConditionMet();
                level.scheduleTick(pos, this, 1);
            }
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final CommandBlockEntity commandBlockEntity) {
            final BaseCommandBlock commandBlock = commandBlockEntity.getCommandBlock();
            final boolean flag = !StringUtil.isNullOrEmpty(commandBlock.getCommand());
            final CommandBlockEntity.Mode mode = commandBlockEntity.getMode();
            final boolean wasConditionMet = commandBlockEntity.wasConditionMet();
            if (mode == CommandBlockEntity.Mode.AUTO) {
                commandBlockEntity.markConditionMet();
                if (wasConditionMet) {
                    this.execute(state, level, pos, commandBlock, flag);
                }
                else if (commandBlockEntity.isConditional()) {
                    commandBlock.setSuccessCount(0);
                }
                if (commandBlockEntity.isPowered() || commandBlockEntity.isAutomatic()) {
                    level.scheduleTick(pos, this, 1);
                }
            }
            else if (mode == CommandBlockEntity.Mode.REDSTONE) {
                if (wasConditionMet) {
                    this.execute(state, level, pos, commandBlock, flag);
                }
                else if (commandBlockEntity.isConditional()) {
                    commandBlock.setSuccessCount(0);
                }
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
    }
    
    private void execute(final BlockState state, final ServerLevel level, final BlockPos pos, final BaseCommandBlock logic, final boolean canTrigger) {
        if (canTrigger) {
            logic.performCommand(level);
        }
        else {
            logic.setSuccessCount(0);
        }
        executeChain(level, pos, state.getValue(CommandBlock.FACING));
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CommandBlockEntity && (player.canUseGameMasterBlocks() || (player.isCreative() && player.getBukkitEntity().hasPermission("minecraft.commandblock")))) {
            player.openCommandBlock((CommandBlockEntity)blockEntity);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return (blockEntity instanceof CommandBlockEntity) ? ((CommandBlockEntity)blockEntity).getCommandBlock().getSuccessCount() : 0;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final CommandBlockEntity commandBlockEntity) {
            final BaseCommandBlock commandBlock = commandBlockEntity.getCommandBlock();
            if (level instanceof final ServerLevel serverLevel) {
                if (!stack.has(DataComponents.BLOCK_ENTITY_DATA)) {
                    commandBlock.setTrackOutput(serverLevel.getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK));
                    commandBlockEntity.setAutomatic(this.automatic);
                }
                final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
                this.setPoweredAndUpdate(level, pos, commandBlockEntity, hasNeighborSignal);
            }
        }
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(CommandBlock.FACING, rotation.rotate(state.getValue(CommandBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(CommandBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CommandBlock.FACING, CommandBlock.CONDITIONAL);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CommandBlock.FACING, context.getNearestLookingDirection().getOpposite());
    }
    
    private static void executeChain(final ServerLevel level, final BlockPos pos, Direction direction) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        final GameRules gameRules = level.getGameRules();
        int i = gameRules.get(GameRules.MAX_COMMAND_SEQUENCE_LENGTH);
        while (i-- > 0) {
            mutableBlockPos.move(direction);
            final BlockState blockState = level.getBlockState(mutableBlockPos);
            final Block block = blockState.getBlock();
            if (!blockState.is(Blocks.CHAIN_COMMAND_BLOCK)) {
                break;
            }
            final BlockEntity blockEntity = level.getBlockEntity(mutableBlockPos);
            if (!(blockEntity instanceof CommandBlockEntity)) {
                break;
            }
            final CommandBlockEntity commandBlockEntity = (CommandBlockEntity)blockEntity;
            if (commandBlockEntity.getMode() != CommandBlockEntity.Mode.SEQUENCE) {
                break;
            }
            if (commandBlockEntity.isPowered() || commandBlockEntity.isAutomatic()) {
                final BaseCommandBlock commandBlock = commandBlockEntity.getCommandBlock();
                if (commandBlockEntity.markConditionMet()) {
                    if (!commandBlock.performCommand(level)) {
                        break;
                    }
                    level.updateNeighbourForOutputSignal(mutableBlockPos, block);
                }
                else if (commandBlockEntity.isConditional()) {
                    commandBlock.setSuccessCount(0);
                }
            }
            direction = blockState.getValue(CommandBlock.FACING);
        }
        if (i <= 0) {
            final int max = Math.max(gameRules.get(GameRules.MAX_COMMAND_SEQUENCE_LENGTH), 0);
            CommandBlock.LOGGER.warn("Command Block chain tried to execute more than {} steps!", (Object)max);
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.fieldOf("automatic").forGetter(commandBlock -> commandBlock.automatic), BlockBehaviour.propertiesCodec()).apply(instance, CommandBlock::new));
        LOGGER = LogUtils.getLogger();
        FACING = DirectionalBlock.FACING;
        CONDITIONAL = BlockStateProperties.CONDITIONAL;
    }
}
