// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

record Brightness(int block, int sky) {
    public static final Codec<Integer> LIGHT_VALUE_CODEC;
    public static final Codec<Brightness> CODEC;
    public static final Brightness FULL_BRIGHT;
    
    public static int pack(final int block, final int sky) {
        return block << 4 | sky << 20;
    }
    
    public int pack() {
        return pack(this.block, this.sky);
    }
    
    public static int block(final int packed) {
        return packed >> 4 & 0xFFFF;
    }
    
    public static int sky(final int packed) {
        return packed >> 20 & 0xFFFF;
    }
    
    public static Brightness unpack(final int packedBrightness) {
        return new Brightness(block(packedBrightness), sky(packedBrightness));
    }
    
    static {
        LIGHT_VALUE_CODEC = ExtraCodecs.intRange(0, 15);
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Brightness.LIGHT_VALUE_CODEC.fieldOf("block").forGetter(Brightness::block), Brightness.LIGHT_VALUE_CODEC.fieldOf("sky").forGetter(Brightness::sky)).apply(instance, Brightness::new));
        FULL_BRIGHT = new Brightness(15, 15);
    }
}
