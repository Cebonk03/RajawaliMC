package com.universeprojects.registry.modifiers;

public interface IRegistryModifier {
   void bootStrap();

   default boolean reloadConditions() {
      return false;
   }
}
