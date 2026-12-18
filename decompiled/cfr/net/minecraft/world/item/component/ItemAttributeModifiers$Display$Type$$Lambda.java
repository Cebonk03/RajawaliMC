/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.function.ToIntFunction;
import net.minecraft.world.item.component.ItemAttributeModifiers;

final class ItemAttributeModifiers$Display$Type$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String BygicWGrcj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemAttributeModifiers$Display$Type$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((ItemAttributeModifiers.Display.Type)object).id();
    }
}

