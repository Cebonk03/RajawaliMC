/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.impl;

public interface RepositorySystemLifecycle {
    public void systemEnded();

    public void addOnSystemEndedHandler(Runnable var1);
}

