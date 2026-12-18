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
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class CherryFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<CherryFoliagePlacer> CODEC;
    private final IntProvider height;
    private final float wideBottomLayerHoleChance;
    private final float cornerHoleChance;
    private final float hangingLeavesChance;
    private final float hangingLeavesExtensionChance;
    
    public CherryFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider height, final float wideBottomLayerHoleChance, final float cornerHoleChance, final float hangingLeavesChance, final float hangingLeavesExtensionChance) {
        super(radius, offset);
        this.height = height;
        this.wideBottomLayerHoleChance = wideBottomLayerHoleChance;
        this.cornerHoleChance = cornerHoleChance;
        this.hangingLeavesChance = hangingLeavesChance;
        this.hangingLeavesExtensionChance = hangingLeavesExtensionChance;
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.CHERRY_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        final boolean doubleTrunk = attachment.doubleTrunk();
        final BlockPos blockPos = attachment.pos().above(offset);
        final int i = foliageRadius + attachment.radiusOffset() - 1;
        this.placeLeavesRow(level, blockSetter, random, config, blockPos, i - 2, foliageHeight - 3, doubleTrunk);
        this.placeLeavesRow(level, blockSetter, random, config, blockPos, i - 1, foliageHeight - 4, doubleTrunk);
        for (int i2 = foliageHeight - 5; i2 >= 0; --i2) {
            this.placeLeavesRow(level, blockSetter, random, config, blockPos, i, i2, doubleTrunk);
        }
        this.placeLeavesRowWithHangingLeavesBelow(level, blockSetter, random, config, blockPos, i, -1, doubleTrunk, this.hangingLeavesChance, this.hangingLeavesExtensionChance);
        this.placeLeavesRowWithHangingLeavesBelow(level, blockSetter, random, config, blockPos, i - 1, -2, doubleTrunk, this.hangingLeavesChance, this.hangingLeavesExtensionChance);
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return this.height.sample(random);
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        if (localY == -1 && (localX == range || localZ == range) && random.nextFloat() < this.wideBottomLayerHoleChance) {
            return true;
        }
        final boolean flag = localX == range && localZ == range;
        final boolean flag2 = range > 2;
        return flag2 ? (flag || (localX + localZ > range * 2 - 2 && random.nextFloat() < this.cornerHoleChance)) : (flag && random.nextFloat() < this.cornerHoleChance);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).and((Products.P5<RecordCodecBuilder.Mu<FoliagePlacer>, IntProvider, Float, Float, Float, Float>)instance.group(IntProvider.codec(4, 16).fieldOf("height").forGetter(cherryFoliagePlacer -> cherryFoliagePlacer.height), Codec.floatRange(0.0f, 1.0f).fieldOf("wide_bottom_layer_hole_chance").forGetter(cherryFoliagePlacer -> cherryFoliagePlacer.wideBottomLayerHoleChance), Codec.floatRange(0.0f, 1.0f).fieldOf("corner_hole_chance").forGetter(cherryFoliagePlacer -> cherryFoliagePlacer.wideBottomLayerHoleChance), Codec.floatRange(0.0f, 1.0f).fieldOf("hanging_leaves_chance").forGetter(cherryFoliagePlacer -> cherryFoliagePlacer.hangingLeavesChance), Codec.floatRange(0.0f, 1.0f).fieldOf("hanging_leaves_extension_chance").forGetter(cherryFoliagePlacer -> cherryFoliagePlacer.hangingLeavesExtensionChance))).apply(instance, CherryFoliagePlacer::new));
    }
}
