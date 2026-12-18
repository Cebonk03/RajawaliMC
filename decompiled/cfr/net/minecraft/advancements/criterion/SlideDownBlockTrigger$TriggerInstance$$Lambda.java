/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Supplier;
import net.minecraft.advancements.criterion.SlideDownBlockTrigger;

final class SlideDownBlockTrigger$TriggerInstance$$Lambda
implements Supplier {
    private final SlideDownBlockTrigger.TriggerInstance arg$1;
    private static transient /* synthetic */ String eAwKFgddBf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SlideDownBlockTrigger$TriggerInstance$$Lambda(SlideDownBlockTrigger.TriggerInstance triggerInstance) {
        this.arg$1 = triggerInstance;
    }

    public Object get() {
        return SlideDownBlockTrigger.TriggerInstance.lambda$validate$5(this.arg$1);
    }
}

