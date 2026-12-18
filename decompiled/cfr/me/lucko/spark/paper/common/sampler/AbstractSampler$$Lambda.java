/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler;

import java.util.function.Predicate;
import me.lucko.spark.paper.common.sampler.AbstractSampler;
import me.lucko.spark.paper.common.ws.ViewerSocket;

final class AbstractSampler$$Lambda
implements Predicate {
    private final AbstractSampler arg$1;
    private static transient /* synthetic */ String eocyIhZFkP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractSampler$$Lambda(AbstractSampler abstractSampler) {
        this.arg$1 = abstractSampler;
    }

    public boolean test(Object object) {
        return this.arg$1.lambda$processWindowRotate$0((ViewerSocket)object);
    }
}

