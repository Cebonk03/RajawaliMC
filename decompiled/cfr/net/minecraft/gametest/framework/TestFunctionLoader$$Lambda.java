/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.TestFunctionLoader;
import net.minecraft.resources.ResourceKey;

final class TestFunctionLoader$$Lambda
implements BiConsumer {
    private final Registry arg$1;
    private static transient /* synthetic */ String DpRgNYawQs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TestFunctionLoader$$Lambda(Registry registry) {
        this.arg$1 = registry;
    }

    public void accept(Object object, Object object2) {
        TestFunctionLoader.lambda$runLoaders$0(this.arg$1, (ResourceKey)object, (Consumer)object2);
    }
}

