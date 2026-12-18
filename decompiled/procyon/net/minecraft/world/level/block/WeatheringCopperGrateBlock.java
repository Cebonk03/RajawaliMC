// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class WeatheringCopperGrateBlock extends WaterloggedTransparentBlock implements WeatheringCopper
{
    public static final MapCodec<WeatheringCopperGrateBlock> CODEC;
    private final WeatherState weatherState;
    
    @Override
    protected MapCodec<WeatheringCopperGrateBlock> codec() {
        return WeatheringCopperGrateBlock.CODEC;
    }
    
    protected WeatheringCopperGrateBlock(final WeatherState weatherState, final Properties properties) {
        super(properties);
        this.weatherState = weatherState;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        this.changeOverTime(state, level, pos, random);
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return WeatheringCopper.getNext(state.getBlock()).isPresent();
    }
    
    @Override
    public WeatherState getAge() {
        return this.weatherState;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeatherState.CODEC.fieldOf("weathering_state").forGetter(WeatheringCopperGrateBlock::getAge), BlockBehaviour.propertiesCodec()).apply(instance, WeatheringCopperGrateBlock::new));
    }
}
