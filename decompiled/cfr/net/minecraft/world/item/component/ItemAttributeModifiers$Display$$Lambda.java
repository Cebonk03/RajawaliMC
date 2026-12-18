/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.function.Function;
import net.minecraft.world.item.component.ItemAttributeModifiers;

final class ItemAttributeModifiers$Display$$Lambda
implements Function {
    private static transient /* synthetic */ String aalPYIEocq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemAttributeModifiers$Display$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ItemAttributeModifiers.Display.Type)object).streamCodec();
    }
}

