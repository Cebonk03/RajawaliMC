// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.sounds.SoundEvent;
import com.mojang.serialization.MapCodec;

public class WeatheringCopperChestBlock extends CopperChestBlock implements WeatheringCopper
{
    public static final MapCodec<WeatheringCopperChestBlock> CODEC;
    
    @Override
    public MapCodec<WeatheringCopperChestBlock> codec() {
        return WeatheringCopperChestBlock.CODEC;
    }
    
    public WeatheringCopperChestBlock(final WeatherState weatherState, final SoundEvent openSound, final SoundEvent closeSound, final Properties properties) {
        super(weatherState, openSound, closeSound, properties);
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return WeatheringCopper.getNext(state.getBlock()).isPresent();
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.getValue(ChestBlock.TYPE).equals(ChestType.RIGHT)) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final ChestBlockEntity chestBlockEntity) {
                if (chestBlockEntity.getEntitiesWithContainerOpen().isEmpty()) {
                    this.changeOverTime(state, level, pos, random);
                }
            }
        }
    }
    
    @Override
    public WeatherState getAge() {
        return this.getState();
    }
    
    @Override
    public boolean isWaxed() {
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeatherState.CODEC.fieldOf("weathering_state").forGetter(CopperChestBlock::getState), BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("open_sound").forGetter(ChestBlock::getOpenChestSound), BuiltInRegistries.SOUND_EVENT.byNameCodec().fieldOf("close_sound").forGetter(ChestBlock::getCloseChestSound), BlockBehaviour.propertiesCodec()).apply(instance, WeatheringCopperChestBlock::new));
    }
}
