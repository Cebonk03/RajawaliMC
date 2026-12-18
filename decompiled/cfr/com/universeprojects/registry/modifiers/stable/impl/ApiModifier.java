/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldTickEvent;
import org.bukkit.plugin.RegisteredListener;
import org.dreeam.leaf.event.player.PlayerInventoryOverflowEvent;

public class ApiModifier
implements IRegistryModifier {
    private static transient /* synthetic */ String QKnroBdXdO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        HandlerList handlerList;
        if (PlayerInventoryOverflowEvent.getHandlerList().getRegisteredListeners().length > 0) {
            handlerList = PlayerInventoryOverflowEvent.getHandlerList();
            for (RegisteredListener registeredListener : handlerList.getRegisteredListeners()) {
                if (!registeredListener.getListener().getClass().getName().contains("fairyproject")) continue;
                handlerList.unregister(registeredListener);
            }
        }
        if (WorldTickEvent.getHandlerList().getRegisteredListeners().length > 0) {
            handlerList = WorldTickEvent.getHandlerList();
            for (RegisteredListener registeredListener : handlerList.getRegisteredListeners()) {
                if (!registeredListener.getListener().getClass().getName().contains("fairyproject")) continue;
                handlerList.unregister(registeredListener);
            }
        }
    }

    @Override
    public boolean reloadConditions() {
        return true;
    }
}

