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

public class PineFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<PineFoliagePlacer> CODEC;
    private final IntProvider height;
    
    public PineFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider height) {
        super(radius, offset);
        this.height = height;
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.PINE_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        int i = 0;
        for (int i2 = offset; i2 >= offset - foliageHeight; --i2) {
            this.placeLeavesRow(level, blockSetter, random, config, attachment.pos(), i, i2, attachment.doubleTrunk());
            if (i >= 1 && i2 == offset - foliageHeight + 1) {
                --i;
            }
            else if (i < foliageRadius + attachment.radiusOffset()) {
                ++i;
            }
        }
    }
    
    @Override
    public int foliageRadius(final RandomSource random, final int radius) {
        return super.foliageRadius(random, radius) + random.nextInt(Math.max(radius + 1, 1));
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return this.height.sample(random);
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return localX == range && localZ == range && range > 0;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).and((App<RecordCodecBuilder.Mu<FoliagePlacer>, IntProvider>)IntProvider.codec(0, 24).fieldOf("height").forGetter(pineFoliagePlacer -> pineFoliagePlacer.height)).apply(instance, PineFoliagePlacer::new));
    }
}
