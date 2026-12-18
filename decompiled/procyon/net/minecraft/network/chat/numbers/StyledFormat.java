// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.numbers;

import net.minecraft.ChatFormatting;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

record StyledFormat(Style style) implements NumberFormat {
    public static final NumberFormatType<StyledFormat> TYPE;
    public static final StyledFormat NO_STYLE;
    public static final StyledFormat SIDEBAR_DEFAULT;
    public static final StyledFormat PLAYER_LIST_DEFAULT;
    
    @Override
    public MutableComponent format(final int number) {
        return Component.literal(Integer.toString(number)).withStyle(this.style);
    }
    
    @Override
    public NumberFormatType<StyledFormat> type() {
        return StyledFormat.TYPE;
    }
    
    static {
        TYPE = new NumberFormatType<StyledFormat>() {
            private static final MapCodec<StyledFormat> CODEC;
            private static final StreamCodec<RegistryFriendlyByteBuf, StyledFormat> STREAM_CODEC;
            
            @Override
            public MapCodec<StyledFormat> mapCodec() {
                return StyledFormat$1.CODEC;
            }
            
            @Override
            public StreamCodec<RegistryFriendlyByteBuf, StyledFormat> streamCodec() {
                return StyledFormat$1.STREAM_CODEC;
            }
            
            static {
                CODEC = Style.Serializer.MAP_CODEC.xmap((Function<? super Style, ? extends StyledFormat>)StyledFormat::new, (Function<? super StyledFormat, ? extends Style>)StyledFormat::style);
                STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Style>)Style.Serializer.TRUSTED_STREAM_CODEC, StyledFormat::style, StyledFormat::new);
            }
        };
        NO_STYLE = new StyledFormat(Style.EMPTY);
        SIDEBAR_DEFAULT = new StyledFormat(Style.EMPTY.withColor(ChatFormatting.RED));
        PLAYER_LIST_DEFAULT = new StyledFormat(Style.EMPTY.withColor(ChatFormatting.YELLOW));
    }
}
