// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.Util;
import com.mojang.serialization.DataResult;
import java.util.stream.LongStream;
import com.mojang.serialization.Codec;

public class Xoroshiro128PlusPlus
{
    private long seedLo;
    private long seedHi;
    public static final Codec<Xoroshiro128PlusPlus> CODEC;
    
    public Xoroshiro128PlusPlus(final RandomSupport.Seed128bit seed) {
        this(seed.seedLo(), seed.seedHi());
    }
    
    public Xoroshiro128PlusPlus(final long seedLo, final long seedHi) {
        this.seedLo = seedLo;
        this.seedHi = seedHi;
        if ((this.seedLo | this.seedHi) == 0x0L) {
            this.seedLo = -7046029254386353131L;
            this.seedHi = 7640891576956012809L;
        }
    }
    
    public long nextLong() {
        final long l = this.seedLo;
        long l2 = this.seedHi;
        final long l3 = Long.rotateLeft(l + l2, 17) + l;
        l2 ^= l;
        this.seedLo = (Long.rotateLeft(l, 49) ^ l2 ^ l2 << 21);
        this.seedHi = Long.rotateLeft(l2, 28);
        return l3;
    }
    
    static {
        CODEC = Codec.LONG_STREAM.comapFlatMap(longStream -> Util.fixedSize(longStream, 2).map(longs -> new Xoroshiro128PlusPlus(longs[0], longs[1])), xoroshiro128PlusPlus -> LongStream.of(xoroshiro128PlusPlus.seedLo, xoroshiro128PlusPlus.seedHi));
    }
}
