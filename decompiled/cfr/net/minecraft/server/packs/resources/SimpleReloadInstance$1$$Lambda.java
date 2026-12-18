/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import java.util.function.BiFunction;
import net.minecraft.server.packs.resources.SimpleReloadInstance;
import net.minecraft.util.Unit;

final class SimpleReloadInstance$1$$Lambda
implements BiFunction {
    private final Object arg$1;
    private static transient /* synthetic */ String XsRLXXBdTb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimpleReloadInstance$1$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object apply(Object object, Object object2) {
        return SimpleReloadInstance.1.lambda$wait$1(this.arg$1, (Unit)((Object)object), object2);
    }
}

