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

public class AcaciaFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<AcaciaFoliagePlacer> CODEC;
    
    public AcaciaFoliagePlacer(final IntProvider radius, final IntProvider offset) {
        super(radius, offset);
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.ACACIA_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        final boolean doubleTrunk = attachment.doubleTrunk();
        final BlockPos blockPos = attachment.pos().above(offset);
        this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + attachment.radiusOffset(), -1 - foliageHeight, doubleTrunk);
        this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius - 1, -foliageHeight, doubleTrunk);
        this.placeLeavesRow(level, blockSetter, random, config, blockPos, foliageRadius + attachment.radiusOffset() - 1, 0, doubleTrunk);
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return 0;
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return (localY == 0) ? ((localX > 1 || localZ > 1) && localX != 0 && localZ != 0) : (localX == range && localZ == range && range > 0);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).apply(instance, AcaciaFoliagePlacer::new));
    }
}
