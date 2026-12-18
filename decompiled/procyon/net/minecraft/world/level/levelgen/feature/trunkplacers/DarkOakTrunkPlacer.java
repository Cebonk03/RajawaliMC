// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.core.Direction;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.serialization.MapCodec;

public class DarkOakTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<DarkOakTrunkPlacer> CODEC;
    
    public DarkOakTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.DARK_OAK_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        final List<FoliagePlacer.FoliageAttachment> list = (List<FoliagePlacer.FoliageAttachment>)Lists.newArrayList();
        final BlockPos blockPos = pos.below();
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos, config);
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos.east(), config);
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos.south(), config);
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos.south().east(), config);
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        final int i = freeTreeHeight - random.nextInt(4);
        int i2 = 2 - random.nextInt(3);
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        int i3 = x;
        int i4 = z;
        final int i5 = y + freeTreeHeight - 1;
        for (int i6 = 0; i6 < freeTreeHeight; ++i6) {
            if (i6 >= i && i2 > 0) {
                i3 += randomDirection.getStepX();
                i4 += randomDirection.getStepZ();
                --i2;
            }
            final int i7 = y + i6;
            final BlockPos blockPos2 = new BlockPos(i3, i7, i4);
            if (TreeFeature.isAirOrLeaves(level, blockPos2)) {
                this.placeLog(level, blockSetter, random, blockPos2, config);
                this.placeLog(level, blockSetter, random, blockPos2.east(), config);
                this.placeLog(level, blockSetter, random, blockPos2.south(), config);
                this.placeLog(level, blockSetter, random, blockPos2.east().south(), config);
            }
        }
        list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(i3, i5, i4), 0, true));
        for (int i6 = -1; i6 <= 2; ++i6) {
            for (int i7 = -1; i7 <= 2; ++i7) {
                if ((i6 < 0 || i6 > 1 || i7 < 0 || i7 > 1) && random.nextInt(3) <= 0) {
                    for (int i8 = random.nextInt(3) + 2, i9 = 0; i9 < i8; ++i9) {
                        this.placeLog(level, blockSetter, random, new BlockPos(x + i6, i5 - i9 - 1, z + i7), config);
                    }
                    list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(x + i6, i5, z + i7), 0, false));
                }
            }
        }
        return list;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).apply(instance, DarkOakTrunkPlacer::new));
    }
}
