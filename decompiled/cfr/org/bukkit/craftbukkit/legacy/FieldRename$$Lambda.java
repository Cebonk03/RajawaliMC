/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy;

import java.util.function.BiFunction;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.legacy.fieldrename.FieldRenameData;
import org.bukkit.craftbukkit.util.ApiVersion;

final class FieldRename$$Lambda
implements BiFunction {
    private final FieldRenameData arg$1;
    private static transient /* synthetic */ String ZNethKVElq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FieldRename$$Lambda(FieldRenameData fieldRenameData) {
        this.arg$1 = fieldRenameData;
    }

    public Object apply(Object object, Object object2) {
        return this.arg$1.getReplacement((NamespacedKey)object, (ApiVersion)object2);
    }
}

