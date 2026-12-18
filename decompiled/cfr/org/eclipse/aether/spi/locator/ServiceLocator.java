/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.locator;

import java.util.List;

@Deprecated
public interface ServiceLocator {
    public <T> T getService(Class<T> var1);

    public <T> List<T> getServices(Class<T> var1);
}

