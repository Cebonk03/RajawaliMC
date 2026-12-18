/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dialog;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;

final class ActionButton$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String AMzLohqEsv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ActionButton$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new ActionButton((CommonButtonData)object, (Optional)object2);
    }
}

