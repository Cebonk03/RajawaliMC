// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.source;

import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.io.IOException;

public interface ProviderSource<I, C>
{
    C prepareContext(final I p0) throws IOException;
    
    void registerProviders(final EntrypointHandler p0, final C p1) throws Exception;
}
