package io.papermc.paper.plugin.entrypoint.classloader;

import io.papermc.paper.plugin.configuration.PluginMeta;
import net.kyori.adventure.util.Services;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public interface ClassloaderBytecodeModifier {
   static ClassloaderBytecodeModifier bytecodeModifier() {
      return ClassloaderBytecodeModifier.Provider.INSTANCE;
   }

   byte[] modify(PluginMeta var1, byte[] var2);

   class Provider {
      private static final ClassloaderBytecodeModifier INSTANCE = Services.service(ClassloaderBytecodeModifier.class).orElseThrow();
   }
}
