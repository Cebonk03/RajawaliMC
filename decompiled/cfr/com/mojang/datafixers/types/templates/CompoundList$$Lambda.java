/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;
import com.mojang.datafixers.types.templates.CompoundList;

final class CompoundList$$Lambda
implements TypeFamily {
    private final CompoundList arg$1;
    private final TypeFamily arg$2;
    private static transient /* synthetic */ String PRTnfWLsoE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CompoundList$$Lambda(CompoundList compoundList, TypeFamily typeFamily) {
        this.arg$1 = compoundList;
        this.arg$2 = typeFamily;
    }

    public Type apply(int n) {
        return this.arg$1.lambda$apply$0(this.arg$2, n);
    }
}

