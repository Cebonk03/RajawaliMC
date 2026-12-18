// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.numbers;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class BlankFormat implements NumberFormat
{
    public static final BlankFormat INSTANCE;
    public static final NumberFormatType<BlankFormat> TYPE;
    
    private BlankFormat() {
    }
    
    @Override
    public MutableComponent format(final int number) {
        return Component.empty();
    }
    
    @Override
    public NumberFormatType<BlankFormat> type() {
        return BlankFormat.TYPE;
    }
    
    static {
        INSTANCE = new BlankFormat();
        TYPE = new NumberFormatType<BlankFormat>() {
            private static final MapCodec<BlankFormat> CODEC;
            private static final StreamCodec<RegistryFriendlyByteBuf, BlankFormat> STREAM_CODEC;
            
            @Override
            public MapCodec<BlankFormat> mapCodec() {
                return BlankFormat$1.CODEC;
            }
            
            @Override
            public StreamCodec<RegistryFriendlyByteBuf, BlankFormat> streamCodec() {
                return BlankFormat$1.STREAM_CODEC;
            }
            
            static {
                CODEC = MapCodec.unit(BlankFormat.INSTANCE);
                STREAM_CODEC = StreamCodec.unit(BlankFormat.INSTANCE);
            }
        };
    }
}
