// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import com.mojang.serialization.DataResult;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.gameevent.PositionSource;
import com.mojang.serialization.Codec;

public class VibrationParticleOption implements ParticleOptions
{
    private static final Codec<PositionSource> SAFE_POSITION_SOURCE_CODEC;
    public static final MapCodec<VibrationParticleOption> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, VibrationParticleOption> STREAM_CODEC;
    private final PositionSource destination;
    private final int arrivalInTicks;
    
    public VibrationParticleOption(final PositionSource destination, final int arrivalInTicks) {
        this.destination = destination;
        this.arrivalInTicks = arrivalInTicks;
    }
    
    @Override
    public ParticleType<VibrationParticleOption> getType() {
        return ParticleTypes.VIBRATION;
    }
    
    public PositionSource getDestination() {
        return this.destination;
    }
    
    public int getArrivalInTicks() {
        return this.arrivalInTicks;
    }
    
    static {
        SAFE_POSITION_SOURCE_CODEC = PositionSource.CODEC.validate(positionSource -> (positionSource instanceof EntityPositionSource) ? DataResult.error(() -> "Entity position sources are not allowed") : DataResult.success(positionSource));
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(VibrationParticleOption.SAFE_POSITION_SOURCE_CODEC.fieldOf("destination").forGetter(VibrationParticleOption::getDestination), Codec.INT.fieldOf("arrival_in_ticks").forGetter(VibrationParticleOption::getArrivalInTicks)).apply(instance, VibrationParticleOption::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, PositionSource>)PositionSource.STREAM_CODEC, VibrationParticleOption::getDestination, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, VibrationParticleOption::getArrivalInTicks, VibrationParticleOption::new);
    }
}
