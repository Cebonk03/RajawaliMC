package com.universeprojects.registry;

import com.universeprojects.registry.impl.StableRegistryEditor;

public final class RegistryManager {
   private static final IRegistryEditor[] REGISTRY_EDITORS = new IRegistryEditor[]{new StableRegistryEditor()};

   private RegistryManager() {
   }

   public static void bootStrap() {
      for (IRegistryEditor registryEditor : REGISTRY_EDITORS) {
         registryEditor.bootStrap();
      }
   }

   public static void reload() {
      for (IRegistryEditor registryEditor : REGISTRY_EDITORS) {
         registryEditor.reload();
      }
   }
}
