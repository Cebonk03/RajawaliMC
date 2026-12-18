/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements;

import java.util.function.BiConsumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.ProblemReporter;

final class Advancement$$Lambda
implements BiConsumer {
    private final ProblemReporter arg$1;
    private final HolderGetter.Provider arg$2;
    private static transient /* synthetic */ String UqQNwzLTZI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Advancement$$Lambda(ProblemReporter problemReporter, HolderGetter.Provider provider) {
        this.arg$1 = problemReporter;
        this.arg$2 = provider;
    }

    public void accept(Object object, Object object2) {
        Advancement.lambda$validate$9(this.arg$1, this.arg$2, (String)object, (Criterion)object2);
    }
}

