package io.papermc.paper.plugin.entrypoint;

import io.papermc.paper.plugin.provider.PluginProvider;

public interface EntrypointHandler {
   <T> void register(Entrypoint<T> var1, PluginProvider<T> var2);

   void enter(Entrypoint<?> var1);
}
