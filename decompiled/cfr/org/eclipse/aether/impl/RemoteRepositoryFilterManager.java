/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;

public interface RemoteRepositoryFilterManager {
    public RemoteRepositoryFilter getRemoteRepositoryFilter(RepositorySystemSession var1);
}

