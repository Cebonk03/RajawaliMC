package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldTickEvent;
import org.bukkit.plugin.RegisteredListener;
import org.dreeam.leaf.event.player.PlayerInventoryOverflowEvent;

public class ApiModifier implements IRegistryModifier {
   @Override
   public void bootStrap() {
      if (PlayerInventoryOverflowEvent.getHandlerList().getRegisteredListeners().length > 0) {
         HandlerList handlerList = PlayerInventoryOverflowEvent.getHandlerList();

         for (RegisteredListener registeredListener : handlerList.getRegisteredListeners()) {
            if (registeredListener.getListener().getClass().getName().contains("fairyproject")) {
               handlerList.unregister(registeredListener);
            }
         }
      }

      if (WorldTickEvent.getHandlerList().getRegisteredListeners().length > 0) {
         HandlerList handlerList = WorldTickEvent.getHandlerList();

         for (RegisteredListener registeredListener : handlerList.getRegisteredListeners()) {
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
