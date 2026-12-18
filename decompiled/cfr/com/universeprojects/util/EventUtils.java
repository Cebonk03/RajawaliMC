/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.world.GenericGameEvent;

public class EventUtils {
    public static boolean HAS_GAME_EVENT_LISTENERS;
    public static boolean HAS_BLOCK_PHYSIC_LISTENERS;
    private static transient /* synthetic */ String idTCrHcODU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void tick() {
        HAS_GAME_EVENT_LISTENERS = GenericGameEvent.getHandlerList().getRegisteredListeners().length > 0;
        HAS_BLOCK_PHYSIC_LISTENERS = BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0;
    }
}

