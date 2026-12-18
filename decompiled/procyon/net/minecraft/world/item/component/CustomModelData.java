// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record CustomModelData(List<Float> floats, List<Boolean> flags, List<String> strings, List<Integer> colors) {
    public static final CustomModelData EMPTY;
    public static final Codec<CustomModelData> CODEC;
    public static final StreamCodec<ByteBuf, CustomModelData> STREAM_CODEC;
    
    @Override
    public boolean equals(final Object obj) {
        if (obj != this) {
            if (obj instanceof final CustomModelData modelData) {
                if (modelData.floats.equals(this.floats) && modelData.flags.equals(this.flags) && modelData.strings.equals(this.strings) && modelData.colors.equals(this.colors)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    private static <T> T getSafe(final List<T> values, final int index) {
        return (index >= 0 && index < values.size()) ? values.get(index) : null;
    }
    
    public Float getFloat(final int index) {
        return getSafe(this.floats, index);
    }
    
    public Boolean getBoolean(final int index) {
        return getSafe(this.flags, index);
    }
    
    public String getString(final int index) {
        return getSafe(this.strings, index);
    }
    
    public Integer getColor(final int index) {
        return getSafe(this.colors, index);
    }
    
    static {
        EMPTY = new CustomModelData(List.of(), List.of(), List.of(), List.of());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.listOf().optionalFieldOf("floats", List.of()).forGetter(CustomModelData::floats), Codec.BOOL.listOf().optionalFieldOf("flags", List.of()).forGetter(CustomModelData::flags), Codec.STRING.listOf().optionalFieldOf("strings", List.of()).forGetter(CustomModelData::strings), ExtraCodecs.RGB_COLOR_CODEC.listOf().optionalFieldOf("colors", List.of()).forGetter(CustomModelData::colors)).apply(instance, CustomModelData::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, List>)ByteBufCodecs.FLOAT.apply((StreamCodec.CodecOperation<ByteBuf, Float, T1>)ByteBufCodecs.list()), CustomModelData::floats, (StreamCodec<? super ByteBuf, List>)ByteBufCodecs.BOOL.apply((StreamCodec.CodecOperation<ByteBuf, Boolean, T2>)ByteBufCodecs.list()), CustomModelData::flags, (StreamCodec<? super ByteBuf, List>)ByteBufCodecs.STRING_UTF8.apply((StreamCodec.CodecOperation<ByteBuf, String, T3>)ByteBufCodecs.list()), CustomModelData::strings, (StreamCodec<? super ByteBuf, List>)ByteBufCodecs.INT.apply((StreamCodec.CodecOperation<ByteBuf, Integer, T4>)ByteBufCodecs.list()), CustomModelData::colors, CustomModelData::new);
    }
}
