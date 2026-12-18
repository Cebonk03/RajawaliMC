/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;

final class MultiNoiseBiomeSourceParameterList$Preset$$Lambda
implements Consumer {
    private final ImmutableList.Builder arg$1;
    private final Function arg$2;
    private static transient /* synthetic */ String EEQmbQKmDQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MultiNoiseBiomeSourceParameterList$Preset$$Lambda(ImmutableList.Builder builder, Function function) {
        this.arg$1 = builder;
        this.arg$2 = function;
    }

    public void accept(Object object) {
        MultiNoiseBiomeSourceParameterList.Preset.lambda$generateOverworldBiomes$5(this.arg$1, this.arg$2, (Pair)object);
    }
}

