/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;
import java.util.function.Function;

final class TaggedChoice$$Lambda
implements Function {
    private final TaggedChoice arg$1;
    private static transient /* synthetic */ String MEFFcKtdRX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TaggedChoice$$Lambda(TaggedChoice taggedChoice) {
        this.arg$1 = taggedChoice;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$apply$0((Pair)object);
    }
}

