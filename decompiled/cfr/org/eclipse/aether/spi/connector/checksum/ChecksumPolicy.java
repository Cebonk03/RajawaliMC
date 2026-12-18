/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.connector.checksum;

import org.eclipse.aether.transfer.ChecksumFailureException;

public interface ChecksumPolicy {
    public boolean onChecksumMatch(String var1, ChecksumKind var2);

    public void onChecksumMismatch(String var1, ChecksumKind var2, ChecksumFailureException var3) throws ChecksumFailureException;

    public void onChecksumError(String var1, ChecksumKind var2, ChecksumFailureException var3) throws ChecksumFailureException;

    public void onNoMoreChecksums() throws ChecksumFailureException;

    public void onTransferRetry();

    public boolean onTransferChecksumFailure(ChecksumFailureException var1);

    public static enum ChecksumKind {
        REMOTE_EXTERNAL,
        REMOTE_INCLUDED,
        PROVIDED;

    }
}

