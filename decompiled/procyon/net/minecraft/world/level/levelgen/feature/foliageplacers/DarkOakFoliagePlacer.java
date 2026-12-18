// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class DarkOakFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<DarkOakFoliagePlacer> CODEC;
    
    public DarkOakFoliagePlacer(final IntProvider radius, final IntProvider offset) {
        super(radius, offset);
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.DARK_OAK_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        final BlockPos blockPos = attachment.pos().above(offset);
        final boolean doubleTrunk = attachment.doubleTrunk();
        if (doubleTrunk) {
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + 2, -1, doubleTrunk);
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + 3, 0, doubleTrunk);
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + 2, 1, doubleTrunk);
            if (random.nextBoolean()) {
                this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius, 2, doubleTrunk);
            }
        }
        else {
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + 2, -1, doubleTrunk);
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + 1, 0, doubleTrunk);
        }
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return 4;
    }
    
    @Override
    protected boolean shouldSkipLocationSigned(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return (localY == 0 && large && (localX == -range || localX >= range) && (localZ == -range || localZ >= range)) || super.shouldSkipLocationSigned(random, localX, localY, localZ, range, large);
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return (localY == -1 && !large) ? (localX == range && localZ == range) : (localY == 1 && localX + localZ > range * 2 - 2);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).apply(instance, DarkOakFoliagePlacer::new));
    }
}
