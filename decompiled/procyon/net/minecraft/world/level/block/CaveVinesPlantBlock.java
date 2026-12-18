// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class CaveVinesPlantBlock extends GrowingPlantBodyBlock implements CaveVines
{
    public static final MapCodec<CaveVinesPlantBlock> CODEC;
    
    public MapCodec<CaveVinesPlantBlock> codec() {
        return CaveVinesPlantBlock.CODEC;
    }
    
    public CaveVinesPlantBlock(final Properties properties) {
        super(properties, Direction.DOWN, CaveVinesPlantBlock.SHAPE, false);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CaveVinesPlantBlock.BERRIES, false));
    }
    
    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock)Blocks.CAVE_VINES;
    }
    
    @Override
    protected BlockState updateHeadAfterConvertedFromBody(final BlockState head, final BlockState body) {
        return ((StateHolder<O, BlockState>)body).setValue((Property<Comparable>)CaveVinesPlantBlock.BERRIES, (Boolean)head.getValue((Property<V>)CaveVinesPlantBlock.BERRIES));
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(Items.GLOW_BERRIES);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        return CaveVines.use(player, state, level, pos);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CaveVinesPlantBlock.BERRIES);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return !state.getValue((Property<Boolean>)CaveVinesPlantBlock.BERRIES);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CaveVinesPlantBlock.BERRIES, true), 2);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CaveVinesPlantBlock::new);
    }
}
