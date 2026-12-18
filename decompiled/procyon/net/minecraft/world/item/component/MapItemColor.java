// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record MapItemColor(int rgb) {
    public static final Codec<MapItemColor> CODEC;
    public static final StreamCodec<ByteBuf, MapItemColor> STREAM_CODEC;
    public static final MapItemColor DEFAULT;
    
    static {
        CODEC = Codec.INT.xmap((Function<? super Object, ? extends MapItemColor>)MapItemColor::new, (Function<? super MapItemColor, ?>)MapItemColor::rgb);
        STREAM_CODEC = ByteBufCodecs.INT.map((Function<? super Integer, ? extends MapItemColor>)MapItemColor::new, (Function<? super MapItemColor, ? extends Integer>)MapItemColor::rgb);
        DEFAULT = new MapItemColor(4603950);
    }
}
