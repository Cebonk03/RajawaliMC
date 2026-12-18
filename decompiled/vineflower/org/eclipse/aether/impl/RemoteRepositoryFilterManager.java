package org.eclipse.aether.impl;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.spi.connector.filter.RemoteRepositoryFilter;

public interface RemoteRepositoryFilterManager {
   RemoteRepositoryFilter getRemoteRepositoryFilter(RepositorySystemSession var1);
}
