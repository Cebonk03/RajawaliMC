/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.fallback;

import java.util.OptionalInt;

final class Util {
    private static transient /* synthetic */ String OIHBzgnyxW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    Util() {
    }

    static OptionalInt negToDef(int value) {
        return value < 0 ? OptionalInt.empty() : OptionalInt.of(value);
    }
}

