package io.papermc.paper.plugin.provider;

public interface ProviderStatusHolder {
   ProviderStatus getLastProvidedStatus();

   void setStatus(ProviderStatus var1);
}
