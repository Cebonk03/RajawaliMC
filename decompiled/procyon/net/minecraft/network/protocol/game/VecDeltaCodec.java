// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.phys.Vec3;

public class VecDeltaCodec
{
    private static final double TRUNCATION_STEPS = 4096.0;
    public Vec3 base;
    
    public VecDeltaCodec() {
        this.base = Vec3.ZERO;
    }
    
    @VisibleForTesting
    static long encode(final double value) {
        return Math.round(value * 4096.0);
    }
    
    @VisibleForTesting
    static double decode(final long value) {
        return value / 4096.0;
    }
    
    public Vec3 decode(final long x, final long y, final long z) {
        if (x == 0L && y == 0L && z == 0L) {
            return this.base;
        }
        final double d = (x == 0L) ? this.base.x : decode(encode(this.base.x) + x);
        final double d2 = (y == 0L) ? this.base.y : decode(encode(this.base.y) + y);
        final double d3 = (z == 0L) ? this.base.z : decode(encode(this.base.z) + z);
        return new Vec3(d, d2, d3);
    }
    
    public long encodeX(final Vec3 value) {
        return encode(value.x) - encode(this.base.x);
    }
    
    public long encodeY(final Vec3 value) {
        return encode(value.y) - encode(this.base.y);
    }
    
    public long encodeZ(final Vec3 value) {
        return encode(value.z) - encode(this.base.z);
    }
    
    public Vec3 delta(final Vec3 value) {
        return value.subtract(this.base);
    }
    
    public void setBase(final Vec3 base) {
        this.base = base;
    }
    
    public Vec3 getBase() {
        return this.base;
    }
}
