// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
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

public class GiantTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<GiantTrunkPlacer> CODEC;
    
    public GiantTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.GIANT_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        final BlockPos blockPos = pos.below();
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos, config);
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos.east(), config);
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos.south(), config);
        TrunkPlacer.setDirtAt(level, blockSetter, random, blockPos.south().east(), config);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < freeTreeHeight; ++i) {
            this.placeLogIfFreeWithOffset(level, blockSetter, random, mutableBlockPos, config, pos, 0, i, 0);
            if (i < freeTreeHeight - 1) {
                this.placeLogIfFreeWithOffset(level, blockSetter, random, mutableBlockPos, config, pos, 1, i, 0);
                this.placeLogIfFreeWithOffset(level, blockSetter, random, mutableBlockPos, config, pos, 1, i, 1);
                this.placeLogIfFreeWithOffset(level, blockSetter, random, mutableBlockPos, config, pos, 0, i, 1);
            }
        }
        return ImmutableList.of(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), 0, true));
    }
    
    private void placeLogIfFreeWithOffset(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos.MutableBlockPos pos, final TreeConfiguration config, final BlockPos offsetPos, final int offsetX, final int offsetY, final int offsetZ) {
        pos.setWithOffset(offsetPos, offsetX, offsetY, offsetZ);
        this.placeLogIfFree(level, blockSetter, random, pos, config);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).apply(instance, GiantTrunkPlacer::new));
    }
}
