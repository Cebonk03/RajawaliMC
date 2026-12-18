/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.repository;

import org.eclipse.aether.repository.Authentication;
import org.eclipse.aether.repository.RemoteRepository;

public interface AuthenticationSelector {
    public Authentication getAuthentication(RemoteRepository var1);
}

