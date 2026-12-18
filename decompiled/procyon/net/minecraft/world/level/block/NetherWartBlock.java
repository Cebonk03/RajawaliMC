// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class NetherWartBlock extends VegetationBlock
{
    public static final MapCodec<NetherWartBlock> CODEC;
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE;
    private static final VoxelShape[] SHAPES;
    
    public MapCodec<NetherWartBlock> codec() {
        return NetherWartBlock.CODEC;
    }
    
    protected NetherWartBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)NetherWartBlock.AGE, 0));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return NetherWartBlock.SHAPES[state.getValue((Property<Integer>)NetherWartBlock.AGE)];
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return state.is(Blocks.SOUL_SAND);
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)NetherWartBlock.AGE) < 3;
    }
    
    @Override
    protected void randomTick(BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final int ageValue = state.getValue((Property<Integer>)NetherWartBlock.AGE);
        if (ageValue < 3 && random.nextFloat() < level.spigotConfig.wartModifier / 1000.0f) {
            state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)NetherWartBlock.AGE, ageValue + 1);
            CraftEventFactory.handleBlockGrowEvent(level, pos, state, 2);
        }
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(Items.NETHER_WART);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NetherWartBlock.AGE);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(NetherWartBlock::new);
        AGE = BlockStateProperties.AGE_3;
        SHAPES = Block.boxes(3, i -> Block.column(16.0, 0.0, 5 + i * 3));
    }
}
