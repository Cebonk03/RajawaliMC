/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;

final class Items$$Lambda
implements Function {
    private static transient /* synthetic */ String joVFtSZXcQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Items$$Lambda() {
    }

    public Object apply(Object object) {
        return SmithingTemplateItem.createArmorTrimTemplate((Item.Properties)object);
    }
}

