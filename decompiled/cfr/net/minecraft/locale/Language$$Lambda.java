/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.locale;

import java.util.Map;
import java.util.function.BiConsumer;

final class Language$$Lambda
implements BiConsumer {
    private final Map arg$1;
    private static transient /* synthetic */ String iuzasmIiUD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Language$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public void accept(Object object, Object object2) {
        String string = this.arg$1.put((String)object, (String)object2);
    }
}

