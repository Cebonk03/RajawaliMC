/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import java.util.function.Function;
import net.minecraft.world.attribute.AttributeRange;

final class EnvironmentAttribute$$Lambda
implements Function {
    private final AttributeRange arg$1;
    private static transient /* synthetic */ String tczVaoweYh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnvironmentAttribute$$Lambda(AttributeRange attributeRange) {
        this.arg$1 = attributeRange;
    }

    public Object apply(Object object) {
        return this.arg$1.validate(object);
    }
}

