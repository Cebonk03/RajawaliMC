/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting.display;

import java.util.function.Function;
import net.minecraft.world.item.crafting.display.SlotDisplay;

final class SlotDisplay$$Lambda
implements Function {
    private static transient /* synthetic */ String olYuQBDPzs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SlotDisplay$$Lambda() {
    }

    public Object apply(Object object) {
        return ((SlotDisplay.Type)object).streamCodec();
    }
}

