/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.state;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

final class StateDefinition$$Lambda
implements Function {
    private final List arg$1;
    private final Property arg$2;
    private static transient /* synthetic */ String XBzxrgzPjZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StateDefinition$$Lambda(List list, Property property) {
        this.arg$1 = list;
        this.arg$2 = property;
    }

    public Object apply(Object object) {
        return StateDefinition.lambda$new$1(this.arg$1, this.arg$2, (Comparable)object);
    }
}

