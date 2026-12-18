/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.synth;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import java.util.function.Consumer;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

final class NormalNoise$NoiseParameters$$Lambda
implements Consumer {
    private final double arg$1;
    private static transient /* synthetic */ String DoWqUwalvX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NormalNoise$NoiseParameters$$Lambda(double d) {
        this.arg$1 = d;
    }

    public void accept(Object object) {
        NormalNoise.NoiseParameters.lambda$new$1(this.arg$1, (DoubleArrayList)object);
    }
}

