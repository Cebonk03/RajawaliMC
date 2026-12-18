// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;

public class RandomPatchFeature extends Feature<RandomPatchConfiguration>
{
    public RandomPatchFeature(final Codec<RandomPatchConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<RandomPatchConfiguration> context) {
        final RandomPatchConfiguration randomPatchConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        int i = 0;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final int i2 = randomPatchConfiguration.xzSpread() + 1;
        final int i3 = randomPatchConfiguration.ySpread() + 1;
        for (int i4 = 0; i4 < randomPatchConfiguration.tries(); ++i4) {
            mutableBlockPos.setWithOffset(blockPos, randomSource.nextInt(i2) - randomSource.nextInt(i2), randomSource.nextInt(i3) - randomSource.nextInt(i3), randomSource.nextInt(i2) - randomSource.nextInt(i2));
            if (randomPatchConfiguration.feature().value().place(worldGenLevel, context.chunkGenerator(), randomSource, mutableBlockPos)) {
                ++i;
            }
        }
        return i > 0;
    }
}
