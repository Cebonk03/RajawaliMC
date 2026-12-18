/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.codec;

import com.google.common.base.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.network.codec.StreamCodec;

final class StreamCodec$19$$Lambda
implements Supplier {
    private final StreamCodec.19 arg$1;
    private final UnaryOperator arg$2;
    private static transient /* synthetic */ String gmIVDJrZYX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StreamCodec$19$$Lambda(StreamCodec.19 var1_1, UnaryOperator unaryOperator) {
        this.arg$1 = var1_1;
        this.arg$2 = unaryOperator;
    }

    @Override
    public Object get() {
        return this.arg$1.lambda$$0(this.arg$2);
    }
}

