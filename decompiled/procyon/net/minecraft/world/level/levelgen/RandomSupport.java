// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.google.common.hash.Hashing;
import com.google.common.primitives.Longs;
import java.nio.charset.StandardCharsets;
import com.google.common.annotations.VisibleForTesting;
import java.util.concurrent.atomic.AtomicLong;
import com.google.common.hash.HashFunction;

public final class RandomSupport
{
    public static final long GOLDEN_RATIO_64 = -7046029254386353131L;
    public static final long SILVER_RATIO_64 = 7640891576956012809L;
    private static final HashFunction MD5_128;
    private static final AtomicLong SEED_UNIQUIFIER;
    
    @VisibleForTesting
    public static long mixStafford13(long seed) {
        seed = (seed ^ seed >>> 30) * -4658895280553007687L;
        seed = (seed ^ seed >>> 27) * -7723592293110705685L;
        return seed ^ seed >>> 31;
    }
    
    public static Seed128bit upgradeSeedTo128bitUnmixed(final long seed) {
        final long l = seed ^ 0x6A09E667F3BCC909L;
        final long l2 = l - 7046029254386353131L;
        return new Seed128bit(l, l2);
    }
    
    public static Seed128bit upgradeSeedTo128bit(final long seed) {
        return upgradeSeedTo128bitUnmixed(seed).mixed();
    }
    
    public static Seed128bit seedFromHashOf(final String string) {
        final byte[] bytes = RandomSupport.MD5_128.hashString(string, StandardCharsets.UTF_8).asBytes();
        final long l = Longs.fromBytes(bytes[0], bytes[1], bytes[2], bytes[3], bytes[4], bytes[5], bytes[6], bytes[7]);
        final long l2 = Longs.fromBytes(bytes[8], bytes[9], bytes[10], bytes[11], bytes[12], bytes[13], bytes[14], bytes[15]);
        return new Seed128bit(l, l2);
    }
    
    public static long generateUniqueSeed() {
        return RandomSupport.SEED_UNIQUIFIER.updateAndGet(l -> l * 1181783497276652981L) ^ System.nanoTime();
    }
    
    static {
        MD5_128 = Hashing.md5();
        SEED_UNIQUIFIER = new AtomicLong(8682522807148012L);
    }
    
    record Seed128bit(long seedLo, long seedHi) {
        public Seed128bit xor(final long seedLo, final long seedHi) {
            return new Seed128bit(this.seedLo ^ seedLo, this.seedHi ^ seedHi);
        }
        
        public Seed128bit xor(final Seed128bit seed) {
            return this.xor(seed.seedLo, seed.seedHi);
        }
        
        public Seed128bit mixed() {
            return new Seed128bit(RandomSupport.mixStafford13(this.seedLo), RandomSupport.mixStafford13(this.seedHi));
        }
    }
}
