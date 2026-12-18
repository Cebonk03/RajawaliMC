/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import java.util.function.Function;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;

final class MultiNoiseBiomeSourceParameterList$$Lambda
implements Function {
    private final HolderGetter arg$1;
    private static transient /* synthetic */ String MhllKktnYS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MultiNoiseBiomeSourceParameterList$$Lambda(HolderGetter holderGetter) {
        this.arg$1 = holderGetter;
    }

    public Object apply(Object object) {
        return this.arg$1.getOrThrow((ResourceKey)object);
    }
}

