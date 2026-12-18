/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.authlib.yggdrasil;

import com.mojang.authlib.yggdrasil.ServicesKeySet;
import com.mojang.authlib.yggdrasil.ServicesKeyType;
import com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo;
import java.util.Collection;
import java.util.List;

final class YggdrasilServicesKeyInfo$$Lambda
implements ServicesKeySet {
    private final List arg$1;
    private final List arg$2;
    private static transient /* synthetic */ String TYdAWyWnfC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private YggdrasilServicesKeyInfo$$Lambda(List list, List list2) {
        this.arg$1 = list;
        this.arg$2 = list2;
    }

    public Collection keys(ServicesKeyType servicesKeyType) {
        return YggdrasilServicesKeyInfo.lambda$fetch$2(this.arg$1, this.arg$2, servicesKeyType);
    }
}

