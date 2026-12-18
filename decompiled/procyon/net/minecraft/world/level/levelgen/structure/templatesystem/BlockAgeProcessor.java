// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class BlockAgeProcessor extends StructureProcessor
{
    public static final MapCodec<BlockAgeProcessor> CODEC;
    private static final float PROBABILITY_OF_REPLACING_FULL_BLOCK = 0.5f;
    private static final float PROBABILITY_OF_REPLACING_STAIRS = 0.5f;
    private static final float PROBABILITY_OF_REPLACING_OBSIDIAN = 0.15f;
    private static final BlockState[] NON_MOSSY_REPLACEMENTS;
    private final float mossiness;
    
    public BlockAgeProcessor(final float mossiness) {
        this.mossiness = mossiness;
    }
    
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos offset, final BlockPos pos, final StructureTemplate.StructureBlockInfo blockInfo, final StructureTemplate.StructureBlockInfo relativeBlockInfo, final StructurePlaceSettings settings) {
        final RandomSource random = settings.getRandom(relativeBlockInfo.pos());
        final BlockState blockState = relativeBlockInfo.state();
        final BlockPos blockPos = relativeBlockInfo.pos();
        BlockState blockState2 = null;
        if (blockState.is(Blocks.STONE_BRICKS) || blockState.is(Blocks.STONE) || blockState.is(Blocks.CHISELED_STONE_BRICKS)) {
            blockState2 = this.maybeReplaceFullStoneBlock(random);
        }
        else if (blockState.is(BlockTags.STAIRS)) {
            blockState2 = this.maybeReplaceStairs(blockState, random);
        }
        else if (blockState.is(BlockTags.SLABS)) {
            blockState2 = this.maybeReplaceSlab(blockState, random);
        }
        else if (blockState.is(BlockTags.WALLS)) {
            blockState2 = this.maybeReplaceWall(blockState, random);
        }
        else if (blockState.is(Blocks.OBSIDIAN)) {
            blockState2 = this.maybeReplaceObsidian(random);
        }
        return (blockState2 != null) ? new StructureTemplate.StructureBlockInfo(blockPos, blockState2, relativeBlockInfo.nbt()) : relativeBlockInfo;
    }
    
    private BlockState maybeReplaceFullStoneBlock(final RandomSource random) {
        if (random.nextFloat() >= 0.5f) {
            return null;
        }
        final BlockState[] blockStates = { Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), getRandomFacingStairs(random, Blocks.STONE_BRICK_STAIRS) };
        final BlockState[] blockStates2 = { Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), getRandomFacingStairs(random, Blocks.MOSSY_STONE_BRICK_STAIRS) };
        return this.getRandomBlock(random, blockStates, blockStates2);
    }
    
    private BlockState maybeReplaceStairs(final BlockState state, final RandomSource random) {
        if (random.nextFloat() >= 0.5f) {
            return null;
        }
        final BlockState[] blockStates = { Blocks.MOSSY_STONE_BRICK_STAIRS.withPropertiesOf(state), Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState() };
        return this.getRandomBlock(random, BlockAgeProcessor.NON_MOSSY_REPLACEMENTS, blockStates);
    }
    
    private BlockState maybeReplaceSlab(final BlockState state, final RandomSource random) {
        return (random.nextFloat() < this.mossiness) ? Blocks.MOSSY_STONE_BRICK_SLAB.withPropertiesOf(state) : null;
    }
    
    private BlockState maybeReplaceWall(final BlockState state, final RandomSource random) {
        return (random.nextFloat() < this.mossiness) ? Blocks.MOSSY_STONE_BRICK_WALL.withPropertiesOf(state) : null;
    }
    
    private BlockState maybeReplaceObsidian(final RandomSource random) {
        return (random.nextFloat() < 0.15f) ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : null;
    }
    
    private static BlockState getRandomFacingStairs(final RandomSource random, final Block stairsBlock) {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)stairsBlock.defaultBlockState()).setValue(StairBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random))).setValue(StairBlock.HALF, (Half)Util.getRandom((V[])Half.values(), random));
    }
    
    private BlockState getRandomBlock(final RandomSource random, final BlockState[] normalStates, final BlockState[] mossyStates) {
        return (random.nextFloat() < this.mossiness) ? getRandomBlock(random, mossyStates) : getRandomBlock(random, normalStates);
    }
    
    private static BlockState getRandomBlock(final RandomSource random, final BlockState[] states) {
        return states[random.nextInt(states.length)];
    }
    
    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.BLOCK_AGE;
    }
    
    static {
        CODEC = Codec.FLOAT.fieldOf("mossiness").xmap((Function<? super Object, ? extends BlockAgeProcessor>)BlockAgeProcessor::new, blockAgeProcessor -> blockAgeProcessor.mossiness);
        NON_MOSSY_REPLACEMENTS = new BlockState[] { Blocks.STONE_SLAB.defaultBlockState(), Blocks.STONE_BRICK_SLAB.defaultBlockState() };
    }
}
