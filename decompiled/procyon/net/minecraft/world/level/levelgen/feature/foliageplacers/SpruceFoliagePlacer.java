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

public class SpruceFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<SpruceFoliagePlacer> CODEC;
    private final IntProvider trunkHeight;
    
    public SpruceFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider trunkHeight) {
        super(radius, offset);
        this.trunkHeight = trunkHeight;
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.SPRUCE_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        final BlockPos blockPos = attachment.pos();
        int randomInt = random.nextInt(2);
        int i = 1;
        int i2 = 0;
        for (int i3 = offset; i3 >= -foliageHeight; --i3) {
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, randomInt, i3, attachment.doubleTrunk());
            if (randomInt >= i) {
                randomInt = i2;
                i2 = 1;
                i = Math.min(i + 1, foliageRadius + attachment.radiusOffset());
            }
            else {
                ++randomInt;
            }
        }
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return Math.max(4, height - this.trunkHeight.sample(random));
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return localX == range && localZ == range && range > 0;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).and((App<RecordCodecBuilder.Mu<FoliagePlacer>, IntProvider>)IntProvider.codec(0, 24).fieldOf("trunk_height").forGetter(spruceFoliagePlacer -> spruceFoliagePlacer.trunkHeight)).apply(instance, SpruceFoliagePlacer::new));
    }
}
