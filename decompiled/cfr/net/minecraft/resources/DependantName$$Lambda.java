/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.resources;

import net.minecraft.resources.DependantName;
import net.minecraft.resources.ResourceKey;

final class DependantName$$Lambda
implements DependantName {
    private final Object arg$1;
    private static transient /* synthetic */ String UUnmptHAFU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DependantName$$Lambda(Object object) {
        this.arg$1 = object;
    }

    public Object get(ResourceKey resourceKey) {
        return DependantName.lambda$fixed$0(this.arg$1, resourceKey);
    }
}

