/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules;

import io.papermc.asm.util.DescriptorUtils;
import java.lang.constant.ClassDesc;
import java.util.function.Function;

final class OwnableRewriteRule$$Lambda
implements Function {
    private static transient /* synthetic */ String YCzQtUdoPW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OwnableRewriteRule$$Lambda() {
    }

    public Object apply(Object object) {
        return DescriptorUtils.toOwner((ClassDesc)object);
    }
}

