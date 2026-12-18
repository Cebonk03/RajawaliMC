// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class BushFoliagePlacer extends BlobFoliagePlacer
{
    public static final MapCodec<BushFoliagePlacer> CODEC;
    
    public BushFoliagePlacer(final IntProvider radius, final IntProvider offset, final int height) {
        super(radius, offset, height);
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.BUSH_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        for (int i = offset; i >= offset - foliageHeight; --i) {
            final int i2 = foliageRadius + attachment.radiusOffset() - 1 - i;
            this.placeLeavesRow(level, blockSetter, random, config, attachment.pos(), i2, i, attachment.doubleTrunk());
        }
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return localX == range && localZ == range && random.nextInt(2) == 0;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> BlobFoliagePlacer.blobParts((RecordCodecBuilder.Instance<BlobFoliagePlacer>)instance).apply(instance, BushFoliagePlacer::new));
    }
}
