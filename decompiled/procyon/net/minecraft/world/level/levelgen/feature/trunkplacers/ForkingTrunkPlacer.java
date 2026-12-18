// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;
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

public class ForkingTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<ForkingTrunkPlacer> CODEC;
    
    public ForkingTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.FORKING_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        TrunkPlacer.setDirtAt(level, blockSetter, random, pos.below(), config);
        final List<FoliagePlacer.FoliageAttachment> list = (List<FoliagePlacer.FoliageAttachment>)Lists.newArrayList();
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        final int i = freeTreeHeight - random.nextInt(4) - 1;
        int i2 = 3 - random.nextInt(3);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int x = pos.getX();
        int z = pos.getZ();
        OptionalInt optionalInt = OptionalInt.empty();
        for (int i3 = 0; i3 < freeTreeHeight; ++i3) {
            final int i4 = pos.getY() + i3;
            if (i3 >= i && i2 > 0) {
                x += randomDirection.getStepX();
                z += randomDirection.getStepZ();
                --i2;
            }
            if (this.placeLog(level, blockSetter, random, mutableBlockPos.set(x, i4, z), config)) {
                optionalInt = OptionalInt.of(i4 + 1);
            }
        }
        if (optionalInt.isPresent()) {
            list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(x, optionalInt.getAsInt(), z), 1, false));
        }
        x = pos.getX();
        z = pos.getZ();
        final Direction randomDirection2 = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        if (randomDirection2 != randomDirection) {
            final int i3x = i - random.nextInt(2) - 1;
            int i5 = 1 + random.nextInt(3);
            optionalInt = OptionalInt.empty();
            for (int i6 = i3x; i6 < freeTreeHeight && i5 > 0; ++i6, --i5) {
                if (i6 >= 1) {
                    final int i7 = pos.getY() + i6;
                    x += randomDirection2.getStepX();
                    z += randomDirection2.getStepZ();
                    if (this.placeLog(level, blockSetter, random, mutableBlockPos.set(x, i7, z), config)) {
                        optionalInt = OptionalInt.of(i7 + 1);
                    }
                }
            }
            if (optionalInt.isPresent()) {
                list.add(new FoliagePlacer.FoliageAttachment(new BlockPos(x, optionalInt.getAsInt(), z), 0, false));
            }
        }
        return list;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).apply(instance, ForkingTrunkPlacer::new));
    }
}
