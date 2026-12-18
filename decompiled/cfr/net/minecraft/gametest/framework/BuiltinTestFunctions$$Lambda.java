/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestHelper;

final class BuiltinTestFunctions$$Lambda
implements Consumer {
    private static transient /* synthetic */ String LGDhPXGQTq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BuiltinTestFunctions$$Lambda() {
    }

    public void accept(Object object) {
        ((GameTestHelper)object).succeed();
    }
}

