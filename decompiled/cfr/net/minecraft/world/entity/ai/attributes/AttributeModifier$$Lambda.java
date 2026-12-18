/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.attributes;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

final class AttributeModifier$$Lambda
implements Function3 {
    private static transient /* synthetic */ String xicrMuJBwH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeModifier$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new AttributeModifier((Identifier)object, (Double)object2, (AttributeModifier.Operation)object3);
    }
}

