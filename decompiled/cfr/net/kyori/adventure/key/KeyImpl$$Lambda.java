/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.key;

import java.util.function.Function;
import net.kyori.adventure.key.Key;

final class KeyImpl$$Lambda
implements Function {
    private static transient /* synthetic */ String GkYquHnqoQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private KeyImpl$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Key)object).namespace();
    }
}

