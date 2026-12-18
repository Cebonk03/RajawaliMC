/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.constraint;

import io.papermc.paper.configuration.constraint.Constraints;
import org.spongepowered.configurate.objectmapping.meta.Constraint;

final class Constraints$Min$Factory$$Lambda
implements Constraint {
    private final Constraints.Min arg$1;
    private static transient /* synthetic */ String oFZOPjAuZA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Constraints$Min$Factory$$Lambda(Constraints.Min min) {
        this.arg$1 = min;
    }

    public void validate(Object object) {
        Constraints.Min.Factory.lambda$make$0(this.arg$1, (Number)object);
    }
}

