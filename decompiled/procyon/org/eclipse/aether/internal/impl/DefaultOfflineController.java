// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.transfer.RepositoryOfflineException;
import java.util.Objects;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import java.util.regex.Pattern;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.impl.OfflineController;

@Singleton
@Named
public class DefaultOfflineController implements OfflineController
{
    static final String CONFIG_PROP_OFFLINE_PROTOCOLS = "aether.offline.protocols";
    static final String CONFIG_PROP_OFFLINE_HOSTS = "aether.offline.hosts";
    private static final Pattern SEP;
    
    @Override
    public void checkOffline(final RepositorySystemSession session, final RemoteRepository repository) throws RepositoryOfflineException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        if (this.isOfflineProtocol(session, repository) || this.isOfflineHost(session, repository)) {
            return;
        }
        throw new RepositoryOfflineException(repository);
    }
    
    private boolean isOfflineProtocol(final RepositorySystemSession session, final RemoteRepository repository) {
        final String[] protocols = this.getConfig(session, "aether.offline.protocols");
        if (protocols != null) {
            final String protocol = repository.getProtocol();
            if (protocol.length() > 0) {
                for (final String p : protocols) {
                    if (p.equalsIgnoreCase(protocol)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private boolean isOfflineHost(final RepositorySystemSession session, final RemoteRepository repository) {
        final String[] hosts = this.getConfig(session, "aether.offline.hosts");
        if (hosts != null) {
            final String host = repository.getHost();
            if (host.length() > 0) {
                for (final String h : hosts) {
                    if (h.equalsIgnoreCase(host)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private String[] getConfig(final RepositorySystemSession session, final String key) {
        final String value = ConfigUtils.getString(session, "", key).trim();
        if (value.isEmpty()) {
            return null;
        }
        return DefaultOfflineController.SEP.split(value);
    }
    
    static {
        SEP = Pattern.compile("\\s*,\\s*");
    }
}
