// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.SharedConstants;

public final class OreVeinifier
{
    private static final float VEININESS_THRESHOLD = 0.4f;
    private static final int EDGE_ROUNDOFF_BEGIN = 20;
    private static final double MAX_EDGE_ROUNDOFF = 0.2;
    private static final float VEIN_SOLIDNESS = 0.7f;
    private static final float MIN_RICHNESS = 0.1f;
    private static final float MAX_RICHNESS = 0.3f;
    private static final float MAX_RICHNESS_THRESHOLD = 0.6f;
    private static final float CHANCE_OF_RAW_ORE_BLOCK = 0.02f;
    private static final float SKIP_ORE_IF_GAP_NOISE_IS_BELOW = -0.3f;
    
    private OreVeinifier() {
    }
    
    protected static NoiseChunk.BlockStateFiller create(final DensityFunction veinToggle, final DensityFunction veinRidged, final DensityFunction veinGap, final PositionalRandomFactory random) {
        final BlockState blockState = SharedConstants.DEBUG_ORE_VEINS ? Blocks.AIR.defaultBlockState() : null;
        return context -> {
            final double d = veinToggle.compute(context);
            final int i = context.blockY();
            final VeinType veinType = (d > 0.0) ? VeinType.COPPER : VeinType.IRON;
            final double abs = Math.abs(d);
            final int i2 = veinType.maxY - i;
            final int i3 = i - veinType.minY;
            if (i3 >= 0 && i2 >= 0) {
                final int min = Math.min(i2, i3);
                final double d2 = Mth.clampedMap(min, 0.0, 20.0, -0.2, 0.0);
                if (abs + d2 < 0.4000000059604645) {
                    return blockState;
                }
                else {
                    final RandomSource randomSource = random.at(context.blockX(), i, context.blockZ());
                    if (randomSource.nextFloat() > 0.7f) {
                        return blockState;
                    }
                    else if (veinRidged.compute(context) >= 0.0) {
                        return blockState;
                    }
                    else {
                        final double d3 = Mth.clampedMap(abs, 0.4000000059604645, 0.6000000238418579, 0.10000000149011612, 0.30000001192092896);
                        if (randomSource.nextFloat() < d3 && veinGap.compute(context) > -0.30000001192092896) {
                            return (randomSource.nextFloat() < 0.02f) ? veinType.rawOreBlock : veinType.ore;
                        }
                        else {
                            return SharedConstants.DEBUG_ORE_VEINS ? Blocks.OAK_BUTTON.defaultBlockState() : veinType.filler;
                        }
                    }
                }
            }
            else {
                return blockState;
            }
        };
    }
    
    protected enum VeinType
    {
        COPPER(Blocks.COPPER_ORE.defaultBlockState(), Blocks.RAW_COPPER_BLOCK.defaultBlockState(), Blocks.GRANITE.defaultBlockState(), 0, 50), 
        IRON(Blocks.DEEPSLATE_IRON_ORE.defaultBlockState(), Blocks.RAW_IRON_BLOCK.defaultBlockState(), Blocks.TUFF.defaultBlockState(), -60, -8);
        
        final BlockState ore;
        final BlockState rawOreBlock;
        final BlockState filler;
        protected final int minY;
        protected final int maxY;
        
        private VeinType(final BlockState ore, final BlockState rawOreBlock, final BlockState filler, final int minY, final int maxY) {
            this.ore = ore;
            this.rawOreBlock = rawOreBlock;
            this.filler = filler;
            this.minY = minY;
            this.maxY = maxY;
        }
    }
}
