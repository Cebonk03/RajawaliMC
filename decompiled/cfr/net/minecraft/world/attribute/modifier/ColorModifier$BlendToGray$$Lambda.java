/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute.modifier;

import java.util.function.BiFunction;
import net.minecraft.world.attribute.modifier.ColorModifier;

final class ColorModifier$BlendToGray$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String noSWQYLKjO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ColorModifier$BlendToGray$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ColorModifier.BlendToGray(((Float)object).floatValue(), ((Float)object2).floatValue());
    }
}

