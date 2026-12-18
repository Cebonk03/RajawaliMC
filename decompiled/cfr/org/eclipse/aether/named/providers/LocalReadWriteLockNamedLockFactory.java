/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.named.providers;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;
import org.eclipse.aether.named.support.ReadWriteLockNamedLock;

@Singleton
@Named(value="rwlock-local")
public class LocalReadWriteLockNamedLockFactory
extends NamedLockFactorySupport {
    public static final String NAME = "rwlock-local";
    private static transient /* synthetic */ String dFZPPqOAdu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    protected ReadWriteLockNamedLock createLock(String name) {
        return new ReadWriteLockNamedLock(name, this, new ReentrantReadWriteLock());
    }
}

