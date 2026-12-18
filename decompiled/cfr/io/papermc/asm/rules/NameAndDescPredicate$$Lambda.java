/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules;

import io.papermc.asm.rules.NameAndDescPredicate;

final class NameAndDescPredicate$$Lambda
implements NameAndDescPredicate {
    private final NameAndDescPredicate arg$1;
    private final NameAndDescPredicate arg$2;
    private static transient /* synthetic */ String HhtyEmEgOc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NameAndDescPredicate$$Lambda(NameAndDescPredicate nameAndDescPredicate, NameAndDescPredicate nameAndDescPredicate2) {
        this.arg$1 = nameAndDescPredicate;
        this.arg$2 = nameAndDescPredicate2;
    }

    @Override
    public boolean test(String string, String string2) {
        return this.arg$1.lambda$or$1(this.arg$2, string, string2);
    }
}

