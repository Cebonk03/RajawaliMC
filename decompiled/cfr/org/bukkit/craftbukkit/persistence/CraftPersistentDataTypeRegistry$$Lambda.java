/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.persistence;

import java.util.function.Function;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;

final class CraftPersistentDataTypeRegistry$$Lambda
implements Function {
    private final CraftPersistentDataTypeRegistry arg$1;
    private static transient /* synthetic */ String AfAtkBrPbl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftPersistentDataTypeRegistry$$Lambda(CraftPersistentDataTypeRegistry craftPersistentDataTypeRegistry) {
        this.arg$1 = craftPersistentDataTypeRegistry;
    }

    public Object apply(Object object) {
        return this.arg$1.createAdapter((Class)object);
    }
}

