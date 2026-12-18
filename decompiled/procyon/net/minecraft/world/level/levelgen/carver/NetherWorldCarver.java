// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableBoolean;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import java.util.function.Function;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.util.RandomSource;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.material.Fluids;
import com.mojang.serialization.Codec;

public class NetherWorldCarver extends CaveWorldCarver
{
    public NetherWorldCarver(final Codec<CaveCarverConfiguration> codec) {
        super(codec);
        super.liquids = ImmutableSet.of(Fluids.LAVA, Fluids.WATER);
    }
    
    @Override
    protected int getCaveBound() {
        return 10;
    }
    
    @Override
    protected float getThickness(final RandomSource random) {
        return (random.nextFloat() * 2.0f + random.nextFloat()) * 2.0f;
    }
    
    @Override
    protected double getYScale() {
        return 5.0;
    }
    
    @Override
    protected boolean carveBlock(final CarvingContext context, final CaveCarverConfiguration config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeGetter, final CarvingMask carvingMask, final BlockPos.MutableBlockPos pos, final BlockPos.MutableBlockPos checkPos, final Aquifer aquifer, final MutableBoolean reachedSurface) {
        if (this.canReplaceBlock(config, chunk.getBlockState(pos))) {
            BlockState blockState;
            if (pos.getY() <= context.getMinGenY() + 31) {
                blockState = WorldCarver.LAVA.createLegacyBlock();
            }
            else {
                blockState = WorldCarver.CAVE_AIR;
            }
            chunk.setBlockState(pos, blockState);
            return true;
        }
        return false;
    }
}
