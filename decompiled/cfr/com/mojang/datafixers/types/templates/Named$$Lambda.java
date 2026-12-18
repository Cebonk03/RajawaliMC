/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;
import com.mojang.datafixers.types.templates.Named;

final class Named$$Lambda
implements TypeFamily {
    private final Named arg$1;
    private final TypeFamily arg$2;
    private static transient /* synthetic */ String jGRnisyMtO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Named$$Lambda(Named named, TypeFamily typeFamily) {
        this.arg$1 = named;
        this.arg$2 = typeFamily;
    }

    public Type apply(int n) {
        return this.arg$1.lambda$apply$0(this.arg$2, n);
    }
}

