/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Consumer;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.CriterionValidator;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;

final class ItemUsedOnLocationTrigger$TriggerInstance$$Lambda
implements Consumer {
    private final CriterionValidator arg$1;
    private static transient /* synthetic */ String yoAoNWxYRg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemUsedOnLocationTrigger$TriggerInstance$$Lambda(CriterionValidator criterionValidator) {
        this.arg$1 = criterionValidator;
    }

    public void accept(Object object) {
        ItemUsedOnLocationTrigger.TriggerInstance.lambda$validate$2(this.arg$1, (ContextAwarePredicate)object);
    }
}

