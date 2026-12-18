/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.functions.ListOperation;

final class ListOperation$$Lambda
implements Function {
    private final int arg$1;
    private static transient /* synthetic */ String ldXJIDtYvN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ListOperation$$Lambda(int n) {
        this.arg$1 = n;
    }

    public Object apply(Object object) {
        return ListOperation.lambda$codec$2(this.arg$1, (ListOperation)object);
    }
}

