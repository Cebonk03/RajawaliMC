/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Supplier;
import net.minecraft.advancements.criterion.EnterBlockTrigger;

final class EnterBlockTrigger$TriggerInstance$$Lambda
implements Supplier {
    private final EnterBlockTrigger.TriggerInstance arg$1;
    private static transient /* synthetic */ String qRAGBohoQK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnterBlockTrigger$TriggerInstance$$Lambda(EnterBlockTrigger.TriggerInstance triggerInstance) {
        this.arg$1 = triggerInstance;
    }

    public Object get() {
        return EnterBlockTrigger.TriggerInstance.lambda$validate$5(this.arg$1);
    }
}

