// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;
import org.eclipse.aether.RepositorySystemSession;

public interface RemoteRepositoryFilterManager
{
    RemoteRepositoryFilter getRemoteRepositoryFilter(final RepositorySystemSession p0);
}
