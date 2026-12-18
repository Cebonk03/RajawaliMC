/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;

final class EntitySelector$$Lambda
implements Predicate {
    private final double arg$1;
    private final double arg$2;
    private final double arg$3;
    private final double arg$4;
    private static transient /* synthetic */ String oirQkKQteV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntitySelector$$Lambda(double d, double d2, double d3, double d4) {
        this.arg$1 = d;
        this.arg$2 = d2;
        this.arg$3 = d3;
        this.arg$4 = d4;
    }

    public boolean test(Object object) {
        return EntitySelector.lambda$withinDistance$8(this.arg$1, this.arg$2, this.arg$3, this.arg$4, (Entity)object);
    }
}

