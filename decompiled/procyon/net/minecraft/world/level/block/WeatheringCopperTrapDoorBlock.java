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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import com.mojang.serialization.MapCodec;

public class WeatheringCopperTrapDoorBlock extends TrapDoorBlock implements WeatheringCopper
{
    public static final MapCodec<WeatheringCopperTrapDoorBlock> CODEC;
    private final WeatherState weatherState;
    
    @Override
    public MapCodec<WeatheringCopperTrapDoorBlock> codec() {
        return WeatheringCopperTrapDoorBlock.CODEC;
    }
    
    protected WeatheringCopperTrapDoorBlock(final BlockSetType type, final WeatherState weatherState, final Properties properties) {
        super(type, properties);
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
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(TrapDoorBlock::getType), WeatherState.CODEC.fieldOf("weathering_state").forGetter(WeatheringCopperTrapDoorBlock::getAge), BlockBehaviour.propertiesCodec()).apply(instance, WeatheringCopperTrapDoorBlock::new));
    }
}
