/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.predicates.PotionsPredicate;

final class PotionsPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String JvhncFSZgI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PotionsPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((PotionsPredicate)object).potions();
    }
}

