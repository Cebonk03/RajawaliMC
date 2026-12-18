/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;

final class HolderLookup$RegistryLookup$1$$Lambda
implements Predicate {
    private final Predicate arg$1;
    private static transient /* synthetic */ String nWdnJPqrxO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HolderLookup$RegistryLookup$1$$Lambda(Predicate predicate) {
        this.arg$1 = predicate;
    }

    public boolean test(Object object) {
        return HolderLookup.RegistryLookup.1.lambda$listElements$1(this.arg$1, (Holder.Reference)object);
    }
}

