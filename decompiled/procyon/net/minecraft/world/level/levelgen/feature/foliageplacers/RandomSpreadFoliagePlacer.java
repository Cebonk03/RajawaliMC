// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class RandomSpreadFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<RandomSpreadFoliagePlacer> CODEC;
    private final IntProvider foliageHeight;
    private final int leafPlacementAttempts;
    
    public RandomSpreadFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider foliageHeight, final int leafPlacementAttempts) {
        super(radius, offset);
        this.foliageHeight = foliageHeight;
        this.leafPlacementAttempts = leafPlacementAttempts;
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.RANDOM_SPREAD_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        final BlockPos blockPos = attachment.pos();
        final BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        for (int i = 0; i < this.leafPlacementAttempts; ++i) {
            mutableBlockPos.setWithOffset(blockPos, random.nextInt(foliageRadius) - random.nextInt(foliageRadius), random.nextInt(foliageHeight) - random.nextInt(foliageHeight), random.nextInt(foliageRadius) - random.nextInt(foliageRadius));
            FoliagePlacer.tryPlaceLeaf(level, blockSetter, random, config, mutableBlockPos);
        }
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return this.foliageHeight.sample(random);
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).and((Products.P2<RecordCodecBuilder.Mu<FoliagePlacer>, IntProvider, Integer>)instance.group(IntProvider.codec(1, 512).fieldOf("foliage_height").forGetter(randomSpreadFoliagePlacer -> randomSpreadFoliagePlacer.foliageHeight), Codec.intRange(0, 256).fieldOf("leaf_placement_attempts").forGetter(randomSpreadFoliagePlacer -> randomSpreadFoliagePlacer.leafPlacementAttempts))).apply(instance, RandomSpreadFoliagePlacer::new));
    }
}
