/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.authlib.yggdrasil;

import com.mojang.authlib.yggdrasil.ServicesKeySet;
import com.mojang.authlib.yggdrasil.ServicesKeyType;
import java.util.Collection;
import java.util.function.Supplier;

final class ServicesKeySet$$Lambda
implements ServicesKeySet {
    private final Supplier arg$1;
    private static transient /* synthetic */ String SDvRxOOKgR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServicesKeySet$$Lambda(Supplier supplier) {
        this.arg$1 = supplier;
    }

    public Collection keys(ServicesKeyType servicesKeyType) {
        return ServicesKeySet.lambda$lazy$1(this.arg$1, servicesKeyType);
    }
}

