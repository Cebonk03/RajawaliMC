/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.functions;

import com.mojang.datafixers.functions.PointFree;
import com.mojang.datafixers.functions.PointFreeRule;
import java.util.Optional;

final class PointFreeRule$CompRewrite$$Lambda
implements PointFreeRule.CompRewrite {
    private final PointFreeRule.CompRewrite[] arg$1;
    private static transient /* synthetic */ String PIfjQjOrzZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PointFreeRule$CompRewrite$$Lambda(PointFreeRule.CompRewrite[] compRewriteArray) {
        this.arg$1 = compRewriteArray;
    }

    public Optional doRewrite(PointFree pointFree, PointFree pointFree2) {
        return PointFreeRule.CompRewrite.lambda$together$0(this.arg$1, pointFree, pointFree2);
    }
}

