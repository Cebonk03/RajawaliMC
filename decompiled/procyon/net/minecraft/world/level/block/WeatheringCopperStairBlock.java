// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;

public class WeatheringCopperStairBlock extends StairBlock implements WeatheringCopper
{
    public static final MapCodec<WeatheringCopperStairBlock> CODEC;
    private final WeatherState weatherState;
    
    @Override
    public MapCodec<WeatheringCopperStairBlock> codec() {
        return WeatheringCopperStairBlock.CODEC;
    }
    
    public WeatheringCopperStairBlock(final WeatherState weatherState, final BlockState baseState, final Properties properties) {
        super(baseState, properties);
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
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeatherState.CODEC.fieldOf("weathering_state").forGetter(ChangeOverTimeBlock::getAge), BlockState.CODEC.fieldOf("base_state").forGetter(weatheringCopperStairBlock -> weatheringCopperStairBlock.baseState), BlockBehaviour.propertiesCodec()).apply(instance, WeatheringCopperStairBlock::new));
    }
}
