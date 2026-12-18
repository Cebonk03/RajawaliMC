/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.PlayerPredicate;

final class PlayerPredicate$AdvancementCriterionsPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String YjFItmqdkp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerPredicate$AdvancementCriterionsPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return ((PlayerPredicate.AdvancementCriterionsPredicate)object).criterions();
    }
}

