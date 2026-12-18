/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Consumer;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.CriterionValidator;

final class CriterionValidator$$Lambda
implements Consumer {
    private final CriterionValidator arg$1;
    private final String arg$2;
    private static transient /* synthetic */ String LKoBUYZnlc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CriterionValidator$$Lambda(CriterionValidator criterionValidator, String string) {
        this.arg$1 = criterionValidator;
        this.arg$2 = string;
    }

    public void accept(Object object) {
        this.arg$1.lambda$validateEntity$0(this.arg$2, (ContextAwarePredicate)object);
    }
}

