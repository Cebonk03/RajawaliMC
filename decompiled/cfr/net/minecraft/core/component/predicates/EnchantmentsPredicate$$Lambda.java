/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;

final class EnchantmentsPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String uvtCVQzmgg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentsPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((EnchantmentsPredicate)object).enchantments();
    }
}

