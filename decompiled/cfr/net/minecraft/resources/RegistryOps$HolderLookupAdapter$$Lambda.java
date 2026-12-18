/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.resources;

import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;

final class RegistryOps$HolderLookupAdapter$$Lambda
implements Function {
    private static transient /* synthetic */ String ksduwtSrOF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryOps$HolderLookupAdapter$$Lambda() {
    }

    public Object apply(Object object) {
        return RegistryOps.RegistryInfo.fromRegistryLookup((HolderLookup.RegistryLookup)object);
    }
}

