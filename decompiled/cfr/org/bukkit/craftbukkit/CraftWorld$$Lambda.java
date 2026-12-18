/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import java.util.function.Function;
import org.bukkit.World;
import org.bukkit.generator.WorldInfo;

final class CraftWorld$$Lambda
implements Function {
    private static transient /* synthetic */ String wPyCYPfffR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftWorld$$Lambda() {
    }

    public Object apply(Object object) {
        return ((WorldInfo)((World)object)).getUID();
    }
}

