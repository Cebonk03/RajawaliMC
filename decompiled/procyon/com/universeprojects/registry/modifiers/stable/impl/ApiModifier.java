// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import org.bukkit.plugin.RegisteredListener;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldTickEvent;
import org.dreeam.leaf.event.player.PlayerInventoryOverflowEvent;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public class ApiModifier implements IRegistryModifier
{
    @Override
    public void bootStrap() {
        if (PlayerInventoryOverflowEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final HandlerList handlerList = PlayerInventoryOverflowEvent.getHandlerList();
            for (final RegisteredListener registeredListener : handlerList.getRegisteredListeners()) {
                if (registeredListener.getListener().getClass().getName().contains("fairyproject")) {
                    handlerList.unregister(registeredListener);
                }
            }
        }
        if (WorldTickEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final HandlerList handlerList = WorldTickEvent.getHandlerList();
            for (final RegisteredListener registeredListener : handlerList.getRegisteredListeners()) {
                if (registeredListener.getListener().getClass().getName().contains("fairyproject")) {
                    handlerList.unregister(registeredListener);
                }
            }
        }
    }
    
    @Override
    public boolean reloadConditions() {
        return true;
    }
}
