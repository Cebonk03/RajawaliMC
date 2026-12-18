package com.universeprojects.registry;

import com.universeprojects.registry.modifiers.IRegistryModifier;

public interface IRegistryEditor {
   default void bootStrap() {
      for (IRegistryModifier registryModifier : this.registryModifiers()) {
         registryModifier.bootStrap();
      }
   }

   default void reload() {
      for (IRegistryModifier registryModifier : this.registryModifiers()) {
         if (registryModifier.reloadConditions()) {
            registryModifier.bootStrap();
         }
      }
   }

   IRegistryModifier[] registryModifiers();
}
