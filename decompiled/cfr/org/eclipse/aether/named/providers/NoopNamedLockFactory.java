/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.named.providers;

import java.util.concurrent.TimeUnit;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;
import org.eclipse.aether.named.support.NamedLockSupport;

@Singleton
@Named(value="noop")
public class NoopNamedLockFactory
extends NamedLockFactorySupport {
    public static final String NAME = "noop";
    private static transient /* synthetic */ String sJxMhNgpab = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    protected NoopNamedLock createLock(String name) {
        return new NoopNamedLock(name, this);
    }

    private static final class NoopNamedLock
    extends NamedLockSupport {
        private static transient /* synthetic */ String QjFqdQwlft = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private NoopNamedLock(String name, NamedLockFactorySupport factory) {
            super(name, factory);
        }

        @Override
        protected boolean doLockShared(long time, TimeUnit unit) {
            return true;
        }

        @Override
        protected boolean doLockExclusively(long time, TimeUnit unit) {
            return true;
        }

        @Override
        protected void doUnlock() {
        }
    }
}

