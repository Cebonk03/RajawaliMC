// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class MegaPineFoliagePlacer extends FoliagePlacer
{
    public static final MapCodec<MegaPineFoliagePlacer> CODEC;
    private final IntProvider crownHeight;
    
    public MegaPineFoliagePlacer(final IntProvider radius, final IntProvider offset, final IntProvider crownHeight) {
        super(radius, offset);
        this.crownHeight = crownHeight;
    }
    
    @Override
    protected FoliagePlacerType<?> type() {
        return FoliagePlacerType.MEGA_PINE_FOLIAGE_PLACER;
    }
    
    @Override
    protected void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius, final int offset) {
        final BlockPos blockPos = attachment.pos();
        int i = 0;
        for (int i2 = blockPos.getY() - foliageHeight + offset; i2 <= blockPos.getY() + offset; ++i2) {
            final int i3 = blockPos.getY() - i2;
            final int i4 = foliageRadius + attachment.radiusOffset() + Mth.floor(i3 / (float)foliageHeight * 3.5f);
            int i5;
            if (i3 > 0 && i4 == i && (i2 & 0x1) == 0x0) {
                i5 = i4 + 1;
            }
            else {
                i5 = i4;
            }
            this.placeLeavesRow(level, blockSetter, random, config, new BlockPos(blockPos.getX(), i2, blockPos.getZ()), i5, 0, attachment.doubleTrunk());
            i = i4;
        }
    }
    
    @Override
    public int foliageHeight(final RandomSource random, final int height, final TreeConfiguration config) {
        return this.crownHeight.sample(random);
    }
    
    @Override
    protected boolean shouldSkipLocation(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        return localX + localZ >= 7 || localX * localX + localZ * localZ > range * range;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> FoliagePlacer.foliagePlacerParts((RecordCodecBuilder.Instance<FoliagePlacer>)instance).and((App<RecordCodecBuilder.Mu<FoliagePlacer>, IntProvider>)IntProvider.codec(0, 24).fieldOf("crown_height").forGetter(megaPineFoliagePlacer -> megaPineFoliagePlacer.crownHeight)).apply(instance, MegaPineFoliagePlacer::new));
    }
}
