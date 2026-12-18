// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys;

import net.minecraft.util.Util;
import com.mojang.serialization.DataResult;
import java.util.List;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;

public class Vec2
{
    public static final Vec2 ZERO;
    public static final Vec2 ONE;
    public static final Vec2 UNIT_X;
    public static final Vec2 NEG_UNIT_X;
    public static final Vec2 UNIT_Y;
    public static final Vec2 NEG_UNIT_Y;
    public static final Vec2 MAX;
    public static final Vec2 MIN;
    public static final Codec<Vec2> CODEC;
    public final float x;
    public final float y;
    
    public Vec2(final float x, final float y) {
        this.x = x;
        this.y = y;
    }
    
    public Vec2 scale(final float factor) {
        return new Vec2(this.x * factor, this.y * factor);
    }
    
    public float dot(final Vec2 other) {
        return this.x * other.x + this.y * other.y;
    }
    
    public Vec2 add(final Vec2 other) {
        return new Vec2(this.x + other.x, this.y + other.y);
    }
    
    public Vec2 add(final float value) {
        return new Vec2(this.x + value, this.y + value);
    }
    
    public boolean equals(final Vec2 other) {
        return this.x == other.x && this.y == other.y;
    }
    
    public Vec2 normalized() {
        final float squareRoot = Mth.sqrt(this.x * this.x + this.y * this.y);
        return (squareRoot < 1.0E-4f) ? Vec2.ZERO : new Vec2(this.x / squareRoot, this.y / squareRoot);
    }
    
    public float length() {
        return Mth.sqrt(this.x * this.x + this.y * this.y);
    }
    
    public float lengthSquared() {
        return this.x * this.x + this.y * this.y;
    }
    
    public float distanceToSqr(final Vec2 other) {
        final float f = other.x - this.x;
        final float f2 = other.y - this.y;
        return f * f + f2 * f2;
    }
    
    public Vec2 negated() {
        return new Vec2(-this.x, -this.y);
    }
    
    static {
        ZERO = new Vec2(0.0f, 0.0f);
        ONE = new Vec2(1.0f, 1.0f);
        UNIT_X = new Vec2(1.0f, 0.0f);
        NEG_UNIT_X = new Vec2(-1.0f, 0.0f);
        UNIT_Y = new Vec2(0.0f, 1.0f);
        NEG_UNIT_Y = new Vec2(0.0f, -1.0f);
        MAX = new Vec2(Float.MAX_VALUE, Float.MAX_VALUE);
        MIN = new Vec2(Float.MIN_VALUE, Float.MIN_VALUE);
        CODEC = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List<Object>)list, 2).map(list1 -> new Vec2(list1.get(0), list1.get(1))), vec2 -> List.of(vec2.x, vec2.y));
    }
}
