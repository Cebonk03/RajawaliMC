// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.world.GenericGameEvent;

public class EventUtils
{
    public static boolean HAS_GAME_EVENT_LISTENERS;
    public static boolean HAS_BLOCK_PHYSIC_LISTENERS;
    
    public static void tick() {
        EventUtils.HAS_GAME_EVENT_LISTENERS = (GenericGameEvent.getHandlerList().getRegisteredListeners().length > 0);
        EventUtils.HAS_BLOCK_PHYSIC_LISTENERS = (BlockPhysicsEvent.getHandlerList().getRegisteredListeners().length > 0);
    }
}
