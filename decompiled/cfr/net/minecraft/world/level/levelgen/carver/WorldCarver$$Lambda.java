/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.carver;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;

final class WorldCarver$$Lambda
implements Function {
    private static transient /* synthetic */ String FiKGETONUt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WorldCarver$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ConfiguredWorldCarver)object).config();
    }
}

