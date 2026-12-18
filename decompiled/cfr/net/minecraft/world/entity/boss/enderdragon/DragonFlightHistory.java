/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.boss.enderdragon;

import java.util.Arrays;
import net.minecraft.util.Mth;

public class DragonFlightHistory {
    public static final int LENGTH = 64;
    private static final int MASK = 63;
    private final Sample[] samples = new Sample[64];
    private int head = -1;
    private static transient /* synthetic */ String VlOazvUmPw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DragonFlightHistory() {
        Arrays.fill(this.samples, new Sample(0.0, 0.0f));
    }

    public void copyFrom(DragonFlightHistory other) {
        System.arraycopy(other.samples, 0, this.samples, 0, 64);
        this.head = other.head;
    }

    public void record(double y, float yRot) {
        Sample sample = new Sample(y, yRot);
        if (this.head < 0) {
            Arrays.fill(this.samples, sample);
        }
        if (++this.head == 64) {
            this.head = 0;
        }
        this.samples[this.head] = sample;
    }

    public Sample get(int index) {
        return this.samples[this.head - index & 0x3F];
    }

    public Sample get(int index, float partialTick) {
        Sample sample = this.get(index);
        Sample sample1 = this.get(index + 1);
        return new Sample(Mth.lerp((double)partialTick, sample1.y, sample.y), Mth.rotLerp(partialTick, sample1.yRot, sample.yRot));
    }

    public record Sample(double y, float yRot) {
        private static transient /* synthetic */ String syksYquBDh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

