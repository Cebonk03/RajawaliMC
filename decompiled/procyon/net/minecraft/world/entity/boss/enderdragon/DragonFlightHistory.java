// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon;

import net.minecraft.util.Mth;
import java.util.Arrays;

public class DragonFlightHistory
{
    public static final int LENGTH = 64;
    private static final int MASK = 63;
    private final Sample[] samples;
    private int head;
    
    public DragonFlightHistory() {
        this.samples = new Sample[64];
        this.head = -1;
        Arrays.fill(this.samples, new Sample(0.0, 0.0f));
    }
    
    public void copyFrom(final DragonFlightHistory other) {
        System.arraycopy(other.samples, 0, this.samples, 0, 64);
        this.head = other.head;
    }
    
    public void record(final double y, final float yRot) {
        final Sample sample = new Sample(y, yRot);
        if (this.head < 0) {
            Arrays.fill(this.samples, sample);
        }
        if (++this.head == 64) {
            this.head = 0;
        }
        this.samples[this.head] = sample;
    }
    
    public Sample get(final int index) {
        return this.samples[this.head - index & 0x3F];
    }
    
    public Sample get(final int index, final float partialTick) {
        final Sample sample = this.get(index);
        final Sample sample2 = this.get(index + 1);
        return new Sample(Mth.lerp(partialTick, sample2.y, sample.y), Mth.rotLerp(partialTick, sample2.yRot, sample.yRot));
    }
    
    record Sample(double y, float yRot) {}
}
