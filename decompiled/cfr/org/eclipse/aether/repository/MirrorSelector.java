/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.repository;

import org.eclipse.aether.repository.RemoteRepository;

public interface MirrorSelector {
    public RemoteRepository getMirror(RemoteRepository var1);
}

