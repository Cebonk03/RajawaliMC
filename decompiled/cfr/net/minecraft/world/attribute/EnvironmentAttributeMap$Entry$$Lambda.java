/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import java.util.function.Function;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.modifier.AttributeModifier;

final class EnvironmentAttributeMap$Entry$$Lambda
implements Function {
    private final AttributeModifier arg$1;
    private static transient /* synthetic */ String glMCcNeqxJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnvironmentAttributeMap$Entry$$Lambda(AttributeModifier attributeModifier) {
        this.arg$1 = attributeModifier;
    }

    public Object apply(Object object) {
        return EnvironmentAttributeMap.Entry.lambda$createFullCodec$5(this.arg$1, object);
    }
}

