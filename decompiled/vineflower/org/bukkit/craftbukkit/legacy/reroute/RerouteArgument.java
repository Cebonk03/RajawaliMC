package org.bukkit.craftbukkit.legacy.reroute;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;

public record RerouteArgument(Type type, Type sourceType, boolean injectPluginName, boolean injectPluginVersion, @Nullable String injectCompatibility) {
   public int instruction() {
      if (!this.injectPluginName() && !this.injectPluginVersion() && this.injectCompatibility() == null) {
         return this.type.getOpcode(21);
      } else {
         throw new IllegalStateException(String.format("Cannot get instruction for plugin name / version argument / compatibility: %s", this));
      }
   }
}
