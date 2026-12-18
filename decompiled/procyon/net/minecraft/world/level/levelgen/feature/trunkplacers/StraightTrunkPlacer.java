// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.serialization.MapCodec;

public class StraightTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<StraightTrunkPlacer> CODEC;
    
    public StraightTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.STRAIGHT_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        TrunkPlacer.setDirtAt(level, blockSetter, random, pos.below(), config);
        for (int i = 0; i < freeTreeHeight; ++i) {
            this.placeLog(level, blockSetter, random, pos.above(i), config);
        }
        return ImmutableList.of(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), 0, false));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).apply(instance, StraightTrunkPlacer::new));
    }
}
