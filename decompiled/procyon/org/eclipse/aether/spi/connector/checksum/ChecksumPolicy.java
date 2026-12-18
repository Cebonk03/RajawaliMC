// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.connector.checksum;

import org.eclipse.aether.transfer.ChecksumFailureException;

public interface ChecksumPolicy
{
    boolean onChecksumMatch(final String p0, final ChecksumPolicy.ChecksumKind p1);
    
    void onChecksumMismatch(final String p0, final ChecksumPolicy.ChecksumKind p1, final ChecksumFailureException p2) throws ChecksumFailureException;
    
    void onChecksumError(final String p0, final ChecksumPolicy.ChecksumKind p1, final ChecksumFailureException p2) throws ChecksumFailureException;
    
    void onNoMoreChecksums() throws ChecksumFailureException;
    
    void onTransferRetry();
    
    boolean onTransferChecksumFailure(final ChecksumFailureException p0);
}
