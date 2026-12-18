/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function3;
import java.util.Map;
import net.minecraft.world.level.biome.MobSpawnSettings;

final class MobSpawnSettings$$Lambda
implements Function3 {
    private static transient /* synthetic */ String efkEIXBecH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MobSpawnSettings$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new MobSpawnSettings(((Float)object).floatValue(), (Map)object2, (Map)object3);
    }
}

