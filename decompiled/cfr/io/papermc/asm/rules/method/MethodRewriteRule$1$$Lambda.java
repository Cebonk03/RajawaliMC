/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules.method;

import io.papermc.asm.rules.RewriteRule;
import io.papermc.asm.rules.method.MethodRewriteRule;
import org.objectweb.asm.commons.GeneratorAdapter;

final class MethodRewriteRule$1$$Lambda
implements RewriteRule.GeneratorAdapterFactory {
    private final MethodRewriteRule.1 arg$1;
    private static transient /* synthetic */ String TIqcVXKOig = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MethodRewriteRule$1$$Lambda(MethodRewriteRule.1 var1_1) {
        this.arg$1 = var1_1;
    }

    @Override
    public GeneratorAdapter create(int n, String string, String string2) {
        return this.arg$1.lambda$visitEnd$0(n, string, string2);
    }
}

