/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Stopwatches;

final class Stopwatches$$Lambda
implements BiConsumer {
    private final Stopwatches arg$1;
    private final long arg$2;
    private static transient /* synthetic */ String ZzulMHYMHV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Stopwatches$$Lambda(Stopwatches stopwatches, long l) {
        this.arg$1 = stopwatches;
        this.arg$2 = l;
    }

    public void accept(Object object, Object object2) {
        Stopwatches.lambda$unpack$0(this.arg$1, this.arg$2, (Identifier)object, (Long)object2);
    }
}

