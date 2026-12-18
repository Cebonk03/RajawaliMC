/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog.input;

import com.mojang.datafixers.util.Function4;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.input.NumberRangeInput;

final class NumberRangeInput$$Lambda
implements Function4 {
    private static transient /* synthetic */ String GSdXvGyolX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NumberRangeInput$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new NumberRangeInput((Integer)object, (Component)object2, (String)object3, (NumberRangeInput.RangeInfo)object4);
    }
}

