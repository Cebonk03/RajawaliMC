// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.Function;
import java.util.HexFormat;
import com.mojang.serialization.Codec;

record ColorRGBA(int rgba) {
    public static final Codec<ColorRGBA> CODEC;
    
    @Override
    public String toString() {
        return HexFormat.of().toHexDigits(this.rgba, 8);
    }
    
    static {
        CODEC = ExtraCodecs.STRING_ARGB_COLOR.xmap((Function<? super Integer, ? extends ColorRGBA>)ColorRGBA::new, (Function<? super ColorRGBA, ? extends Integer>)ColorRGBA::rgba);
    }
}
