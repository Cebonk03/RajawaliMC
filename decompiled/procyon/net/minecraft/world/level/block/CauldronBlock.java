// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.block.CauldronLevelChangeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class CauldronBlock extends AbstractCauldronBlock
{
    public static final MapCodec<CauldronBlock> CODEC;
    private static final float RAIN_FILL_CHANCE = 0.05f;
    private static final float POWDER_SNOW_FILL_CHANCE = 0.1f;
    
    public MapCodec<CauldronBlock> codec() {
        return CauldronBlock.CODEC;
    }
    
    public CauldronBlock(final Properties properties) {
        super(properties, CauldronInteraction.EMPTY);
    }
    
    @Override
    public boolean isFull(final BlockState state) {
        return false;
    }
    
    protected static boolean shouldHandlePrecipitation(final Level level, final Biome.Precipitation precipitation) {
        return (precipitation == Biome.Precipitation.RAIN) ? (level.getRandom().nextFloat() < 0.05f) : (precipitation == Biome.Precipitation.SNOW && level.getRandom().nextFloat() < 0.1f);
    }
    
    @Override
    public void handlePrecipitation(final BlockState state, final Level level, final BlockPos pos, final Biome.Precipitation precipitation) {
        if (shouldHandlePrecipitation(level, precipitation)) {
            if (precipitation == Biome.Precipitation.RAIN) {
                if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.WATER_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL, false)) {
                    return;
                }
                level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState());
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
            }
            else if (precipitation == Biome.Precipitation.SNOW) {
                if (!LayeredCauldronBlock.changeLevel(level, pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState(), null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL, false)) {
                    return;
                }
                level.setBlockAndUpdate(pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState());
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
            }
        }
    }
    
    @Override
    protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
        return true;
    }
    
    @Override
    protected void receiveStalactiteDrip(final BlockState state, final Level level, final BlockPos pos, final Fluid fluid) {
        if (fluid == Fluids.WATER) {
            final BlockState blockState = Blocks.WATER_CAULDRON.defaultBlockState();
            if (!LayeredCauldronBlock.changeLevel(level, pos, blockState, null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                return;
            }
            level.levelEvent(1047, pos, 0);
        }
        else if (fluid == Fluids.LAVA) {
            final BlockState blockState = Blocks.LAVA_CAULDRON.defaultBlockState();
            if (!LayeredCauldronBlock.changeLevel(level, pos, blockState, null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                return;
            }
            level.levelEvent(1046, pos, 0);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CauldronBlock::new);
    }
}
