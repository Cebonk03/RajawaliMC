// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import javax.annotation.Nullable;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class CaveVinesBlock extends GrowingPlantHeadBlock implements CaveVines
{
    public static final MapCodec<CaveVinesBlock> CODEC;
    private static final float CHANCE_OF_BERRIES_ON_GROWTH = 0.11f;
    
    public MapCodec<CaveVinesBlock> codec() {
        return CaveVinesBlock.CODEC;
    }
    
    public CaveVinesBlock(final Properties properties) {
        super(properties, Direction.DOWN, CaveVinesBlock.SHAPE, false, 0.1);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, 0)).setValue((Property<Comparable>)CaveVinesBlock.BERRIES, false));
    }
    
    @Override
    protected int getBlocksToGrowWhenBonemealed(final RandomSource random) {
        return 1;
    }
    
    @Override
    protected boolean canGrowInto(final BlockState state) {
        return state.isAir();
    }
    
    @Override
    protected Block getBodyBlock() {
        return Blocks.CAVE_VINES_PLANT;
    }
    
    @Override
    protected BlockState updateBodyAfterConvertedFromHead(final BlockState head, final BlockState body) {
        return ((StateHolder<O, BlockState>)body).setValue((Property<Comparable>)CaveVinesBlock.BERRIES, (Boolean)head.getValue((Property<V>)CaveVinesBlock.BERRIES));
    }
    
    @Override
    protected BlockState getGrowIntoState(final BlockState state, final RandomSource random) {
        return this.getGrowIntoState(state, random, null);
    }
    
    @Override
    protected BlockState getGrowIntoState(final BlockState state, final RandomSource random, @Nullable final Level level) {
        final boolean value = random.nextFloat() < ((level != null) ? (0.11f * (level.spigotConfig.glowBerryModifier / 100.0f)) : 0.11f);
        return ((StateHolder<O, BlockState>)super.getGrowIntoState(state, random)).setValue((Property<Comparable>)CaveVinesBlock.BERRIES, value);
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
        super.createBlockStateDefinition(builder);
        builder.add(CaveVinesBlock.BERRIES);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return !state.getValue((Property<Boolean>)CaveVinesBlock.BERRIES);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CaveVinesBlock.BERRIES, true), 2);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CaveVinesBlock::new);
    }
}
