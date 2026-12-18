/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute.modifier;

import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.modifier.ColorModifier;

final class ColorModifier$$Lambda
implements ColorModifier.ArgbModifier {
    private static transient /* synthetic */ String AVjVnAfhXc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ColorModifier$$Lambda() {
    }

    @Override
    public Object apply(Object object, Object object2) {
        return ARGB.multiply((Integer)object, (Integer)object2);
    }
}

