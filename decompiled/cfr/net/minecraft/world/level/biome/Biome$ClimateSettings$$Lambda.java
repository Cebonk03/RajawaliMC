/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function4;
import net.minecraft.world.level.biome.Biome;

final class Biome$ClimateSettings$$Lambda
implements Function4 {
    private static transient /* synthetic */ String jFtEOmaBVC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Biome$ClimateSettings$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new Biome.ClimateSettings((Boolean)object, ((Float)object2).floatValue(), (Biome.TemperatureModifier)object3, ((Float)object4).floatValue());
    }
}

