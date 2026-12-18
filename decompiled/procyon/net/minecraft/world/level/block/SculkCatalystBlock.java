// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class SculkCatalystBlock extends BaseEntityBlock
{
    public static final MapCodec<SculkCatalystBlock> CODEC;
    public static final BooleanProperty PULSE;
    private final IntProvider xpRange;
    
    public MapCodec<SculkCatalystBlock> codec() {
        return SculkCatalystBlock.CODEC;
    }
    
    public SculkCatalystBlock(final Properties properties) {
        super(properties);
        this.xpRange = ConstantInt.of(5);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SculkCatalystBlock.PULSE, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SculkCatalystBlock.PULSE);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SculkCatalystBlock.PULSE)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SculkCatalystBlock.PULSE, false), 3);
        }
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new SculkCatalystBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.SCULK_CATALYST, SculkCatalystBlockEntity::serverTick);
    }
    
    @Override
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
    }
    
    @Override
    public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        if (dropExperience) {
            return this.tryDropExperience(level, pos, stack, this.xpRange);
        }
        return 0;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SculkCatalystBlock::new);
        PULSE = BlockStateProperties.BLOOM;
    }
}
