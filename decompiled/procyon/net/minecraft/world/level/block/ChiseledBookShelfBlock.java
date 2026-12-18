// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import java.util.OptionalInt;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.List;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class ChiseledBookShelfBlock extends BaseEntityBlock implements SelectableSlotContainer
{
    public static final MapCodec<ChiseledBookShelfBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty SLOT_0_OCCUPIED;
    public static final BooleanProperty SLOT_1_OCCUPIED;
    public static final BooleanProperty SLOT_2_OCCUPIED;
    public static final BooleanProperty SLOT_3_OCCUPIED;
    public static final BooleanProperty SLOT_4_OCCUPIED;
    public static final BooleanProperty SLOT_5_OCCUPIED;
    private static final int MAX_BOOKS_IN_STORAGE = 6;
    private static final int BOOKS_PER_ROW = 3;
    public static final List<BooleanProperty> SLOT_OCCUPIED_PROPERTIES;
    
    public MapCodec<ChiseledBookShelfBlock> codec() {
        return ChiseledBookShelfBlock.CODEC;
    }
    
    @Override
    public int getRows() {
        return 2;
    }
    
    @Override
    public int getColumns() {
        return 3;
    }
    
    public ChiseledBookShelfBlock(final Properties properties) {
        super(properties);
        BlockState blockState = ((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(ChiseledBookShelfBlock.FACING, Direction.NORTH);
        for (final BooleanProperty booleanProperty : ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES) {
            blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)booleanProperty, false);
        }
        this.registerDefaultState(blockState);
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof ChiseledBookShelfBlockEntity)) {
            return InteractionResult.PASS;
        }
        final ChiseledBookShelfBlockEntity chiseledBookShelfBlockEntity = (ChiseledBookShelfBlockEntity)blockEntity;
        if (!stack.is(ItemTags.BOOKSHELF_BOOKS)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        final OptionalInt hitSlot = this.getHitSlot(hitResult, state.getValue(ChiseledBookShelfBlock.FACING));
        if (hitSlot.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (state.getValue((Property<Boolean>)ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(hitSlot.getAsInt()))) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        addBook(level, pos, player, chiseledBookShelfBlockEntity, stack, hitSlot.getAsInt());
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof ChiseledBookShelfBlockEntity)) {
            return InteractionResult.PASS;
        }
        final ChiseledBookShelfBlockEntity chiseledBookShelfBlockEntity = (ChiseledBookShelfBlockEntity)blockEntity;
        final OptionalInt hitSlot = this.getHitSlot(hitResult, state.getValue(ChiseledBookShelfBlock.FACING));
        if (hitSlot.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!state.getValue((Property<Boolean>)ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(hitSlot.getAsInt()))) {
            return InteractionResult.CONSUME;
        }
        removeBook(level, pos, player, chiseledBookShelfBlockEntity, hitSlot.getAsInt());
        return InteractionResult.SUCCESS;
    }
    
    private static void addBook(final Level level, final BlockPos pos, final Player player, final ChiseledBookShelfBlockEntity blockEntity, final ItemStack bookStack, final int slot) {
        if (!level.isClientSide()) {
            player.awardStat(Stats.ITEM_USED.get(bookStack.getItem()));
            final SoundEvent soundEvent = bookStack.is(Items.ENCHANTED_BOOK) ? SoundEvents.CHISELED_BOOKSHELF_INSERT_ENCHANTED : SoundEvents.CHISELED_BOOKSHELF_INSERT;
            blockEntity.setItem(slot, bookStack.consumeAndReturn(1, player));
            level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    private static void removeBook(final Level level, final BlockPos pos, final Player player, final ChiseledBookShelfBlockEntity blockEntity, final int slot) {
        if (!level.isClientSide()) {
            final ItemStack itemStack = blockEntity.removeItem(slot, 1);
            final SoundEvent soundEvent = itemStack.is(Items.ENCHANTED_BOOK) ? SoundEvents.CHISELED_BOOKSHELF_PICKUP_ENCHANTED : SoundEvents.CHISELED_BOOKSHELF_PICKUP;
            level.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (!player.getInventory().add(itemStack)) {
                player.drop(itemStack, false);
            }
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ChiseledBookShelfBlockEntity(pos, state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ChiseledBookShelfBlock.FACING);
        ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.forEach(property -> builder.add(property));
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(ChiseledBookShelfBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(ChiseledBookShelfBlock.FACING, rotation.rotate(state.getValue(ChiseledBookShelfBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(ChiseledBookShelfBlock.FACING)));
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (level.isClientSide()) {
            return 0;
        }
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        int n;
        if (blockEntity instanceof final ChiseledBookShelfBlockEntity chiseledBookShelfBlockEntity) {
            n = chiseledBookShelfBlockEntity.getLastInteractedSlot() + 1;
        }
        else {
            n = 0;
        }
        return n;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ChiseledBookShelfBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        SLOT_0_OCCUPIED = BlockStateProperties.SLOT_0_OCCUPIED;
        SLOT_1_OCCUPIED = BlockStateProperties.SLOT_1_OCCUPIED;
        SLOT_2_OCCUPIED = BlockStateProperties.SLOT_2_OCCUPIED;
        SLOT_3_OCCUPIED = BlockStateProperties.SLOT_3_OCCUPIED;
        SLOT_4_OCCUPIED = BlockStateProperties.SLOT_4_OCCUPIED;
        SLOT_5_OCCUPIED = BlockStateProperties.SLOT_5_OCCUPIED;
        SLOT_OCCUPIED_PROPERTIES = List.of(ChiseledBookShelfBlock.SLOT_0_OCCUPIED, ChiseledBookShelfBlock.SLOT_1_OCCUPIED, ChiseledBookShelfBlock.SLOT_2_OCCUPIED, ChiseledBookShelfBlock.SLOT_3_OCCUPIED, ChiseledBookShelfBlock.SLOT_4_OCCUPIED, ChiseledBookShelfBlock.SLOT_5_OCCUPIED);
    }
}
