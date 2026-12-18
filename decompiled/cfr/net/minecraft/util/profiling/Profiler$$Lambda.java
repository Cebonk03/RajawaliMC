/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling;

import java.util.function.Supplier;
import net.minecraft.util.profiling.TracyZoneFiller;

final class Profiler$$Lambda
implements Supplier {
    private static transient /* synthetic */ String CoYbZpYtml = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Profiler$$Lambda() {
    }

    public Object get() {
        return new TracyZoneFiller();
    }
}

