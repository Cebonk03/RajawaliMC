/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.google.common.base.Supplier;
import org.bukkit.Material;

final class Material$$Lambda
implements Supplier {
    private final Material arg$1;
    private static transient /* synthetic */ String SkPynkZXhS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Material$$Lambda(Material material) {
        this.arg$1 = material;
    }

    @Override
    public Object get() {
        return this.arg$1.lambda$new$1();
    }
}

