/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.repository;

import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.RemoteRepository;

public interface ProxySelector {
    public Proxy getProxy(RemoteRepository var1);
}

