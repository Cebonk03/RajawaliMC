// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class TorchflowerCropBlock extends CropBlock
{
    public static final MapCodec<TorchflowerCropBlock> CODEC;
    public static final int MAX_AGE = 1;
    public static final IntegerProperty AGE;
    private static final VoxelShape[] SHAPES;
    private static final int BONEMEAL_INCREASE = 1;
    
    @Override
    public MapCodec<TorchflowerCropBlock> codec() {
        return TorchflowerCropBlock.CODEC;
    }
    
    public TorchflowerCropBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TorchflowerCropBlock.AGE);
    }
    
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return TorchflowerCropBlock.SHAPES[this.getAge(state)];
    }
    
    @Override
    protected IntegerProperty getAgeProperty() {
        return TorchflowerCropBlock.AGE;
    }
    
    @Override
    public int getMaxAge() {
        return 2;
    }
    
    @Override
    protected ItemLike getBaseSeedId() {
        return Items.TORCHFLOWER_SEEDS;
    }
    
    @Override
    public BlockState getStateForAge(final int age) {
        return (age == 2) ? Blocks.TORCHFLOWER.defaultBlockState() : super.getStateForAge(age);
    }
    
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(3) != 0) {
            super.randomTick(state, level, pos, random);
        }
    }
    
    @Override
    protected int getBonemealAgeIncrease(final Level level) {
        return 1;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TorchflowerCropBlock::new);
        AGE = BlockStateProperties.AGE_1;
        SHAPES = Block.boxes(1, i -> Block.column(6.0, 0.0, 6 + i * 4));
    }
}
