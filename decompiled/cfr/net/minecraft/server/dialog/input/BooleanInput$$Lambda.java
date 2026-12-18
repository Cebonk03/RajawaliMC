/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog.input;

import com.mojang.datafixers.util.Function4;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.input.BooleanInput;

final class BooleanInput$$Lambda
implements Function4 {
    private static transient /* synthetic */ String uQeYWaaDSA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BooleanInput$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new BooleanInput((Component)object, (Boolean)object2, (String)object3, (String)object4);
    }
}

