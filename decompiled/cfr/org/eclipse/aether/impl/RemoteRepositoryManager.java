/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

import java.util.List;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.RepositoryPolicy;

public interface RemoteRepositoryManager {
    public List<RemoteRepository> aggregateRepositories(RepositorySystemSession var1, List<RemoteRepository> var2, List<RemoteRepository> var3, boolean var4);

    public RepositoryPolicy getPolicy(RepositorySystemSession var1, RemoteRepository var2, boolean var3, boolean var4);
}

