// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.world.item.HoneycombItem;
import com.google.common.collect.BiMap;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.sounds.SoundEvent;
import java.util.function.Supplier;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class CopperChestBlock extends ChestBlock
{
    public static final MapCodec<CopperChestBlock> CODEC;
    private static final Map<Block, Supplier<Block>> COPPER_TO_COPPER_CHEST_MAPPING;
    private final WeatheringCopper.WeatherState weatherState;
    
    @Override
    public MapCodec<? extends CopperChestBlock> codec() {
        return CopperChestBlock.CODEC;
    }
    
    public CopperChestBlock(final WeatheringCopper.WeatherState weatherState, final SoundEvent openSound, final SoundEvent closeSound, final Properties properties) {
        super(() -> BlockEntityType.CHEST, openSound, closeSound, properties);
        this.weatherState = weatherState;
    }
    
    @Override
    public boolean chestCanConnectTo(final BlockState state) {
        return state.is(BlockTags.COPPER_CHESTS) && state.hasProperty(ChestBlock.TYPE);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = super.getStateForPlacement(context);
        return getLeastOxidizedChestOfConnectedBlocks(blockState, context.getLevel(), context.getClickedPos());
    }
    
    private static BlockState getLeastOxidizedChestOfConnectedBlocks(final BlockState state, final Level level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos.relative(ChestBlock.getConnectedDirection(state)));
        if (!state.getValue(ChestBlock.TYPE).equals(ChestType.SINGLE)) {
            final Block block2 = state.getBlock();
            if (block2 instanceof final CopperChestBlock copperChestBlock) {
                final Block block3 = blockState.getBlock();
                if (block3 instanceof final CopperChestBlock copperChestBlock2) {
                    BlockState blockState2 = state;
                    BlockState blockState3 = blockState;
                    if (copperChestBlock.isWaxed() != copperChestBlock2.isWaxed()) {
                        blockState2 = unwaxBlock(copperChestBlock, state).orElse(state);
                        blockState3 = unwaxBlock(copperChestBlock2, blockState).orElse(blockState);
                    }
                    final Block block = (copperChestBlock.weatherState.ordinal() <= copperChestBlock2.weatherState.ordinal()) ? blockState2.getBlock() : blockState3.getBlock();
                    return block.withPropertiesOf(blockState2);
                }
            }
        }
        return state;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final BlockState blockState = super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        if (this.chestCanConnectTo(neighborState)) {
            final ChestType chestType = blockState.getValue(ChestBlock.TYPE);
            if (!chestType.equals(ChestType.SINGLE) && ChestBlock.getConnectedDirection(blockState) == direction) {
                return neighborState.getBlock().withPropertiesOf(blockState);
            }
        }
        return blockState;
    }
    
    private static Optional<BlockState> unwaxBlock(final CopperChestBlock chestBlock, final BlockState state) {
        return chestBlock.isWaxed() ? Optional.ofNullable(HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock())).map(block -> block.withPropertiesOf(state)) : Optional.of(state);
    }
    
    public WeatheringCopper.WeatherState getState() {
        return this.weatherState;
    }
    
    public static BlockState getFromCopperBlock(final Block copperBlock, final Direction direction, final Level level, final BlockPos pos) {
        final Map<Block, Supplier<Block>> copper_TO_COPPER_CHEST_MAPPING = CopperChestBlock.COPPER_TO_COPPER_CHEST_MAPPING;
        final Block copper_CHEST = Blocks.COPPER_CHEST;
        Objects.requireNonNull(copper_CHEST);
        final CopperChestBlock copperChestBlock = (CopperChestBlock)copper_TO_COPPER_CHEST_MAPPING.getOrDefault(copperBlock, copper_CHEST::asBlock).get();
        final ChestType chestType = copperChestBlock.getChestType(level, pos, direction);
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)copperChestBlock.defaultBlockState()).setValue(ChestBlock.FACING, direction)).setValue(ChestBlock.TYPE, chestType);
        return getLeastOxidizedChestOfConnectedBlocks(blockState, level, pos);
    }
    
    public boolean isWaxed() {
        return true;
    }
    
    public boolean shouldChangedStateKeepBlockEntity(final BlockState state) {
        return state.is(BlockTags.COPPER_CHESTS);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeatheringCopper.WeatherState.CODEC.fieldOf("weathering_state").forGetter(CopperChestBlock::getState), BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("open_sound").forGetter(ChestBlock::getOpenChestSound), BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("close_sound").forGetter(ChestBlock::getCloseChestSound), BlockBehaviour.propertiesCodec()).apply(instance, CopperChestBlock::new));
        COPPER_TO_COPPER_CHEST_MAPPING = Map.of(Blocks.COPPER_BLOCK, () -> Blocks.COPPER_CHEST, Blocks.EXPOSED_COPPER, () -> Blocks.EXPOSED_COPPER_CHEST, Blocks.WEATHERED_COPPER, () -> Blocks.WEATHERED_COPPER_CHEST, Blocks.OXIDIZED_COPPER, () -> Blocks.OXIDIZED_COPPER_CHEST, Blocks.WAXED_COPPER_BLOCK, () -> Blocks.COPPER_CHEST, Blocks.WAXED_EXPOSED_COPPER, () -> Blocks.EXPOSED_COPPER_CHEST, Blocks.WAXED_WEATHERED_COPPER, () -> Blocks.WEATHERED_COPPER_CHEST, Blocks.WAXED_OXIDIZED_COPPER, () -> Blocks.OXIDIZED_COPPER_CHEST);
    }
}
