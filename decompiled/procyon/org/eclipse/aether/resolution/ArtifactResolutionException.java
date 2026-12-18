// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.resolution;

import org.eclipse.aether.transfer.RepositoryOfflineException;
import org.eclipse.aether.transfer.ArtifactFilteredOutException;
import org.eclipse.aether.transfer.ArtifactNotFoundException;
import org.eclipse.aether.repository.LocalArtifactResult;
import java.util.Iterator;
import java.util.Collections;
import java.util.List;
import org.eclipse.aether.RepositoryException;

public class ArtifactResolutionException extends RepositoryException
{
    private final transient List<ArtifactResult> results;
    
    public ArtifactResolutionException(final List<ArtifactResult> results) {
        super(getMessage(results), getCause(results));
        this.results = ((results != null) ? results : Collections.emptyList());
    }
    
    public ArtifactResolutionException(final List<ArtifactResult> results, final String message) {
        super(message, getCause(results));
        this.results = ((results != null) ? results : Collections.emptyList());
    }
    
    public ArtifactResolutionException(final List<ArtifactResult> results, final String message, final Throwable cause) {
        super(message, cause);
        this.results = ((results != null) ? results : Collections.emptyList());
    }
    
    public List<ArtifactResult> getResults() {
        return this.results;
    }
    
    public ArtifactResult getResult() {
        return (this.results != null && !this.results.isEmpty()) ? this.results.get(0) : null;
    }
    
    private static String getMessage(final List<? extends ArtifactResult> results) {
        final StringBuilder buffer = new StringBuilder(256);
        buffer.append("The following artifacts could not be resolved: ");
        String sep = "";
        for (final ArtifactResult result : results) {
            if (!result.isResolved()) {
                buffer.append(sep);
                buffer.append(result.getRequest().getArtifact());
                final LocalArtifactResult localResult = result.getLocalArtifactResult();
                if (localResult != null) {
                    buffer.append(" (");
                    if (localResult.getFile() != null) {
                        buffer.append("present");
                        if (!localResult.isAvailable()) {
                            buffer.append(", but unavailable");
                        }
                    }
                    else {
                        buffer.append("absent");
                    }
                    buffer.append(")");
                }
                sep = ", ";
            }
        }
        final Throwable cause = getCause(results);
        if (cause != null) {
            buffer.append(": ").append(cause.getMessage());
        }
        return buffer.toString();
    }
    
    private static Throwable getCause(final List<? extends ArtifactResult> results) {
        for (final ArtifactResult result : results) {
            if (!result.isResolved()) {
                Throwable notFound = null;
                Throwable offline = null;
                for (final Throwable t : result.getExceptions()) {
                    if (!(t instanceof ArtifactNotFoundException)) {
                        return t;
                    }
                    if (notFound == null || notFound instanceof ArtifactFilteredOutException) {
                        notFound = t;
                    }
                    if (offline != null || !(t.getCause() instanceof RepositoryOfflineException)) {
                        continue;
                    }
                    offline = t;
                }
                if (offline != null) {
                    return offline;
                }
                if (notFound != null) {
                    return notFound;
                }
                continue;
            }
        }
        return null;
    }
}
