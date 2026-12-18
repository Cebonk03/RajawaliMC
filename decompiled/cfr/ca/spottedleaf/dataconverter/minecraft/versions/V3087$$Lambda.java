/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntFunction;

final class V3087$$Lambda
implements IntFunction {
    private final Int2ObjectOpenHashMap arg$1;
    private static transient /* synthetic */ String vxvyAsYuiV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private V3087$$Lambda(Int2ObjectOpenHashMap int2ObjectOpenHashMap) {
        this.arg$1 = int2ObjectOpenHashMap;
    }

    public Object apply(int n) {
        return this.arg$1.get(n);
    }
}

