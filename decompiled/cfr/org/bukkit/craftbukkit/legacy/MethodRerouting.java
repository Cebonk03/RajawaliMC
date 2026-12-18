/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy;

import org.bukkit.craftbukkit.legacy.reroute.NotInBukkit;
import org.bukkit.event.entity.EntityCombustEvent;

public class MethodRerouting {
    private static transient /* synthetic */ String vnlzWxZdYt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @NotInBukkit
    public static int getDuration(EntityCombustEvent event) {
        return (int)event.getDuration();
    }
}

