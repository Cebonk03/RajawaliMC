/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;

final class EnchantmentsPredicate$StoredEnchantments$$Lambda
implements Function {
    private static transient /* synthetic */ String cHJOzyVPuk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentsPredicate$StoredEnchantments$$Lambda() {
    }

    public Object apply(Object object) {
        return new EnchantmentsPredicate.StoredEnchantments((List)object);
    }
}

