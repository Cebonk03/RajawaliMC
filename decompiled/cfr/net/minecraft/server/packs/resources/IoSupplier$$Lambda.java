/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.resources;

import java.nio.file.Path;
import net.minecraft.server.packs.resources.IoSupplier;

final class IoSupplier$$Lambda
implements IoSupplier {
    private final Path arg$1;
    private static transient /* synthetic */ String jyxNSpdkyS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IoSupplier$$Lambda(Path path) {
        this.arg$1 = path;
    }

    public Object get() {
        return IoSupplier.lambda$create$0(this.arg$1);
    }
}

