/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.source;

import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.io.IOException;

public interface ProviderSource<I, C> {
    public C prepareContext(I var1) throws IOException;

    public void registerProviders(EntrypointHandler var1, C var2) throws Exception;
}

