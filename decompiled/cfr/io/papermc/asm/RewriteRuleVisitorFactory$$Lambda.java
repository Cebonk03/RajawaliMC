/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm;

import io.papermc.asm.RewriteRuleVisitorFactory;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class RewriteRuleVisitorFactory$$Lambda
implements Supplier {
    private final Consumer arg$1;
    private static transient /* synthetic */ String idsbtZudMp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RewriteRuleVisitorFactory$$Lambda(Consumer consumer) {
        this.arg$1 = consumer;
    }

    public Object get() {
        return RewriteRuleVisitorFactory.lambda$create$1(this.arg$1);
    }
}

