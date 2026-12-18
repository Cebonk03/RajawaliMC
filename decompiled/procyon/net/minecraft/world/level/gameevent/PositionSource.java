// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public interface PositionSource
{
    public static final Codec<PositionSource> CODEC = BuiltInRegistries.POSITION_SOURCE_TYPE.byNameCodec().dispatch((Function<? super PositionSource, ? extends PositionSourceType<?>>)PositionSource::getType, (Function<? super PositionSourceType<?>, ? extends MapCodec<? extends PositionSource>>)PositionSourceType::codec);
    public static final StreamCodec<RegistryFriendlyByteBuf, PositionSource> STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.POSITION_SOURCE_TYPE).dispatch((Function<? super PositionSource, ?>)PositionSource::getType, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends PositionSource>>)PositionSourceType::streamCodec);
    
    Optional<Vec3> getPosition(final Level p0);
    
    PositionSourceType<? extends PositionSource> getType();
}
