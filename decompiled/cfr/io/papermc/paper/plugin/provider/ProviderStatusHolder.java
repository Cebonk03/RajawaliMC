/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider;

import io.papermc.paper.plugin.provider.ProviderStatus;

public interface ProviderStatusHolder {
    public ProviderStatus getLastProvidedStatus();

    public void setStatus(ProviderStatus var1);
}

