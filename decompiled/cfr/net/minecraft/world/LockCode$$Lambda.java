/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import java.util.function.Function;
import net.minecraft.world.LockCode;

final class LockCode$$Lambda
implements Function {
    private static transient /* synthetic */ String xJKgQlFwVc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LockCode$$Lambda() {
    }

    public Object apply(Object object) {
        return ((LockCode)object).predicate();
    }
}

