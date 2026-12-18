/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.metadata.pack;

import java.util.function.Function;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.util.InclusiveRange;

final class PackFormat$$Lambda
implements Function {
    private final int arg$1;
    private static transient /* synthetic */ String iEExqTFFzv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PackFormat$$Lambda(int n) {
        this.arg$1 = n;
    }

    public Object apply(Object object) {
        return PackFormat.lambda$packCodec$3(this.arg$1, (InclusiveRange)object);
    }
}

