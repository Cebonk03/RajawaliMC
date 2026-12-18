// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.numbers;

import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public class NumberFormatTypes
{
    public static final MapCodec<NumberFormat> MAP_CODEC;
    public static final Codec<NumberFormat> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, NumberFormat> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<NumberFormat>> OPTIONAL_STREAM_CODEC;
    
    public static NumberFormatType<?> bootstrap(final Registry<NumberFormatType<?>> registry) {
        Registry.register(registry, "blank", BlankFormat.TYPE);
        Registry.register(registry, "styled", StyledFormat.TYPE);
        return Registry.register(registry, "fixed", FixedFormat.TYPE);
    }
    
    static {
        MAP_CODEC = BuiltInRegistries.NUMBER_FORMAT_TYPE.byNameCodec().dispatchMap((Function<? super NumberFormat, ? extends NumberFormatType<?>>)NumberFormat::type, (Function<? super NumberFormatType<?>, ? extends MapCodec<? extends NumberFormat>>)NumberFormatType::mapCodec);
        CODEC = NumberFormatTypes.MAP_CODEC.codec();
        STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.NUMBER_FORMAT_TYPE).dispatch((Function<? super NumberFormat, ?>)NumberFormat::type, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends NumberFormat>>)NumberFormatType::streamCodec);
        OPTIONAL_STREAM_CODEC = NumberFormatTypes.STREAM_CODEC.apply(ByteBufCodecs::optional);
    }
}
