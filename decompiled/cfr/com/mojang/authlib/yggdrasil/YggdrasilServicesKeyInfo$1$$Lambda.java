/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.authlib.yggdrasil;

import com.mojang.authlib.yggdrasil.ServicesKeySet;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

final class YggdrasilServicesKeyInfo$1$$Lambda
implements Consumer {
    private final AtomicReference arg$1;
    private static transient /* synthetic */ String mAOlpEnVra = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private YggdrasilServicesKeyInfo$1$$Lambda(AtomicReference atomicReference) {
        this.arg$1 = atomicReference;
    }

    public void accept(Object object) {
        this.arg$1.set((ServicesKeySet)object);
    }
}

