// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.numbers;

import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

record FixedFormat(Component value) implements NumberFormat {
    public static final NumberFormatType<FixedFormat> TYPE;
    
    @Override
    public MutableComponent format(final int number) {
        return this.value.copy();
    }
    
    @Override
    public NumberFormatType<FixedFormat> type() {
        return FixedFormat.TYPE;
    }
    
    static {
        TYPE = new NumberFormatType<FixedFormat>() {
            private static final MapCodec<FixedFormat> CODEC;
            private static final StreamCodec<RegistryFriendlyByteBuf, FixedFormat> STREAM_CODEC;
            
            @Override
            public MapCodec<FixedFormat> mapCodec() {
                return FixedFormat$1.CODEC;
            }
            
            @Override
            public StreamCodec<RegistryFriendlyByteBuf, FixedFormat> streamCodec() {
                return FixedFormat$1.STREAM_CODEC;
            }
            
            static {
                CODEC = ComponentSerialization.CODEC.fieldOf("value").xmap((Function<? super Component, ? extends FixedFormat>)FixedFormat::new, (Function<? super FixedFormat, ? extends Component>)FixedFormat::value);
                STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.TRUSTED_STREAM_CODEC, FixedFormat::value, FixedFormat::new);
            }
        };
    }
}
