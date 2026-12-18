// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.util.Util;
import com.mojang.serialization.DataResult;
import java.util.List;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

record Rotations(float x, float y, float z) {
    public static final Codec<Rotations> CODEC;
    public static final StreamCodec<ByteBuf, Rotations> STREAM_CODEC;
    private static boolean SKIP_VALIDATION;
    
    public Rotations {
        if (!Rotations.SKIP_VALIDATION) {
            x = ((!Float.isInfinite(x) && !Float.isNaN(x)) ? (x % 360.0f) : 0.0f);
            y = ((!Float.isInfinite(y) && !Float.isNaN(y)) ? (y % 360.0f) : 0.0f);
            z = ((!Float.isInfinite(z) && !Float.isNaN(z)) ? (z % 360.0f) : 0.0f);
        }
    }
    
    public static Rotations createWithoutValidityChecks(final float x, final float y, final float z) {
        Rotations.SKIP_VALIDATION = true;
        final Rotations rotations = new Rotations(x, y, z);
        Rotations.SKIP_VALIDATION = false;
        return rotations;
    }
    
    static {
        CODEC = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 3).map(list1 -> new Rotations(list1.get(0), list1.get(1), list1.get(2))), rotations -> List.of(rotations.x(), rotations.y(), rotations.z()));
        STREAM_CODEC = new StreamCodec<ByteBuf, Rotations>() {
            @Override
            public Rotations decode(final ByteBuf buffer) {
                return new Rotations(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
            }
            
            @Override
            public void encode(final ByteBuf buffer, final Rotations value) {
                buffer.writeFloat(value.x);
                buffer.writeFloat(value.y);
                buffer.writeFloat(value.z);
            }
        };
        Rotations.SKIP_VALIDATION = false;
    }
}
