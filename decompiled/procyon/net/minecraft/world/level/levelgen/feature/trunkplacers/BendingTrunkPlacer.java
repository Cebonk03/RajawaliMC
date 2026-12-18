// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import com.google.common.collect.Lists;
import net.minecraft.core.Direction;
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

public class BendingTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<BendingTrunkPlacer> CODEC;
    private final int minHeightForLeaves;
    private final IntProvider bendLength;
    
    public BendingTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB, final int minHeightForLeaves, final IntProvider bendLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.minHeightForLeaves = minHeightForLeaves;
        this.bendLength = bendLength;
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.BENDING_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        final int i = freeTreeHeight - 1;
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        final BlockPos blockPos = mutableBlockPos.below();
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos, config);
        final List<FoliagePlacer.FoliageAttachment> list = (List<FoliagePlacer.FoliageAttachment>)Lists.newArrayList();
        for (int i2 = 0; i2 <= i; ++i2) {
            if (i2 + 1 >= i + random.nextInt(2)) {
                mutableBlockPos.move(randomDirection);
            }
            if (TreeFeature.validTreePos(level, mutableBlockPos)) {
                this.placeLog(level, blockSetter, random, mutableBlockPos, config);
            }
            if (i2 >= this.minHeightForLeaves) {
                list.add(new FoliagePlacer.FoliageAttachment(mutableBlockPos.immutable(), 0, false));
            }
            mutableBlockPos.move(Direction.UP);
        }
        for (int i2 = this.bendLength.sample(random), i3 = 0; i3 <= i2; ++i3) {
            if (TreeFeature.validTreePos(level, mutableBlockPos)) {
                this.placeLog(level, blockSetter, random, mutableBlockPos, config);
            }
            list.add(new FoliagePlacer.FoliageAttachment(mutableBlockPos.immutable(), 0, false));
            mutableBlockPos.move(randomDirection);
        }
        return list;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).and((Products.P2<RecordCodecBuilder.Mu<TrunkPlacer>, Integer, IntProvider>)instance.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("min_height_for_leaves", 1).forGetter(trunkPlacer -> trunkPlacer.minHeightForLeaves), IntProvider.codec(1, 64).fieldOf("bend_length").forGetter(trunkPlacer -> trunkPlacer.bendLength))).apply(instance, BendingTrunkPlacer::new));
    }
}
