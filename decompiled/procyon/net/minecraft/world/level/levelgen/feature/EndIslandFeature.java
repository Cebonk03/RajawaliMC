// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndIslandFeature extends Feature<NoneFeatureConfiguration>
{
    public EndIslandFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        float f = randomSource.nextInt(3) + 4.0f;
        for (int i = 0; f > 0.5f; f -= randomSource.nextInt(2) + 0.5f, --i) {
            for (int floor = Mth.floor(-f); floor <= Mth.ceil(f); ++floor) {
                for (int floor2 = Mth.floor(-f); floor2 <= Mth.ceil(f); ++floor2) {
                    if (floor * floor + floor2 * floor2 <= (f + 1.0f) * (f + 1.0f)) {
                        this.setBlock(worldGenLevel, blockPos.offset(floor, i, floor2), Blocks.END_STONE.defaultBlockState());
                    }
                }
            }
        }
        return true;
    }
}
