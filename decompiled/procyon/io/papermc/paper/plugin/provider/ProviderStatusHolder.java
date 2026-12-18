// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider;

public interface ProviderStatusHolder
{
    ProviderStatus getLastProvidedStatus();
    
    void setStatus(final ProviderStatus p0);
}
