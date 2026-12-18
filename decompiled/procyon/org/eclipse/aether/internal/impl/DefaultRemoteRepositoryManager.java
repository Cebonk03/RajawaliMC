// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.RepositoryCache;
import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.Authentication;
import java.util.ListIterator;
import java.util.Iterator;
import org.eclipse.aether.repository.ProxySelector;
import org.eclipse.aether.repository.AuthenticationSelector;
import org.eclipse.aether.repository.MirrorSelector;
import java.util.Collection;
import java.util.ArrayList;
import org.eclipse.aether.repository.RemoteRepository;
import java.util.List;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.spi.connector.checksum.ChecksumPolicyProvider;
import org.eclipse.aether.impl.UpdatePolicyAnalyzer;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.RemoteRepositoryManager;

@Singleton
@Named
public class DefaultRemoteRepositoryManager implements RemoteRepositoryManager, Service
{
    private static final Logger LOGGER;
    private UpdatePolicyAnalyzer updatePolicyAnalyzer;
    private ChecksumPolicyProvider checksumPolicyProvider;
    
    @Deprecated
    public DefaultRemoteRepositoryManager() {
    }
    
    @Inject
    public DefaultRemoteRepositoryManager(final UpdatePolicyAnalyzer updatePolicyAnalyzer, final ChecksumPolicyProvider checksumPolicyProvider) {
        this.setUpdatePolicyAnalyzer(updatePolicyAnalyzer);
        this.setChecksumPolicyProvider(checksumPolicyProvider);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setUpdatePolicyAnalyzer(locator.getService(UpdatePolicyAnalyzer.class));
        this.setChecksumPolicyProvider(locator.getService(ChecksumPolicyProvider.class));
    }
    
    public DefaultRemoteRepositoryManager setUpdatePolicyAnalyzer(final UpdatePolicyAnalyzer updatePolicyAnalyzer) {
        this.updatePolicyAnalyzer = Objects.requireNonNull(updatePolicyAnalyzer, "update policy analyzer cannot be null");
        return this;
    }
    
    public DefaultRemoteRepositoryManager setChecksumPolicyProvider(final ChecksumPolicyProvider checksumPolicyProvider) {
        this.checksumPolicyProvider = Objects.requireNonNull(checksumPolicyProvider, "checksum policy provider cannot be null");
        return this;
    }
    
    @Override
    public List<RemoteRepository> aggregateRepositories(final RepositorySystemSession session, final List<RemoteRepository> dominantRepositories, final List<RemoteRepository> recessiveRepositories, final boolean recessiveIsRaw) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(dominantRepositories, "dominantRepositories cannot be null");
        Objects.requireNonNull(recessiveRepositories, "recessiveRepositories cannot be null");
        if (recessiveRepositories.isEmpty()) {
            return dominantRepositories;
        }
        final MirrorSelector mirrorSelector = session.getMirrorSelector();
        final AuthenticationSelector authSelector = session.getAuthenticationSelector();
        final ProxySelector proxySelector = session.getProxySelector();
        final List<RemoteRepository> result = new ArrayList<RemoteRepository>(dominantRepositories);
    Label_0074:
        for (RemoteRepository repository : recessiveRepositories) {
            final RemoteRepository recessiveRepository = repository;
            if (recessiveIsRaw) {
                final RemoteRepository mirrorRepository = mirrorSelector.getMirror(recessiveRepository);
                if (mirrorRepository != null) {
                    this.logMirror(session, recessiveRepository, mirrorRepository);
                    repository = mirrorRepository;
                }
            }
            final String key = this.getKey(repository);
            final ListIterator<RemoteRepository> it = result.listIterator();
            while (it.hasNext()) {
                final RemoteRepository dominantRepository = it.next();
                if (key.equals(this.getKey(dominantRepository))) {
                    if (!dominantRepository.getMirroredRepositories().isEmpty() && !repository.getMirroredRepositories().isEmpty()) {
                        final RemoteRepository mergedRepository = this.mergeMirrors(session, dominantRepository, repository);
                        if (mergedRepository != dominantRepository) {
                            it.set(mergedRepository);
                        }
                        continue Label_0074;
                    }
                    continue Label_0074;
                }
            }
            if (recessiveIsRaw) {
                RemoteRepository.Builder builder = null;
                final Authentication auth = authSelector.getAuthentication(repository);
                if (auth != null) {
                    builder = new RemoteRepository.Builder(repository);
                    builder.setAuthentication(auth);
                }
                final Proxy proxy = proxySelector.getProxy(repository);
                if (proxy != null) {
                    if (builder == null) {
                        builder = new RemoteRepository.Builder(repository);
                    }
                    builder.setProxy(proxy);
                }
                if (builder != null) {
                    repository = builder.build();
                }
            }
            result.add(repository);
        }
        return result;
    }
    
    private void logMirror(final RepositorySystemSession session, final RemoteRepository original, final RemoteRepository mirror) {
        if (!DefaultRemoteRepositoryManager.LOGGER.isDebugEnabled()) {
            return;
        }
        final RepositoryCache cache = session.getCache();
        if (cache != null) {
            final Object key = new DefaultRemoteRepositoryManager.LoggedMirror(original, mirror);
            if (cache.get(session, key) != null) {
                return;
            }
            cache.put(session, key, (Object)Boolean.TRUE);
        }
        DefaultRemoteRepositoryManager.LOGGER.debug("Using mirror {} ({}) for {} ({}).", mirror.getId(), mirror.getUrl(), original.getId(), original.getUrl());
    }
    
    private String getKey(final RemoteRepository repository) {
        return repository.getId();
    }
    
    private RemoteRepository mergeMirrors(final RepositorySystemSession session, final RemoteRepository dominant, final RemoteRepository recessive) {
        RemoteRepository.Builder merged = null;
        RepositoryPolicy releases = null;
        RepositoryPolicy snapshots = null;
    Label_0020:
        for (final RemoteRepository rec : recessive.getMirroredRepositories()) {
            final String recKey = this.getKey(rec);
            for (final RemoteRepository dom : dominant.getMirroredRepositories()) {
                if (recKey.equals(this.getKey(dom))) {
                    continue Label_0020;
                }
            }
            if (merged == null) {
                merged = new RemoteRepository.Builder(dominant);
                releases = dominant.getPolicy(false);
                snapshots = dominant.getPolicy(true);
            }
            releases = this.merge(session, releases, rec.getPolicy(false), false);
            snapshots = this.merge(session, snapshots, rec.getPolicy(true), false);
            merged.addMirroredRepository(rec);
        }
        if (merged == null) {
            return dominant;
        }
        return merged.setReleasePolicy(releases).setSnapshotPolicy(snapshots).build();
    }
    
    @Override
    public RepositoryPolicy getPolicy(final RepositorySystemSession session, final RemoteRepository repository, final boolean releases, final boolean snapshots) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        final RepositoryPolicy policy1 = releases ? repository.getPolicy(false) : null;
        final RepositoryPolicy policy2 = snapshots ? repository.getPolicy(true) : null;
        return this.merge(session, policy1, policy2, true);
    }
    
    private RepositoryPolicy merge(final RepositorySystemSession session, final RepositoryPolicy policy1, final RepositoryPolicy policy2, final boolean globalPolicy) {
        RepositoryPolicy policy3;
        if (policy2 == null) {
            if (globalPolicy) {
                policy3 = this.merge(policy1, session.getUpdatePolicy(), session.getChecksumPolicy());
            }
            else {
                policy3 = policy1;
            }
        }
        else if (policy1 == null) {
            if (globalPolicy) {
                policy3 = this.merge(policy2, session.getUpdatePolicy(), session.getChecksumPolicy());
            }
            else {
                policy3 = policy2;
            }
        }
        else if (!policy2.isEnabled()) {
            if (globalPolicy) {
                policy3 = this.merge(policy1, session.getUpdatePolicy(), session.getChecksumPolicy());
            }
            else {
                policy3 = policy1;
            }
        }
        else if (!policy1.isEnabled()) {
            if (globalPolicy) {
                policy3 = this.merge(policy2, session.getUpdatePolicy(), session.getChecksumPolicy());
            }
            else {
                policy3 = policy2;
            }
        }
        else {
            String checksums = session.getChecksumPolicy();
            if (!globalPolicy || checksums == null || checksums.isEmpty()) {
                checksums = this.checksumPolicyProvider.getEffectiveChecksumPolicy(session, policy1.getChecksumPolicy(), policy2.getChecksumPolicy());
            }
            String updates = session.getUpdatePolicy();
            if (!globalPolicy || updates == null || updates.isEmpty()) {
                updates = this.updatePolicyAnalyzer.getEffectiveUpdatePolicy(session, policy1.getUpdatePolicy(), policy2.getUpdatePolicy());
            }
            policy3 = new RepositoryPolicy(true, updates, checksums);
        }
        return policy3;
    }
    
    private RepositoryPolicy merge(RepositoryPolicy policy, String updates, String checksums) {
        if (policy != null) {
            if (updates == null || updates.isEmpty()) {
                updates = policy.getUpdatePolicy();
            }
            if (checksums == null || checksums.isEmpty()) {
                checksums = policy.getChecksumPolicy();
            }
            if (!policy.getUpdatePolicy().equals(updates) || !policy.getChecksumPolicy().equals(checksums)) {
                policy = new RepositoryPolicy(policy.isEnabled(), updates, checksums);
            }
        }
        return policy;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultRemoteRepositoryManager.class);
    }
}
