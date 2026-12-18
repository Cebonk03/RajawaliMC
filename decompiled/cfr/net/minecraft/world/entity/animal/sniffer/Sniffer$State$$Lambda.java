/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.sniffer;

import java.util.function.ToIntFunction;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

final class Sniffer$State$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String iDqtgOZoam = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Sniffer$State$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((Sniffer.State)((Object)object)).id();
    }
}

