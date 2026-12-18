// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import java.util.function.Function;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.core.Direction;
import java.util.ArrayList;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.valueproviders.UniformInt;
import com.mojang.serialization.Codec;

public class CherryTrunkPlacer extends TrunkPlacer
{
    private static final Codec<UniformInt> BRANCH_START_CODEC;
    public static final MapCodec<CherryTrunkPlacer> CODEC;
    private final IntProvider branchCount;
    private final IntProvider branchHorizontalLength;
    private final UniformInt branchStartOffsetFromTop;
    private final UniformInt secondBranchStartOffsetFromTop;
    private final IntProvider branchEndOffsetFromTop;
    
    public CherryTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB, final IntProvider branchCount, final IntProvider branchHorizontalLength, final UniformInt branchStartOffsetFromTop, final IntProvider branchEndOffsetFromTop) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchCount = branchCount;
        this.branchHorizontalLength = branchHorizontalLength;
        this.branchStartOffsetFromTop = branchStartOffsetFromTop;
        this.secondBranchStartOffsetFromTop = UniformInt.of(branchStartOffsetFromTop.getMinValue(), branchStartOffsetFromTop.getMaxValue() - 1);
        this.branchEndOffsetFromTop = branchEndOffsetFromTop;
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.CHERRY_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        TrunkPlacer.setDirtAt(level, blockSetter, random, pos.below(), config);
        final int max = Math.max(0, freeTreeHeight - 1 + this.branchStartOffsetFromTop.sample(random));
        int max2 = Math.max(0, freeTreeHeight - 1 + this.secondBranchStartOffsetFromTop.sample(random));
        if (max2 >= max) {
            ++max2;
        }
        final int i = this.branchCount.sample(random);
        final boolean flag = i == 3;
        final boolean flag2 = i >= 2;
        int i2;
        if (flag) {
            i2 = freeTreeHeight;
        }
        else if (flag2) {
            i2 = Math.max(max, max2) + 1;
        }
        else {
            i2 = max + 1;
        }
        for (int i3 = 0; i3 < i2; ++i3) {
            this.placeLog(level, blockSetter, random, pos.above(i3), config);
        }
        final List<FoliagePlacer.FoliageAttachment> list = new ArrayList<FoliagePlacer.FoliageAttachment>();
        if (flag) {
            list.add(new FoliagePlacer.FoliageAttachment(pos.above(i2), 0, false));
        }
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        final Function<BlockState, BlockState> function = (Function<BlockState, BlockState>)(blockState -> ((StateHolder<O, BlockState>)blockState).trySetValue(RotatedPillarBlock.AXIS, randomDirection.getAxis()));
        list.add(this.generateBranch(level, blockSetter, random, freeTreeHeight, pos, config, function, randomDirection, max, max < i2 - 1, mutableBlockPos));
        if (flag2) {
            list.add(this.generateBranch(level, blockSetter, random, freeTreeHeight, pos, config, function, randomDirection.getOpposite(), max2, max2 < i2 - 1, mutableBlockPos));
        }
        return list;
    }
    
    private FoliagePlacer.FoliageAttachment generateBranch(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config, final Function<BlockState, BlockState> propertySetter, final Direction direction, final int secondBranchStartOffsetFromTop, final boolean doubleBranch, final BlockPos.MutableBlockPos currentPos) {
        currentPos.set(pos).move(Direction.UP, secondBranchStartOffsetFromTop);
        final int i = freeTreeHeight - 1 + this.branchEndOffsetFromTop.sample(random);
        final boolean flag = doubleBranch || i < secondBranchStartOffsetFromTop;
        final int i2 = this.branchHorizontalLength.sample(random) + (flag ? 1 : 0);
        final BlockPos blockPos = pos.relative(direction, i2).above(i);
        for (int i3 = flag ? 2 : 1, i4 = 0; i4 < i3; ++i4) {
            this.placeLog(level, blockSetter, random, currentPos.move(direction), config, propertySetter);
        }
        final Direction direction2 = (blockPos.getY() > currentPos.getY()) ? Direction.UP : Direction.DOWN;
        while (true) {
            final int i5 = currentPos.distManhattan(blockPos);
            if (i5 == 0) {
                break;
            }
            final float f = Math.abs(blockPos.getY() - currentPos.getY()) / (float)i5;
            final boolean flag2 = random.nextFloat() < f;
            currentPos.move(flag2 ? direction2 : direction);
            this.placeLog(level, blockSetter, random, currentPos, config, flag2 ? Function.identity() : propertySetter);
        }
        return new FoliagePlacer.FoliageAttachment(blockPos.above(), 0, false);
    }
    
    static {
        BRANCH_START_CODEC = UniformInt.CODEC.codec().validate(uniformInt -> (uniformInt.getMaxValue() - uniformInt.getMinValue() < 1) ? DataResult.error(() -> "Need at least 2 blocks variation for the branch starts to fit both branches") : DataResult.success(uniformInt));
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).and((Products.P4<RecordCodecBuilder.Mu<TrunkPlacer>, IntProvider, IntProvider, UniformInt, IntProvider>)instance.group(IntProvider.codec(1, 3).fieldOf("branch_count").forGetter(trunkPlacer -> trunkPlacer.branchCount), IntProvider.codec(2, 16).fieldOf("branch_horizontal_length").forGetter(trunkPlacer -> trunkPlacer.branchHorizontalLength), IntProvider.validateCodec(-16, 0, CherryTrunkPlacer.BRANCH_START_CODEC).fieldOf("branch_start_offset_from_top").forGetter(trunkPlacer -> trunkPlacer.branchStartOffsetFromTop), IntProvider.codec(-16, 16).fieldOf("branch_end_offset_from_top").forGetter(trunkPlacer -> trunkPlacer.branchEndOffsetFromTop))).apply(instance, CherryTrunkPlacer::new));
    }
}
