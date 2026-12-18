/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.raid;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.function.Function;
import net.minecraft.world.entity.raid.Raids;

final class Raids$$Lambda
implements Function {
    private static transient /* synthetic */ String GVFENMGOoQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Raids$$Lambda() {
    }

    public Object apply(Object object) {
        return Raids.RaidWithId.from((Int2ObjectMap.Entry)object);
    }
}

