/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.internal.impl.LocalPathPrefixComposer;

public interface LocalPathPrefixComposerFactory {
    public LocalPathPrefixComposer createComposer(RepositorySystemSession var1);
}

