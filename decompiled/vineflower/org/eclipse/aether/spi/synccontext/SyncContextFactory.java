package org.eclipse.aether.spi.synccontext;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.SyncContext;

public interface SyncContextFactory {
   SyncContext newInstance(RepositorySystemSession var1, boolean var2);
}
