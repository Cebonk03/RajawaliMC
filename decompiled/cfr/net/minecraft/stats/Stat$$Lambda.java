/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.stats;

import java.util.function.Function;
import net.minecraft.stats.StatType;

final class Stat$$Lambda
implements Function {
    private static transient /* synthetic */ String LaUVUMwjYK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Stat$$Lambda() {
    }

    public Object apply(Object object) {
        return ((StatType)object).streamCodec();
    }
}

