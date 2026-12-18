/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.repository;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.server.packs.repository.BuiltInPackSource;

final class BuiltInPackSource$$Lambda
implements BiConsumer {
    private final Consumer arg$1;
    private static transient /* synthetic */ String bYnBTnmAzK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BuiltInPackSource$$Lambda(Consumer consumer) {
        this.arg$1 = consumer;
    }

    public void accept(Object object, Object object2) {
        BuiltInPackSource.lambda$listBundledPacks$0(this.arg$1, (String)object, (Function)object2);
    }
}

