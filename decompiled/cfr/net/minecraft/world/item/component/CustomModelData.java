/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import org.jspecify.annotations.Nullable;

public record CustomModelData(List<Float> floats, List<Boolean> flags, List<String> strings, List<Integer> colors) {
    public static final CustomModelData EMPTY = new CustomModelData(List.of(), List.of(), List.of(), List.of());
    public static final Codec<CustomModelData> CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.FLOAT.listOf().optionalFieldOf("floats", List.of()).forGetter(CustomModelData::floats), Codec.BOOL.listOf().optionalFieldOf("flags", List.of()).forGetter(CustomModelData::flags), Codec.STRING.listOf().optionalFieldOf("strings", List.of()).forGetter(CustomModelData::strings), ExtraCodecs.RGB_COLOR_CODEC.listOf().optionalFieldOf("colors", List.of()).forGetter(CustomModelData::colors)).apply((Applicative<CustomModelData, ?>)instance, CustomModelData::new));
    public static final StreamCodec<ByteBuf, CustomModelData> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()), CustomModelData::floats, ByteBufCodecs.BOOL.apply(ByteBufCodecs.list()), CustomModelData::flags, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), CustomModelData::strings, ByteBufCodecs.INT.apply(ByteBufCodecs.list()), CustomModelData::colors, CustomModelData::new);
    private static transient /* synthetic */ String SYYcExwBCS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (!(obj instanceof CustomModelData)) return false;
        CustomModelData modelData = (CustomModelData)obj;
        if (!modelData.floats.equals(this.floats)) return false;
        if (!modelData.flags.equals(this.flags)) return false;
        if (!modelData.strings.equals(this.strings)) return false;
        if (!modelData.colors.equals(this.colors)) return false;
        return true;
    }

    private static <T> @Nullable T getSafe(List<T> values, int index) {
        return index >= 0 && index < values.size() ? (T)values.get(index) : null;
    }

    public @Nullable Float getFloat(int index) {
        return CustomModelData.getSafe(this.floats, index);
    }

    public @Nullable Boolean getBoolean(int index) {
        return CustomModelData.getSafe(this.flags, index);
    }

    public @Nullable String getString(int index) {
        return CustomModelData.getSafe(this.strings, index);
    }

    public @Nullable Integer getColor(int index) {
        return CustomModelData.getSafe(this.colors, index);
    }
}

