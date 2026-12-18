// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class BeetrootBlock extends CropBlock
{
    public static final MapCodec<BeetrootBlock> CODEC;
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE;
    private static final VoxelShape[] SHAPES;
    
    @Override
    public MapCodec<BeetrootBlock> codec() {
        return BeetrootBlock.CODEC;
    }
    
    public BeetrootBlock(final Properties properties) {
        super(properties);
    }
    
    @Override
    protected IntegerProperty getAgeProperty() {
        return BeetrootBlock.AGE;
    }
    
    @Override
    public int getMaxAge() {
        return 3;
    }
    
    @Override
    protected ItemLike getBaseSeedId() {
        return Items.BEETROOT_SEEDS;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(3) != 0) {
            super.randomTick(state, level, pos, random);
        }
    }
    
    @Override
    protected int getBonemealAgeIncrease(final Level level) {
        return super.getBonemealAgeIncrease(level) / 3;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BeetrootBlock.AGE);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BeetrootBlock.SHAPES[this.getAge(state)];
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BeetrootBlock::new);
        AGE = BlockStateProperties.AGE_3;
        SHAPES = Block.boxes(3, i -> Block.column(16.0, 0.0, 2 + i * 2));
    }
}
