/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.persistence;

import java.util.function.Function;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;

final class CraftPersistentDataContainer$$Lambda
implements Function {
    private static transient /* synthetic */ String UXWIFVsTkX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftPersistentDataContainer$$Lambda() {
    }

    public Object apply(Object object) {
        return ((CraftPersistentDataContainer)object).toTagCompound();
    }
}

