/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.valueproviders;

import java.util.Arrays;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.SampledFloat;

public class MultipliedFloats
implements SampledFloat {
    private final SampledFloat[] values;
    private static transient /* synthetic */ String HqtIPEoFVu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MultipliedFloats(SampledFloat ... values) {
        this.values = values;
    }

    @Override
    public float sample(RandomSource random) {
        float f = 1.0f;
        for (SampledFloat sampledFloat : this.values) {
            f *= sampledFloat.sample(random);
        }
        return f;
    }

    public String toString() {
        return "MultipliedFloats" + Arrays.toString(this.values);
    }
}

