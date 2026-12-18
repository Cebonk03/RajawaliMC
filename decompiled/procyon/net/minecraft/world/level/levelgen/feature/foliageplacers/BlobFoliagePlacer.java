// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;

public class BlobFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<BlobFoliagePlacer> CODEC;
    protected final int height;
    
    protected static <P extends BlobFoliagePlacer> Products.P3<RecordCodecBuilder.Mu<P>, IntProvider, IntProvider, Integer> blobParts(final RecordCodecBuilder.Instance<P> instance) {
        return FoliagePlacer.foliagePlacerParts(instance).and((App<RecordCodecBuilder.Mu<P>, Integer>)Codec.intRange(0, 16).fieldOf("height").forGetter(blobFoliagePlacer -> blobFoliagePlacer.height));
    }
    
    public BlobFoliagePlacer(final IntProvider radius, final IntProvider offset, final int height) {
        super(radius, offset);
        this.height = height;
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.BLOB_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        for (int i = offset; i >= offset - foliageHeight; --i) {
            final int max = Math.max(foliageRadius + attachment.radiusOffset() - 1 - i / 2, 0);
            this.placeLeavesRow(level, blockSetter, random, config, attachment.pos(), max, i, attachment.doubleTrunk());
        }
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return this.height;
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return localX == range && localZ == range && (random.nextInt(2) == 0 || localY == 0);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> blobParts((RecordCodecBuilder.Instance<BlobFoliagePlacer>)instance).apply(instance, BlobFoliagePlacer::new));
    }
}
