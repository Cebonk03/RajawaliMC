/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute.modifier;

import net.minecraft.world.attribute.modifier.FloatModifier;

final class FloatModifier$$Lambda
implements FloatModifier.Simple {
    private static transient /* synthetic */ String SfpbJDVumT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FloatModifier$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return Float.valueOf(Math.max(((Float)object).floatValue(), ((Float)object2).floatValue()));
    }
}

