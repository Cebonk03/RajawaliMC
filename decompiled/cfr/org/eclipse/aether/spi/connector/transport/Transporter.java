/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.transport;

import java.io.Closeable;
import org.eclipse.aether.spi.connector.transport.GetTask;
import org.eclipse.aether.spi.connector.transport.PeekTask;
import org.eclipse.aether.spi.connector.transport.PutTask;

public interface Transporter
extends Closeable {
    public static final int ERROR_OTHER = 0;
    public static final int ERROR_NOT_FOUND = 1;

    public int classify(Throwable var1);

    public void peek(PeekTask var1) throws Exception;

    public void get(GetTask var1) throws Exception;

    public void put(PutTask var1) throws Exception;

    @Override
    public void close();
}

