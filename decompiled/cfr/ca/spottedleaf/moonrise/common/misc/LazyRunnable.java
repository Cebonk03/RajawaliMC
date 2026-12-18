/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.lang.invoke.VarHandle;

public final class LazyRunnable
implements Runnable {
    private volatile Runnable toRun;
    private static final VarHandle TO_RUN_HANDLE = ConcurrentUtil.getVarHandle(LazyRunnable.class, "toRun", Runnable.class);
    private static transient /* synthetic */ String SPBbykgNDO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void setRunnable(Runnable run) {
        Runnable prev = TO_RUN_HANDLE.compareAndExchange(this, null, run);
        if (prev != null) {
            throw new IllegalStateException("Runnable already set");
        }
    }

    @Override
    public void run() {
        TO_RUN_HANDLE.getVolatile(this).run();
    }
}

