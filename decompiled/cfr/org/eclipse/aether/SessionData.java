/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether;

import java.util.function.Supplier;

public interface SessionData {
    public void set(Object var1, Object var2);

    public boolean set(Object var1, Object var2, Object var3);

    public Object get(Object var1);

    public Object computeIfAbsent(Object var1, Supplier<Object> var2);
}

